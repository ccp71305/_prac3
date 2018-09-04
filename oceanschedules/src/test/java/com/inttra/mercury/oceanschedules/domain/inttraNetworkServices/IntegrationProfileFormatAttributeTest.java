package com.inttra.mercury.oceanschedules.domain.inttraNetworkServices;

import mockit.Deencapsulation;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

@RunWith(JMockit.class)
public class IntegrationProfileFormatAttributeTest {

    private IntegrationProfileFormatAttribute integrationProfileFormatAttribute;
    
    @Before
    public void setUp()  {
        integrationProfileFormatAttribute = new IntegrationProfileFormatAttribute();
    }
    @Test
    public void getAdditionalProperties() {
        Map<String, Object> expectedValue = new HashMap<>();
        expectedValue.put("key1", "value1");
        expectedValue.put("key2", "value2");
        integrationProfileFormatAttribute.setAdditionalProperties(expectedValue);
        assertEquals(expectedValue, integrationProfileFormatAttribute.getAdditionalProperties());
    }

    @Test
    public void setAdditionalProperties() {
        Map<String, Object> expectedValue = new HashMap<>();
        expectedValue.put("key1", "value1");
        expectedValue.put("key2", "value2");
        integrationProfileFormatAttribute.setAdditionalProperties(expectedValue);
        Map<String, Object> actualValue =
                Deencapsulation.getField(integrationProfileFormatAttribute, "additionalProperties");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void setAdditionalProperty() {
        Map<String, Object> expectedValue = new HashMap<>();
        expectedValue.put("key1", "value1");
        integrationProfileFormatAttribute.setAdditionalProperties(expectedValue);
        integrationProfileFormatAttribute.setAdditionalProperty("key2","value2");
        Map<String, Object> actualValue =
                Deencapsulation.getField(integrationProfileFormatAttribute, "additionalProperties");
        assertEquals(2, actualValue.size());
    }

    @Test
    public void getIntegrationProfileFormatAttributeId() {
        Integer expectedValue = 100;
        integrationProfileFormatAttribute.setIntegrationProfileFormatAttributeId(expectedValue);
        assertEquals(expectedValue, integrationProfileFormatAttribute.getIntegrationProfileFormatAttributeId());
    }

    @Test
    public void setIntegrationProfileFormatAttributeId() {
        Integer expectedValue = 100;
        integrationProfileFormatAttribute.setIntegrationProfileFormatAttributeId(expectedValue);
        Integer actualValue = Deencapsulation.getField(integrationProfileFormatAttribute, "integrationProfileFormatAttributeId");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getCode() {
        String expectedValue = "Code";
        integrationProfileFormatAttribute.setCode(expectedValue);
        assertEquals(expectedValue, integrationProfileFormatAttribute.getCode());
    }

    @Test
    public void setCode() {
        String expectedValue = "Code";
        integrationProfileFormatAttribute.setCode(expectedValue);
        String actualValue = Deencapsulation.getField(integrationProfileFormatAttribute, "code");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getValue() {
        String expectedValue = "Value";
        integrationProfileFormatAttribute.setValue(expectedValue);
        assertEquals(expectedValue, integrationProfileFormatAttribute.getValue());
    }

    @Test
    public void setValue() {
        String expectedValue = "Value";
        integrationProfileFormatAttribute.setValue(expectedValue);
        String actualValue = Deencapsulation.getField(integrationProfileFormatAttribute, "value");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getCreatedBy() {
        String expectedValue = "Created";
        integrationProfileFormatAttribute.setCreatedBy(expectedValue);
        assertEquals(expectedValue, integrationProfileFormatAttribute.getCreatedBy());
    }

    @Test
    public void setCreatedBy() {
        String expectedValue = "Created";
        integrationProfileFormatAttribute.setCreatedBy(expectedValue);
        String actualValue = Deencapsulation.getField(integrationProfileFormatAttribute, "createdBy");
        assertEquals(expectedValue, actualValue);
    }


    @Test
    public void getCreatedDateUtc() {
        String expectedValue = "Created";
        integrationProfileFormatAttribute.setCreatedDateUtc(expectedValue);
        assertEquals(expectedValue, integrationProfileFormatAttribute.getCreatedDateUtc());
    }

    @Test
    public void setCreatedDateUtc() {
        String expectedValue = "Created";
        integrationProfileFormatAttribute.setCreatedDateUtc(expectedValue);
        String actualValue = Deencapsulation.getField(integrationProfileFormatAttribute, "createdDateUtc");
        assertEquals(expectedValue, actualValue);
    }


    @Test
    public void getLastModifiedBy() {
        String expectedValue = "LastModified";
        integrationProfileFormatAttribute.setLastModifiedBy(expectedValue);
        assertEquals(expectedValue, integrationProfileFormatAttribute.getLastModifiedBy());
    }

    @Test
    public void setLastModifiedBy() {
        String expectedValue = "LastModified";
        integrationProfileFormatAttribute.setLastModifiedBy(expectedValue);
        String actualValue = Deencapsulation.getField(integrationProfileFormatAttribute, "lastModifiedBy");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getLastModifiedByDateUtc() {
        String expectedValue = "LastModified";
        integrationProfileFormatAttribute.setLastModifiedByDateUtc(expectedValue);
        assertEquals(expectedValue, integrationProfileFormatAttribute.getLastModifiedByDateUtc());
    }

    @Test
    public void setLastModifiedByDateUtc() {
        String expectedValue = "LastModified";
        integrationProfileFormatAttribute.setLastModifiedByDateUtc(expectedValue);
        String actualValue = Deencapsulation.getField(integrationProfileFormatAttribute, "lastModifiedByDateUtc");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void testEquals() {
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("key1", "value1");
        attributes.put("key2", "value2");
        integrationProfileFormatAttribute.setIntegrationProfileFormatAttributeId(1);
        integrationProfileFormatAttribute.setCode("code");
        integrationProfileFormatAttribute.setValue("value");
        integrationProfileFormatAttribute.setCreatedBy("createdBy");
        integrationProfileFormatAttribute.setCreatedDateUtc("createDateUtc");
        integrationProfileFormatAttribute.setLastModifiedBy("lastModifiedBy");
        integrationProfileFormatAttribute.setLastModifiedByDateUtc("lastModifiedDate");
        integrationProfileFormatAttribute.setAdditionalProperties(attributes);

        IntegrationProfileFormatAttribute integrationProfileAttribute2 = new IntegrationProfileFormatAttribute();
        integrationProfileAttribute2.setIntegrationProfileFormatAttributeId(1);
        integrationProfileAttribute2.setCode("code");
        integrationProfileAttribute2.setValue("value");
        integrationProfileAttribute2.setCreatedBy("createdBy");
        integrationProfileAttribute2.setCreatedDateUtc("createDateUtc");
        integrationProfileAttribute2.setLastModifiedBy("lastModifiedBy");
        integrationProfileAttribute2.setLastModifiedByDateUtc("lastModifiedDate");
        integrationProfileAttribute2.setAdditionalProperties(attributes);
        assertTrue(integrationProfileFormatAttribute.equals(integrationProfileAttribute2));

        integrationProfileAttribute2.setIntegrationProfileFormatAttributeId(2);
        integrationProfileAttribute2.setCode("code2");
        integrationProfileAttribute2.setValue("value2");
        integrationProfileAttribute2.setCreatedBy("createdBy2");
        integrationProfileAttribute2.setCreatedDateUtc("createDateUtc2");
        integrationProfileAttribute2.setLastModifiedBy("lastModifiedBy2");
        integrationProfileAttribute2.setLastModifiedByDateUtc("lastModifiedDate2");
        integrationProfileAttribute2.setAdditionalProperty("key3", "value3");
        assertFalse(integrationProfileFormatAttribute.equals(integrationProfileAttribute2));
    }

    @Test
    public void testHashCode() {
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("key1", "value1");
        attributes.put("key2", "value2");
        integrationProfileFormatAttribute.setIntegrationProfileFormatAttributeId(1);
        integrationProfileFormatAttribute.setCode("code");
        integrationProfileFormatAttribute.setValue("value");
        integrationProfileFormatAttribute.setCreatedBy("createdBy");
        integrationProfileFormatAttribute.setCreatedDateUtc("createDateUtc");
        integrationProfileFormatAttribute.setLastModifiedBy("lastModifiedBy");
        integrationProfileFormatAttribute.setLastModifiedByDateUtc("lastModifiedDate");
        integrationProfileFormatAttribute.setAdditionalProperties(attributes);
        Integer hashCode = integrationProfileFormatAttribute.hashCode();

        IntegrationProfileFormatAttribute integrationProfileAttribute2 = new IntegrationProfileFormatAttribute();
        integrationProfileAttribute2.setIntegrationProfileFormatAttributeId(1);
        integrationProfileAttribute2.setCode("code");
        integrationProfileAttribute2.setValue("value");
        integrationProfileAttribute2.setCreatedBy("createdBy");
        integrationProfileAttribute2.setCreatedDateUtc("createDateUtc");
        integrationProfileAttribute2.setLastModifiedBy("lastModifiedBy");
        integrationProfileAttribute2.setLastModifiedByDateUtc("lastModifiedDate");
        integrationProfileAttribute2.setAdditionalProperties(attributes);
        Integer hashCode2 = integrationProfileAttribute2.hashCode();
        assertEquals(hashCode, hashCode2);

        integrationProfileAttribute2.setIntegrationProfileFormatAttributeId(2);
        integrationProfileAttribute2.setCode("code2");
        integrationProfileAttribute2.setValue("value2");
        integrationProfileAttribute2.setCreatedBy("createdBy2");
        integrationProfileAttribute2.setCreatedDateUtc("createDateUtc2");
        integrationProfileAttribute2.setLastModifiedBy("lastModifiedBy2");
        integrationProfileAttribute2.setLastModifiedByDateUtc("lastModifiedDate2");
        integrationProfileAttribute2.setAdditionalProperty("key3", "value3");
        hashCode2 = integrationProfileAttribute2.hashCode();
        assertNotEquals(hashCode, hashCode2);
    }
}