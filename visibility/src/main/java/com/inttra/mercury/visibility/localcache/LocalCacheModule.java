package com.inttra.mercury.visibility.localcache;

import com.google.inject.AbstractModule;
import com.google.inject.matcher.Matchers;

public class LocalCacheModule extends AbstractModule {

    @Override
    protected void configure() {
        bindListener(Matchers.any(), new LocalCacheAnnotationListener());
    }
}
