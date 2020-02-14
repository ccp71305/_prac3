package com.inttra.mercury;

import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.inject.AbstractModule;
import com.inttra.mercury.txtracking.config.ReprocessConfig;

import java.time.Clock;

public class TxTrackingModule extends AbstractModule {

    private final NetworkServicesConfig networkServicesConfig;

    public TxTrackingModule(NetworkServicesConfig networkServicesConfig) {
        this.networkServicesConfig = networkServicesConfig;
    }

    @Override
    protected void configure() {
        bind(ReprocessConfig.class).toInstance(networkServicesConfig.getReprocessConfig());
        bind(AmazonSQS.class).toInstance(AmazonSQSClientBuilder.standard().build());
        bind(Clock.class).toInstance(Clock.systemUTC());
    }
}
