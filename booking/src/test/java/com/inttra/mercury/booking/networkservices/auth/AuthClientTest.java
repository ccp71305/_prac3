package com.inttra.mercury.booking.networkservices.auth;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import org.testng.Assert;
import org.testng.annotations.Test;

public class AuthClientTest extends AbstractIntegrationTest {

    @Test(groups = {"integration"})
    public void testGetToken() throws Exception {

        AuthClient authClient = getInstance(AuthClient.class);

        boolean authorized = authClient.newToken();

        Assert.assertTrue(authorized);
    }
}
