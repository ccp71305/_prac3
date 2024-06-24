package com.inttra.mercury.common.networkservices.integrationprofile;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.util.Optional;

@Slf4j
public class IntegrationProfileServiceImpl implements IntegrationProfileService {
    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;

    @Inject
    public IntegrationProfileServiceImpl(@Named(PATH_KEY) final ServiceDefinition serviceDefinition,
                                         final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    @Override
    public Optional<IntegrationProfileList> getIntegrationProfile(IntegrationProfileRequestParams params) {
        log.debug("before calling the Network service");
        final MultivaluedHashMap<String, Object> paramsMap = new MultivaluedHashMap<>();
        if(params.getMtfId() != null)
            paramsMap.putSingle("mftId", params.getMtfId());
        if(params.getEdiId() != null)
            paramsMap.putSingle("ediId", params.getEdiId());
        paramsMap.putSingle("status", params.getStatus());

        return client.get(serviceDefinition.getUri(), paramsMap, IntegrationProfileList.class);

    }
}
