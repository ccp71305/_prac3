package com.inttra.mercury;

import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

import com.inttra.mercury.model.networkparticipant.INetworkParticipant;
import com.inttra.mercury.model.networkparticipant.impl.NetworkParticipant;
import com.inttra.mercury.persistence.INetworkParticipantDao;
import com.inttra.mercury.persistence.impl.NetworkParticipantDaoImpl;
import com.inttra.mercury.resources.NetworkParticipantResource;
import com.yammer.dropwizard.testing.ResourceTest;
import java.util.UUID;
import org.junit.After;
import org.junit.Test;


public class NetworkParticipantServiceTest extends ResourceTest {

  private static final INetworkParticipantDao dao = mock(NetworkParticipantDaoImpl.class);

  private final INetworkParticipant expectedResult = new NetworkParticipant.Builder()
      .setId(UUID.fromString("2640e74a-9217-40d5-a5c3-114e70b86aef"))
      .setName("Henry the Eighth, I am")
      .build();

  protected void setUpResources() throws Exception {
    when(dao.getNetworkParticipant(eq(UUID.fromString("2640e74a-9217-40d5-a5c3-114e70b86aef"))))
        .thenReturn(expectedResult);
    addResource(new NetworkParticipantResource(dao));
  }

  @After
  public void tearDown() {
    reset(dao);
  }

  @Test
  public void main() throws Exception {
    // Create an actual client for the web service, go to the specified URL, and get the result
    // deserialized as a NetworkParticipant.
    final INetworkParticipant result = client()
        .resource("/network-participant/2640e74a-9217-40d5-a5c3-114e70b86aef")
        .get(NetworkParticipant.class);

    assertEquals(expectedResult, result);
  }
}