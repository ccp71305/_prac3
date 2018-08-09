package com.inttra.mercury.rates.infrastructure;

@FunctionalInterface
public interface ValidationInterface<T> {
    boolean validate(T value);
}
