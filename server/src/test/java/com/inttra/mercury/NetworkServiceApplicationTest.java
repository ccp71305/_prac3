package com.inttra.mercury;

import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.config.ApplicationConfiguration;
import io.dropwizard.testing.ResourceHelpers;
import io.dropwizard.testing.junit.DropwizardAppRule;
import org.glassfish.jersey.client.JerseyClient;
import org.glassfish.jersey.client.JerseyClientBuilder;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;
import java.util.List;

import static org.eclipse.jetty.servlets.CrossOriginFilter.ACCESS_CONTROL_ALLOW_ORIGIN_HEADER;

@Category(IntegrationTest.class)
public class NetworkServiceApplicationTest {

    public static class NPTestServer extends InttraServer {
        public NPTestServer() {
        }
    }

    @ClassRule
    public static final DropwizardAppRule<ApplicationConfiguration> RULE =
          new DropwizardAppRule(NPTestServer.class,
                ResourceHelpers.resourceFilePath("sample.yaml"));


    private static JerseyClient client;

    @BeforeClass
    public static void setUp() {
        client = new JerseyClientBuilder().build();
    }
    @Test
    public void testCors() {
        System.setProperty("sun.net.http.allowRestrictedHeaders", "true");
        String origin = "notlocalhost";

        Response response = client.target(
              String.format("http://localhost:%d", RULE.getLocalPort()))
              .path("network/reference/country/123")
              .request()
              .header("Origin", origin)
              .get();

        MultivaluedMap<String, Object> headers = response.getHeaders();

        List origins = headers.get(ACCESS_CONTROL_ALLOW_ORIGIN_HEADER);

        Assert.assertNotNull(origins);
        Assert.assertTrue(origins.contains(origin));

   /*     assertThat(headers.get());
        assertThat(headers).contains(MapEntry.entry(ACCESS_CONTROL_ALLOW_ORIGIN_HEADER, asList(GOOD_ORIGIN)));
        assertThat(headers).contains(MapEntry.entry(ACCESS_CONTROL_ALLOW_CREDENTIALS_HEADER, asList("true")));
        assertThat(headers).contains(MapEntry.entry(ACCESS_CONTROL_MAX_AGE_HEADER, asList("1800")));
        assertThat(headers).contains(MapEntry.entry(ACCESS_CONTROL_ALLOW_METHODS_HEADER, asList("GET,PUT,POST,OPTIONS")));
        assertThat(headers).contains(MapEntry.entry(ACCESS_CONTROL_ALLOW_HEADERS_HEADER, asList("Origin, Content-Type, Accept")));*/
    }

}