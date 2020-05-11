package com.inttra.mercury.visibility.localcache;

import com.google.inject.TypeLiteral;
import com.google.inject.matcher.Matchers;
import com.google.inject.spi.TypeEncounter;
import com.google.inject.spi.TypeListener;
import lombok.extern.slf4j.Slf4j;
import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

@Slf4j
public class LocalCacheAnnotationListener implements TypeListener {

    public LocalCacheAnnotationListener() {
    }

    @Override
    public <T> void hear(TypeLiteral<T> literal, TypeEncounter<T> encounter) {
        Class<? super T> klass = literal.getRawType();
        for (Method method : klass.getDeclaredMethods()) {
            WithLocalCache annotation = method.getAnnotation(WithLocalCache.class);
            if (annotation != null) {
                encounter.bindInterceptor(Matchers.only(method), methodInterceptor);
            }
        }
    }

    private MethodInterceptor methodInterceptor = (MethodInvocation methodInvocation) -> {
        WithLocalCache withLocalCacheAnnotation = methodInvocation.getMethod().getAnnotation(WithLocalCache.class);
        // TODO: init and lookup cache
        return methodInvocation.proceed();
    };

}
