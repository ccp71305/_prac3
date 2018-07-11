package com.inttra.mercury.booking.networkservices.auth;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.github.tomakehurst.wiremock.junit.WireMockRule;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.config.ServiceDefinition;
import java.util.Date;
import java.util.UUID;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import org.junit.Rule;

import org.testng.Assert;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

public class AuthClientStubTest {

    WireMockServer wireMockServer;
    int httpPort = 0;
    int httpsPort = 0;

    @BeforeTest
    public void setUp() {
        wireMockServer = new WireMockServer(wireMockConfig().dynamicPort().dynamicHttpsPort());
        wireMockServer.start();
        httpPort = wireMockServer.port();
        httpsPort = wireMockServer.httpsPort();
        WireMock.configureFor("localhost", httpPort);

    }

    @AfterTest
    public void destroy() {
        if(wireMockServer != null) {
            wireMockServer.stop();
        }
    }

    @Test
    public void testAuth() throws Exception {

        Token responseToken = Token.builder()
            .accessToken(UUID.randomUUID().toString())
            .clientId("booking_app")
            .grantType("client_credentials")
            .tokenExpiryType("InactivityTimeout")
            .scope("OBO_ADMIN CONNECTION_EDIT NETWORK_ADMIN ContainerAllocationManagement Network Shipment Booking OceanSchedule")
            .tokenGeneratedUtc(new Date())
            .tokenLastAccessUtc(new Date())
            .tokenTtl(3600)
            .tokenType("Bearer")
            .build();

    stubFor(
        get(urlEqualTo("/auth"))
            .withHeader("grant_type", equalTo("client_credentials"))
            .withHeader("client_id", equalTo("booking_app"))
            .withHeader("client_secret", equalTo("UltraSecretKey"))
            .willReturn(
                aResponse()
                    .withStatus(200)
                    .withHeader("Content-Type", "application/json")
                    .withBody(Json.toJsonString(responseToken))));

        String endPoint = "http://localhost:"+httpPort+ "/auth";
        Client client = ClientBuilder.newClient();
        ServiceDefinition serviceDefinition = new ServiceDefinition();
        serviceDefinition.setName("auth");
        serviceDefinition.setUri(endPoint);
        serviceDefinition.setClientId("booking_app");
        serviceDefinition.setClientSecret("UltraSecretKey");

        AuthClient authClient = new AuthClient(client, serviceDefinition);
        authClient.newToken();
        Token token = authClient.getToken();
        System.out.println(token);
    }


    @Test
    public void testAuth_401() throws Exception {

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

        String endPoint = "http://localhost:"+httpPort+ "/auth";
        Client client = ClientBuilder.newClient();
        ServiceDefinition serviceDefinition = new ServiceDefinition();
        serviceDefinition.setName("auth");
        serviceDefinition.setUri(endPoint);
        serviceDefinition.setClientId("booking_app");
        serviceDefinition.setClientSecret("UltraSecretKey");

        AuthClient authClient = new AuthClient(client, serviceDefinition);
        authClient.newToken();
        Token token = authClient.getToken();
        System.out.println(token);
    }
}
