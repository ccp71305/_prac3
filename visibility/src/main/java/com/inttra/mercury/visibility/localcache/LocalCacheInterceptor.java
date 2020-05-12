package com.inttra.mercury.visibility.localcache;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;

@Singleton
@Slf4j
@NoArgsConstructor
@AllArgsConstructor
class LocalCacheInterceptor implements MethodInterceptor {

    @Inject
    LocalCacheProvider localCacheProvider;

    public Object invoke(MethodInvocation networkServiceMethodInvocation) throws Throwable {
        WithLocalCache annotation = networkServiceMethodInvocation.getMethod().getAnnotation(WithLocalCache.class);
        localCacheProvider.addNewCacheIfNotExists(annotation);
        // TODO :get value
        return networkServiceMethodInvocation.proceed();
    }
}
