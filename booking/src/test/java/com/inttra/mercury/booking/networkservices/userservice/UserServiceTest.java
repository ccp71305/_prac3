package com.inttra.mercury.booking.networkservices.userservice;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import org.junit.jupiter.api.Assertions;
import org.testng.annotations.Test;


public class UserServiceTest extends AbstractIntegrationTest {

  @Test(groups = { "integration"})
  public void getUserCompanyId() {
    UserService userService = getInstance(UserService.class);
    String inttraCompanyId = userService.getUserCompanyId("devtest@inttra.com");
    Assertions.assertNotNull(inttraCompanyId);
    Assertions.assertEquals(inttraCompanyId, "1000");

    String inttraCompanyIdNotFound = userService.getUserCompanyId("devtest@invalid.com");
    Assertions.assertTrue(Strings.isNullOrEmpty(inttraCompanyIdNotFound));
  }
}
