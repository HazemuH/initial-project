package com.bmi.common.quartz.config;

import com.bmi.common.quartz.AutowiringSpringBeanJobFactory;
import com.bmi.common.quartz.QuartzProperties;
import com.bmi.common.quartz.annotation.QuartzScheduledAnnotationBeanFactoryPostProcessor;
import com.bmi.common.quartz.annotation.QuartzScheduledAnnotationBeanPostProcessor;
import org.quartz.spi.JobFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Role;

import static org.springframework.beans.factory.config.BeanDefinition.ROLE_INFRASTRUCTURE;

@Configuration
@EnableConfigurationProperties({ QuartzProperties.class })
public class QuartzConfiguration {

    @Bean
    public JobFactory jobFactory() {
        return new AutowiringSpringBeanJobFactory();
    }

    @Bean
    @Role(ROLE_INFRASTRUCTURE)
    public static QuartzScheduledAnnotationBeanFactoryPostProcessor quartzScheduledAnnotationBeanFactoryPostProcessor(
    ) {
        return new QuartzScheduledAnnotationBeanFactoryPostProcessor();
    }

    @Bean
    @Role(ROLE_INFRASTRUCTURE)
    public QuartzScheduledAnnotationBeanPostProcessor quartzScheduledAnnotationBeanPostProcessor() {
        return new QuartzScheduledAnnotationBeanPostProcessor();
    }
}
