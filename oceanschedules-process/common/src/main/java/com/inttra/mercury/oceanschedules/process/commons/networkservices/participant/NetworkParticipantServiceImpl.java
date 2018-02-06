package com.inttra.mercury.oceanschedules.process.commons.networkservices.participant;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.process.commons.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.oceanschedules.process.commons.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.process.commons.networkservices.participant.model.NetworkParticipant;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class NetworkParticipantServiceImpl implements NetworkParticipantService {

    private final NetworkServiceClient client;
    private final String path;

    @Inject
    public NetworkParticipantServiceImpl(@Named(PATH_KEY) final String path,
                                         final NetworkServiceClient client) {
        this.client = client;
        this.path = path;
    }

    @Override
    @ExternalCall
    public List<NetworkParticipant> getNetworkParticipants(NetworkParticipantQuery query) {
        final MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>(query.toMap());

        final List<NetworkParticipant> participants = client.get(
                path,
                params,
                new GenericType<List<NetworkParticipant>>() {
                });
        return Optional.ofNullable(participants).orElse(Collections.emptyList());
    }
}
