package com.inttra.mercury.oceanschedules.client.networkservices;

import com.inttra.mercury.oceanschedules.client.networkservices.auth.AuthClient;
import com.inttra.mercury.oceanschedules.client.networkservices.auth.model.Token;
import com.inttra.mercury.oceanschedules.exception.CommonClientException;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import javax.ws.rs.NotFoundException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.GenericType;

import static javax.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.junit.Assert.assertEquals;

@RunWith(JMockit.class)
public class NetworkServiceClientTest {
    @Mocked
    private Client client;

    @Mocked
    private AuthClient authClient;

    private NetworkServiceClient networkServiceClient;

    @Before
    public void setUp() throws Exception {
        networkServiceClient = new NetworkServiceClient(client, authClient);
    }

    @Test(expected = CommonClientException.class)
    public void failedGet(@Mocked WebTarget webTarget,
                          @Mocked Invocation.Builder request,
                          @Mocked Token token) {

        String url = "http://api.com/api";
        GenericType<String> genericType = new GenericType<String>(){};
        new Expectations() {{
            authClient.newToken(); result = true;
            authClient.getToken(); result = token;
            request.get(genericType); result = new NotFoundException();
        }};
        networkServiceClient.get(url, null, genericType);

        new Verifications() {{
            authClient.newToken(); times = 3;
        }};

    }

    @Test
    public void prepareRequest() {
    }

    @Test
    public void handleRequestAndResponse() {
    }
}