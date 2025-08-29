package com.bmi.common.quartz.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ ElementType.METHOD, ElementType.ANNOTATION_TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Repeatable(QuartzSchedules.class)
public @interface QuartzScheduled {

    String cron() default "";

    String zone() default "";

    long repeatInterval() default -1;

    String repeatIntervalString() default "";

    long repeatCount() default -1;

    String repeatCountString() default "";

    long startDelay() default -1;

    String startDelayString() default "";
}
