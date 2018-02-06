package com.inttra.mercury.oceanschedules.process.commons.networkservices.integrationprofileformat;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.process.commons.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.oceanschedules.process.commons.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.process.commons.networkservices.NetworkServicesException;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.MultivaluedHashMap;
import java.util.List;

@Slf4j
public class IntegrationProfileFormatServiceImpl implements IntegrationProfileFormatService {
    private final NetworkServiceClient client;
    private final String path;

    @Inject
    public IntegrationProfileFormatServiceImpl(@Named(PATH_KEY) final String path,
                                               final NetworkServiceClient client) {
        this.client = client;
        this.path = path;
    }

    @Override
    @ExternalCall
    public List<IntegrationProfileFormat> getIntegrationProfileFormat(IntegrationProfileFormatRequestParams params) throws NetworkServicesException {
        final MultivaluedHashMap<String, Object> paramsMap = new MultivaluedHashMap<>();

        paramsMap.putSingle("integrationProfileId", params.getIntegrationProfileId());
        paramsMap.putSingle("format", params.getFormat());
        paramsMap.putSingle("envelopeVersion", params.getEnvelopeVersion());
        paramsMap.putSingle("active", params.isActive());

        IntegrationProfileFormatList ret = client.get(path,
                paramsMap, IntegrationProfileFormatList.class);
        return ret.getIntegrationProfileFormats();
    }

    @Override
    @ExternalCall
    public IntegrationProfileFormat getIntegrationProfileFormat(String id) {
        return client.get(path + "/" + id, null, IntegrationProfileFormat.class);
    }
}
