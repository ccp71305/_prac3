package com.inttra.mercury.visibility.externalwrapper.guice;

import com.google.inject.AbstractModule;
import com.google.inject.matcher.Matchers;

public class ExternalWrapperModule extends AbstractModule {

    @Override
    protected void configure() {
        bindListener(Matchers.any(), new ExternalCallAnnotationListener());
    }
}
