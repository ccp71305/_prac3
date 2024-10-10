package com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofileformat;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServicesException;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.oceanschedules.process.common.networkservices.integrationprofileformat.model.IntegrationProfileFormatList;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.core.MultivaluedHashMap;
import java.util.List;

@Slf4j
public class IntegrationProfileFormatServiceImpl implements IntegrationProfileFormatService {
    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    private final String path;

    @Inject
    public IntegrationProfileFormatServiceImpl(@Named(PATH_KEY) final ServiceDefinition serviceDefinition,
                                               final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
        this.path = this.serviceDefinition.getUri();
    }

    @Override
    public List<IntegrationProfileFormat> getIntegrationProfileFormat(IntegrationProfileFormatRequestParams params) throws NetworkServicesException {
        final MultivaluedHashMap<String, Object> paramsMap = new MultivaluedHashMap<>();

        if (params.getIntegrationProfileId() != null) {
            paramsMap.putSingle("integrationProfileId", params.getIntegrationProfileId());
        }
        if (!Strings.isNullOrEmpty(params.getFormat())) {
            paramsMap.putSingle("format", params.getFormat());
        }
        if (!Strings.isNullOrEmpty(params.getEnvelopeVersion())) {
            paramsMap.putSingle("envelopeVersion", params.getEnvelopeVersion());
        }
         paramsMap.putSingle("active", params.isActive());

        IntegrationProfileFormatList ret = client.get(path,
                paramsMap, IntegrationProfileFormatList.class);
        return ret.getIntegrationProfileFormats();
    }

    @Override
    public IntegrationProfileFormat getIntegrationProfileFormat(String id) {
        return client.get(path + "/" + id, null, IntegrationProfileFormat.class);
    }
}
