package com.inttra.mercury.booking.networkservices.auth;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.github.tomakehurst.wiremock.junit.WireMockRule;
import com.inttra.mercury.booking.AbstractIntegrationTest;
import com.inttra.mercury.config.ServiceDefinition;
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
        WireMock.configureFor("localhost", 8089);
    }

    @AfterTest
    public void destroy() {
        if(wireMockServer != null) {
            wireMockServer.stop();
        }
    }

    @Test
    public void testAuth() throws Exception {

        stubFor(get(urlEqualTo("/auth"))
            .withHeader("Content-Type", equalTo("application/json"))
            .willReturn(aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "text/xml")
                .withBody("<response>Some content</response>")));

        String endPoint = "https://api-alpha.inttra.com/auth";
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
