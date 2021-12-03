package com.inttra.mercury.vas.service;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.client.EXternalVesselVisibilityClient;
import com.inttra.mercury.vas.config.ValueAddedServiceConfig;
import com.inttra.mercury.vas.dynamodb.ValueAddedServiceDao;
import com.inttra.mercury.vas.model.inttra.response.ErrorResponse;
import com.inttra.mercury.vas.model.inttra.response.InttraPartyResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.glassfish.jersey.message.internal.MessageBodyProviderNotFoundException;

import javax.ws.rs.WebApplicationException;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class VesslVisibilityClientService {

    private final Map<String, EXternalVesselVisibilityClient> scacToVesselVisibilityServiceClientMap = new ConcurrentHashMap<>();
    private final ValueAddedServiceDao valueAddedServiceDao;
    private final ValueAddedServiceConfig valueAddedServiceConfig;

    @Inject
    public VesslVisibilityClientService(Set<EXternalVesselVisibilityClient> vesselVisibilityClients,
                                        ValueAddedServiceDao valueAddedServiceDao,
                                        ValueAddedServiceConfig valueAddedServiceConfig) {
        this.valueAddedServiceDao = valueAddedServiceDao;
        this.valueAddedServiceConfig = valueAddedServiceConfig;

        vesselVisibilityClients
                .forEach(vesselVisibilityClient -> {
                    if (vesselVisibilityClient.getScacs() != null) {
                        vesselVisibilityClient.getScacs()
                                .stream()
                                .filter(Objects::nonNull)
                                .forEach(scac -> {
                                    scacToVesselVisibilityServiceClientMap.put(scac.toUpperCase(), vesselVisibilityClient);
                                });
                    }
                });
    }

    public InttraPartyResponse getContractParties(String scacCode, String contractOrTariffNumber, InttraPrincipal actor) {
        EXternalVesselVisibilityClient vesselVisibilityClient = getClientByScacCode(scacCode);
        if (vesselVisibilityClient != null) {
            return getPartyResponse(processContractRequest(vesselVisibilityClient, scacCode, contractOrTariffNumber, actor));
        } else {
            log.error("No External Clients were found for SCAC code : " + StringUtils.trimToEmpty(scacCode));
            return getPartyResponse(null);
        }
    }

    private InttraPartyResponse getPartyResponse(Optional<InttraPartyResponse> response) {
        if (null != response && response.isPresent()) {
            return response.get();
        } else {
            return InttraPartyResponse.builder().error(ErrorResponse.builder().detail("Internal Processing Error").
                    statusCode(500).build()).build();
        }
    }

    private EXternalVesselVisibilityClient getClientByScacCode(String scac) {
        return (scac == null) ? null : scacToVesselVisibilityServiceClientMap.get(scac.toUpperCase());
    }

    private Optional<InttraPartyResponse> processContractRequest(EXternalVesselVisibilityClient vesselVisibilityClient, String scacCode, String contractOrTariffNumber, InttraPrincipal actor) {
        try {
            return vesselVisibilityClient.processContractPartyRequest(scacCode, contractOrTariffNumber, actor);
        } catch (WebApplicationException | MessageBodyProviderNotFoundException webApplicationException) {
            log.error(webApplicationException.getMessage());
            return Optional.empty();
        }
    }
}
