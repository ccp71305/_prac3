package com.inttra.mercury.common.networkservices.integrationprofileformat;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.MultivaluedHashMap;
import java.util.List;
import java.util.Optional;

@Slf4j
public class IntegrationProfileFormatServiceImpl implements IntegrationProfileFormatService {
    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;

    @Inject
    public IntegrationProfileFormatServiceImpl(@Named(PATH_KEY) final ServiceDefinition serviceDefinition,
                                               final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    @Override
    public List<IntegrationProfileFormat> getIntegrationProfileFormat(IntegrationProfileFormatRequestParams params) throws com.inttra.mercury.common.networkservices.NetworkServicesException {
        final MultivaluedHashMap<String, Object> paramsMap = new MultivaluedHashMap<>();

        paramsMap.putSingle("integrationProfileId", params.getIntegrationProfileId());
        paramsMap.putSingle("format", params.getFormat());
        paramsMap.putSingle("envelopeVersion", params.getEnvelopeVersion());
        paramsMap.putSingle("active", params.isActive());

        Optional<IntegrationProfileFormatList> ret = client.get(serviceDefinition.getUri(),
                paramsMap, IntegrationProfileFormatList.class);
        return ret.orElse(new IntegrationProfileFormatList()).getIntegrationProfileFormats();
    }

    @Override
    public IntegrationProfileFormat getIntegrationProfileFormat(String id) {
        return client.get(serviceDefinition.getUri() + "/" + id, null, IntegrationProfileFormat.class).orElse(null);
    }
}
