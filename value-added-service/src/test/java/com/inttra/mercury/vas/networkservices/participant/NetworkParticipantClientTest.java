package com.inttra.mercury.vas.networkservices.participant;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.vas.networkservices.NetworkClient;
import com.inttra.mercury.vas.networkservices.participant.model.NetworkParticipant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;

import static com.inttra.mercury.vas.TestUtil.createNetworkParticipant;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NetworkParticipantClientTest {
    @Mock
    private NetworkClient networkClient;

    private NetworkParticipantClient networkParticipantClient;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        ServiceDefinition serviceDefinition = new ServiceDefinition();
        serviceDefinition.setUri("some uri");
        serviceDefinition.setName("name");
        networkParticipantClient = new NetworkParticipantClient(serviceDefinition, networkClient);
    }

    @Test
    public void getByScacCode() {
        NetworkParticipant networkParticipant = createNetworkParticipant("SCAC");
        Mockito.when(
                        networkClient.get(Mockito.anyString(),Mockito.any(MultivaluedHashMap.class), Mockito.any(GenericType.class)))
                .thenReturn(Arrays.asList(networkParticipant));
        NetworkParticipant actualParticipant = networkParticipantClient.getByScacCode("SCAC");
        assertEquals(networkParticipant, actualParticipant);
    }

    @Test
    public void getByScacCodeNotFound() {
        Mockito.when(
                        networkClient.get(Mockito.anyString(),Mockito.any(MultivaluedHashMap.class), Mockito.any(GenericType.class)))
                .thenReturn(null);
        NetworkParticipant actualParticipant = networkParticipantClient.getByScacCode("SCAC");
        assertNull(actualParticipant);
    }

    @Test
    public void getByScacCodeNullScac() {
        NetworkParticipant actualParticipant = networkParticipantClient.getByScacCode(null);
        assertNull(actualParticipant);
    }

    @Test
    public void getByScacCodeEmptyScac() {
        NetworkParticipant actualParticipant = networkParticipantClient.getByScacCode("");
        assertNull(actualParticipant);
    }

    @Test
    public void isScacCodeValid() {
        NetworkParticipant networkParticipant = createNetworkParticipant("SCAC");
        Mockito.when(
                        networkClient.get(Mockito.anyString(),Mockito.any(MultivaluedHashMap.class), Mockito.any(GenericType.class)))
                .thenReturn(Arrays.asList(networkParticipant));
        networkParticipantClient.getByScacCode("SCAC");
        assertTrue(networkParticipantClient.isScacCodeValid("SCAC"));
    }
}