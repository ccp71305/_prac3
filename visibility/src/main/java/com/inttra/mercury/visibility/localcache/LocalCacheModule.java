package com.inttra.mercury.visibility.localcache;

import com.google.inject.AbstractModule;
import com.google.inject.matcher.Matchers;
import org.aopalliance.intercept.MethodInterceptor;

public class LocalCacheModule extends AbstractModule {

    @Override
    protected void configure() {
        MethodInterceptor localCacheInterceptor = new LocalCacheInterceptor();
        bind(MethodInterceptor.class).toInstance(localCacheInterceptor);
        requestInjection(localCacheInterceptor);
        bindInterceptor(Matchers.any(), Matchers.annotatedWith(WithLocalCache.class), localCacheInterceptor);
    }
}
