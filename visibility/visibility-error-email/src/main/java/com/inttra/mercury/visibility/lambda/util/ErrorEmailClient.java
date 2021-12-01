package com.inttra.mercury.visibility.lambda.util;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;

import java.util.Map;

public class ErrorEmailClient {
    public enum CustomerType {
        scacCode,
        ediId,
        companyId
    }

    private final String SERVICE_KEY = "error-email";

    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;

    @Inject
    public ErrorEmailClient(@Named(SERVICE_KEY) final ServiceDefinition serviceDefinition,
                            final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    public Map sendEmailByCompanyId(String inttraCompanyId) {
        String serviceUri = serviceDefinition.getUri() + "/" + CustomerType.companyId.name() + "/" + inttraCompanyId ;
        return client.post(serviceUri, null, Map.class);
    }

    public Map sendEmailByEdiId(String ediId) {
        String serviceUri = serviceDefinition.getUri() + "/" + CustomerType.ediId.name() + "/" + ediId ;
        return client.post(serviceUri, null, Map.class);
    }
}
