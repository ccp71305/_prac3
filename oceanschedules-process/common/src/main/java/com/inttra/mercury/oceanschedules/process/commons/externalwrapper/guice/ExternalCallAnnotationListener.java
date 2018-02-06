package com.inttra.mercury.oceanschedules.process.commons.externalwrapper.guice;

import com.google.inject.TypeLiteral;
import com.google.inject.matcher.Matchers;
import com.google.inject.spi.TypeEncounter;
import com.google.inject.spi.TypeListener;
import com.inttra.mercury.oceanschedules.process.commons.externalwrapper.ExternalCallSettings;
import com.inttra.mercury.oceanschedules.process.commons.externalwrapper.ExternalCallWrapperFactory;
import com.inttra.mercury.oceanschedules.process.commons.externalwrapper.guice.annotation.ExternalCall;
import org.aopalliance.intercept.MethodInterceptor;

import javax.annotation.Nullable;
import java.lang.reflect.Method;

public class ExternalCallAnnotationListener implements TypeListener {

    private final ExternalCallWrapperFactory<Object> externalWrapperFactory = new ExternalCallWrapperFactory<>();

    @Override
    public <T> void hear(TypeLiteral<T> literal,
                         TypeEncounter<T> encounter) {
        Class<? super T> klass = literal.getRawType();
        do {
            for (Method method : klass.getDeclaredMethods()) {
                final MethodInterceptor interceptor = getInterceptor(klass, method);
                if (interceptor != null) {
                    encounter.bindInterceptor(Matchers.only(method), interceptor);
                }
            }
        } while ((klass = klass.getSuperclass()) != null);
    }

    @Nullable
    private MethodInterceptor getInterceptor(Class klass, Method method) {
        final ExternalCall annotation = method.getAnnotation(ExternalCall.class);

        if (annotation != null) {
            ExternalCallSettings settings = compileSettings(klass, method, annotation);
            return new RetriableMethodInterceptor(externalWrapperFactory.createRetryer(settings));
        }
        return null;
    }

    private ExternalCallSettings compileSettings(Class klass, Method method, ExternalCall annotation) {
        return ExternalCallSettings.builder()
                .hystrixCommandKey(method.getName())
                .hystrixGroupKey(klass.getSimpleName())
                .retryableExceptions(annotation.retryableException())
                .maxAttempts(annotation.maxAttempts())
                .executionTimeout(annotation.executionTimeout())
                .recoverable(annotation.isRecoverable()).build();
    }
}
