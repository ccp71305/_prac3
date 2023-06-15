package com.inttra.mercury;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.google.inject.AbstractModule;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ServerModule extends AbstractModule {

    private NetworkServicesConfig networkServicesConfig;
    private Environment environment;

    public ServerModule(NetworkServicesConfig networkServicesConfig, Environment environment) {
        this.networkServicesConfig = networkServicesConfig;
        this.environment = environment;
    }

    @Override
    protected void configure() {

        // Generic Binding
        bind(AmazonS3.class).toInstance(AmazonS3ClientBuilder.defaultClient());
    }
}
