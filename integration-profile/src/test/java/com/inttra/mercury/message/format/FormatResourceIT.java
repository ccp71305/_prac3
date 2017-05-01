package com.inttra.mercury.message.format;

import com.inttra.mercury.InttraServer;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.config.DataSourceConfiguration;
import com.inttra.mercury.message.model.Format;
import com.inttra.mercury.message.persistence.FormatDao;
import com.inttra.mercury.message.persistence.FormatMapper;
import com.inttra.mercury.message.resources.FormatResource;
import com.inttra.mercury.testing.TestConfiguration;
import io.dropwizard.testing.DropwizardTestSupport;
import io.dropwizard.testing.ResourceHelpers;
import io.dropwizard.testing.junit.DropwizardAppRule;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.glassfish.jersey.client.JerseyClientBuilder;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.experimental.categories.Category;
import org.junit.rules.ExpectedException;
import org.junit.rules.RuleChain;

import javax.ws.rs.WebApplicationException;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertNotNull;

@Category(IntegrationTest.class)
public class FormatResourceIT {

    /**
     * Resource should return a status of Notfound
     */
    @Rule
    public ExpectedException expectedException = ExpectedException.none();

   public static class FormatTestServer extends InttraServer {
       public FormatTestServer() {
            this.resourceList = Collections.singletonList(FormatResource.class);
            this.myBatisMapperClasses = Collections.singletonList(FormatMapper.class);
       }
    }

    @ClassRule
    public static final DropwizardAppRule<DataSourceConfiguration> RULE =
            new DropwizardAppRule<DataSourceConfiguration>(FormatTestServer.class,
                    ResourceHelpers.resourceFilePath("local.yaml"));

    @Test
    public void testGetAllFormat() throws Exception {
        // Create an actual client for the web service, go to the specified URL, and get the result
        // de-serialized as a NetworkParticipant.

        final List<Format> result = new JerseyClientBuilder()
                .build()
                .target(String.format("http://localhost:%d", RULE.getLocalPort()))
                .path("/network/message/format")
                .request()
                .get(List.class);
        assertNotNull(result);
    }

    /**
     * Happy Path!
     */
    @Test
    public void getFormatByID() {
        Format f = new JerseyClientBuilder()
                .build()
                .target(String.format("http://localhost:%d", RULE.getLocalPort()))
                .path(String.format("/network/message/format/%s", 1))
                .request()
                .get(Format.class);

        System.out.println(f.getId());
        assert(f.getId() == 1);
    }

    /**
     * 404
     */
    @Test
    public void getFormatByIdNoResult() {
        expectedException.expect(WebApplicationException.class);
        expectedException.expectMessage("HTTP 404");
        Format f = new JerseyClientBuilder()
                .build()
                .target(String.format("http://localhost:%d", RULE.getLocalPort()))
                .path(String.format("/network/message/format/abc"))
                .request()
                .get(Format.class);
    }

}
