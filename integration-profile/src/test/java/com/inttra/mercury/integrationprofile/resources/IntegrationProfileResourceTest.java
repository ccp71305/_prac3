package com.inttra.mercury.integrationprofile.resources;

import com.inttra.mercury.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.integrationprofile.model.IntegrationProfileAttribute;
import com.inttra.mercury.integrationprofile.model.IntegrationProfiles;
import com.inttra.mercury.integrationprofile.persistence.IntegrationProfileDao;
import com.inttra.mercury.integrationprofile.resources.IntegrationProfileResource;
import org.junit.BeforeClass;
import org.junit.Test;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Test for Network Participant Resource
 */
public class IntegrationProfileResourceTest {

    @Mock
    private static IntegrationProfileDao integrationProfileDao = mock(IntegrationProfileDao.class);
    private static IntegrationProfileResource resource;

    private static IntegrationProfile expectedIntegrationProfileResult = null;
    private static IntegrationProfile expectedUpdateIntegrationProfileResult = null;
    private static List<IntegrationProfile> expectedIntegrationProfileList = null;

    @BeforeClass
    public static void before() {
        resource = new IntegrationProfileResource(integrationProfileDao);

        IntegrationProfileAttribute integrationProfileAttribute1 = IntegrationProfileAttribute.builder().code("FTP_ID").value("TestInsert")
              .createdDateUtc(new Date()).createdBy("100").lastModifiedByDateUtc(new Date()).lastModifiedBy("100").build();

        List<IntegrationProfileAttribute> integrationProfileAttributes = new ArrayList<>();
        integrationProfileAttributes.add(integrationProfileAttribute1);

        expectedIntegrationProfileResult = IntegrationProfile.builder().networkParticipantId(1)
              .name("APISimple Test Update").integrationProtocolCode("APISimple").integrationProfileAttributes(integrationProfileAttributes).status("Active")
              .createdDateUtc(new Date()).createdBy("100").lastModifiedByDateUtc(new Date()).lastModifiedBy("100").build();

        IntegrationProfileAttribute integrationProfileAttribute2 = IntegrationProfileAttribute.builder().code("FTP_ID").value("TestInsert")
              .createdDateUtc(new Date()).createdBy("100").lastModifiedByDateUtc(new Date()).lastModifiedBy("100").build();

        IntegrationProfileAttribute integrationProfileAttribute3 = IntegrationProfileAttribute.builder().code("FTP_ID").value("TestUpdate")
              .createdDateUtc(new Date()).createdBy("100").lastModifiedByDateUtc(new Date()).lastModifiedBy("100").build();

        List<IntegrationProfileAttribute> integrationProfileAttributes1 = new ArrayList<>();
        integrationProfileAttributes1.add(integrationProfileAttribute2);
        integrationProfileAttributes1.add(integrationProfileAttribute3);

        expectedUpdateIntegrationProfileResult = IntegrationProfile.builder().networkParticipantId(1)
              .name("APISimple Test Insert").integrationProtocolCode("APISimple").integrationProfileAttributes(integrationProfileAttributes1).status("Active")
              .createdDateUtc(new Date()).createdBy("100").lastModifiedByDateUtc(new Date()).lastModifiedBy("100").build();

        expectedIntegrationProfileList = new ArrayList<>();
        expectedIntegrationProfileList.add(expectedIntegrationProfileResult);
        expectedIntegrationProfileList.add(expectedUpdateIntegrationProfileResult);

    }

    @Test
    public void getIntegrationProfileById() throws Exception {
        when(integrationProfileDao.getIntegrationProfileById(16)).thenReturn(expectedIntegrationProfileResult);
        IntegrationProfile integrationProfile = resource.getIntegrationProfileById(16);
        assertEquals(expectedIntegrationProfileResult.getIntegrationProfileId(), integrationProfile.getIntegrationProfileId());
    }

    @Test
    public void getIntegrationProfile() throws Exception {
        when(integrationProfileDao.getAllIntegrationProfiles()).thenReturn(expectedIntegrationProfileList);
        IntegrationProfiles integrationProfiles = resource.getIntegrationProfile(0, null, null, null,null, null);
        assertTrue(2 == integrationProfiles.getIntegrationProfiles().size());
    }

    @Test
    public void addIntegrationProfile() throws Exception {
        when(integrationProfileDao.addIntegrationProfile(expectedIntegrationProfileResult)).thenReturn(expectedIntegrationProfileResult);
        IntegrationProfile integrationProfile = resource.addIntegrationProfile(expectedIntegrationProfileResult);
        assertEquals(expectedIntegrationProfileResult.getIntegrationProfileId(), integrationProfile.getIntegrationProfileId());
    }

    @Test
    public void updateIntegrationProfile() throws Exception {
        when(integrationProfileDao.updateIntegrationProfile(expectedUpdateIntegrationProfileResult)).thenReturn(expectedUpdateIntegrationProfileResult);
        IntegrationProfile integrationProfile = resource.updateIntegrationProfile(expectedUpdateIntegrationProfileResult.getIntegrationProfileId(), expectedUpdateIntegrationProfileResult);
        assertTrue(2 == integrationProfile.getIntegrationProfileAttributes().size());
    }

}