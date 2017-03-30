package com.inttra.mercury.resources.impl;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.message.model.Format;
import com.inttra.mercury.message.persistence.FormatDao;
import com.inttra.mercury.message.resources.FormatResource;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileAttribute;
import com.inttra.mercury.model.integrationprofile.IntegrationProfiles;
import com.inttra.mercury.persistence.IIntegrationProfileDao;
import com.inttra.mercury.persistence.impl.IntegrationProfileDaoImpl;
import com.inttra.mercury.resources.IIntegrationProfileResource;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.mockito.Mock;

import java.io.IOException;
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
    private static IIntegrationProfileDao integrationProfileDao = mock(IntegrationProfileDaoImpl.class);
    private static IIntegrationProfileResource resource;

    private static IntegrationProfile expectedIntegrationProfileResult = null;
    private static IntegrationProfile expectedUpdateIntegrationProfileResult = null;
    private static List<IntegrationProfile> expectedIntegrationProfileList = null;

    @BeforeClass
    public static void before() {
        resource = new IntegrationProfileResource(integrationProfileDao);

        expectedIntegrationProfileResult = new IntegrationProfile();
        expectedIntegrationProfileResult.setIntegrationProfileId(16);
        expectedIntegrationProfileResult.setNetworkParticipantId("0d1fef1f-fd9e-4cbb-a7e6-e7afe9efdf62");
        expectedIntegrationProfileResult.setName("APISimple Test Update");
        expectedIntegrationProfileResult.setIntegrationProtocolCode("APISimple");
        expectedIntegrationProfileResult.setStatus("Active");
        expectedIntegrationProfileResult.setCreatedDateUtc(new Date());
        expectedIntegrationProfileResult.setCreatedBy("100");
        expectedIntegrationProfileResult.setLastModifiedByDateUtc(new Date());
        expectedIntegrationProfileResult.setLastModifiedBy("100");

        IntegrationProfileAttribute integrationProfileAttribute1 = new IntegrationProfileAttribute();
        integrationProfileAttribute1.setIntegrationProfileAttributeId(9);
        integrationProfileAttribute1.setCode("FTP_ID");
        integrationProfileAttribute1.setValue("TestInsert");
        integrationProfileAttribute1.setCreatedDateUtc(new Date());
        integrationProfileAttribute1.setCreatedBy("100");
        integrationProfileAttribute1.setLastModifiedByDateUtc(new Date());
        integrationProfileAttribute1.setLastModifiedBy("100");

        List<IntegrationProfileAttribute> integrationProfileAttributes = new ArrayList<>();
        integrationProfileAttributes.add(integrationProfileAttribute1);

        expectedIntegrationProfileResult.setIntegrationProfileAttributes(integrationProfileAttributes);

        expectedUpdateIntegrationProfileResult = new IntegrationProfile();
        expectedUpdateIntegrationProfileResult.setIntegrationProfileId(17);
        expectedUpdateIntegrationProfileResult.setNetworkParticipantId("0d1fef1f-fd9e-4cbb-a7e6-e7afe9efdf62");
        expectedUpdateIntegrationProfileResult.setName("APISimple Test Update");
        expectedUpdateIntegrationProfileResult.setIntegrationProtocolCode("APISimple");
        expectedUpdateIntegrationProfileResult.setStatus("Active");
        expectedUpdateIntegrationProfileResult.setCreatedDateUtc(new Date());
        expectedUpdateIntegrationProfileResult.setCreatedBy("100");
        expectedUpdateIntegrationProfileResult.setLastModifiedByDateUtc(new Date());
        expectedUpdateIntegrationProfileResult.setLastModifiedBy("100");

        IntegrationProfileAttribute integrationProfileAttribute2 = new IntegrationProfileAttribute();
        integrationProfileAttribute2.setIntegrationProfileAttributeId(9);
        integrationProfileAttribute2.setCode("FTP_ID");
        integrationProfileAttribute2.setValue("TestInsert");
        integrationProfileAttribute2.setCreatedDateUtc(new Date());
        integrationProfileAttribute2.setCreatedBy("100");
        integrationProfileAttribute2.setLastModifiedByDateUtc(new Date());
        integrationProfileAttribute2.setLastModifiedBy("100");

        IntegrationProfileAttribute integrationProfileAttribute3 = new IntegrationProfileAttribute();
        integrationProfileAttribute3.setIntegrationProfileAttributeId(10);
        integrationProfileAttribute3.setCode("FTP_ID");
        integrationProfileAttribute3.setValue("TestInsert");
        integrationProfileAttribute3.setCreatedDateUtc(new Date());
        integrationProfileAttribute3.setCreatedBy("100");
        integrationProfileAttribute3.setLastModifiedByDateUtc(new Date());
        integrationProfileAttribute3.setLastModifiedBy("100");

        List<IntegrationProfileAttribute> integrationProfileAttributes1 = new ArrayList<>();
        integrationProfileAttributes1.add(integrationProfileAttribute2);
        integrationProfileAttributes1.add(integrationProfileAttribute3);

        expectedUpdateIntegrationProfileResult.setIntegrationProfileAttributes(integrationProfileAttributes1);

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
        IntegrationProfiles integrationProfiles = resource.getIntegrationProfile(null, null, null, null,null, null);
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
        IntegrationProfile integrationProfile = resource.updateIntegrationProfile(17, expectedUpdateIntegrationProfileResult);
        assertTrue(2 == integrationProfile.getIntegrationProfileAttributes().size());
    }

}