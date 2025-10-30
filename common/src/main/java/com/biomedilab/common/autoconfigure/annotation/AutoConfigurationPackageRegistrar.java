package com.biomedilab.common.autoconfigure.annotation;

import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.boot.autoconfigure.AutoConfigurationPackages;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.AnnotationAttributes;
import org.springframework.core.annotation.Order;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.util.ClassUtils;

import java.util.Optional;
import java.util.stream.Stream;

@Order(Ordered.HIGHEST_PRECEDENCE)
class AutoConfigurationPackageRegistrar implements ImportBeanDefinitionRegistrar {

    @Override
    public void registerBeanDefinitions(AnnotationMetadata importingClassMetadata, BeanDefinitionRegistry registry) {

        AnnotationAttributes attributes = AnnotationAttributes
            .fromMap(importingClassMetadata.getAnnotationAttributes(AutoConfigurationPackageScan.class.getName()));
        String[] basePackages = Optional.ofNullable(attributes.getStringArray("basePackages"))
            .orElse(new String[] {});
        Class<?>[] basePackageClasses = Optional.ofNullable(attributes.getClassArray("basePackageClasses"))
            .orElse(new Class[] {});
        String[] packageNames = Stream
            .concat(Stream.of(basePackages), Stream.of(basePackageClasses).map(ClassUtils::getPackageName))
            .toArray(String[]::new);
        AutoConfigurationPackages.register(registry, packageNames);
    }
}
