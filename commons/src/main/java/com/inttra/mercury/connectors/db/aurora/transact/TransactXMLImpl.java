package com.inttra.mercury.connectors.db.aurora.transact;

import com.google.inject.BindingAnnotation;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Annotation Class to inject My Batis Implementation with XML
 */
@Retention(RetentionPolicy.RUNTIME)
@BindingAnnotation
public @interface TransactXMLImpl {
}
