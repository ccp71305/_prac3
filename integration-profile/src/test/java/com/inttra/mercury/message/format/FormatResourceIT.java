package com.inttra.mercury.message.format;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.message.model.Format;
import com.inttra.mercury.message.persistence.FormatDao;
import com.inttra.mercury.message.persistence.FormatMapper;
import com.inttra.mercury.message.resources.FormatResource;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.experimental.categories.Category;
import org.junit.rules.ExpectedException;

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

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Collections.singleton(FormatMapper.class),
            Collections.emptyList()
    );

    /**
     * Resource Class Rule needs to be a method so it can be ordered
     * after GuiceDatabaseRule. There may be a better way to accomplish this.
     *
     * @return
     */
    @ClassRule
    public static ResourceTestRule getResourceTestRule() {
        return ResourceTestRule.builder()
                .addResource(new FormatResource(databaseRule.getInstance(FormatDao.class)))
                .build();
    }
    public static ResourceTestRule resource = getResourceTestRule();

    @Test
    public void testGetAllFormat() throws Exception {
        // Create an actual client for the web service, go to the specified URL, and get the result
        // de-serialized as a NetworkParticipant.
        final List<Format> result = (List<Format>)resource
                .client()
                .target("/network/message/format")
                .request()
                .get(List.class);

        assertNotNull(result);
    }

    /**
     * Happy Path!
     */
    @Test
    public void getFormatByID() {
        Format f = resource
                .client()
                .target(String.format("/network/message/format/%s", 1))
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
        Format f = resource
                .client()
                .target(String.format("/network/message/format/abc"))
                .request()
                .get(Format.class);

    }

}
