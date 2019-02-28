package com.inttra.mercury.oceanschedules.process.loader.module;

import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Verifications;
import mockit.integration.junit4.JMockit;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;

@RunWith(JMockit.class)
public class JestClientRetryHandlerTest {

    @Before
    public void setUp() throws Exception {
    }

    @Test
    public void retryRequest() throws Exception {
        JestClientRetryHandler jestClientRetryHandler = new JestClientRetryHandler(1);
        HttpClientBuilder httpClientBuilder = HttpClientBuilder.create()
                .setRetryHandler(jestClientRetryHandler);

        CloseableHttpClient client = httpClientBuilder.build();
        try {
            new Expectations() {{
                Deencapsulation.invoke(jestClientRetryHandler, "sleep", anyLong);
                result = null;
            }};

            HttpGet httpget = new HttpGet("http://localhost:1234");
            client.execute(httpget);
        } catch (IOException e) {
            // do nothing
        }
        new Verifications() {{
            Thread.sleep(anyLong);
        }};

    }
}