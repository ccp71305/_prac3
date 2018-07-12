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

    private Token token;

    @BeforeTest
    public void setUp() {

        token = Token.builder()
            .accessToken(UUID.randomUUID().toString())
            .clientId("booking_app").grantType("client_credentials")
            .tokenExpiryType("InactivityTimeout")
            .scope("OBO_ADMIN CONNECTION_EDIT NETWORK_ADMIN ContainerAllocationManagement Network Shipment Booking OceanSchedule")
            .tokenGeneratedUtc(new Date()).tokenLastAccessUtc(new Date()).tokenTtl(3600)
            .tokenType("Bearer").build();
    }

    @Test(groups = {"networkservicestub"})
    public void testAuth() throws Exception {
        stubForPositiveAuthResponse();
        AuthClient authClient = getInstance(AuthClient.class);
        authClient.newToken();
        Assert.assertNotNull(authClient.getToken());
        Assert.assertEquals(authClient.getToken().getClientId(), "booking_app");
    }

    @Test(groups = {"networkservicestub"}, expectedExceptions = ExternalCallExecutionException.class)
    public void testGeographyServiceRetry() throws Exception {

        stubFor401AuthResponse();
        Geography geography = Geography.builder().locationId(206161)
            .unLocode("ADSCO")
            .countryId(1844)
            .countryName("ANDORRA")
            .locationName("Santa Coloma")
            .build();


        // stub for geography ADSCO
        stubFor(
            get(urlEqualTo("//network/reference/geography/ADSCO"))
                .willReturn(
                    aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(Json.toJsonString(geography))));

        GeographyService geographyService = getInstance(GeographyService.class);
        Optional<Geography> geographyResult =  geographyService.getByLocationCode("ADSCO");
    }


    private void stubForPositiveAuthResponse() {
        resetWireMockStubs();
        stubFor(
            get(urlEqualTo("/auth"))
                .withHeader("grant_type", equalTo("client_credentials"))
                .withHeader("client_id", equalTo("booking_app"))
                .withHeader("client_secret", equalTo("UltraSecretKey"))
                .willReturn(
                    aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(Json.toJsonString(token))));
    }

    private void stubFor401AuthResponse() {
        resetWireMockStubs();
        String responseMsg =
            "{\n"
                + "    \"uuid\": \"27a7d2e3-f3e4-4ce9-baf7-43153bfe4457\",\n"
                + "    \"errorCode\": 0,\n"
                + "    \"errorMessages\": [\n"
                + "        \"HTTP 401 Unauthorized\"\n"
                + "    ]\n"
                + "}";

        stubFor(
            get(urlEqualTo("/auth"))
                .withHeader("grant_type", equalTo("client_credentials"))
                .withHeader("client_id", equalTo("booking_app"))
                .withHeader("client_secret", equalTo("UltraSecretKey"))
                .willReturn(
                    aResponse()
                        .withStatus(401)
                        .withHeader("Content-Type", "application/json")
                        .withBody(responseMsg)));
    }
}
