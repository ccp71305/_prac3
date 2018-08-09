package com.inttra.mercury.rates.infrastructure;

import com.inttra.mercury.rates.infrastructure.validation.Result;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public abstract class Validator<T> {
    private final List<BiConsumer<Result, T>> consumers = new ArrayList<>();

    public Result validate(T value) {
        Result result = new Result();
        consumers.stream().forEach((consumer) -> consumer.accept(result, value));

        return result;
    }

    public Validator addValidation(ValidationInterface<T> validator, String failMessage) {
        consumers.add((valid, value) -> {
            if (!validator.validate(value)) {
                valid.failure(failMessage);
            }
        });

        return this;
    }
}
