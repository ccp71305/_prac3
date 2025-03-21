package com.inttra.mercury.message.format;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.message.model.Format;
import com.inttra.mercury.message.persistence.FormatMapper;
import com.inttra.mercury.message.resources.FormatResource;
import jakarta.ws.rs.WebApplicationException;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;
import org.junit.rules.ExpectedException;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertNotNull;

@Category(IntegrationTest.class)
public class FormatResourceIT {

    /**
     * Resource should return a status of Notfound
     */
    public ExpectedException expectedException = ExpectedException.none();


    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Collections.singleton(FormatMapper.class),
            Collections.emptyList(),
            new String[] {ServiceName.NETWORK_PARTICIPANT, ServiceName.INTEGRATION_PROFILE}
    );

    static FormatResource instance;
    @BeforeClass
    public static void before() {
        instance = databaseRule.getInstance(FormatResource.class);
    }

    @Test
    public void testGetAllFormat() throws Exception {
        // Create an actual client for the web service, go to the specified URL, and get the result
        // de-serialized as a NetworkParticipant.
        final List<Format> result = instance.getAll();
        assertNotNull(result);
    }

    /**
     * Happy Path!
     */
    @Test
    public void getFormatByID() {
        Format f = instance.getFormatById(122);
        System.out.println(f.getId());
        assert(f.getId() == 122);
    }

    /**
     * 404
     */
    @Test(expected = WebApplicationException.class)
    public void getFormatByIdNoResult() {
        expectedException.expect(WebApplicationException.class);
        expectedException.expectMessage("HTTP 404");
        Format f = instance.getFormatById(-5);
    }

}
