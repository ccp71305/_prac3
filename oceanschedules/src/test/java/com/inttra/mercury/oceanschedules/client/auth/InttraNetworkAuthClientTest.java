package com.inttra.mercury.oceanschedules.client.auth;

import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNull;

@RunWith(JMockit.class)
public class InttraNetworkAuthClientTest {
    @Mocked
    private Client client;

    @Mocked
    Invocation.Builder request;

    private ServiceDiscoveryConfig serviceDiscoveryConfig;
    private InttraNetworkAuthClient authClient;

    @Before
    public void setUp() {
        serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setId("0");
        serviceDiscoveryConfig.setOwner("inttra");
        serviceDiscoveryConfig.setMethod("GET");
        serviceDiscoveryConfig.setProtocol("https");
        serviceDiscoveryConfig.setDomain("api-alpha.inttra.com");
        serviceDiscoveryConfig.setBaseUri("/auth");
        HashMap<String, String> headers = new HashMap<>();
        headers.put("client_id", "value1");
        headers.put("client_secret", "value2");
        headers.put("grant_type", "client_credentials");
        serviceDiscoveryConfig.setHeaders(headers);
        serviceDiscoveryConfig.setAuthorizationRequired(false);

        authClient = new InttraNetworkAuthClient(client, serviceDiscoveryConfig);
    }

    /**
     * Valid URL
     */
    @Test
    public void createdValidURL() {
        String expectedUrl = "https://api-alpha.inttra.com/auth";
        String url = Deencapsulation.getField(authClient, "url");
        assertEquals(expectedUrl, url);
    }

    /**
     * Get new token on first request
     */
    @Test
    public void getNewTokenFirstRequestValid(@Mocked Token token) {
        new Expectations() {{
            request.get(Token.class);
            result = token;
        }};

        boolean actualResponse = authClient.newToken();
        assertTrue(actualResponse);
    }

    /**
     * Get new token fail first attempt, valid second request
     */
    @Test
    public void getNewTokenSecondRequestValid(@Mocked Token token) {
        new Expectations() {{
            request.get(Token.class);
            result = new Exception("mock error");
            result = token;
        }};

        boolean actualResponse = authClient.newToken();
        assertTrue(actualResponse);
    }

    /**
     * Get new token fail
     */
    @Test(expected = RuntimeException.class)
    public void getNewTokenFailure() {
        new Expectations() {{
            request.get(Token.class);
            result = new Exception("mock error");
        }};

        authClient.newToken();
    }

    /**
     * get token on startup
     */
    @Test
    public void getTokenOnStartup() {
        Token token = authClient.getToken();
        assertNull(token);
    }

    /**
     * get token after newToken
     */
    @Test
    public void getToken(@Mocked Token token) {
        new Expectations() {{
            request.get(Token.class);
            result = token;
        }};

        boolean actualResponse = authClient.newToken();
        assertTrue(actualResponse);

        Token actualToken = authClient.getToken();
        assertEquals(token, actualToken);

    }
}