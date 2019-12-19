package com.inttra.mercury.shippinginstruction.config;

import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.google.common.base.Supplier;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestClientFactory;
import io.searchbox.client.config.HttpClientConfig;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.nio.client.HttpAsyncClientBuilder;
import vc.inreach.aws.request.AWSSigner;
import vc.inreach.aws.request.AWSSigningRequestInterceptor;

import java.time.Clock;
import java.time.LocalDateTime;

public class JestModule extends AbstractModule {

    private final SIApplicationConfig configuration;

    public JestModule(SIApplicationConfig configuration) {
        this.configuration = configuration;
    }

    @Override
    protected void configure() {
    }

    @Provides
    @Singleton
    AWSSigner getAWSSigner(Clock utcClock) {
        final Supplier<LocalDateTime> clock = () -> LocalDateTime.now(utcClock);
        final AWSCredentialsProvider awsCredentialsProvider = new DefaultAWSCredentialsProviderChain();
        return new AWSSigner(awsCredentialsProvider,
                configuration.getSiElasticSearch().getRegion(),
                configuration.getSiElasticSearch().getService(), clock);
    }

    public final JestClient newClient() {
        AWSSigner awsSigner = getAWSSigner(Clock.systemUTC());
        return createJestClientFactoryWithRequestInterceptor(awsSigner).getObject();
    }

    @Provides
    @Singleton
    JestClient jestClient(final AWSSigner awsSigner) {
        return createJestClientFactoryWithRequestInterceptor(awsSigner).getObject();
    }

    private JestClientFactory createJestClientFactoryWithRequestInterceptor(final AWSSigner awsSigner) {
        final AWSSigningRequestInterceptor requestInterceptor = new AWSSigningRequestInterceptor(awsSigner);
        final JestClientFactory factory = new JestClientFactory() {
            @Override
            protected HttpClientBuilder configureHttpClient(HttpClientBuilder builder) {
                builder.addInterceptorLast(requestInterceptor);
                return builder;
            }

            @Override
            protected HttpAsyncClientBuilder configureHttpClient(HttpAsyncClientBuilder builder) {
                builder.addInterceptorLast(requestInterceptor);
                return builder;
            }
        };
        factory.setHttpClientConfig(new HttpClientConfig
                .Builder(configuration.getSiElasticSearch().getEndpointUrl())
                .multiThreaded(true)
                .build());
        return factory;
    }
}
