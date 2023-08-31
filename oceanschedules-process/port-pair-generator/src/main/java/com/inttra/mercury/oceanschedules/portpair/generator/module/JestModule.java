package com.inttra.mercury.oceanschedules.portpair.generator.module;

import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.regions.AwsRegionProvider;
import com.amazonaws.regions.DefaultAwsRegionProviderChain;
import com.amazonaws.util.StringUtils;
import com.google.common.base.Supplier;
import com.google.inject.AbstractModule;
import com.inttra.mercury.config.ElasticSearchServiceConfig;
import com.inttra.mercury.elasticsearch.JestClientRetryHandler;
import com.inttra.mercury.oceanschedules.portpair.generator.interceptor.ElasticRequestInterceptor;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestClientFactory;
import io.searchbox.client.config.HttpClientConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.client.HttpRequestRetryHandler;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.nio.client.HttpAsyncClientBuilder;
import vc.inreach.aws.request.AWSSigner;
import vc.inreach.aws.request.AWSSigningRequestInterceptor;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

/**
 * Jest is a Java HTTP Rest client for ElasticSearch.
 * This module can
 * 1. Create a client which signs requests with AWS signature
 * 2. Create a client without a signer (using username/password)
 */
@Slf4j
public class JestModule extends AbstractModule {
    private ElasticSearchServiceConfig config;

    public JestModule(ElasticSearchServiceConfig config) {
        this.config = config;
    }

    @Override
    protected void configure() {
        bind(JestClient.class).toInstance(newClient(config));
    }

    public static final JestClient newClient(ElasticSearchServiceConfig config) {
        if (StringUtils.isNullOrEmpty(config.getUsername())) {

            return newAwsSigningClient(config.getEndpointUrl(),
                    config.getRegion(),
                    config.getService(),
                    config.getConnTimeoutMillis(),
                    config.getReadTimeoutMillis(),
                    new JestClientRetryHandler(config.getMaxRetries()));
        }
        else {
            return newUsernamePasswordClient(config.getEndpointUrl(),
                    config.getUsername(),
                    config.getPassword(),
                    config.getConnTimeoutMillis(),
                    config.getReadTimeoutMillis(),
                    new JestClientRetryHandler(config.getMaxRetries()));
        }
    }

    private static final JestClient newAwsSigningClient(String endpointUrl, String region, String service,
                                                        int connTimeoutMillis, int readTimeoutMillis, HttpRequestRetryHandler retryHandler) {
        final Supplier<LocalDateTime> clock = () -> LocalDateTime.now(ZoneOffset.UTC);
        AWSCredentialsProvider awsCredentialsProvider = new DefaultAWSCredentialsProviderChain();
        AwsRegionProvider regionProvider = new DefaultAwsRegionProviderChain();
        String regionOrDefault = StringUtils.isNullOrEmpty(region) ? regionProvider.getRegion() : region;
        final AWSSigner awsSigner = new AWSSigner(awsCredentialsProvider,
                regionOrDefault, service, clock);
        final AWSSigningRequestInterceptor requestInterceptor = new AWSSigningRequestInterceptor(awsSigner);
        final JestClientFactory factory = getFactory(requestInterceptor, retryHandler,new ElasticRequestInterceptor());

        factory.setHttpClientConfig(new HttpClientConfig
                .Builder(endpointUrl)
                .multiThreaded(true)
                .connTimeout(connTimeoutMillis)
                .readTimeout(readTimeoutMillis)
                .build());

        final JestClient client = factory.getObject();

        log.info(String.format("Created client with endpoint %s, signer %s, region %s", endpointUrl,
                awsCredentialsProvider.getCredentials().getAWSAccessKeyId(),
                regionOrDefault));

        return client;

    }

    private static final JestClient newUsernamePasswordClient(String endpointUrl, String username, String password,
                                                              int connTimeoutMillis, int readTimeoutMillis, HttpRequestRetryHandler retryHandler) {

        final JestClientFactory factory = getFactory(null, retryHandler, new ElasticRequestInterceptor());

        factory.setHttpClientConfig(new HttpClientConfig
                .Builder(endpointUrl)
                .defaultCredentials(username, password)
                .multiThreaded(true)
                .connTimeout(connTimeoutMillis)
                .readTimeout(readTimeoutMillis)
                .build());

        JestClient client = factory.getObject();

        log.info(String.format("Created client with endpoint %s, username %s", endpointUrl, username));

        return client;
    }


    private static JestClientFactory getFactory(AWSSigningRequestInterceptor requestInterceptor,
                                                HttpRequestRetryHandler retryHandler, ElasticRequestInterceptor elasticRequestInterceptor) {
        final JestClientFactory factory = new JestClientFactory() {
            @Override
            protected HttpClientBuilder configureHttpClient(HttpClientBuilder builder) {
                if (retryHandler != null) {
                    builder.setRetryHandler(retryHandler);
                }
                if (requestInterceptor != null) {
                    builder.addInterceptorLast(requestInterceptor);
                }
                if(elasticRequestInterceptor!=null){
                    builder.addInterceptorLast(elasticRequestInterceptor);
                }
                return builder;
            }

            @Override
            protected HttpAsyncClientBuilder configureHttpClient(HttpAsyncClientBuilder builder) {
                if (requestInterceptor != null) {
                    builder.addInterceptorLast(requestInterceptor);
                }
                if(elasticRequestInterceptor!=null){
                    builder.addInterceptorLast(elasticRequestInterceptor);
                }
                return builder;
            }
        };

        return factory;
    }
}
