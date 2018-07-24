package com.inttra.mercury.booking.externalwrapper;

import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.inttra.mercury.booking.externalwrapper.exception.ExternalCallExecutionException;
import com.inttra.mercury.booking.externalwrapper.exception.RecoverableException;
import com.inttra.mercury.booking.externalwrapper.hystrix.GenericHystrixCommandWithCallable;
import com.inttra.mercury.booking.externalwrapper.hystrix.GenericHystrixCommandWithInvocation;
import com.netflix.hystrix.HystrixCommand;
import com.netflix.hystrix.exception.HystrixRuntimeException;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Supplier;
import java.util.stream.Stream;
import javax.ws.rs.core.GenericType;
import lombok.extern.slf4j.Slf4j;
import org.aopalliance.intercept.MethodInvocation;
import static com.inttra.mercury.booking.externalwrapper.Throwables.unwrap;

/**
 * Wraps execution in generic HystrixCommand (circuit breaker).
 * Retries calls based on RetrySettings.
 */
@Slf4j
public class ExternalCallWrapper<T> {

    private final Retryer<T> retryer;
    private final ExternalCallSettings settings;

    public ExternalCallWrapper(Retryer<T> retryer, ExternalCallSettings settings) {
        this.retryer = retryer;
        this.settings = settings;
    }

    public Object execute(MethodInvocation invocation) {
        Supplier<HystrixCommand<T>> supplier = () -> new GenericHystrixCommandWithInvocation<>(settings.getHystrixGroupKey(), settings.getHystrixCommandKey(), invocation);
        return executeCommand(supplier);
    }

    public T execute(Callable<T> callable) {
        Supplier<HystrixCommand<T>> supplier = () -> new GenericHystrixCommandWithCallable<>(settings.getHystrixGroupKey(), settings.getHystrixCommandKey(), callable);
        return executeCommand(supplier);
    }

    private T executeCommand(Supplier<HystrixCommand<T>> supplier) {
        T result = null;
        Throwable throwable = null;

        try {
            result = retryer.call(() -> supplier.get().execute());
        } catch (ExecutionException e) {
            log.error(String.format("Exception occurred during the execution of %s: ", settings.getTargetName()), e);

            Throwable cause = unwrap(e);

            if ((!isRetryableException(cause) && !isIgnorableException(cause)) || HystrixRuntimeException.class.isInstance(cause)) {
                throwable = cause;
            }
        } catch (RetryException e) {
            log.error(String.format("Exception occurred during the execution of %s: ", settings.getTargetName()), e);
            throwable = unwrap(e.getCause());
        }

        throwIfPresent(throwable);
        return getResult(result, supplier.get());
    }

    private void throwIfPresent(Throwable ex) {
        if (ex != null) {
            if (settings.isRecoverable()) {
                if (HystrixRuntimeException.class.isInstance(ex)) {
                    throw new RecoverableException(String.format("Failed to execute external call: %s", ex.getMessage()), ex);
                } else if (isRetryableException(ex)) {
                    throw new RecoverableException(String.format("Failed to execute external call: %s", ex.getMessage()), ex);
                }
            }
            throw new ExternalCallExecutionException(String.format("Failed to execute external call: %s", ex.getMessage()), ex);
        }
    }

    private boolean isRetryableException(Throwable e) {
        return Stream.of(settings.getRetryableExceptions())
                .anyMatch((retryable) -> retryable.isInstance(e));
    }

    private boolean isIgnorableException(Throwable e) {
        return Stream.of(settings.getIgnorableExceptions())
            .anyMatch((ignorableException) -> ignorableException.isInstance(e));
    }

    private T getResult(T result, HystrixCommand<T> hystrixCommand) {
        if (result == null) {
            if (hystrixCommand instanceof GenericHystrixCommandWithInvocation) {
                Method methodInvoked = ((GenericHystrixCommandWithInvocation<T>) hystrixCommand).getInvocation().getMethod();
                if (Optional.class.equals(methodInvoked.getReturnType())) {
                    result = (T) Optional.empty();
                } else if (GenericType.class.equals(methodInvoked.getReturnType())) {
                    result = (T) Collections.emptyList();
                }
            }
        }
        return result;
    }
}
