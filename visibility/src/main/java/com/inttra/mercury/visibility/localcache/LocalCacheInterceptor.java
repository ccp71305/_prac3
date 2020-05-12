package com.inttra.mercury.visibility.localcache;

import com.google.inject.Inject;
import com.google.inject.Injector;
import com.google.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;

@Singleton
@Slf4j
public class LocalCacheInterceptor implements MethodInterceptor {

    @Inject
    Injector injector;

    public LocalCacheInterceptor() {}

    public Object invoke(MethodInvocation methodInvocation) throws Throwable {
        WithLocalCache withLocalCacheAnnotation = methodInvocation.getMethod().getAnnotation(WithLocalCache.class);
        // TODO: build and lookup cache
        return methodInvocation.proceed();
    }
}
