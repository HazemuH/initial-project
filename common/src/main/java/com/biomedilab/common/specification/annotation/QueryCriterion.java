package com.biomedilab.common.specification.annotation;

import com.biomedilab.common.specification.executor.DefaultOperationExecutor;
import com.biomedilab.common.specification.executor.OperationExecutor;
import com.biomedilab.common.specification.operation.Operator;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface QueryCriterion {

    String key();

    Operator operator() default Operator.NONE;

    String value() default "";

    Class<? extends OperationExecutor> customExecutor() default DefaultOperationExecutor.class;

}