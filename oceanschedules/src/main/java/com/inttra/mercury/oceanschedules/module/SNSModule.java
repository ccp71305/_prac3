package com.inttra.mercury.oceanschedules.module;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.google.inject.AbstractModule;

public class SNSModule extends AbstractModule {

    @Override
    protected void configure() {
        ClientConfiguration sns_publish = new ClientConfiguration()
                .withMaxErrorRetry(0)
                .withConnectionTimeout(1000)
                .withClientExecutionTimeout(10000)
                .withSocketTimeout(5000) //read timeout
                .withMaxConnections(50);

        bind(AmazonSNS.class).toInstance(AmazonSNSClientBuilder.standard().withClientConfiguration(sns_publish).build());
    }
}
