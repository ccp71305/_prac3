package com.inttra.mercury.booking.networkservices.alias;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.model.Common.Artifacts.Alias;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Named;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.Optional;

@Slf4j
@Singleton
public class ParticipantsAliasServiceImpl implements ParticipantsAliasService {
    private static final String PARTICIPANTS_ALIAES_SERVICE_KEY = "participants-alias";
    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;

    @Inject
    public ParticipantsAliasServiceImpl(@Named(PARTICIPANTS_ALIAES_SERVICE_KEY) ServiceDefinition serviceDefinition,
                                        NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    @Override
    @ExternalCall
    public Optional<Alias> getByParticipantId(String aliasId, int participantId) {
        try {
            final MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>(1);
            params.putSingle("participantId", participantId);
            Alias alias = client.get(serviceDefinition.getUri() + "/" + aliasId, params, Alias.class);
            return  Optional.ofNullable(alias);
        } catch (NotFoundException e) {
            log.warn(e.getMessage());
            return Optional.empty();
        }
    }
}
