package com.inttra.mercury.oceanschedules.process.loader.module;


import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.amazonaws.regions.AwsRegionProvider;
import com.amazonaws.regions.DefaultAwsRegionProviderChain;
import com.amazonaws.util.StringUtils;
import com.google.common.base.Supplier;
import com.google.inject.AbstractModule;
import com.inttra.mercury.elasticsearch.JestClientBuilder;
import com.inttra.mercury.oceanschedules.process.loader.config.ElasticSearchConfig;
import io.searchbox.client.JestClient;
import lombok.extern.slf4j.Slf4j;
import vc.inreach.aws.request.AWSSigner;
import vc.inreach.aws.request.AWSSigningRequestInterceptor;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.regex.Pattern;

@Slf4j
public class JestClientModule extends AbstractModule {

    ElasticSearchConfig config;

    public JestClientModule(ElasticSearchConfig config) {
        this.config = config;
    }

    @Override
    protected void configure() {
        bind(JestClient.class).toInstance(newClient(config));
    }

    public static final JestClient newClient(ElasticSearchConfig config) {
        final Supplier<LocalDateTime> clock = () -> LocalDateTime.now(ZoneOffset.UTC);
        AWSCredentialsProvider awsCredentialsProvider = new DefaultAWSCredentialsProviderChain();
        AwsRegionProvider regionProvider = new DefaultAwsRegionProviderChain();

        String endpointUrl = config.getEsNode();
        String region = getRegionsFromNode(endpointUrl);
        String service = getServiceFromNode(endpointUrl);
        String regionOrDefault = StringUtils.isNullOrEmpty(region) ? regionProvider.getRegion() : region;

        final AWSSigner awsSigner = new AWSSigner(awsCredentialsProvider, regionOrDefault, service, clock);
        final AWSSigningRequestInterceptor requestInterceptor = new AWSSigningRequestInterceptor(awsSigner);
        final JestClient client = new JestClientBuilder(requestInterceptor, endpointUrl).getJestClient();

        log.info(String.format("Created client with endpoint %s, signer %s, region %s", endpointUrl,
                awsCredentialsProvider.getCredentials().getAWSAccessKeyId(),
                regionOrDefault));

        return client;
    }

    private static String getRegionsFromNode(String hostUrl) {
        return extractPartFromNode(hostUrl, 1);
    }

    private static String getServiceFromNode(String hostUrl) {
        return extractPartFromNode(hostUrl, 2);
    }

    private static String extractPartFromNode(String hostUrl, int part) {
        String partName = null;
        String[] hostParts = hostUrl.split(Pattern.quote("."));
        if(hostParts.length > part) {
            partName = hostParts[part];
        }
        return partName;
    }

}
