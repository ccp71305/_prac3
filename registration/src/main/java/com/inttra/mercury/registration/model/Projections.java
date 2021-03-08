package com.inttra.mercury.registration.model;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Projections {

  ProjectionType[] type() default {ProjectionType.DASHBOARD};
}
