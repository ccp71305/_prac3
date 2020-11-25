package com.inttra.mercury.booking.networkservices.userservice;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import org.junit.Assert;
import org.testng.annotations.Test;

import static org.junit.Assert.*;

public class UserServiceTest extends AbstractIntegrationTest {

  @Test(groups = { "integration"})
  public void getUserCompanyId() {
    UserService userService = getInstance(UserService.class);
    String inttraCompanyId = userService.getUserCompanyId("devtest@inttra.com");
    Assert.assertNotNull(inttraCompanyId);
    Assert.assertEquals(inttraCompanyId, "1000");

    String inttraCompanyIdNotFound = userService.getUserCompanyId("devtest@invalid.com");
    Assert.assertTrue(Strings.isNullOrEmpty(inttraCompanyIdNotFound));
  }
}
