package com.inttra.mercury;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormat;
import com.inttra.mercury.persistence.IIntegrationProfileDao;
import com.inttra.mercury.persistence.IIntegrationProfileFormatDao;
import com.inttra.mercury.persistence.impl.IntegrationProfileDaoImpl;
import com.inttra.mercury.persistence.impl.IntegrationProfileFormatDaoImpl;
import com.inttra.mercury.resources.impl.IntegrationProfileFormatResource;
import com.inttra.mercury.resources.impl.IntegrationProfileResource;
import io.dropwizard.testing.junit.ResourceTestRule;
import java.io.IOException;
import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;


/**
 * Unit Test for Network Participant Service
 */
public class IntegrationProfileWebServiceTest {

    private static final IIntegrationProfileDao integrationProfileDao = mock(IntegrationProfileDaoImpl.class);
    private static final IIntegrationProfileFormatDao integrationProfileFormatDao = mock(IntegrationProfileFormatDaoImpl.class);

    @ClassRule
    public static final ResourceTestRule resources = ResourceTestRule.builder()
          .addResource(new IntegrationProfileResource(integrationProfileDao))
          .addResource(new IntegrationProfileFormatResource(integrationProfileFormatDao))
          .build();

    private static final String SAMPLE_UUID_STRING = "2640e74a-9217-40d5-a5c3-114e70b86aef";
    private IntegrationProfile expectedResultNoUid;
    private IntegrationProfile expectedResult = new IntegrationProfile();

    private IntegrationProfileFormat expectedFormatResultNoUid;
    private IntegrationProfileFormat expectedFormatResult = new IntegrationProfileFormat();


    @Before
    public void setUp() {
        expectedResultNoUid = new IntegrationProfile();
        expectedResultNoUid.setId(SAMPLE_UUID_STRING);
        expectedResultNoUid.setName("Henry the Eighth, I am");

        expectedResult = new IntegrationProfile();
        expectedResult.setId(SAMPLE_UUID_STRING);
        expectedResult.setName("Henry the Eighth, I am");


        expectedFormatResultNoUid = new IntegrationProfileFormat();
        expectedFormatResultNoUid.setFormat("Henry the Eighth, I am");

        expectedFormatResult = new IntegrationProfileFormat();
        expectedFormatResult.setFormat("Henry the Eighth, I am");
    }

    @After
    public void tearDown() {
        reset(integrationProfileDao);
        reset(integrationProfileFormatDao);
    }

    @Test
    public void testIntegrationProfileGet() throws Exception {
        when(integrationProfileDao.getIntegrationProfileById(eq(SAMPLE_UUID_STRING)))
              .thenReturn(expectedResult);

        // Create an actual client for the web service, go to the specified URL, and get the result
        // deserialized as a NetworkParticipant.
        final IntegrationProfile result = resources
              .client()
              .target(String.format("/network/participant/integrationProfile/%s", SAMPLE_UUID_STRING))
              .request()
              .get(IntegrationProfile.class);

        assertEquals(expectedResult, result);
    }

    @Test
    public void testIntegrationProfileGet_exception() throws Exception {
        when(integrationProfileDao.getIntegrationProfileById(eq(SAMPLE_UUID_STRING))).thenThrow(IOException.class);

        // Create an actual client for the web service, go to the specified URL, and get the result
        // deserialized as a NetworkParticipant.
        final IntegrationProfile result = resources
              .client()
              .target(String.format("/network/participant/integrationProfile/%s", SAMPLE_UUID_STRING))
              .request()
              .get(IntegrationProfile.class);

        assertNull(result);
    }


    @Test
    public void testIntegrationProfileFormatGet() throws Exception {
        when(integrationProfileFormatDao.getIntegrationProfileFormatById(eq(SAMPLE_UUID_STRING)))
              .thenReturn(expectedFormatResult);

        // Create an actual client for the web service, go to the specified URL, and get the result
        // deserialized as a NetworkParticipant.
        final IntegrationProfileFormat result = resources
              .client()
              .target(String.format("/network/participant/integrationProfile/format/%s", SAMPLE_UUID_STRING))
              .request()
              .get(IntegrationProfileFormat.class);

        assertEquals(expectedFormatResult, result);
    }

    @Test
    public void testIntegrationProfileFormatGet_exception() throws Exception {
        when(integrationProfileFormatDao.getIntegrationProfileFormatById(eq(SAMPLE_UUID_STRING))).thenThrow(IOException.class);

        // Create an actual client for the web service, go to the specified URL, and get the result
        // deserialized as a NetworkParticipant.
        final IntegrationProfileFormat result = resources
              .client()
              .target(String.format("/network/participant/integrationProfile/format/%s", SAMPLE_UUID_STRING))
              .request()
              .get(IntegrationProfileFormat.class);

        assertNull(result);
    }

//
//    @Test
//    public void testPut() throws Exception {
//        when(integrationProfileDao.replaceIntegrationProfile(expectedResultNoUid)).thenReturn(expectedResult);
//
//        // Create an actual client for the web service, go to the specified URL, and get the result
//        // deserialized as a NetworkParticipant.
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