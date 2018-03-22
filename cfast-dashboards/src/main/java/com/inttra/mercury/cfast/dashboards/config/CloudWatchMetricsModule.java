package com.inttra.mercury.cfast.dashboards.config;

import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.services.kinesis.metrics.impl.CWMetricsFactory;
import com.amazonaws.services.kinesis.metrics.interfaces.IMetricsFactory;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;

public class CloudWatchMetricsModule extends AbstractModule {

    private static final String CW_METRICS_NAMESPACE = "%sdashboards";
    private static final int METRICS_BUFFER_TIME_MS = 10000;
    private static final int METRICS_QUEUE_SIZE = 1000;

    @Override
    protected void configure() {

    }

    @Provides
    public IMetricsFactory metricsFactory(CfastDashboardsConfig config) {
        String namespace = String.format(CW_METRICS_NAMESPACE, config.getDynamoDBPrefix());
        return new CWMetricsFactory(new DefaultAWSCredentialsProviderChain(), namespace, METRICS_BUFFER_TIME_MS, METRICS_QUEUE_SIZE);
    }


}
