package com.inttra.mercury.oceanschedules.collector.client.external;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.collector.client.APIClient;
import com.inttra.mercury.oceanschedules.collector.client.APIRequest;
import com.inttra.mercury.oceanschedules.collector.client.throttling.TokenBucket;
import com.inttra.mercury.oceanschedules.collector.config.ThrottlingConfig;
import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.collector.config.ExternalServiceDefinition;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.HttpMethod;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;

@Slf4j
public abstract class ExternalClient implements OceanSchedulesMapper {
    protected final ExternalServiceDefinition externalServiceDefinition;
    protected final APIClient client;
    protected final APIRequest<String> externalRequest;
    protected final MultivaluedMap<String, Object> headers;
    protected TokenBucket tokenBucket;

    @Inject
    public ExternalClient(ExternalServiceDefinition externalServiceDefinition,
                          APIClient client) {
        this.externalServiceDefinition = externalServiceDefinition;
        this.client = client;

        if (externalServiceDefinition.getHeaders() == null || externalServiceDefinition.getHeaders().isEmpty()) {
            headers = null;
        } else {
            headers = new MultivaluedHashMap<>(externalServiceDefinition.getHeaders());
        }

        String method = externalServiceDefinition.getMethod();
        if (HttpMethod.GET.equalsIgnoreCase(method)) {
            externalRequest = this.client::get;
        } else if (HttpMethod.POST.equalsIgnoreCase(method)) {
            externalRequest = this.client::post;
        } else {
            throw new IllegalArgumentException(String.format("Invalid method type %s was given for External Service Config %s", method, externalServiceDefinition.getName()));
        }
    }
    @Override
    public TokenBucket initializeTokenBucket(ThrottlingConfig throttlingConfig) {
        TokenBucket tokenBucket = new TokenBucket(throttlingConfig);
        log.info("TokenBucket initialized for service {} with config {}", externalServiceDefinition.getName(), throttlingConfig);
        this.tokenBucket = tokenBucket;
        return tokenBucket;
    }
    protected abstract ExternalAPIResponse processRequest(int retryCount, MultivaluedMap<String, Object> maerskRequestParameters, String scac,int portPairId,String dateTypeIndicator,String originUnloc,String destinationUnloc);
}
