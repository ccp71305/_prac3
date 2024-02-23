package com.inttra.mercury.vas.networkservices.participant;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.vas.networkservices.NetworkClient;
import com.inttra.mercury.vas.networkservices.participant.model.NetworkParticipant;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.util.Arrays;

import static com.inttra.mercury.vas.TestUtil.createNetworkParticipant;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class NetworkParticipantClientTest {
    @Mocked
    private NetworkClient networkClient;

    private NetworkParticipantClient networkParticipantClient;

    @Before
    public void setup() {
        ServiceDefinition serviceDefinition = new ServiceDefinition();
        serviceDefinition.setUri("some uri");
        serviceDefinition.setName("name");
        networkParticipantClient = new NetworkParticipantClient(serviceDefinition, networkClient);
    }

    @Test
    public void getByScacCode() {
        NetworkParticipant networkParticipant = createNetworkParticipant("SCAC");
        new Expectations() {{
            networkClient.get(anyString, (MultivaluedHashMap) any, (GenericType) any);
            result = Arrays.asList(networkParticipant);
        }};
        NetworkParticipant actualParticipant = networkParticipantClient.getByScacCode("SCAC");
        assertEquals(networkParticipant, actualParticipant);
    }

    @Test
    public void getByScacCodeNotFound() {
        new Expectations() {{
            networkClient.get(anyString, (MultivaluedHashMap) any, (GenericType) any);
            result = null;
        }};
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
        new Expectations() {{
            networkClient.get(anyString, (MultivaluedHashMap) any, (GenericType) any);
            result = Arrays.asList(networkParticipant);
        }};
        networkParticipantClient.getByScacCode("SCAC");
        assertTrue(networkParticipantClient.isScacCodeValid("SCAC"));
    }
}