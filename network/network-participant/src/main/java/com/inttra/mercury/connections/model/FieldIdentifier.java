package com.inttra.mercury.connections.model;

/**
 * Field Identifier class
 */
public abstract class FieldIdentifier<T> {

    protected abstract String getFieldName();

    protected abstract String getDisplayName();

    protected abstract boolean hasSameIdentifier(T fieldToCompare);
}
