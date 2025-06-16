package com.inttra.mercury.webbl.networkservices.integrationprofileformat;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.webbl.model.integrationprofileformat.IntegrationProfileFormat;
import com.inttra.mercury.webbl.networkservices.NetworkServiceClient;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class IntegrationProfileFormatService {
    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;

    @Inject
    public IntegrationProfileFormatService(@Named("integration-profile-format") final ServiceDefinition serviceDefinition,
                                           final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    public IntegrationProfileFormat getIntegrationProfileFormat(String id) {
        return client.get(serviceDefinition.getUri() + "/" + id, null, IntegrationProfileFormat.class).orElse(null);
    }
}
