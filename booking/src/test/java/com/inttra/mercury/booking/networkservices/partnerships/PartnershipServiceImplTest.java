package com.inttra.mercury.booking.networkservices.partnerships;

import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.GenericType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PartnershipServiceImplTest {

    private NetworkServiceClient client;
    private ServiceDefinition serviceDefinition;
    private PartnershipServiceImpl service;

    @BeforeEach
    void setUp() {
        client = mock(NetworkServiceClient.class);
        serviceDefinition = mock(ServiceDefinition.class);
        when(serviceDefinition.getUri()).thenReturn("http://test");
        service = new PartnershipServiceImpl(serviceDefinition, client);
    }

    @Test
    void testGetPartnershipParticipantsReturnsList() {
        List<NetworkParticipant> expected = Arrays.asList(mock(NetworkParticipant.class), mock(NetworkParticipant.class));
        when(client.get(eq("http://test/verify/123"), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(expected));

        List<NetworkParticipant> result = service.getPartnershipParticipants(123);

        assertEquals(expected, result);
    }

    @Test
    void testGetPartnershipParticipantsReturnsEmptyListOnEmptyOptional() {
        when(client.get(anyString(), isNull(), any(GenericType.class)))
                .thenReturn(Optional.empty());

        List<NetworkParticipant> result = service.getPartnershipParticipants(456);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetPartnershipParticipantsWithNullId() {
        when(client.get(eq("http://test/verify/null"), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(Collections.emptyList()));

        List<NetworkParticipant> result = service.getPartnershipParticipants(null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}