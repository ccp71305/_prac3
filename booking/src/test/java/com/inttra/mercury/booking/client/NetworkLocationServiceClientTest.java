package com.inttra.mercury.booking.client;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.model.Common.Artifacts.LocationAlias;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkLocation;
import org.testng.Assert;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class NetworkLocationServiceClientTest extends AbstractIntegrationTest {

    @Test(groups = {"integration"})
  public void testGetLocationFromUNCLOCCode() throws Exception {
      NetworkLocationServiceClient client = getInstance(NetworkLocationServiceClient.class);
      NetworkLocation networkLocation = client.getLocationFromUNCLOCCode("ADCAN");

      Assert.assertNotNull(networkLocation);
      Assert.assertEquals(networkLocation.getLocationId().toString(), "206152");
  }

    @Test(groups = {"integration"})
  public void testGetAlias() throws Exception {
      NetworkLocationServiceClient client = getInstance(NetworkLocationServiceClient.class);
      LocationAlias locationAlias = client.getAlias(1234,"ABCD");

      Assert.assertNotNull(locationAlias);
      Assert.assertEquals(locationAlias.getRefId().toString(), "206152");
  }
}