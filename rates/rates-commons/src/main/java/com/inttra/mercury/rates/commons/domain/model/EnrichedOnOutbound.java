package com.inttra.mercury.rates.commons.domain.model;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.SOURCE;


/**
 * To mark fields that are enriched on outbound.
 * e.g. total price which is calculated based on volatile fx rates.
 */
@Target({FIELD})
@Retention(SOURCE)
public @interface EnrichedOnOutbound {
}
