package com.inttra.mercury;

import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.resources.NetworkParticipantResource;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;
import org.mockito.Mockito;

import javax.ws.rs.client.Entity;
import javax.ws.rs.core.Response;
import java.util.Optional;


/**
 * Unit Test for Network Participant Service
 */
public class NetworkParticipantWebServiceTest {
    private static final NetworkParticipantService networkParticipantService = Mockito.mock(NetworkParticipantService.class);

    @ClassRule
    public static final ResourceTestRule resources = ResourceTestRule.builder()
            .addResource(new NetworkParticipantResource(networkParticipantService))
            .build();

    private NetworkParticipant expectedResultNoUid;
    private NetworkParticipant expectedResult = new NetworkParticipant();

    @Before
    public void setUp() {
        expectedResultNoUid = new NetworkParticipant();
        expectedResultNoUid.setId(1);
        expectedResultNoUid.setName("Henry the Eighth, I am");

        expectedResult = new NetworkParticipant();
        expectedResult.setId(1);
        expectedResult.setName("Henry the Eighth, I am");
    }

    @After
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
                .client()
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