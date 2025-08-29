package com.bmi.common.quartz.annotation;

import org.aopalliance.aop.Advice;
import org.springframework.aop.Pointcut;
import org.springframework.aop.framework.autoproxy.AbstractBeanFactoryAwareAdvisingPostProcessor;
import org.springframework.aop.support.ComposablePointcut;
import org.springframework.aop.support.DefaultPointcutAdvisor;
import org.springframework.aop.support.annotation.AnnotationMatchingPointcut;
import org.springframework.beans.factory.BeanFactory;

public class QuartzScheduledAnnotationBeanPostProcessor extends AbstractBeanFactoryAwareAdvisingPostProcessor {

    private static final long serialVersionUID = -5312872992911580214L;

    @Override
    public void setBeanFactory(BeanFactory beanFactory) {
        super.setBeanFactory(beanFactory);

        Pointcut quartzScheduledPointcut = AnnotationMatchingPointcut.forMethodAnnotation(QuartzScheduled.class);
        Pointcut quartzSchedulesPointcut = AnnotationMatchingPointcut.forMethodAnnotation(QuartzSchedules.class);
        ComposablePointcut pointcut = new ComposablePointcut(quartzScheduledPointcut).union(quartzSchedulesPointcut);
        Advice advice = new QuartzScheduledAnnotationInterceptor();
        this.advisor = new DefaultPointcutAdvisor(pointcut, advice);
    }
}
