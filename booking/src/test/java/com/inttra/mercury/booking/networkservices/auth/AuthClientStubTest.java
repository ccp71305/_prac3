package com.inttra.mercury.booking.networkservices.auth;

import com.inttra.mercury.booking.NetworkServiceIntegrationTest;
import com.inttra.mercury.booking.externalwrapper.exception.ExternalCallExecutionException;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.util.Json;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.testng.Assert;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;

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
