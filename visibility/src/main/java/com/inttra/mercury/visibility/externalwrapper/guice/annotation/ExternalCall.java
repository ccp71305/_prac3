package com.inttra.mercury.visibility.externalwrapper.guice.annotation;

import com.inttra.mercury.visibility.externalwrapper.ExternalCallWrapper;
import com.inttra.mercury.visibility.externalwrapper.guice.ExternalWrapperModule;

import javax.ws.rs.InternalServerErrorException;
import javax.ws.rs.NotAuthorizedException;
import javax.ws.rs.NotFoundException;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Executes method in the following sequence:
 * <p>
 * Retryer -> CircuitBreaker -> method invocation
 * <p>
 * Throws RecoverableException if execution failed due to {@link #retryableException()} cause.
 * <p>
 * Annotation is only processed if you have {@link ExternalWrapperModule} installed
 *
 * @see ExternalCallWrapper
 */
@Inherited
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface ExternalCall {

    /**
     * @return exceptions eligible for retry
     */
    Class<? extends Throwable>[] retryableException() default {NotAuthorizedException.class, InternalServerErrorException.class};

    /**
     * @return number of attempts before giving up
     */
    int maxAttempts() default 3;

    /**
     * @return disregarding the number of retries retryer will stop execution after executionTimeout.
     * Note: timeout condition will be checked between retries
     */
    int executionTimeout() default -1;

    /**
     * @return true - throw RecoverableException if last attempt did not succeed due to {@link #retryableException()}
     * <br/>
     * false - throw original exception if last attempt did not succeed
     */
    boolean isRecoverable() default true;

    /**
     * @return exceptions that can be ignored
     */
    Class<? extends Throwable>[] ignorableExceptions() default {NotFoundException.class};

}
