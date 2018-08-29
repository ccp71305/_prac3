package com.inttra.mercury.booking.networkservices.connections;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.networkservices.connections.model.ConnectionType;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.participant.model.ModuleType;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Singleton
public class ConnectionsService {

    private static final String CONNECTIONS_SERVICE_KEY = "connections";
    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    private final NetworkParticipantService networkParticipantService;

    @Inject
    public ConnectionsService(@Named(CONNECTIONS_SERVICE_KEY) ServiceDefinition serviceDefinition,
                                  NetworkParticipantServiceImpl networkParticipantService,
                                  NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
        this.networkParticipantService = networkParticipantService;
    }

    @ExternalCall
    public boolean verify(String sourceCompanyId, ConnectionType connectionType, String targetCompanyId) {

        Optional<NetworkParticipant> source = networkParticipantService.getByInttraCompanyId(sourceCompanyId);

        Optional<NetworkParticipant> target = networkParticipantService.getByInttraCompanyId(targetCompanyId);

        if (source.isPresent() && target.isPresent()) {
            int sourceId = source.get().getId();
            int targetId = target.get().getId();

            return verify(sourceId, connectionType, targetId);
        } else {
            return false;
        }
    }

    @ExternalCall
    public boolean verify(int sourceParticipantId, ConnectionType connectionType, int targetParticipantId) {

        final MultivaluedMap<String, Object> params = new MultivaluedHashMap<>();
        params.add("sourceId", sourceParticipantId);
        params.add("type", connectionType);
        params.add("module", ModuleType.Booking);
        params.add("targetId", targetParticipantId);
        return this.client.get(serviceDefinition.getUri() + "/verify", params, new GenericType<Map<Integer, Boolean>>(){})
                .orElse(Collections.emptyMap()).getOrDefault(targetParticipantId, false);
    }
}
