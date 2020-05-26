package com.inttra.mercury.vas.service;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.vas.client.ExternalValueAddedServiceClient;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ValueAddedServiceClientService {
    private final Map<String, ExternalValueAddedServiceClient> scacToValueAddedServiceClientMap = new HashMap<>();

    @Inject
    public ValueAddedServiceClientService(Set<ExternalValueAddedServiceClient> valueAddedServiceClients) {
        valueAddedServiceClients
                .forEach(valueAddedServiceClient -> {
                    if (valueAddedServiceClient.getScacs() != null) {
                        valueAddedServiceClient.getScacs()
                                .forEach(scac -> {
                                    scacToValueAddedServiceClientMap.put(scac, valueAddedServiceClient);
                                });
                    }
                });
    }

    public List<ValueAddedServiceResponse> getValueAddedServices(String scacCode, ValueAddedServiceRequest valueAddedServiceRequest, InttraPrincipal actor) {
        List<ValueAddedServiceResponse> valueAddedServiceResponses = new ArrayList<>();
        if (scacCode != null) {
            ExternalValueAddedServiceClient valueAddedServiceClient = scacToValueAddedServiceClientMap.get(scacCode.toUpperCase());
            if (valueAddedServiceClient != null) {
                valueAddedServiceResponses.add(valueAddedServiceClient.process(valueAddedServiceRequest, actor));
            }
        }
        return valueAddedServiceResponses;
    }

}

