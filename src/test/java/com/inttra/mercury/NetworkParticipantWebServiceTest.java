package com.inttra.mercury;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.persistence.INetworkParticipantDao;
import com.inttra.mercury.persistence.impl.NetworkParticipantDaoImpl;
import com.inttra.mercury.resources.impl.NetworkParticipantResource;
import io.dropwizard.testing.junit.ResourceTestRule;
import java.io.IOException;
import javax.ws.rs.client.Entity;
import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;


public class NetworkParticipantWebServiceTest {

  private static final INetworkParticipantDao dao = mock(NetworkParticipantDaoImpl.class);

  private static final String SAMPLE_UUID_STRING = "2640e74a-9217-40d5-a5c3-114e70b86aef";

  private NetworkParticipant expectedResultNoUid;
  private NetworkParticipant expectedResult = new NetworkParticipant();

  @Before
  public void setUp() {
    expectedResultNoUid = new NetworkParticipant();
    expectedResultNoUid.setId(SAMPLE_UUID_STRING);
    expectedResultNoUid.setName("Henry the Eighth, I am");

    expectedResult = new NetworkParticipant();
    expectedResult.setId(SAMPLE_UUID_STRING);
    expectedResult.setName("Henry the Eighth, I am");
  }

  @ClassRule
  public static final ResourceTestRule resources = ResourceTestRule.builder()
          .addResource(new NetworkParticipantResource(dao))
          .build();

  @After
  public void tearDown() {
    reset(dao);
  }

  @Test
  public void testGet() throws Exception {
    when(dao.getNetworkParticipantById(eq(SAMPLE_UUID_STRING)))
            .thenReturn(expectedResult);

    // Create an actual client for the web service, go to the specified URL, and get the result
    // deserialized as a NetworkParticipant.
    final NetworkParticipant result = resources
            .client()
            .target(String.format("/network/reference/participants/%s", SAMPLE_UUID_STRING))
            .request()
            .get(NetworkParticipant.class);

    assertEquals(expectedResult, result);
  }

  @Test
  public void testGet_exception() throws Exception {
    when(dao.getNetworkParticipantById(eq(SAMPLE_UUID_STRING))).thenThrow(IOException.class);

    // Create an actual client for the web service, go to the specified URL, and get the result
    // deserialized as a NetworkParticipant.
    final NetworkParticipant result = resources
            .client()
            .target(String.format("/network/reference/participants/%s", SAMPLE_UUID_STRING))
            .request()
            .get(NetworkParticipant.class);

    assertNull(result);
  }


  @Test
  public void testPut() throws Exception {
    when(dao.replaceNetworkParticipant(expectedResultNoUid)).thenReturn(expectedResult);

    // Create an actual client for the web service, go to the specified URL, and get the result
    // deserialized as a NetworkParticipant.
    final NetworkParticipant result = resources
            .client()
            .target("/network/reference/participants")
            .request()
            .put(Entity.json(expectedResultNoUid)).readEntity(NetworkParticipant.class);

    assertEquals(expectedResult, result);
  }


  @Test
  public void testPut_exception() throws Exception {
    when(dao.replaceNetworkParticipant(expectedResultNoUid)).thenThrow(IOException.class);

    // Create an actual client for the web service, go to the specified URL, and get the result
    // deserialized as a NetworkParticipant.
    final NetworkParticipant result = resources
            .client()
            .target("/network/reference/participants")
            .request()
            .put(Entity.json(expectedResultNoUid)).readEntity(NetworkParticipant.class);

    assertNull(result);
  }}