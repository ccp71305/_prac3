package com.inttra.mercury.audittrail.model;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Custom annotation to define if the fields is required to be compared.
 */
@Retention(RetentionPolicy.RUNTIME)
public @interface CompareField {
    String displayName() default "";
}
