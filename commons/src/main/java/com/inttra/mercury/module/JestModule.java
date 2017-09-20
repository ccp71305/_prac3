package com.inttra.mercury.module;

import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.google.common.base.Supplier;
import com.google.inject.AbstractModule;
import com.inttra.mercury.config.ElasticSearchServiceConfig;
import com.inttra.mercury.elasticsearch.JestClientBuilder;
import io.dropwizard.setup.Environment;
import io.searchbox.client.JestClient;
import vc.inreach.aws.request.AWSSigner;
import vc.inreach.aws.request.AWSSigningRequestInterceptor;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 *
 */
public class JestModule extends AbstractModule {

    ElasticSearchServiceConfig config;

    public JestModule(ElasticSearchServiceConfig config) {
        this.config = config;
    }

    @Override
    protected void configure() {
        final Supplier<LocalDateTime> clock = () -> LocalDateTime.now(ZoneOffset.UTC);
        AWSCredentialsProvider awsCredentialsProvider = new DefaultAWSCredentialsProviderChain();
        final AWSSigner awsSigner = new AWSSigner(awsCredentialsProvider, config.getRegion(),
                config.getService(), clock);
        final AWSSigningRequestInterceptor requestInterceptor =
                new AWSSigningRequestInterceptor(awsSigner);
        bind(JestClient.class).toInstance(new JestClientBuilder(requestInterceptor, config.
                getEndpointUrl()).getJestClient());
    }

    public static JestModule generator(ElasticSearchServiceConfig config, Environment environment) {
        return new JestModule(config);
    }
}
