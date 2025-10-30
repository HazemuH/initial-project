package com.biomedilab.common.specification.config;

import com.biomedilab.common.specification.annotation.EnableQuerySpecification;
import com.biomedilab.common.specification.annotation.QuerySpecificationBuilder;
import com.biomedilab.common.specification.builder.EntitySpecificationBuilder;
import com.biomedilab.common.specification.executor.OperationExecutorWrapper;
import com.biomedilab.common.specification.factory.QuerySpecificationBuilderFactoryBean;
import com.biomedilab.common.specification.resolver.EqualResolver;
import com.biomedilab.common.specification.resolver.FieldResolver;
import com.biomedilab.common.specification.resolver.GreaterThanEqualResolver;
import com.biomedilab.common.specification.resolver.LessThanEqualResolver;
import com.biomedilab.common.specification.resolver.OperationExecutorResolver;
import com.biomedilab.common.specification.resolver.OperationExecutorWrapperResolver;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanClassLoaderAware;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.annotation.AnnotatedBeanDefinition;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.BeanDefinitionHolder;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.BeanDefinitionReaderUtils;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.context.ResourceLoaderAware;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.io.ResourceLoader;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.util.Assert;
import org.springframework.util.ClassUtils;
import org.springframework.util.StringUtils;

import java.beans.Introspector;
import java.lang.annotation.Annotation;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class QuerySpecificationRegistrar
    implements ImportBeanDefinitionRegistrar, ResourceLoaderAware, BeanClassLoaderAware, BeanFactoryAware {

    private ResourceLoader resourceLoader;

    private ClassLoader classLoader;

    private OperationExecutorWrapperResolver operationExecutorWrapperResolver;

    @Override
    public void setResourceLoader(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    @Override
    public void setBeanClassLoader(ClassLoader classLoader) {
        this.classLoader = classLoader;
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        OperationExecutorResolver operationExecutorResolver = new OperationExecutorResolver();
        operationExecutorResolver.setFieldResolver(new FieldResolver());
        operationExecutorResolver.setBeanFactory(beanFactory);
        operationExecutorWrapperResolver = new OperationExecutorWrapperResolver(new EqualResolver(),
            new LessThanEqualResolver(), new GreaterThanEqualResolver(), operationExecutorResolver);
    }

    @Override
    public void registerBeanDefinitions(AnnotationMetadata importingClassMetadata, BeanDefinitionRegistry registry) {
        ClassPathScanningCandidateComponentProvider scanner = getScanner();
        scanner.setResourceLoader(this.resourceLoader);

        Set<String> basePackages = getBasePackages(importingClassMetadata);
        AnnotationTypeFilter annotationTypeFilter = new AnnotationTypeFilter(QuerySpecificationBuilder.class);
        scanner.addIncludeFilter(annotationTypeFilter);

        for (String basePackage : basePackages) {
            Set<BeanDefinition> candidateComponents = scanner.findCandidateComponents(basePackage);
            for (BeanDefinition candidateComponent : candidateComponents) {
                if (candidateComponent instanceof AnnotatedBeanDefinition) {
                    registerSpecificationBuilder(candidateComponent, registry);
                }
            }
        }

    }

    protected Set<String> getBasePackages(AnnotationMetadata importingClassMetadata) {
        Map<String, Object> attributes = importingClassMetadata
            .getAnnotationAttributes(EnableQuerySpecification.class.getCanonicalName());

        Set<String> basePackages = new HashSet<>();
        for (String pkg : (String[]) attributes.get("value")) {
            if (StringUtils.hasText(pkg)) {
                basePackages.add(pkg);
            }
        }
        for (String pkg : (String[]) attributes.get("basePackages")) {
            if (StringUtils.hasText(pkg)) {
                basePackages.add(pkg);
            }
        }
        for (Class<?> clazz : (Class[]) attributes.get("basePackageClasses")) {
            basePackages.add(ClassUtils.getPackageName(clazz));
        }

        if (basePackages.isEmpty()) {
            basePackages.add(ClassUtils.getPackageName(importingClassMetadata.getClassName()));
        }
        return basePackages;
    }

    protected ClassPathScanningCandidateComponentProvider getScanner() {
        return new ClassPathScanningCandidateComponentProvider(false) {

            @Override
            protected boolean isCandidateComponent(AnnotatedBeanDefinition beanDefinition) {
                if (beanDefinition.getMetadata().isIndependent()) {
                    if (beanDefinition.getMetadata().isInterface()
                        && beanDefinition.getMetadata().getInterfaceNames().length == 1 && Annotation.class.getName()
                        .equals(beanDefinition.getMetadata().getInterfaceNames()[0])) {
                        try {
                            Class<?> target = ClassUtils.forName(beanDefinition.getMetadata().getClassName(),
                                QuerySpecificationRegistrar.this.classLoader);
                            return !target.isAnnotation();
                        } catch (Exception ex) {
                            this.logger
                                .error("Could not load target class: " + beanDefinition.getMetadata().getClassName(),
                                    ex);

                        }
                    }
                    return true;
                }
                return false;

            }
        };
    }

    private void registerSpecificationBuilder(BeanDefinition candidateComponent, BeanDefinitionRegistry registry) {

        AnnotatedBeanDefinition beanDefinition = (AnnotatedBeanDefinition) candidateComponent;
        AnnotationMetadata annotationMetadata = beanDefinition.getMetadata();

        Assert.isTrue(annotationMetadata.isInterface(),
            "@QuerySpecificationBuilder can only be specified on an interface");

        Map<String, Object> attributes = annotationMetadata
            .getAnnotationAttributes(QuerySpecificationBuilder.class.getCanonicalName());

        String className = annotationMetadata.getClassName();
        OperationExecutorWrapper operationExecutorWrapper = this.resolveOperationExecutor(className);

        BeanDefinitionBuilder definition = BeanDefinitionBuilder
            .genericBeanDefinition(QuerySpecificationBuilderFactoryBean.class);
        definition.addPropertyValue("type", className);
        definition.addPropertyValue("operationExecutorWrapper", operationExecutorWrapper);
        definition.setAutowireMode(AbstractBeanDefinition.AUTOWIRE_BY_TYPE);

        AbstractBeanDefinition factoryBeanDefinition = definition.getBeanDefinition();
        beanDefinition.setPrimary(true);

        String alias = Optional.ofNullable(attributes)
            .map(annotationAttributes -> (String) annotationAttributes.get("qualifier"))
            .filter(StringUtils::hasText)
            .orElseGet(() -> Introspector.decapitalize(ClassUtils.getShortName(className)));

        BeanDefinitionHolder holder = new BeanDefinitionHolder(factoryBeanDefinition, className,
            new String[] { alias });
        BeanDefinitionReaderUtils.registerBeanDefinition(holder, registry);
    }

    private OperationExecutorWrapper resolveOperationExecutor(String className) {
        try {
            Class<?> target = ClassUtils.forName(className, QuerySpecificationRegistrar.this.classLoader);
            validate(target);
            return this.operationExecutorWrapperResolver.resolve(target);
        } catch (ClassNotFoundException ex) {
            throw new IllegalArgumentException(
                "Could not resolve operation executor caused by the loaded target class: " + className + " not found");
        }
    }

    private void validate(Class<?> type) {
        if (!containsSuperInterface(type, EntitySpecificationBuilder.class)) {
            throw new IllegalArgumentException(
                "Failed to create bean " + type.getSimpleName() + " caused not inheriting from "
                    + EntitySpecificationBuilder.class.getName());
        }
    }

    private boolean containsSuperInterface(Class<?> type, Class<?> interfaceType) {
        return Arrays.stream(type.getInterfaces())
            .map(interfaceClass -> containsSuperInterface(interfaceClass, interfaceType)).reduce((o1, o2) -> o1 || o2)
            .orElse(false) || interfaceType.equals(type);
    }

}
