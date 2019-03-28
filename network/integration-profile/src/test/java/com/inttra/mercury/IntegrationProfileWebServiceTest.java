package com.inttra.mercury;

import com.inttra.mercury.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.integrationprofile.persistence.IntegrationProfileDao;
import com.inttra.mercury.integrationprofile.resources.IntegrationProfileResource;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.integrationprofileformat.persistence.IntegrationProfileFormatDao;
import com.inttra.mercury.integrationprofileformat.resources.IntegrationProfileFormatResource;
import com.inttra.mercury.message.persistence.FormatDao;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;

import javax.ws.rs.WebApplicationException;

import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.*;


/**
 * Unit Test for Network Participant Service
 */
public class IntegrationProfileWebServiceTest {

    private static final IntegrationProfileDao integrationProfileDao = mock(IntegrationProfileDao.class);
    private static final IntegrationProfileFormatDao integrationProfileFormatDao = mock(IntegrationProfileFormatDao.class);
    private static final NetworkParticipantService networkParticipantService = mock(NetworkParticipantService.class);
    private static final FormatDao formatDao = mock(FormatDao.class);

    @ClassRule
    public static final ResourceTestRule resources = ResourceTestRule.builder()
          .addResource(new IntegrationProfileResource(integrationProfileDao))
          .addResource(new IntegrationProfileFormatResource(integrationProfileFormatDao, networkParticipantService, integrationProfileDao, formatDao))
          .build();

    @Rule
    public ExpectedException expectedException = ExpectedException.none();

    private static final String SAMPLE_UUID_STRING = "2640e74a-9217-40d5-a5c3-114e70b86aef";
    private IntegrationProfile expectedResultNoUid;
    private IntegrationProfile expectedResult = new IntegrationProfile();

    private IntegrationProfileFormat expectedFormatResultNoUid;
    private IntegrationProfileFormat expectedFormatResult = new IntegrationProfileFormat();


    @Before
    public void setUp() {

        when(formatDao.getFormat()).thenReturn(Collections.emptyList());

        expectedResultNoUid = new IntegrationProfile();
        expectedResultNoUid.setIntegrationProfileId(1);
        expectedResultNoUid.setName("Henry the Eighth, I am");

        expectedResult = new IntegrationProfile();
        expectedResult.setIntegrationProfileId(1);
        expectedResult.setName("Henry the Eighth, I am");


        expectedFormatResultNoUid = new IntegrationProfileFormat();
        expectedFormatResultNoUid.setTransformer("Henry the Eighth, I am");

        expectedFormatResult = new IntegrationProfileFormat();
        expectedFormatResult.setTransformer("Henry the Eighth, I am");
    }

    @After
    public void tearDown() {
        reset(integrationProfileDao);
        reset(integrationProfileFormatDao);
    }

    @Test
    public void testIntegrationProfileGet() throws Exception {
        when(integrationProfileDao.getIntegrationProfileById(eq(1)))
              .thenReturn(expectedResult);

        // Create an actual client for the web service, go to the specified URL, and get the result
        // de-serialized as a NetworkParticipant.
        final IntegrationProfile result = resources
              .client()
              .target(String.format("/participant/integrationProfile/%s", 1))
              .request()
              .get(IntegrationProfile.class);

        assertEquals(expectedResult, result);
    }

    @Test
    public void testIntegrationProfileGet_exception() throws Exception {
        when(integrationProfileDao.getIntegrationProfileById(eq(1))).thenThrow(RuntimeException.class);

        // Create an actual client for the web service, go to the specified URL, and get the result
        // de-serialized as a NetworkParticipant.
        final IntegrationProfile result = resources
              .client()
              .target(String.format("/participant/integrationProfile/%s", 1))
              .request()
              .get(IntegrationProfile.class);

        assertNull(result);
    }


    @Test
    public void testIntegrationProfileFormatGet() throws Exception {
        when(integrationProfileFormatDao.getIntegrationProfileFormatById(eq(1)))
              .thenReturn(expectedFormatResult);

        // Create an actual client for the web service, go to the specified URL, and get the result
        // de-serialized as a NetworkParticipant.
        final IntegrationProfileFormat result = resources
              .client()
              .target(String.format("/participant/integrationProfile/format/%s", 1))
              .request()
              .get(IntegrationProfileFormat.class);

        assertEquals(expectedFormatResult, result);
    }

    @Test
    public void testIntegrationProfileFormatGet_exception() throws Exception {
        when(integrationProfileFormatDao.getIntegrationProfileFormatById(eq(1))).thenThrow(RuntimeException.class);

        expectedException.expect(WebApplicationException.class);
        expectedException.expectMessage("HTTP 500 Internal Server Error");

        // Create an actual client for the web service, go to the specified URL, and get the result
        // de-serialized as a NetworkParticipant.
        final IntegrationProfileFormat result = resources
              .client()
              .target(String.format("/participant/integrationProfile/format/%s", 1))
              .request()
              .get(IntegrationProfileFormat.class);
    }

//
//    @Test
//    public void testPut() throws Exception {
//        when(integrationProfileDao.replaceIntegrationProfile(expectedResultNoUid)).thenReturn(expectedResult);
//
//        // Create an actual client for the web service, go to the specified URL, and get the result
//        // de-serialized as a NetworkParticipant.
//        final IntegrationProfile result = resources
//              .client()
//              .target("/network/reference/participants")
//              .request()
//              .put(Entity.json(expectedResultNoUid)).readEntity(IntegrationProfile.class);
//
//        assertEquals(expectedResult, result);
//    }
//
//
//    @Test
//    public void testPut_exception() throws Exception {
//        when(integrationProfileDao.replaceIntegrationProfile(expectedResultNoUid)).thenThrow(IOException.class);
//
//        // Create an actual client for the web service, go to the specified URL, and get the result
//        // deserialized as a NetworkParticipant.
//        final IntegrationProfile result = resources
//              .client()
//              .target("/network/reference/participants")
//              .request()
//              .put(Entity.json(expectedResultNoUid)).readEntity(IntegrationProfile.class);
//
//        assertNull(result);
//    }
}