package com.bmi.common.quartz.annotation;

import org.quartz.JobDetail;
import org.quartz.Trigger;

import java.util.Collection;

public interface QuartzConfigurer {

    void configureJobDetail(JobDetail jobDetail);

    void configureTrigger(Collection<Trigger> triggers);
}
