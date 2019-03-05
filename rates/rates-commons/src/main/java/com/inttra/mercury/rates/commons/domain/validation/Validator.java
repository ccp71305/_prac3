package com.inttra.mercury.rates.commons.domain.validation;

/**
 * Validator checks T and returns success of R type or failure message
 *
 * @param <T> - validated type
 * @param <R> - success type
 */
public interface Validator<T, R> {

    Result<R> validate(T value);
}
