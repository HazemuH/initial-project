package com.biomedilab.common.specification.annotation;

import com.biomedilab.common.specification.builder.EntitySpecificationBuilder;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface QuerySpecification {

    Class<? extends EntitySpecificationBuilder<?>> builder();

    String value() default "query";

    boolean dataTrusteeEnabled() default false;

}