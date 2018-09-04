package com.inttra.mercury.oceanschedules.domain.inttraNetworkServices;

import mockit.Deencapsulation;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

@RunWith(JMockit.class)
public class IntegrationProfileFormatListTest {
    private IntegrationProfileFormatList integrationProfileFormatList;
    private List<IntegrationProfileFormat> integrationProfileFormats;

    @Before
    public void setUp() {
        integrationProfileFormatList = new IntegrationProfileFormatList();
        integrationProfileFormats = new ArrayList<>();
        IntegrationProfileFormat integrationProfileFormat = new IntegrationProfileFormat();
        integrationProfileFormat.setIntegrationProfileId(1);
        integrationProfileFormat.setIntegrationProfileFormatId(1);
        integrationProfileFormat.setFormatId(1);
        integrationProfileFormat.setTransformer("transformer");
        integrationProfileFormats.add(integrationProfileFormat);
        integrationProfileFormatList.setIntegrationProfileFormats(integrationProfileFormats);
    }

    @Test
    public void getIntegrationProfileFormats() {
        List<IntegrationProfileFormat> expectedValue = integrationProfileFormatList.getIntegrationProfileFormats();
        assertEquals(expectedValue, integrationProfileFormats);
    }

    @Test
    public void setIntegrationProfileFormats() {
        List<IntegrationProfileFormat> newIntegrationProfileFormatList = new ArrayList<>();
        newIntegrationProfileFormatList.add(new IntegrationProfileFormat());
        integrationProfileFormatList.setIntegrationProfileFormats(newIntegrationProfileFormatList);
        List<IntegrationProfileFormat> actualValue = Deencapsulation.getField(integrationProfileFormatList, "integrationProfileFormats");
        assertEquals(newIntegrationProfileFormatList, actualValue);
    }

    @Test
    public void testEquals() {
        IntegrationProfileFormatList integrationProfileFormatList2 = new IntegrationProfileFormatList();
        integrationProfileFormatList2.setIntegrationProfileFormats(integrationProfileFormats);
        assertTrue(integrationProfileFormatList.equals(integrationProfileFormatList2));

        List<IntegrationProfileFormat> integrationProfiles2 = new ArrayList<>();
        integrationProfiles2.add(new IntegrationProfileFormat());
        integrationProfileFormatList2.setIntegrationProfileFormats(integrationProfiles2);
        assertFalse(integrationProfileFormatList.equals(integrationProfileFormatList2));
    }

    @Test
    public void testHashCode() {
        Integer hashCode = integrationProfileFormatList.hashCode();

        IntegrationProfileFormatList integrationProfileFormatList2 = new IntegrationProfileFormatList();
        integrationProfileFormatList2.setIntegrationProfileFormats(integrationProfileFormats);
        Integer hashCode2 = integrationProfileFormatList2.hashCode();
        assertEquals(hashCode, hashCode2);

        List<IntegrationProfileFormat> integrationProfiles2 = new ArrayList<>();
        integrationProfiles2.add(new IntegrationProfileFormat());
        integrationProfileFormatList2.setIntegrationProfileFormats(integrationProfiles2);
        hashCode2 = integrationProfileFormatList2.hashCode();
        assertNotEquals(hashCode, hashCode2);
    }
}