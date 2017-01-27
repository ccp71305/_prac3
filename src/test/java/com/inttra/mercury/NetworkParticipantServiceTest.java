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
import io.dropwizard.testing.junit.ResourceTestRule;
import java.util.UUID;
import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;


public class NetworkParticipantServiceTest {

  private static final INetworkParticipantDao dao = mock(NetworkParticipantDaoImpl.class);

  private static final String SAMPLE_UUID_STRING = "2640e74a-9217-40d5-a5c3-114e70b86aef";
  private static final UUID SAMPLE_UUID = UUID.fromString(SAMPLE_UUID_STRING);

  private final INetworkParticipant expectedResult = new NetworkParticipant.Builder()
      .setId(SAMPLE_UUID)
      .setName("Henry the Eighth, I am")
      .build();

  @ClassRule
  public static final ResourceTestRule resources = ResourceTestRule.builder()
      .addResource(new NetworkParticipantResource(dao))
      .build();

  @Before
  public void setUp() throws Exception {
    when(dao.getNetworkParticipant(eq(SAMPLE_UUID)))
        .thenReturn(expectedResult);
  }

  @After
  public void tearDown() {
    reset(dao);
  }

  @Test
  public void main() throws Exception {
    // Create an actual client for the web service, go to the specified URL, and get the result
    // deserialized as a NetworkParticipant.
    final INetworkParticipant result = resources
        .client()
        .target(String.format("/network-participant/%s", SAMPLE_UUID_STRING))
        .request()
        .get(NetworkParticipant.class);

    assertEquals(expectedResult, result);
  }
}