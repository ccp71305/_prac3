package com.inttra.mercury.oceanschedules.client;

import mockit.Expectations;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.GenericType;
import java.util.Arrays;
import java.util.List;

import static javax.ws.rs.core.MediaType.APPLICATION_JSON;
import static org.junit.Assert.assertEquals;

@RunWith(JMockit.class)
public class CommonClientTest {
    @Mocked
    private Client client;

    private CommonClient commonClient;

    @Before
    public void setUp() throws Exception {
        commonClient = new CommonClient(client);
    }

    @Test
    public void postWithClass(@Mocked WebTarget webTarget,
                              @Mocked Invocation.Builder request) {
        String url = "http://api.com/api";
        new Expectations() {{
            request.post(Entity.entity(null, APPLICATION_JSON), String.class); result = url;
        }};

        String result = commonClient.post(url, null, 1, null, String.class);
        assertEquals(result, url);
    }

    @Test
    public void postWithGenericType(@Mocked WebTarget webTarget,
                                    @Mocked Invocation.Builder request) {
        String url = "http://api.com/api";
        GenericType<List<String>> listStringType = new GenericType<List<String>>() {};
        List<String> values = Arrays.asList("a", "b");
        new Expectations() {{
            request.post(Entity.entity(null, APPLICATION_JSON), listStringType); result = values;
        }};

        List<String> result = commonClient.post(url, null, 1, null, listStringType);
        assertEquals(result, values);
    }

    @Test
    public void getWithClass(@Mocked WebTarget webTarget,
                             @Mocked Invocation.Builder request) {
        String url = "http://api.com/api";
        new Expectations() {{
            request.get(String.class); result = url;
        }};

        String result = commonClient.get(url, null, 1, null, String.class);
        assertEquals(result, url);
    }

    @Test
    public void getWithGenericType(@Mocked WebTarget webTarget,
                                    @Mocked Invocation.Builder request) {
        String url = "http://api.com/api";
        GenericType<List<String>> listStringType = new GenericType<List<String>>() {};
        List<String> values = Arrays.asList("a", "b");
        new Expectations() {{
            request.get(listStringType); result = values;
        }};

        List<String> result = commonClient.get(url, null, 1, null, listStringType);
        assertEquals(result, values);
    }

}