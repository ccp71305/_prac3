package com.inttra.mercury.rates.commons.domain.model;


import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.SOURCE;

/**
 * Mark the field of type String which contains enum name().
 */
@Target({FIELD})
@Retention(SOURCE)
public @interface EnumAsString {
    Class<?> value();
}
