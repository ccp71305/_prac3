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
public class PortPairBuilderFactory {

    private final Map<String, PortPairRequestBuilder> scacToPortPairRequestBuilder = new ConcurrentHashMap<>();

    @Inject
    public PortPairBuilderFactory(Set<PortPairRequestBuilder> portPairRequestBuilders) {
        if (portPairRequestBuilders != null) {
            portPairRequestBuilders.stream()
                    .filter(Objects::nonNull)
                    .filter(builder -> builder.getScacs() != null)
                    .forEach(builder -> {
                        builder.getScacs()
                                .forEach(scac -> scacToPortPairRequestBuilder.put(scac.toUpperCase(), builder));
                    });
        }
    }

    public PortPairRequestBuilder getBuilder(String scac) {
        return (scac == null)
                ? null
                : scacToPortPairRequestBuilder.get(scac);
    }

    public boolean containsScac(String scac) {
        return scac != null && scacToPortPairRequestBuilder.containsKey(scac);
    }

}
