package com.inttra.mercury.elasticsearch;

import io.searchbox.client.JestClient;
import io.searchbox.client.config.HttpClientConfig;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.nio.client.HttpAsyncClientBuilder;
import vc.inreach.aws.request.AWSSigningRequestInterceptor;


public class JestClientBuilder {

    private final AWSSigningRequestInterceptor requestInterceptor;
    private final String endpointURL;

    public JestClientBuilder(AWSSigningRequestInterceptor requestInterceptor, String endpointURL){
        this.requestInterceptor = requestInterceptor;
        this.endpointURL = endpointURL;
    }

    public JestClient getJestClient() {
        final io.searchbox.client.JestClientFactory factory = new io.searchbox.client.JestClientFactory() {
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
                .Builder(endpointURL)
                .multiThreaded(true)
                //Per default this implementation will create no more than 2 concurrent connections per given route
                //.defaultMaxTotalConnectionPerRoute(<YOUR_DESIRED_LEVEL_OF_CONCURRENCY_PER_ROUTE>)
                // and no more 20 connections in total
                //.maxTotalConnection(<YOUR_DESIRED_LEVEL_OF_CONCURRENCY_TOTAL>)
                .readTimeout(15000)
                .connTimeout(7500)
                .build());
        return factory.getObject();
    }
}
