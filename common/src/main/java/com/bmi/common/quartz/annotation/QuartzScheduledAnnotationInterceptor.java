package com.bmi.common.quartz.annotation;

import lombok.extern.slf4j.Slf4j;
import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.quartz.JobExecutionContext;

@Slf4j
public class QuartzScheduledAnnotationInterceptor implements MethodInterceptor {

    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        JobExecutionContext context = (JobExecutionContext) invocation.getArguments()[0];
        String message = String.format(
            "Execute JobDetail '%s' Trigger '%s'", context.getJobDetail().getKey(), context.getTrigger().getKey()
        );
        log.debug(message);
        return invocation.proceed();
    }
}
