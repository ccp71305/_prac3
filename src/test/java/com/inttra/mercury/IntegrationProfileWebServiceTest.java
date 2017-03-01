package com.inttra.mercury;

import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.persistence.IIntegrationProfileDao;
import com.inttra.mercury.persistence.impl.IntegrationProfileDaoImpl;
import com.inttra.mercury.resources.IntegrationProfileResource;
import io.dropwizard.testing.junit.ResourceTestRule;
import java.util.UUID;
import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;


public class IntegrationProfileWebServiceTest {

  private static final IIntegrationProfileDao dao = mock(IntegrationProfileDaoImpl.class);

  private static final String SAMPLE_UUID_STRING = "2640e74a-9217-40d5-a5c3-114e70b86aef";
  private static final UUID SAMPLE_UUID = UUID.fromString(SAMPLE_UUID_STRING);

  private final IntegrationProfile expectedResult = new IntegrationProfile.Builder()
      .setId(SAMPLE_UUID)
      .setName("Henry the Eighth, I am")
      .build();

  @ClassRule
  public static final ResourceTestRule resources = ResourceTestRule.builder()
      .addResource(new IntegrationProfileResource(dao))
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
    final IntegrationProfile result = resources
        .client()
        .target(String.format("/integration-profile/%s", SAMPLE_UUID_STRING))
        .request()
        .get(IntegrationProfile.class);

    assertEquals(expectedResult, result);
  }
}