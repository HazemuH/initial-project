package com.biomedilab.common.autoconfigure.annotation;

import org.springframework.context.annotation.Import;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Import(AutoConfigurationPackageRegistrar.class)
public @interface AutoConfigurationPackageScan {

    String[] basePackages() default {};

    Class<?>[] basePackageClasses() default {};
}
