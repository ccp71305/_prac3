package com.inttra.mercury.oceanschedules.process.common.networkservices.alias;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.alias.model.Alias;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Named;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class AliasServiceImpl {
    private final static String ALIAS = "alias";
    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    private final static String OWNER_ID = "ownerId";

    @Inject
    public AliasServiceImpl(@Named(ALIAS) ServiceDefinition serviceDefinition, NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    @ExternalCall
    public Optional<Alias> findAlias(Integer participantId, Integer ownerId) {
        final MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>();
        params.add(OWNER_ID, ownerId);
        String serviceUri = serviceDefinition.getUri() + "/" + String.valueOf(participantId) + "/aliases";
        final Alias alias = client.get(serviceUri, params, Alias.class);
        return Optional.ofNullable(alias);
    }
}
