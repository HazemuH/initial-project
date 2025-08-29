package com.bmi.common.quartz.annotation;

import org.quartz.CronTrigger;
import org.quartz.Job;
import org.quartz.JobDetail;
import org.quartz.JobExecutionContext;
import org.quartz.SimpleTrigger;
import org.quartz.Trigger;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.context.EmbeddedValueResolverAware;
import org.springframework.core.MethodIntrospector;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.scheduling.quartz.CronTriggerFactoryBean;
import org.springframework.scheduling.quartz.JobDetailFactoryBean;
import org.springframework.scheduling.quartz.SimpleTriggerFactoryBean;
import org.springframework.util.Assert;
import org.springframework.util.ClassUtils;
import org.springframework.util.ReflectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.util.StringValueResolver;

import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.quartz.SimpleTrigger.REPEAT_INDEFINITELY;
import static org.springframework.beans.factory.BeanFactoryUtils.GENERATED_BEAN_NAME_SEPARATOR;

public class QuartzScheduledAnnotationBeanFactoryPostProcessor implements
    Ordered, BeanFactoryAware, EmbeddedValueResolverAware, BeanFactoryPostProcessor, SmartInitializingSingleton {

    private static final long DEFAULT_START_DELAY = 0;

    private ConfigurableListableBeanFactory beanFactory;

    private BeanDefinitionRegistry registry;

    private StringValueResolver embeddedValueResolver;

    private final Map<Class<?>, String> jobDetailBeanNameByClass = new ConcurrentHashMap<>();

    private final Map<Class<?>, Set<String>> triggerBeanNamesByClass = new ConcurrentHashMap<>();

    @Override
    public int getOrder() {
        return LOWEST_PRECEDENCE;
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        Assert.isInstanceOf(ConfigurableListableBeanFactory.class, beanFactory);
        this.beanFactory = (ConfigurableListableBeanFactory) beanFactory;
        Assert.isInstanceOf(BeanDefinitionRegistry.class, beanFactory);
        this.registry = (BeanDefinitionRegistry) beanFactory;
    }

    @Override
    public void setEmbeddedValueResolver(StringValueResolver resolver) {
        this.embeddedValueResolver = resolver;
    }

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        Stream.of(beanFactory.getBeanNamesForType(Job.class)).forEach(beanName -> {
            Class<?> targetClass = beanFactory.getType(beanName);
            Map<Method, Set<QuartzScheduled>> quartzScheduledMethodsByMethod = MethodIntrospector
                .selectMethods(
                    targetClass,
                    (MethodIntrospector.MetadataLookup<Set<QuartzScheduled>>) method ->
                        AnnotatedElementUtils.getMergedRepeatableAnnotations(
                            method,
                            QuartzScheduled.class,
                            QuartzSchedules.class
                        )
                );
            quartzScheduledMethodsByMethod.entrySet().stream()
                .filter(entry -> !entry.getValue().isEmpty())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue))
                .forEach(
                    (method, quartzScheduledMethods) -> processQuartzScheduled(method, quartzScheduledMethods, beanName)
                );
        });
    }

    protected void processQuartzScheduled(
        Method method,
        Collection<QuartzScheduled> quartzScheduledMethods,
        String beanName
    ) {
        try {
            Class<?> targetClass = method.getDeclaringClass();
            Assert.isTrue(
                method.getParameterCount() == 1
                    && ClassUtils.isAssignable(JobExecutionContext.class, method.getParameterTypes()[0])
                    && ClassUtils.isAssignable(Job.class, targetClass),
                "Only method which implements Job interface may be annotated with @QuartzScheduled"
            );

            BeanDefinitionBuilder jobDetailBeanDefinitionBuilder = BeanDefinitionBuilder
                .genericBeanDefinition(JobDetailFactoryBean.class)
                .addPropertyValue("jobClass", targetClass)
                .addPropertyValue("durability", Boolean.TRUE)
                .addPropertyValue("requestsRecovery", Boolean.TRUE);
            String jobDetailBeanName = beanName + ClassUtils.getShortName(JobDetail.class);
            BeanDefinition jobDetailBeanDefinition = jobDetailBeanDefinitionBuilder.getBeanDefinition();
            registry.registerBeanDefinition(jobDetailBeanName, jobDetailBeanDefinition);
            jobDetailBeanNameByClass.put(targetClass, jobDetailBeanName);

            Set<String> triggerBeanNames = processTrigger(quartzScheduledMethods, beanName, jobDetailBeanName);
            triggerBeanNamesByClass.put(targetClass, triggerBeanNames);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(
                "Encountered invalid @QuartzScheduled method '" + method.getName() + "': " + e.getMessage()
            );
        }
    }

    protected Set<String> processTrigger(
        Collection<QuartzScheduled> quartzScheduledMethods,
        String beanName,
        String jobDetailBeanName
    ) {
        AtomicInteger cronTriggerCounter = new AtomicInteger();
        AtomicInteger simpleTriggerCounter = new AtomicInteger();
        return quartzScheduledMethods.stream().map(quartzScheduled -> {
            String triggerBeanName = null;
            String errorMessage = "Exactly one of the 'cron' or 'repeatInterval' attributes is required";

            long startDelay = resolveAttribute(quartzScheduled, "startDelay");
            if (startDelay < 0) {
                startDelay = DEFAULT_START_DELAY;
            }

            String cron = quartzScheduled.cron();
            if (StringUtils.hasText(cron)) {
                BeanDefinitionBuilder triggerBeanDefinitionBuilder = BeanDefinitionBuilder
                    .genericBeanDefinition(CronTriggerFactoryBean.class)
                    .addPropertyReference("jobDetail", jobDetailBeanName)
                    .addPropertyValue("startDelay", startDelay);
                triggerBeanName = beanName + ClassUtils.getShortName(CronTrigger.class)
                    + GENERATED_BEAN_NAME_SEPARATOR + cronTriggerCounter.getAndIncrement();
                processCronTrigger(quartzScheduled, triggerBeanName, triggerBeanDefinitionBuilder);
            }

            long repeatInterval = resolveAttribute(quartzScheduled, "repeatInterval");
            if (repeatInterval >= 0) {
                Assert.isTrue(!StringUtils.hasText(triggerBeanName), errorMessage);
                BeanDefinitionBuilder triggerBeanDefinitionBuilder = BeanDefinitionBuilder
                    .genericBeanDefinition(SimpleTriggerFactoryBean.class)
                    .addPropertyReference("jobDetail", jobDetailBeanName)
                    .addPropertyValue("startDelay", startDelay);
                triggerBeanName = beanName + ClassUtils.getShortName(SimpleTrigger.class)
                    + GENERATED_BEAN_NAME_SEPARATOR + simpleTriggerCounter.getAndIncrement();
                processSimpleTrigger(quartzScheduled, triggerBeanName, triggerBeanDefinitionBuilder);
            }

            Assert.isTrue(StringUtils.hasText(triggerBeanName), errorMessage);
            return triggerBeanName;
        }).collect(Collectors.toSet());
    }

    protected void processCronTrigger(
        QuartzScheduled quartzScheduled,
        String triggerBeanName,
        BeanDefinitionBuilder triggerBeanDefinitionBuilder
    ) {
        String cron = quartzScheduled.cron();
        String zone = quartzScheduled.zone();
        if (embeddedValueResolver != null) {
            cron = embeddedValueResolver.resolveStringValue(cron);
            zone = embeddedValueResolver.resolveStringValue(zone);
        }
        TimeZone timeZone;
        if (StringUtils.hasText(zone)) {
            timeZone = StringUtils.parseTimeZoneString(zone);
        } else {
            timeZone = TimeZone.getDefault();
        }
        triggerBeanDefinitionBuilder
            .addPropertyValue("cronExpression", cron)
            .addPropertyValue("timeZone", timeZone);
        BeanDefinition triggerBeanDefinition = triggerBeanDefinitionBuilder.getBeanDefinition();
        registry.registerBeanDefinition(triggerBeanName, triggerBeanDefinition);
    }

    protected void processSimpleTrigger(
        QuartzScheduled quartzScheduled,
        String triggerBeanName,
        BeanDefinitionBuilder triggerBeanDefinitionBuilder
    ) {
        long repeatInterval = resolveAttribute(quartzScheduled, "repeatInterval");
        long repeatCount = resolveAttribute(quartzScheduled, "repeatCount");
        if (repeatCount < 0) {
            repeatCount = REPEAT_INDEFINITELY;
        }
        triggerBeanDefinitionBuilder
            .addPropertyValue("repeatInterval", repeatInterval)
            .addPropertyValue("repeatCount", repeatCount);
        BeanDefinition triggerBeanDefinition = triggerBeanDefinitionBuilder.getBeanDefinition();
        registry.registerBeanDefinition(triggerBeanName, triggerBeanDefinition);
    }

    protected long resolveAttribute(QuartzScheduled quartzScheduled, String longAttributeName) {
        Method longMethod = ReflectionUtils.findMethod(QuartzScheduled.class, longAttributeName);
        long longValue = (long) ReflectionUtils.invokeMethod(longMethod, quartzScheduled);
        String stringAttributeName = longAttributeName + "String";
        Method stringMethod = ReflectionUtils.findMethod(QuartzScheduled.class, stringAttributeName);
        String stringValue = (String) ReflectionUtils.invokeMethod(stringMethod, quartzScheduled);
        if (StringUtils.hasText(stringValue)) {
            String errorMessage = "Specify '" + longAttributeName + "' or '" + stringAttributeName + "', not both";
            Assert.isTrue(longValue < 0, errorMessage);
            if (embeddedValueResolver != null) {
                stringValue = embeddedValueResolver.resolveStringValue(stringValue);
            }
            try {
                longValue = Long.parseLong(stringValue);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                    "Invalid '" + stringAttributeName + "' value \"" + stringValue + "\" - cannot parse into integer"
                );
            }
        }
        return longValue;
    }

    @Override
    public void afterSingletonsInstantiated() {
        beanFactory.getBeansOfType(QuartzConfigurer.class).values().forEach(quartzConfigurer -> {
            Class<?> targetClass = AopUtils.getTargetClass(quartzConfigurer);
            Optional.ofNullable(jobDetailBeanNameByClass.get(targetClass))
                .map(jobDetailBeanName -> beanFactory.getBean(jobDetailBeanName, JobDetail.class))
                .ifPresent(quartzConfigurer::configureJobDetail);
            Optional.ofNullable(triggerBeanNamesByClass.get(targetClass))
                .map(triggerBeanNames -> triggerBeanNames.stream()
                    .map(triggerBeanName -> beanFactory.getBean(triggerBeanName, Trigger.class))
                    .collect(Collectors.toSet())
                ).ifPresent(quartzConfigurer::configureTrigger);
        });
    }
}
