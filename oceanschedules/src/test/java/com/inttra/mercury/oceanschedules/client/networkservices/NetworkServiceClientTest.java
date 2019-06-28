package com.inttra.mercury.oceanschedules.client.networkservices;

import com.inttra.mercury.oceanschedules.client.networkservices.auth.AuthClient;
import com.inttra.mercury.oceanschedules.client.networkservices.auth.model.Token;
import com.inttra.mercury.oceanschedules.exception.CommonClientException;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.NotFoundException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;

import static javax.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.junit.Assert.assertEquals;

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

    @Test
    public void postWithClass(@Mocked WebTarget webTarget,
                              @Mocked Invocation.Builder request,
                              @Mocked Token token) {
        String url = "http://api.com/api";
        new Expectations() {{
            authClient.newToken(); result = true;
            authClient.getToken(); result = token;
            request.post(Entity.entity(null, APPLICATION_JSON), String.class); result = url;
        }};

        String result = networkServiceClient.post(url, null, 1, null, String.class);
        assertEquals(result, url);

        new Verifications() {{
            authClient.newToken();
        }};
    }

    @Test(expected = CommonClientException.class)
    public void postWithClass3Times(@Mocked WebTarget webTarget,
                                    @Mocked Invocation.Builder request,
                                    @Mocked Token token) {
        String url = "http://api.com/api";
        new Expectations() {{
            authClient.newToken(); result = true;
            authClient.getToken(); result = token;
            request.post(Entity.entity(null, APPLICATION_JSON), String.class); result = new NotFoundException();
        }};

        String result = networkServiceClient.post(url, null, String.class);
        assertEquals(result, url);

        new Verifications() {{
            authClient.newToken(); times = 3;
        }};
    }
}