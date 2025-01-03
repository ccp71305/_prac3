package com.inttra.mercury.booking.networkservices.connections;

import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.networkservices.connections.model.ConnectionType;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.outbound.OutboundSupport;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.GenericType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ConnectionsServiceTest {


    NetworkServiceClient client;
    ServiceDefinition serviceDefinition;
    NetworkParticipantService networkParticipantService;
    ConnectionsService connectionsService;

    @BeforeEach
    public void setUp() {
        client = mock(NetworkServiceClient.class);
        serviceDefinition = mock(ServiceDefinition.class);
        networkParticipantService = mock(NetworkParticipantService.class);
        when(serviceDefinition.getUri()).thenReturn("urlTest");
        connectionsService = new ConnectionsService(serviceDefinition,networkParticipantService,client);
    }

    @Test
    public void testConnectionsServiceVerify() {
        when(networkParticipantService.getByInttraCompanyId(any()))
                .thenReturn(Optional.ofNullable(OutboundSupport.getNetworkParticipant("12345")));
        Map<Integer,Boolean> test = new LinkedHashMap<>();
        test.put(1,true);
        doReturn(Optional.ofNullable(test)).when(client).get(any(),any(),any(GenericType.class));

        boolean result = connectionsService.verify("12345", ConnectionType.CARRIER,"67890");
        Assertions.assertFalse(result);

    }

    @Test
    public void testConnectionsServiceVerify_false() {
        when(networkParticipantService.getByInttraCompanyId(any()))
                .thenReturn(Optional.ofNullable(null));
        boolean result = connectionsService.verify("12345", ConnectionType.CARRIER,"67890");
        Assertions.assertFalse(result);

    }

}
