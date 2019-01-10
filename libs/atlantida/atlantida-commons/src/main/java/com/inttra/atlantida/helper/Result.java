package com.inttra.atlantida.helper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.Optional.empty;
import static java.util.stream.Collectors.toList;


/**
 * May contain either errors or value. Cannot be both at the same time (inspired by Either monad).
 * For convenience successful result will always contain empty errors collection.
 */
public abstract class Result<T> {
    private final T value;
    private final Collection<ErrorString> errors;

    public abstract boolean isSuccess();

    public boolean isFailure() {
        return !isSuccess();
    }

    public static <T> Result<T> failure(ErrorString... errors) {
        return new FailureResult<>(asList(errors));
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

    public static <T> Result<List<T>> collectToList(List<Result<T>> results) {
        List<Result<T>> failedResults = results.stream()
                .filter(Result::isFailure)
                .collect(toList());

        if (failedResults.isEmpty()) {
            return Result.success(
                    results.stream().map(Result::get).collect(toList())
            );
        }

        List<ErrorString> errorMessages = failedResults.stream()
                .map(Result::getErrors)
                .flatMap(Collection::stream)
                .collect(toList());
        return Result.failure(errorMessages);
    }

    public static Result<Void> collectErrors(Result<?>... results) {
        List<Result<?>> failedResults = Arrays.stream(results)
                .filter(Result::isFailure)
                .collect(toList());

        if (failedResults.isEmpty()) {
            return Result.success();
        }

        List<ErrorString> errorMessages = failedResults.stream()
                .map(Result::getErrors)
                .flatMap(Collection::stream)
                .collect(toList());
        return Result.failure(errorMessages);
    }

    private Result(Collection<ErrorString> errors) {
        this.value = null;
        this.errors = errors;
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
        return Collections.unmodifiableList(new ArrayList<>(errors));
    }

    public <U> Optional<U> map(Function<? super T, ? extends U> mapper) {
        Objects.requireNonNull(mapper);
        if (!isPresent()) {
            return empty();
        } else {
            return Optional.ofNullable(mapper.apply(value));
        }
    }

    public Result<T> filter(Predicate<? super T> predicate) {
        Objects.requireNonNull(predicate);
        if (!isPresent()) {
            return this;
        } else {
            return predicate.test(value) ? this : Result.success();
        }
    }

    public Result<T> ifSuccess(Consumer<? super T> consumer) {
        if (isPresent()) {
            consumer.accept(value);
        }
        return this;
    }

    public Result<T> ifFailure(Consumer<List<ErrorString>> consumer) {
        if (isFailure()) {
            consumer.accept(getErrors());
        }
        return this;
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