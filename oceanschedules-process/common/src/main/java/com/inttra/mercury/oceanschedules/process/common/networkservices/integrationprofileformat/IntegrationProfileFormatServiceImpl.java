package com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofileformat;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServicesException;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.MultivaluedHashMap;
import java.util.List;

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
    @ExternalCall
    public List<IntegrationProfileFormat> getIntegrationProfileFormat(IntegrationProfileFormatRequestParams params) throws NetworkServicesException {
        final MultivaluedHashMap<String, Object> paramsMap = new MultivaluedHashMap<>();

        paramsMap.putSingle("integrationProfileId", params.getIntegrationProfileId());
        paramsMap.putSingle("format", params.getFormat());
        paramsMap.putSingle("envelopeVersion", params.getEnvelopeVersion());
        paramsMap.putSingle("active", params.isActive());

        IntegrationProfileFormatList ret = client.get(serviceDefinition.getUri(),
                paramsMap, IntegrationProfileFormatList.class);
        return ret.getIntegrationProfileFormats();
    }

    @Override
    @ExternalCall
    public IntegrationProfileFormat getIntegrationProfileFormat(String id) {
        return client.get(serviceDefinition.getUri() + "/" + id, null, IntegrationProfileFormat.class);
    }
}
