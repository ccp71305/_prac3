package com.inttra.mercury.booking.networkservices.auth;

import com.inttra.mercury.booking.NetworkServiceIntegrationTest;
import lombok.extern.slf4j.Slf4j;
import org.testng.Assert;
import org.testng.annotations.Test;

@Slf4j
public class AuthClientStubTest extends NetworkServiceIntegrationTest {

    @Test(groups = {"networkservicestub"})
    public void testAuth() throws Exception {
        stubForPositiveAuthResponse();
        AuthClient authClient = getInstance(AuthClient.class);
        authClient.newToken();
        Assert.assertNotNull(authClient.getToken());
        Assert.assertEquals(authClient.getToken().getClientId(), "booking_app");
    }

}
