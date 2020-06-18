package com.inttra.mercury.vas.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.client.ExternalValueAddedServiceClient;
import com.inttra.mercury.vas.config.ValueAddedServiceConfig;
import com.inttra.mercury.vas.dynamodb.ValueAddedServiceDao;
import com.inttra.mercury.vas.model.dynamodb.DynamoDBValueAddedService;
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
import java.util.stream.Collectors;

@Slf4j
public class ValueAddedServiceClientService {
    private final Map<String, ExternalValueAddedServiceClient> scacToValueAddedServiceClientMap = new HashMap<>();
    private final ValueAddedServiceDao valueAddedServiceDao;
    private final ValueAddedServiceConfig valueAddedServiceConfig;

    @Inject
    public ValueAddedServiceClientService(Set<ExternalValueAddedServiceClient> valueAddedServiceClients,
                                          ValueAddedServiceDao valueAddedServiceDao,
                                          ValueAddedServiceConfig valueAddedServiceConfig) {
        this.valueAddedServiceDao = valueAddedServiceDao;
        this.valueAddedServiceConfig = valueAddedServiceConfig;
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
        if (!valueAddedServiceConfig.isValueAddedServiceEnabled()) {
            return Collections.emptyList();
        }
        if (valueAddedServiceRequest == null) {
            throw new WebApplicationException("Value Added Request is required", Response.Status.BAD_REQUEST);
        }
        ExternalValueAddedServiceClient valueAddedServiceClient = getClientByScacCode(valueAddedServiceRequest.getScacCode());
        return (valueAddedServiceClient == null)
                ? Collections.emptyList()
                : List.of(valueAddedServiceClient.process(valueAddedServiceRequest, actor));
    }

    public List<ValueAddedServiceResponse> findSavedValueAddedServiceById(String id) {
        return (Strings.isNullOrEmpty(id))
                ? Collections.emptyList()
                : valueAddedServiceDao.findById(id)
                .stream()
                .map(DynamoDBValueAddedService::getInttraResponse)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
}

