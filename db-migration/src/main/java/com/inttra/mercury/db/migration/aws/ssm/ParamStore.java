package com.inttra.mercury.db.migration.aws.ssm;

import com.inttra.mercury.cloudsdk.aws.config.AwsCredentialsProviderWrapper;
import com.inttra.mercury.cloudsdk.aws.config.AwsRegionWrapper;
import com.inttra.mercury.cloudsdk.paramstore.api.CloudParameterStore;
import com.inttra.mercury.cloudsdk.paramstore.config.AwsParameterStoreConfig;
import com.inttra.mercury.cloudsdk.paramstore.factory.ParameterStoreClientFactory;
import software.amazon.awssdk.auth.credentials.ProfileCredentialsProvider;
import software.amazon.awssdk.regions.Region;

import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ParamStore {
    // Fall back to default profile as evident from Jenkins Build logs
    private static final AwsCredentialsProviderWrapper DEFAULT_CREDENTIALS = AwsCredentialsProviderWrapper.of(ProfileCredentialsProvider.create());
    
    private static final AwsRegionWrapper DEFAULT_REGION = new AwsRegionWrapper(Region.US_EAST_1);

    private final CloudParameterStore ssmClient;

    public ParamStore() {
        this.ssmClient = getCloudParameterStore();
    }
    
    private CloudParameterStore getCloudParameterStore() {
        return ParameterStoreClientFactory
            .createParameterStore(
                AwsParameterStoreConfig.builder()
                    .region(DEFAULT_REGION)
                    .credentialsProvider(DEFAULT_CREDENTIALS)
                    .build());
    }

    public Map<String, String> getParameters(String... parameterKeys) {
        Map<String, String> parameterMap = new HashMap<>();
        for (String parameterKey : parameterKeys) {
            log.info("Fetching SSM parameter: {}", parameterKey);
            String parameterValue = ssmClient.getParameter(parameterKey, true)
                .map(param -> param.getValue())
                .orElseThrow(() -> {
                    log.error("Parameter not found: {}", parameterKey);
                    return new ParameterNameNotFound(
                        String.format("Invalid SSM Parameter Store parameters: %s", parameterKey));
                });
            parameterMap.put(parameterKey, parameterValue);
        }
        return parameterMap;
    }
}
