package com.inttra.mercury.booking.networkservices.auth;

import com.inttra.mercury.booking.AbstractIntegrationTest;
import org.testng.Assert;
import org.testng.annotations.Test;

public class AuthClientTest extends AbstractIntegrationTest {

    @Test(groups = {"integration"})
    public void testGetToken() throws Exception {

        AuthClient authClient = getInstance(AuthClient.class);

        authClient.newToken();
        Token token = authClient.getToken();

        Assert.assertNotNull(token);
        Assert.assertEquals(token.getClientId(), "booking_app");
    }
}
