package com.inttra.mercury.vas.service;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.client.ExternalContractPartyClient;
import com.inttra.mercury.vas.client.ExternalRoutingClient;
import com.inttra.mercury.vas.config.ValueAddedServiceConfig;
import com.inttra.mercury.vas.dynamodb.ValueAddedServiceDao;
import com.inttra.mercury.vas.model.inttra.request.RoutingsRequest;
import com.inttra.mercury.vas.model.inttra.response.ErrorResponse;
import com.inttra.mercury.vas.model.inttra.response.PartyResponse;
import com.inttra.mercury.vas.model.inttra.response.RoutingsDetails;
import com.inttra.mercury.vas.model.inttra.response.RoutingsResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpStatus;
import org.apache.http.protocol.HTTP;
import org.glassfish.jersey.message.internal.MessageBodyProviderNotFoundException;

import javax.ws.rs.WebApplicationException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class VesslVisibilityClientService {

    private final Map<String, ExternalContractPartyClient> scacToContractClientMap = new ConcurrentHashMap<>();
    private final Map<String, ExternalRoutingClient> scacToRoutingClientMap = new ConcurrentHashMap<>();
    private final ValueAddedServiceDao valueAddedServiceDao;
    private final ValueAddedServiceConfig valueAddedServiceConfig;

    @Inject
    public VesslVisibilityClientService(Set<ExternalContractPartyClient> contractPartyClients,
                                        Set<ExternalRoutingClient> routingClients,
                                        ValueAddedServiceDao valueAddedServiceDao,
                                        ValueAddedServiceConfig valueAddedServiceConfig) {
        this.valueAddedServiceDao = valueAddedServiceDao;
        this.valueAddedServiceConfig = valueAddedServiceConfig;

        contractPartyClients
                .forEach(contractPartyClient -> {
                    if (contractPartyClient.getScacs() != null) {
                        contractPartyClient.getScacs()
                                .stream()
                                .filter(Objects::nonNull)
                                .forEach(scac -> {
                                    scacToContractClientMap.put(scac.toUpperCase(), contractPartyClient);
                                });
                    }
                });

        routingClients
                .forEach(routingClient -> {
                    if (routingClient.getScacs() != null) {
                        routingClient.getScacs()
                                .stream()
                                .filter(Objects::nonNull)
                                .forEach(scac -> {
                                    scacToRoutingClientMap.put(scac.toUpperCase(), routingClient);
                                });
                    }
                });
    }

    public PartyResponse getContractParties(String scacCode, String contractOrTariffNumber, InttraPrincipal actor) {
        ExternalContractPartyClient vesselVisibilityClient = getContractPartyClientByScacCode(scacCode);
        if (vesselVisibilityClient != null) {
            return getPartyResponse(processContractRequest(vesselVisibilityClient, scacCode, contractOrTariffNumber,
                    actor));
        } else {
            log.error("No External Clients were found for SCAC code : " + StringUtils.trimToEmpty(scacCode));
            return getPartyResponse(null);
        }
    }

    public RoutingsResponse getRoutings(RoutingsRequest request, InttraPrincipal actor) {
        if (null != request && StringUtils.isNotEmpty(request.getScacCode())) {
            String scacCode = request.getScacCode();
            ExternalRoutingClient routingClient = getRoutingClientByScacCode(scacCode);
            if (routingClient != null) {
                return getRoutingsResponse(processRoutingRequest(routingClient, request, actor));
            } else {
                log.error("No External Clients were found for SCAC code : " + StringUtils.trimToEmpty(scacCode));
                return getRoutingsResponse(null);
            }
        } else {
            log.error("Invalid Request Parameters for routing request: ", request);
            return RoutingsResponse.builder().error(ErrorResponse.builder().detail("Invalid Input")
                    .statusCode(HttpStatus.SC_BAD_REQUEST).build()).build();
        }
    }

    private RoutingsResponse getRoutingsResponse(Optional<RoutingsResponse> response) {
        if (null != response && response.isPresent()) {
            return response.get();
        } else {
            return RoutingsResponse.builder().error(ErrorResponse.builder().detail("Internal Processing Error").
                    statusCode(500).build()).build();
        }
    }

    private PartyResponse getPartyResponse(Optional<PartyResponse> response) {
        if (null != response && response.isPresent()) {
            return response.get();
        } else {
            return PartyResponse.builder().error(ErrorResponse.builder().detail("Internal Processing Error").
                    statusCode(500).build()).build();
        }
    }

    private ExternalContractPartyClient getContractPartyClientByScacCode(String scac) {
        return (scac == null) ? null : scacToContractClientMap.get(scac.toUpperCase());
    }

    private ExternalRoutingClient getRoutingClientByScacCode(String scac) {
        return (scac == null) ? null : scacToRoutingClientMap.get(scac.toUpperCase());
    }

    private Optional<PartyResponse> processContractRequest(ExternalContractPartyClient vesselVisibilityClient, String scacCode, String contractOrTariffNumber, InttraPrincipal actor) {
        try {
            return vesselVisibilityClient.processContractPartyRequest(scacCode, contractOrTariffNumber, actor);
        } catch (WebApplicationException | MessageBodyProviderNotFoundException webApplicationException) {
            log.error(webApplicationException.getMessage());
            return Optional.empty();
        }
    }

    private Optional<RoutingsResponse> processRoutingRequest(ExternalRoutingClient routingClient,
                                                                  RoutingsRequest request,
                                                                  InttraPrincipal actor) {
        try {
            return routingClient.processRoutingsRequest(request, actor);
        } catch (WebApplicationException | MessageBodyProviderNotFoundException webApplicationException) {
            log.error(webApplicationException.getMessage());
            return Optional.empty();
        }
    }
}
