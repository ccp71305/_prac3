package com.inttra.mercury.oceanschedules.domain.inttraNetworkServices;

import mockit.Deencapsulation;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

@RunWith(JMockit.class)
public class IntegrationProfileAttributeTest {

    private IntegrationProfileAttribute integrationProfileAttribute;
    @Before
    public void setUp()  {
        integrationProfileAttribute = new IntegrationProfileAttribute();
    }
    @Test
    public void getAdditionalProperties() {
        Map<String, Object> expectedValue = new HashMap<>();
        expectedValue.put("key1", "value1");
        expectedValue.put("key2", "value2");
        integrationProfileAttribute.setAdditionalProperties(expectedValue);
        assertEquals(expectedValue, integrationProfileAttribute.getAdditionalProperties());
    }

    @Test
    public void setAdditionalProperties() {
        Map<String, Object> expectedValue = new HashMap<>();
        expectedValue.put("key1", "value1");
        expectedValue.put("key2", "value2");
        integrationProfileAttribute.setAdditionalProperties(expectedValue);
        Map<String, Object> actualValue =
                Deencapsulation.getField(integrationProfileAttribute, "additionalProperties");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void setAdditionalProperty() {
        Map<String, Object> expectedValue = new HashMap<>();
        expectedValue.put("key1", "value1");
        integrationProfileAttribute.setAdditionalProperties(expectedValue);
        integrationProfileAttribute.setAdditionalProperty("key2","value2");
        Map<String, Object> actualValue =
                Deencapsulation.getField(integrationProfileAttribute, "additionalProperties");
        assertEquals(2, actualValue.size());
    }

    @Test
    public void getCode() {
        String expectedValue = "Code";
        integrationProfileAttribute.setCode(expectedValue);
        assertEquals(expectedValue, integrationProfileAttribute.getCode());
    }

    @Test
    public void setCode() {
        String expectedValue = "Code";
        integrationProfileAttribute.setCode(expectedValue);
        String actualValue = Deencapsulation.getField(integrationProfileAttribute, "code");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getValue() {
        String expectedValue = "Value";
        integrationProfileAttribute.setValue(expectedValue);
        assertEquals(expectedValue, integrationProfileAttribute.getValue());
    }

    @Test
    public void setValue() {
        String expectedValue = "Value";
        integrationProfileAttribute.setValue(expectedValue);
        String actualValue = Deencapsulation.getField(integrationProfileAttribute, "value");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getCreatedBy() {
        String expectedValue = "Created";
        integrationProfileAttribute.setCreatedBy(expectedValue);
        assertEquals(expectedValue, integrationProfileAttribute.getCreatedBy());
    }

    @Test
    public void setCreatedBy() {
        String expectedValue = "Created";
        integrationProfileAttribute.setCreatedBy(expectedValue);
        String actualValue = Deencapsulation.getField(integrationProfileAttribute, "createdBy");
        assertEquals(expectedValue, actualValue);
    }


    @Test
    public void getCreatedDateUtc() {
        String expectedValue = "Created";
        integrationProfileAttribute.setCreatedDateUtc(expectedValue);
        assertEquals(expectedValue, integrationProfileAttribute.getCreatedDateUtc());
    }

    @Test
    public void setCreatedDateUtc() {
        String expectedValue = "Created";
        integrationProfileAttribute.setCreatedDateUtc(expectedValue);
        String actualValue = Deencapsulation.getField(integrationProfileAttribute, "createdDateUtc");
        assertEquals(expectedValue, actualValue);
    }


    @Test
    public void getLastModifiedBy() {
        String expectedValue = "LastModified";
        integrationProfileAttribute.setLastModifiedBy(expectedValue);
        assertEquals(expectedValue, integrationProfileAttribute.getLastModifiedBy());
    }

    @Test
    public void setLastModifiedBy() {
        String expectedValue = "LastModified";
        integrationProfileAttribute.setLastModifiedBy(expectedValue);
        String actualValue = Deencapsulation.getField(integrationProfileAttribute, "lastModifiedBy");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getLastModifiedByDateUtc() {
        String expectedValue = "LastModified";
        integrationProfileAttribute.setLastModifiedByDateUtc(expectedValue);
        assertEquals(expectedValue, integrationProfileAttribute.getLastModifiedByDateUtc());
    }

    @Test
    public void setLastModifiedByDateUtc() {
        String expectedValue = "LastModified";
        integrationProfileAttribute.setLastModifiedByDateUtc(expectedValue);
        String actualValue = Deencapsulation.getField(integrationProfileAttribute, "lastModifiedByDateUtc");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void testEquals() {
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("key1", "value1");
        attributes.put("key2", "value2");
        integrationProfileAttribute.setIntegrationProfileAttributeId(1);
        integrationProfileAttribute.setCode("code");
        integrationProfileAttribute.setValue("value");
        integrationProfileAttribute.setCreatedBy("createdBy");
        integrationProfileAttribute.setCreatedDateUtc("createDateUtc");
        integrationProfileAttribute.setLastModifiedBy("lastModifiedBy");
        integrationProfileAttribute.setLastModifiedByDateUtc("lastModifiedDate");
        integrationProfileAttribute.setAdditionalProperties(attributes);

        IntegrationProfileAttribute integrationProfileAttribute2 = new IntegrationProfileAttribute();
        integrationProfileAttribute2.setIntegrationProfileAttributeId(1);
        integrationProfileAttribute2.setCode("code");
        integrationProfileAttribute2.setValue("value");
        integrationProfileAttribute2.setCreatedBy("createdBy");
        integrationProfileAttribute2.setCreatedDateUtc("createDateUtc");
        integrationProfileAttribute2.setLastModifiedBy("lastModifiedBy");
        integrationProfileAttribute2.setLastModifiedByDateUtc("lastModifiedDate");
        integrationProfileAttribute2.setAdditionalProperties(attributes);
        assertTrue(integrationProfileAttribute.equals(integrationProfileAttribute2));

        integrationProfileAttribute2.setIntegrationProfileAttributeId(2);
        integrationProfileAttribute2.setCode("code2");
        integrationProfileAttribute2.setValue("value2");
        integrationProfileAttribute2.setCreatedBy("createdBy2");
        integrationProfileAttribute2.setCreatedDateUtc("createDateUtc2");
        integrationProfileAttribute2.setLastModifiedBy("lastModifiedBy2");
        integrationProfileAttribute2.setLastModifiedByDateUtc("lastModifiedDate2");
        integrationProfileAttribute2.setAdditionalProperty("key3", "value3");
        assertFalse(integrationProfileAttribute.equals(integrationProfileAttribute2));
    }

    @Test
    public void testHashCode() {
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("key1", "value1");
        attributes.put("key2", "value2");
        integrationProfileAttribute.setIntegrationProfileAttributeId(1);
        integrationProfileAttribute.setCode("code");
        integrationProfileAttribute.setValue("value");
        integrationProfileAttribute.setCreatedBy("createdBy");
        integrationProfileAttribute.setCreatedDateUtc("createDateUtc");
        integrationProfileAttribute.setLastModifiedBy("lastModifiedBy");
        integrationProfileAttribute.setLastModifiedByDateUtc("lastModifiedDate");
        integrationProfileAttribute.setAdditionalProperties(attributes);
        Integer hashCode = integrationProfileAttribute.hashCode();

        IntegrationProfileAttribute integrationProfileAttribute2 = new IntegrationProfileAttribute();
        integrationProfileAttribute2.setIntegrationProfileAttributeId(1);
        integrationProfileAttribute2.setCode("code");
        integrationProfileAttribute2.setValue("value");
        integrationProfileAttribute2.setCreatedBy("createdBy");
        integrationProfileAttribute2.setCreatedDateUtc("createDateUtc");
        integrationProfileAttribute2.setLastModifiedBy("lastModifiedBy");
        integrationProfileAttribute2.setLastModifiedByDateUtc("lastModifiedDate");
        integrationProfileAttribute2.setAdditionalProperties(attributes);
        Integer hashCode2 = integrationProfileAttribute2.hashCode();
        assertEquals(hashCode, hashCode2);

        integrationProfileAttribute2.setIntegrationProfileAttributeId(2);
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