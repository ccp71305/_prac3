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
import org.glassfish.jersey.message.internal.MessageBodyProviderNotFoundException;

import jakarta.ws.rs.WebApplicationException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
public class ValueAddedServiceClientService {
    private final Map<String, ExternalValueAddedServiceClient> scacToValueAddedServiceClientMap = new ConcurrentHashMap<>();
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
            return Collections.emptyList();
        }

        ExternalValueAddedServiceClient valueAddedServiceClient = getClientByScacCode(valueAddedServiceRequest.getScacCode());
        if (valueAddedServiceClient == null) {
            return Collections.emptyList();
        }

        return processRequest(valueAddedServiceClient, valueAddedServiceRequest, actor);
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

    private List<ValueAddedServiceResponse> processRequest(ExternalValueAddedServiceClient valueAddedServiceClient, ValueAddedServiceRequest valueAddedServiceRequest, InttraPrincipal actor) {
        try {
            return List.of(valueAddedServiceClient.process(valueAddedServiceRequest, actor));
        } catch (WebApplicationException | MessageBodyProviderNotFoundException webApplicationException) {
            log.error("Error processing request", webApplicationException);
            log.error(webApplicationException.getMessage());
        }
        return Collections.emptyList();
    }
}

