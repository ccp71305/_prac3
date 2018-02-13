package com.inttra.mercury.booking.networkservices.connections;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.networkservices.connections.model.ConnectionType;
import com.inttra.mercury.booking.networkservices.participant.model.ModuleType;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.util.Map;
import java.util.Set;

@Slf4j
@Singleton
public class ConnectionsService {

    private static final String CONNECTIONS_SERVICE_KEY = "connections";
    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;

    @Inject
    public ConnectionsService(@Named(CONNECTIONS_SERVICE_KEY) ServiceDefinition serviceDefinition,
                                  NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    @ExternalCall
    public Map<Integer, Boolean> verify(Integer globalParticipantId,
                                        ConnectionType connectionType,
                                        ModuleType moduleType,
                                        Set<Integer> idsToVerify) {

        final MultivaluedMap<String, Object> params = new MultivaluedHashMap<>();
        params.add("globalParticipantId", globalParticipantId);
        params.add("type", connectionType);
        params.add("module", moduleType);
        if (idsToVerify != null) {
            idsToVerify.forEach(id -> params.add("targetId", id));
        }
        params.add("targetId", StringUtils.join(idsToVerify, ","));

        return this.client.get(serviceDefinition.getUri() + "/verify", params, new GenericType<Map<Integer, Boolean>>(){});
    }

}
