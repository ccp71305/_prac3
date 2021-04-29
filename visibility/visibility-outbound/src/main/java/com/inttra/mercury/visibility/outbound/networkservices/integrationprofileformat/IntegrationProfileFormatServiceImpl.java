package com.inttra.mercury.visibility.outbound.networkservices.integrationprofileformat;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.format.FormatService;
import com.inttra.mercury.visibility.common.networkservices.format.model.Format;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormatRequestParams;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
public class IntegrationProfileFormatServiceImpl implements IntegrationProfileFormatService {
    private final String IPF_SERVICE_KEY = "integrationProfileFormat";
    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    private final FormatService formatService;

    @Inject
    public IntegrationProfileFormatServiceImpl(@Named(IPF_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                                               final NetworkServiceClient client,
                                               FormatService formatService) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
        this.formatService = formatService;
        System.out.println("this is it");
    }

    @Override
    @WithLocalCache(cacheName = "INTEGRATION_PROFILE_FORMAT_PARAM_CACHE", maximumSize = 2000, expireAfterWriteInMinutes = 30, enableMetrics = true)
    public List<IntegrationProfileFormat> getIntegrationProfileFormat(IntegrationProfileFormatRequestParams params)  {
        final MultivaluedHashMap<String, Object> paramsMap = new MultivaluedHashMap<>();

        if (params != null) {
            if (params.getIntegrationProfileId() != null) {
                paramsMap.putSingle("integrationProfileId", params.getIntegrationProfileId());
            }
            if (params.getFormat() != null) {
                paramsMap.putSingle("format", params.getFormat());
            }
            if (params.getEnvelopeVersion() != null) {
                paramsMap.putSingle("envelopeVersion", params.getEnvelopeVersion());
            }
            paramsMap.putSingle("active", params.isActive());
        }
        Optional<List<IntegrationProfileFormat>> integrationProfileFormatList = client.get(serviceDefinition.getUri(), paramsMap, new GenericType<List<IntegrationProfileFormat>>(){});
        if (integrationProfileFormatList.isEmpty()) {
            return Collections.emptyList();
        } else {
            integrationProfileFormatList.get().forEach(this::updateFormatCode);
            return integrationProfileFormatList.get();
        }
    }

    @Override
    @WithLocalCache(cacheName = "INTEGRATION_PROFILE_FORMAT_ID_CACHE", maximumSize = 500, expireAfterWriteInMinutes = 5, enableMetrics = true)
    public IntegrationProfileFormat getIntegrationProfileFormat(String id) {
        if (Strings.isBlank(id)) {
            log.warn("Integration Profile Format ID cannot be blank");
            return null;
        }
        return client.get(serviceDefinition.getUri() + "/" + id, null, IntegrationProfileFormat.class).orElse(null);
    }

    private void updateFormatCode(IntegrationProfileFormat integrationProfileFormat) {
        Format format = formatService.getFormat(String.valueOf(integrationProfileFormat.getFormatId()));
        if (format != null) {
            integrationProfileFormat.setFormatCode(format.getFormat());
        }
    }
}
