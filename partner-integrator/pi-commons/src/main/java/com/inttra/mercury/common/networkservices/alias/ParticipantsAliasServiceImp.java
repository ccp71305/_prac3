package com.inttra.mercury.common.networkservices.alias;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.common.networkservices.alias.model.Alias;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Named;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.util.Optional;

@Slf4j
@Singleton
public class ParticipantsAliasServiceImp implements ParticipantsAliasService {
    private static final String PARTICIPANTS_ALIAES_SERVICE_KEY = "participants-alias";
    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;

    @Inject
    public ParticipantsAliasServiceImp(@Named(PARTICIPANTS_ALIAES_SERVICE_KEY) ServiceDefinition serviceDefinition,
                                       NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    @Override
    public Optional<Alias> getByAliasName(String aliasName, int aliasOwnerId) {
        final MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>(1);
        params.putSingle("participantId", aliasOwnerId);
        return client.get(serviceDefinition.getUri() + "/" + aliasName, params, Alias.class);
    }

    @Override
    public Optional<Alias> getByParticipantId(int participantId, int ownerId) {
        MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>(1);
        params.add("ownerId", ownerId);
        // This is a temp hack until uri issue is fixed.
        String serviceUri = serviceDefinition.getUri().replace("aliases", participantId + "/aliases");
        return client.get(serviceUri, params, Alias.class);
    }

}