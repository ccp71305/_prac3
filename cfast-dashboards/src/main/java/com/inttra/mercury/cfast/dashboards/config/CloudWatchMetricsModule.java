package com.inttra.mercury.cfast.dashboards.config;

import com.amazonaws.services.kinesis.metrics.impl.NullMetricsFactory;
import com.amazonaws.services.kinesis.metrics.interfaces.IMetricsFactory;
import com.google.inject.AbstractModule;

public class CloudWatchMetricsModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(IMetricsFactory.class).toInstance(new NullMetricsFactory());
    }
}
