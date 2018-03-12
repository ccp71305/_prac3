package com.inttra.mercury.cam.excel;

import com.inttra.mercury.cam.core.service.message.ErrorString;

import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

import static com.google.common.collect.ImmutableList.copyOf;
import static java.util.Collections.emptyList;
import static java.util.Optional.empty;

/**
 * May contain either errors or value. Cannot be both at the same time (inspired by Either monad).
 * For convenience successful result will always contain empty errors collection.
 */
public abstract class Result<T> {
    private final T value;
    private final List<ErrorString> errors;

    public abstract boolean isSuccess();

    public boolean isFailure() {
        return !isSuccess();
    }

    public static <T> Result<T> failure(ErrorString... errors) {
        return new FailureResult<>(copyOf(errors));
    }

    public static <T> Result<T> failure(Collection<ErrorString> errors) {
        return new FailureResult<>(errors);
    }

    public static <T> Result<T> success(T value) {
        return new SuccessfulResult<>(value);
    }

    public static <T> Result<T> success() {
        return new SuccessfulResult<>();
    }

    private Result(Collection<ErrorString> errors) {
        this.value = null;
        this.errors = copyOf(errors);
    }

    private Result(T value) {
        this.value = value;
        this.errors = emptyList();
    }

    public T get() {
        if (isSuccess()) {
            return value;
        }
        throw new NoSuchElementException("No value present");
    }

    public T orElse(T other) {
        return isSuccess() && value != null ? value : other;
    }

    public boolean isPresent() {
        return isSuccess() && value != null;
    }

    public List<ErrorString> getErrors() {
        return copyOf(errors);
    }

    public <U> Optional<U> map(Function<? super T, ? extends U> mapper) {
        Objects.requireNonNull(mapper);
        if (!isPresent())
            return empty();
        else {
            return Optional.ofNullable(mapper.apply(value));
        }
    }

    public Result<T> filter(Predicate<? super T> predicate) {
        Objects.requireNonNull(predicate);
        if (!isPresent())
            return this;
        else
            return predicate.test(value) ? this : Result.success();
    }

    public void ifSuccess(Consumer<? super T> consumer) {
        if (isPresent())
            consumer.accept(value);
    }

    public static class SuccessfulResult<T> extends Result<T> {

        @Override
        public boolean isSuccess() {
            return true;
        }

        private SuccessfulResult(T value) {
            super(value);
        }

        private SuccessfulResult() {
            super((T) null);
        }
    }

    public static class FailureResult<T> extends Result<T> {

        @Override
        public boolean isSuccess() {
            return false;
        }

        private FailureResult(Collection<ErrorString> errors) {
            super(errors);
        }
    }
}
