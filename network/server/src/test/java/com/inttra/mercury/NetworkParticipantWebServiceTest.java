package com.inttra.mercury;

import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.resources.NetworkParticipantResource;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import io.dropwizard.testing.junit5.DropwizardExtensionsSupport;
import io.dropwizard.testing.junit5.ResourceExtension;
import org.junit.Assert;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;

import jakarta.ws.rs.core.Response;
import java.util.Optional;


/**
 * Unit Test for Network Participant Service
 */

@ExtendWith(DropwizardExtensionsSupport.class)
public class NetworkParticipantWebServiceTest {
    private static final NetworkParticipantService networkParticipantService = Mockito.mock(NetworkParticipantService.class);

    public static final ResourceExtension resources = ResourceExtension.builder()
            .addResource(new NetworkParticipantResource(networkParticipantService))
            .build();

    private NetworkParticipant expectedResultNoUid;
    private NetworkParticipant expectedResult = new NetworkParticipant();

    @BeforeEach
    public void setUp() {
        expectedResultNoUid = new NetworkParticipant();
        expectedResultNoUid.setId(1);
        expectedResultNoUid.setName("Henry the Eighth, I am");

        expectedResult = new NetworkParticipant();
        expectedResult.setId(1);
        expectedResult.setName("Henry the Eighth, I am");
    }

    @AfterEach
    public void tearDown() {
        Mockito.reset(networkParticipantService);
    }

    @Test
    public void testGetById() throws Exception {
        Mockito.when(networkParticipantService.getNetworkParticipantById(1))
                .thenReturn(Optional.of(expectedResult));

        // Create an actual client for the web service, go to the specified URL, and get the result
        // de-serialized as a NetworkParticipant.
        final NetworkParticipant result = resources
                .client()
                .target(String.format("/reference/participants/%s", 1))
                .request()
                .get(NetworkParticipant.class);

        Assert.assertEquals(expectedResult, result);
    }

    @Test
    public void testGet_exception() throws Exception {
        Mockito.when(networkParticipantService.getNetworkParticipantById(1)).thenReturn(Optional.empty());

        // Create an actual client for the web service, go to the specified URL, and get the result
        // de-serialized as a NetworkParticipant.
        final Response result = resources
                .target(String.format("/reference/participants/%s", 1))
                .request()
                .get();

        Assert.assertEquals(404, result.getStatus());
    }

    //TODO: removing temporarily - effort to setup security context... need to use GrizzlyWebTestContainerFactory to simulate Auth Filter
    /*@Test
    public void testPut() throws Exception {
        Mockito.when(networkParticipantService.upsertNetworkParticipant(expectedResultNoUid)).thenReturn(expectedResult);

        // Create an actual client for the web service, go to the specified URL, and get the result
        // de-serialized as a NetworkParticipant.
        final NetworkParticipant result = resources
                .client()
                .target(String.format("/reference/participants/%s", 1))
                .request()
                .put(Entity.json(expectedResultNoUid)).readEntity(NetworkParticipant.class);

        Assert.assertEquals(expectedResult, result);
    }*/
}