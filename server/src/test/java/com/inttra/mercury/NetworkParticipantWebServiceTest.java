package com.inttra.mercury;

import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import com.inttra.mercury.networkparticipant.resources.NetworkParticipantResource;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.junit.*;
import org.mockito.Matchers;
import org.mockito.Mockito;

import javax.ws.rs.client.Entity;
import java.io.IOException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Matchers.eq;


/**
 * Unit Test for Network Participant Service
 */
public class NetworkParticipantWebServiceTest {

    private static final NetworkParticipantDao dao = Mockito.mock(NetworkParticipantDao.class);

    @ClassRule
    public static final ResourceTestRule resources = ResourceTestRule.builder()
            .addResource(new NetworkParticipantResource(dao))
            .build();

    private static final String SAMPLE_UUID_STRING = "2640e74a-9217-40d5-a5c3-114e70b86aef";
    private NetworkParticipant expectedResultNoUid;
    private NetworkParticipant expectedResult = new NetworkParticipant();

    @Before
    public void setUp() {
        expectedResultNoUid = new NetworkParticipant();
//        expectedResultNoUid.setId(1);
        expectedResultNoUid.setName("Henry the Eighth, I am");

        expectedResult = new NetworkParticipant();
        expectedResult.setId(1);
        expectedResult.setName("Henry the Eighth, I am");
    }

    @After
    public void tearDown() {
        Mockito.reset(dao);
    }

    @Test
    public void testGet() throws Exception {
        Mockito.when(dao.getNetworkParticipantById(Matchers.eq(1)))
                .thenReturn(expectedResult);

        // Create an actual client for the web service, go to the specified URL, and get the result
        // deserialized as a NetworkParticipant.
        final NetworkParticipant result = resources
                .client()
                .target(String.format("/network/reference/participants/%s", 1))
                .request()
                .get(NetworkParticipant.class);

        Assert.assertEquals(expectedResult, result);
    }

    @Test
    public void testGet_exception() throws Exception {
        Mockito.when(dao.getNetworkParticipantById(Matchers.eq(1))).thenThrow(IOException.class);

        // Create an actual client for the web service, go to the specified URL, and get the result
        // deserialized as a NetworkParticipant.
        final NetworkParticipant result = resources
                .client()
                .target(String.format("/network/reference/participants/%s", 1))
                .request()
                .get(NetworkParticipant.class);

        Assert.assertNull(result);
    }


    @Test
    public void testPut() throws Exception {
        Mockito.when(dao.upsertNetworkParticipant(expectedResultNoUid)).thenReturn(expectedResult);

        // Create an actual client for the web service, go to the specified URL, and get the result
        // deserialized as a NetworkParticipant.
        final NetworkParticipant result = resources
                .client()
                .target("/network/reference/participants")
                .request()
                .put(Entity.json(expectedResultNoUid)).readEntity(NetworkParticipant.class);

        Assert.assertEquals(expectedResult, result);
    }


    //TODO: Removing the test temporarily until Exception Handling cleanup
    public void testPut_exception() throws Exception {
        Mockito.when(dao.upsertNetworkParticipant(expectedResultNoUid)).thenThrow(IOException.class);

        // Create an actual client for the web service, go to the specified URL, and get the result
        // deserialized as a NetworkParticipant.
        final NetworkParticipant result = resources
                .client()
                .target("/network/reference/participants")
                .request()
                .put(Entity.json(expectedResultNoUid)).readEntity(NetworkParticipant.class);

        Assert.assertNull(result);
    }
}