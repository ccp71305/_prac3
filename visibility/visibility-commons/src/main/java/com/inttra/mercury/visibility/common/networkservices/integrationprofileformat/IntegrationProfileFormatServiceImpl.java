package com.inttra.mercury.visibility.common.networkservices.integrationprofileformat;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormatAttribute;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormatRequestParams;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Singleton
public class IntegrationProfileFormatServiceImpl implements IntegrationProfileFormatService {
    private final String IPF_SERVICE_KEY = "integrationProfileFormat";
    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;

    @Inject
    public IntegrationProfileFormatServiceImpl(@Named(IPF_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                                               final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    @Override
    @WithLocalCache(cacheName = "INTEGRATION_PROFILE_FORMAT_PARAM_CACHE", maximumSize = 1500, expireAfterWriteInMinutes = 60, enableMetrics = true)
    public List<IntegrationProfileFormat> getIntegrationProfileFormat(IntegrationProfileFormatRequestParams params)  {
        log.info("CACHE: {} - params: {}, none: none", "INTEGRATION_PROFILE_FORMAT_PARAM_CACHE", params);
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
        return integrationProfileFormatList
                .map(ipfList ->{
                    return ipfList
                            .stream()
                            .map(ipf -> {return getAndSetDefaultValues(Optional.ofNullable(ipf));})
                            .filter(Objects::nonNull)
                            .collect(Collectors.toList());
                })
                .orElse(Collections.emptyList());
    }

    @Override
    @WithLocalCache(cacheName = "INTEGRATION_PROFILE_FORMAT_ID_CACHE", maximumSize = 1500, expireAfterWriteInMinutes = 60, enableMetrics = true)
    public IntegrationProfileFormat getIntegrationProfileFormat(String id) {
        log.info("CACHE: {} - id: {}, none: none", "INTEGRATION_PROFILE_FORMAT_ID_CACHE", id);
        if (Strings.isBlank(id)) {
            log.warn("Integration Profile Format ID cannot be blank");
            return null;
        }
        return getAndSetDefaultValues(client.get(serviceDefinition.getUri() + "/" + id, null, IntegrationProfileFormat.class));
    }

    @Override
    public IntegrationProfileFormat getAndSetDefaultValues(Optional<IntegrationProfileFormat> optionalIntegrationProfileFormat) {
        return optionalIntegrationProfileFormat
                .map(ipf -> {
                    if (ipf.getIntegrationProfileFormatAttributes() == null) {
                        ipf.setIntegrationProfileFormatAttributes(new ArrayList<>());
                    }
                    if (ipf.getTransactionsPerFile() == null) {
                        ipf.getIntegrationProfileFormatAttributes().add(createIntegrationProfileFormatAttribute(IntegrationProfileFormatAttribute.ATTRIBUTES.transactionsPerFile.name(), "1"));
                    }
                    if (ipf.getTimeLimitInMinutes() == null) {
                        ipf.getIntegrationProfileFormatAttributes().add(createIntegrationProfileFormatAttribute(IntegrationProfileFormatAttribute.ATTRIBUTES.timeLimitInMinutes.name(), "1"));
                    }
                    return ipf;
                })
                .orElse(null);
    }

    private IntegrationProfileFormatAttribute createIntegrationProfileFormatAttribute(String code, String value) {
        return new IntegrationProfileFormatAttribute(-1, code, value, null, null, null, null);
    }
}
