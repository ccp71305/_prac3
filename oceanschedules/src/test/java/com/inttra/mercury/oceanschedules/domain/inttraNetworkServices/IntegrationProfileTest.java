package com.inttra.mercury.oceanschedules.domain.inttraNetworkServices;

import com.inttra.mercury.oceanschedules.domain.Status;
import mockit.Deencapsulation;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

@RunWith(JMockit.class)
public class IntegrationProfileTest {
    private IntegrationProfile integrationProfile;

    @Before
    public void setUp() {
        integrationProfile = new IntegrationProfile();
    }

    @Test
    public void getAdditionalProperties() {
        Map<String, Object> expectedValue = new HashMap<>();
        expectedValue.put("key1", "value1");
        expectedValue.put("key2", "value2");
        integrationProfile.setAdditionalProperties(expectedValue);
        assertEquals(expectedValue, integrationProfile.getAdditionalProperties());
    }

    @Test
    public void setAdditionalProperties() {
        Map<String, Object> expectedValue = new HashMap<>();
        expectedValue.put("key1", "value1");
        expectedValue.put("key2", "value2");
        integrationProfile.setAdditionalProperties(expectedValue);
        Map<String, Object> actualValue =
                Deencapsulation.getField(integrationProfile, "additionalProperties");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void setAdditionalProperty() {
        Map<String, Object> expectedValue = new HashMap<>();
        expectedValue.put("key1", "value1");
        integrationProfile.setAdditionalProperties(expectedValue);
        integrationProfile.setAdditionalProperty("key2","value2");

        Map<String, Object> actualValue =
                Deencapsulation.getField(integrationProfile, "additionalProperties");
        assertEquals(2, actualValue.size());
    }

    @Test
    public void getIntegrationProfileId() {
        Integer expectedValue = 1;
        integrationProfile.setIntegrationProfileId(expectedValue);
        assertEquals(expectedValue, integrationProfile.getIntegrationProfileId());
    }

    @Test
    public void setIntegrationProfileId() {
        Integer expectedValue = 1;
        integrationProfile.setIntegrationProfileId(expectedValue);
        Integer actualValue = Deencapsulation.getField(integrationProfile, "integrationProfileId");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getNetworkParticipantId() {
        String expectedValue = "id";
        integrationProfile.setNetworkParticipantId(expectedValue);
        assertEquals(expectedValue, integrationProfile.getNetworkParticipantId());
    }

    @Test
    public void setNetworkParticipantId() {
        String expectedValue = "id";
        integrationProfile.setNetworkParticipantId(expectedValue);
        String actualValue = Deencapsulation.getField(integrationProfile, "networkParticipantId");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getName() {
        String expectedValue = "name";
        integrationProfile.setName(expectedValue);
        assertEquals(expectedValue, integrationProfile.getName());
    }

    @Test
    public void setName() {
        String expectedValue = "name";
        integrationProfile.setName(expectedValue);
        String actualValue = Deencapsulation.getField(integrationProfile, "name");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getIntegrationProtocolCode() {
        String expectedValue = "Code";
        integrationProfile.setIntegrationProtocolCode(expectedValue);
        assertEquals(expectedValue, integrationProfile.getIntegrationProtocolCode());
    }

    @Test
    public void setIntegrationProtocolCode() {
        String expectedValue = "Code";
        integrationProfile.setIntegrationProtocolCode(expectedValue);
        String actualValue = Deencapsulation.getField(integrationProfile, "integrationProtocolCode");
        assertEquals(expectedValue, actualValue);
    }


    @Test
    public void getIntegrationProfileAttributes() {
        List<IntegrationProfileAttribute> expectedValue = new ArrayList<>();
        expectedValue.add(new IntegrationProfileAttribute());
        integrationProfile.setIntegrationProfileAttributes(expectedValue);
        assertEquals(expectedValue, integrationProfile.getIntegrationProfileAttributes());
    }

    @Test
    public void setIntegrationProfileAttributes() {
        List<IntegrationProfileAttribute> expectedValue = new ArrayList<>();
        expectedValue.add(new IntegrationProfileAttribute());
        integrationProfile.setIntegrationProfileAttributes(expectedValue);
        List<IntegrationProfileAttribute> actualValue = Deencapsulation.getField(integrationProfile, "integrationProfileAttributes");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getStatus() {
        Status expectedValue = Status.Active;
        integrationProfile.setStatus(expectedValue);
        assertEquals(expectedValue, integrationProfile.getStatus());
    }

    @Test
    public void setStatus() {
        Status expectedValue = Status.Active;
        integrationProfile.setStatus(expectedValue);
        Status actualValue = Deencapsulation.getField(integrationProfile, "status");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getCreatedBy() {
        String expectedValue = "Created";
        integrationProfile.setCreatedBy(expectedValue);
        assertEquals(expectedValue, integrationProfile.getCreatedBy());
    }

    @Test
    public void setCreatedBy() {
        String expectedValue = "Created";
        integrationProfile.setCreatedBy(expectedValue);
        String actualValue = Deencapsulation.getField(integrationProfile, "createdBy");
        assertEquals(expectedValue, actualValue);
    }


    @Test
    public void getCreatedDateUtc() {
        String expectedValue = "Created";
        integrationProfile.setCreatedDateUtc(expectedValue);
        assertEquals(expectedValue, integrationProfile.getCreatedDateUtc());
    }

    @Test
    public void setCreatedDateUtc() {
        String expectedValue = "Created";
        integrationProfile.setCreatedDateUtc(expectedValue);
        String actualValue = Deencapsulation.getField(integrationProfile, "createdDateUtc");
        assertEquals(expectedValue, actualValue);
    }


    @Test
    public void getLastModifiedBy() {
        String expectedValue = "LastModified";
        integrationProfile.setLastModifiedBy(expectedValue);
        assertEquals(expectedValue, integrationProfile.getLastModifiedBy());
    }

    @Test
    public void setLastModifiedBy() {
        String expectedValue = "LastModified";
        integrationProfile.setLastModifiedBy(expectedValue);
        String actualValue = Deencapsulation.getField(integrationProfile, "lastModifiedBy");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getLastModifiedByDateUtc() {
        String expectedValue = "LastModified";
        integrationProfile.setLastModifiedByDateUtc(expectedValue);
        assertEquals(expectedValue, integrationProfile.getLastModifiedByDateUtc());
    }

    @Test
    public void setLastModifiedByDateUtc() {
        String expectedValue = "LastModified";
        integrationProfile.setLastModifiedByDateUtc(expectedValue);
        String actualValue = Deencapsulation.getField(integrationProfile, "lastModifiedByDateUtc");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getVersion() {
        String expectedValue = "Version";
        integrationProfile.setVersion(expectedValue);
        assertEquals(expectedValue, integrationProfile.getVersion());
    }

    @Test
    public void setVersion() {
        String expectedValue = "Version";
        integrationProfile.setVersion(expectedValue);
        String actualValue = Deencapsulation.getField(integrationProfile, "version");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void testEquals() {
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("key1", "value1");
        attributes.put("key2", "value2");

        List<IntegrationProfileAttribute> integrationProfileAttributes = new ArrayList<>();
        integrationProfileAttributes.add(new IntegrationProfileAttribute());

        integrationProfile.setIntegrationProfileId(1);
        integrationProfile.setNetworkParticipantId("npId");
        integrationProfile.setName("name");
        integrationProfile.setIntegrationProtocolCode("code");
        integrationProfile.setIntegrationProfileAttributes(integrationProfileAttributes);
        integrationProfile.setStatus(Status.Active);
        integrationProfile.setCreatedBy("createdBy");
        integrationProfile.setCreatedDateUtc("createDateUtc");
        integrationProfile.setLastModifiedBy("lastModifiedBy");
        integrationProfile.setLastModifiedByDateUtc("lastModifiedDate");
        integrationProfile.setVersion("version");
        integrationProfile.setAdditionalProperties(attributes);

        IntegrationProfile integrationProfile2 = new IntegrationProfile();
        integrationProfile2.setIntegrationProfileId(1);
        integrationProfile2.setNetworkParticipantId("npId");
        integrationProfile2.setName("name");
        integrationProfile2.setIntegrationProtocolCode("code");
        integrationProfile2.setIntegrationProfileAttributes(integrationProfileAttributes);
        integrationProfile2.setStatus(Status.Active);
        integrationProfile2.setCreatedBy("createdBy");
        integrationProfile2.setCreatedDateUtc("createDateUtc");
        integrationProfile2.setLastModifiedBy("lastModifiedBy");
        integrationProfile2.setLastModifiedByDateUtc("lastModifiedDate");
        integrationProfile2.setVersion("version");
        integrationProfile2.setAdditionalProperties(attributes);

        assertTrue(integrationProfile.equals(integrationProfile2));

        integrationProfileAttributes.add(new IntegrationProfileAttribute());
        integrationProfile2.setIntegrationProfileId(2);
        integrationProfile2.setNetworkParticipantId("npId2");
        integrationProfile2.setName("name2");
        integrationProfile2.setIntegrationProtocolCode("code2");
        integrationProfile2.setIntegrationProfileAttributes(integrationProfileAttributes);
        integrationProfile2.setStatus(Status.Inactive);
        integrationProfile2.setCreatedBy("createdBy2");
        integrationProfile2.setCreatedDateUtc("createDateUtc2");
        integrationProfile2.setLastModifiedBy("lastModifiedBy2");
        integrationProfile2.setLastModifiedByDateUtc("lastModifiedDate2");
        integrationProfile2.setVersion("version2");
        assertFalse(integrationProfile.equals(integrationProfile2));
    }

    @Test
    public void testHashCode() {
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("key1", "value1");
        attributes.put("key2", "value2");

        List<IntegrationProfileAttribute> integrationProfileAttributes = new ArrayList<>();
        integrationProfileAttributes.add(new IntegrationProfileAttribute());

        integrationProfile.setIntegrationProfileId(1);
        integrationProfile.setNetworkParticipantId("npId");
        integrationProfile.setName("name");
        integrationProfile.setIntegrationProtocolCode("code");
        integrationProfile.setIntegrationProfileAttributes(integrationProfileAttributes);
        integrationProfile.setStatus(Status.Active);
        integrationProfile.setCreatedBy("createdBy");
        integrationProfile.setCreatedDateUtc("createDateUtc");
        integrationProfile.setLastModifiedBy("lastModifiedBy");
        integrationProfile.setLastModifiedByDateUtc("lastModifiedDate");
        integrationProfile.setVersion("version");
        integrationProfile.setAdditionalProperties(attributes);
        Integer hashCode = integrationProfile.hashCode();

        IntegrationProfile integrationProfile2 = new IntegrationProfile();
        integrationProfile2.setIntegrationProfileId(1);
        integrationProfile2.setNetworkParticipantId("npId");
        integrationProfile2.setName("name");
        integrationProfile2.setIntegrationProtocolCode("code");
        integrationProfile2.setIntegrationProfileAttributes(integrationProfileAttributes);
        integrationProfile2.setStatus(Status.Active);
        integrationProfile2.setCreatedBy("createdBy");
        integrationProfile2.setCreatedDateUtc("createDateUtc");
        integrationProfile2.setLastModifiedBy("lastModifiedBy");
        integrationProfile2.setLastModifiedByDateUtc("lastModifiedDate");
        integrationProfile2.setVersion("version");
        integrationProfile2.setAdditionalProperties(attributes);
        Integer hashCode2 = integrationProfile2.hashCode();
        assertEquals(hashCode, hashCode2);

        integrationProfileAttributes.add(new IntegrationProfileAttribute());
        integrationProfile2.setIntegrationProfileId(2);
        integrationProfile2.setNetworkParticipantId("npId2");
        integrationProfile2.setName("name2");
        integrationProfile2.setIntegrationProtocolCode("code2");
        integrationProfile2.setIntegrationProfileAttributes(integrationProfileAttributes);
        integrationProfile2.setStatus(Status.Inactive);
        integrationProfile2.setCreatedBy("createdBy2");
        integrationProfile2.setCreatedDateUtc("createDateUtc2");
        integrationProfile2.setLastModifiedBy("lastModifiedBy2");
        integrationProfile2.setLastModifiedByDateUtc("lastModifiedDate2");
        integrationProfile2.setVersion("version2");
        hashCode2 = integrationProfile2.hashCode();
        assertNotEquals(hashCode, hashCode2);
    }
}