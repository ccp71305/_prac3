package com.inttra.mercury.vas.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.client.ExternalValueAddedServiceClient;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Slf4j
public class ValueAddedServiceClientService {
    private final Map<String, ExternalValueAddedServiceClient> scacToValueAddedServiceClientMap = new HashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Inject
    public ValueAddedServiceClientService(Set<ExternalValueAddedServiceClient> valueAddedServiceClients) {
        valueAddedServiceClients
                .forEach(valueAddedServiceClient -> {
                    if (valueAddedServiceClient.getScacs() != null) {
                        valueAddedServiceClient.getScacs()
                                .stream()
                                .filter(Objects::nonNull)
                                .forEach(scac -> {
                                    scacToValueAddedServiceClientMap.put(scac.toUpperCase(), valueAddedServiceClient);
                                });
                    }
                });
    }

    private ExternalValueAddedServiceClient getClientByScacCode(String scac) {
        return (scac == null) ? null : scacToValueAddedServiceClientMap.get(scac.toUpperCase());
    }

    public List<ValueAddedServiceResponse> getValueAddedServices(ValueAddedServiceRequest valueAddedServiceRequest, InttraPrincipal actor) {
        if (valueAddedServiceRequest == null) {
            throw new WebApplicationException("Value Added Request is required", Response.Status.BAD_REQUEST);
        }
        ExternalValueAddedServiceClient valueAddedServiceClient = getClientByScacCode(valueAddedServiceRequest.getScacCode());
        return (valueAddedServiceClient == null)
                ? Collections.emptyList()
                : List.of(valueAddedServiceClient.process(valueAddedServiceRequest, actor));
    }

    public List<ValueAddedServiceResponse> getValueAddedServices(String valueAddedServiceRequestJson, InttraPrincipal actor) {
        ValueAddedServiceRequest valueAddedServiceRequest = convertStringToValueAddedServiceRequest(valueAddedServiceRequestJson);
        return getValueAddedServices(valueAddedServiceRequest, actor);
    }

    private ValueAddedServiceRequest convertStringToValueAddedServiceRequest(String valueAddedServiceRequestJson) {
        try {
            return (valueAddedServiceRequestJson == null)
                    ? null
                    : objectMapper.readValue(valueAddedServiceRequestJson, ValueAddedServiceRequest.class);
        } catch (JsonProcessingException e) {
            log.warn("Failed to convert input string to a ValueAddedServiceRequest - {}", e.getMessage());
            throw new WebApplicationException("Could not convert input to a valid Value Added Service Request", Response.Status.BAD_REQUEST);
        }
    }
}

