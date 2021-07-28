package com.inttra.mercury.visibility.inbound.config;

import com.amazonaws.auth.AWS4Signer;
import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.google.inject.AbstractModule;
import com.inttra.mercury.config.ElasticSearchServiceConfig;
import com.inttra.mercury.visibility.inbound.aws.AwsRequestSigner;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpHost;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestHighLevelClient;

@Slf4j
public class ElasticSearchClientModule extends AbstractModule {
    ElasticSearchServiceConfig config;

    public ElasticSearchClientModule(ElasticSearchServiceConfig config) {
        this.config = config;
    }

    @Override
    protected void configure() {
        if (config != null) {
            bind(RestHighLevelClient.class).toInstance(newClient(config));
        }
    }

    private RestHighLevelClient newClient(ElasticSearchServiceConfig config) {
        AWSCredentialsProvider credentialsProvider = new DefaultAWSCredentialsProviderChain();
        AWS4Signer signer = new AWS4Signer();
        signer.setServiceName(config.getService());
        signer.setRegionName(config.getRegion());

        AwsRequestSigner interceptor = new AwsRequestSigner(config.getService(), signer, credentialsProvider);

        return new RestHighLevelClient(RestClient.builder(HttpHost.create(config.getEndpointUrl()))
                .setHttpClientConfigCallback(hacb -> hacb.addInterceptorLast(interceptor)));
    }

}
