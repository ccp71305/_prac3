package com.inttra.mercury.visibility.lambda.networkservices.erroremail;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.core.GenericType;
import java.util.Map;

@Slf4j
@Singleton
public class ErrorEmailService {
    private static final String SERVICE_KEY = "error-email";
    private static final GenericType<Map<String, Object>> responseType = new GenericType<>(){};
    public enum CustomerType {
        scacCode,
        ediId,
        companyId
    }

    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;

    @Inject
    public ErrorEmailService(@Named(SERVICE_KEY) final ServiceDefinition serviceDefinition,
                             final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    public Map<String, Object> sendEmailByCompanyId(String inttraCompanyId) {
        String serviceUri = serviceDefinition.getUri() + "/" + CustomerType.companyId.name() + "/" + inttraCompanyId ;
        return client.post(serviceUri, null, responseType);
    }

    public Map<String, Object> sendEmailByEdiId(String ediId) {
        String serviceUri = serviceDefinition.getUri() + "/" + CustomerType.ediId.name() + "/" + ediId ;
        return client.post(serviceUri, null, responseType);
    }
}
