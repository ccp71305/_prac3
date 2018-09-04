package com.inttra.mercury.oceanschedules.domain.inttraNetworkServices;

import mockit.Deencapsulation;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

@RunWith(JMockit.class)
public class IntegrationProfileListTest {

    private IntegrationProfileList integrationProfileList;
    private List<IntegrationProfile> integrationProfiles;

    @Before
    public void setUp()  {
        integrationProfileList = new IntegrationProfileList();
        integrationProfiles = new ArrayList<>();
        IntegrationProfile profile1 = new IntegrationProfile();
        profile1.setIntegrationProfileId(1);
        profile1.setNetworkParticipantId("npId1");
        profile1.setName("name");
        integrationProfiles.add(profile1);
        integrationProfileList.setIntegrationProfiles(integrationProfiles);
    }

    @Test
    public void getIntegrationProfiles() {
        List<IntegrationProfile> expectedValue = integrationProfileList.getIntegrationProfiles();
        assertEquals(expectedValue, integrationProfiles);
    }

    @Test
    public void setIntegrationProfiles() {
        List<IntegrationProfile> newProfileList = new ArrayList<>();
        newProfileList.add(new IntegrationProfile());
        integrationProfileList.setIntegrationProfiles(newProfileList);
        List<IntegrationProfile> actualValue = Deencapsulation.getField(integrationProfileList, "integrationProfiles");
        assertEquals(newProfileList, actualValue);
    }

    @Test
    public void testEquals() {
        IntegrationProfileList integrationProfileList2 = new IntegrationProfileList();
        integrationProfileList2.setIntegrationProfiles(integrationProfiles);
        assertTrue(integrationProfileList.equals(integrationProfileList2));

        List<IntegrationProfile> integrationProfiles2 = new ArrayList<>();
        integrationProfiles2.add(new IntegrationProfile());
        integrationProfileList2.setIntegrationProfiles(integrationProfiles2);
        assertFalse(integrationProfileList.equals(integrationProfileList2));
    }

    @Test
    public void testHashCode() {
        Integer hashCode = integrationProfileList.hashCode();

        IntegrationProfileList integrationProfileList2 = new IntegrationProfileList();
        integrationProfileList2.setIntegrationProfiles(integrationProfiles);
        Integer hashCode2 = integrationProfileList2.hashCode();
        assertEquals(hashCode, hashCode2);

        List<IntegrationProfile> integrationProfiles2 = new ArrayList<>();
        integrationProfiles2.add(new IntegrationProfile());
        integrationProfileList2.setIntegrationProfiles(integrationProfiles2);
        hashCode2 = integrationProfileList2.hashCode();
        assertNotEquals(hashCode, hashCode2);
    }
}