package com.inttra.mercury.oceanschedules.client.external;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Singleton
public class ExternalClientFactory {
    private final Map<String, ExternalClient> scacToExternalClient = new ConcurrentHashMap<>();

    @Inject
    public ExternalClientFactory(Set<ExternalClient> externalClients) {
        if (externalClients != null) {
            externalClients.stream()
                    .filter(Objects::nonNull)
                    .filter(externalClient -> externalClient.getExternalServiceDefinition() != null)
                    .filter(externalClient -> externalClient.getExternalServiceDefinition().getScacs() != null)
                    .forEach(externalClient -> {
                        externalClient.getExternalServiceDefinition().getScacs()
                                .forEach(scac -> scacToExternalClient.put(scac.toUpperCase(), externalClient));
                    });
        }
    }

    public ExternalClient getExternalClient(String scac) {
        return scacToExternalClient.get(scac);
    }

    public boolean containsScac(String scac) {
        return scacToExternalClient.containsKey(scac);
    }

}
