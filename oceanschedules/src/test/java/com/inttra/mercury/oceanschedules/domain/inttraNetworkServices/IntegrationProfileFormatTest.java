package com.inttra.mercury.oceanschedules.domain.inttraNetworkServices;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

@RunWith(JMockit.class)
public class IntegrationProfileFormatTest {

    private IntegrationProfileFormat integrationProfileFormat;

    @Before
    public void setUp() {
        integrationProfileFormat = new IntegrationProfileFormat();
    }

    @Test
    public void getAdditionalProperties() {
        Map<String, Object> expectedValue = new HashMap<>();
        expectedValue.put("key1", "value1");
        expectedValue.put("key2", "value2");
        integrationProfileFormat.setAdditionalProperties(expectedValue);
        assertEquals(expectedValue, integrationProfileFormat.getAdditionalProperties());
    }

    @Test
    public void setAdditionalProperties() {
        Map<String, Object> expectedValue = new HashMap<>();
        expectedValue.put("key1", "value1");
        expectedValue.put("key2", "value2");
        integrationProfileFormat.setAdditionalProperties(expectedValue);
        Map<String, Object> actualValue =
                Deencapsulation.getField(integrationProfileFormat, "additionalProperties");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void setAdditionalProperty() {
        Map<String, Object> expectedValue = new HashMap<>();
        expectedValue.put("key1", "value1");
        integrationProfileFormat.setAdditionalProperties(expectedValue);
        integrationProfileFormat.setAdditionalProperty("key2","value2");

        Map<String, Object> actualValue =
                Deencapsulation.getField(integrationProfileFormat, "additionalProperties");
        assertEquals(2, actualValue.size());
    }

    @Test
    public void getIntegrationProfileFormatId() {
        Integer expectedValue = 100;
        integrationProfileFormat.setIntegrationProfileFormatId(expectedValue);
        assertEquals(expectedValue, integrationProfileFormat.getIntegrationProfileFormatId());
    }

    @Test
    public void setIntegrationProfileFormatId() {
        Integer expectedValue = 100;
        integrationProfileFormat.setIntegrationProfileFormatId(expectedValue);
        Integer actualValue = Deencapsulation.getField(integrationProfileFormat, "integrationProfileFormatId");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getIntegrationProfileId() {
        Integer expectedValue = 1;
        integrationProfileFormat.setIntegrationProfileId(expectedValue);
        assertEquals(expectedValue, integrationProfileFormat.getIntegrationProfileId());
    }

    @Test
    public void setIntegrationProfileId() {
        Integer expectedValue = 1;
        integrationProfileFormat.setIntegrationProfileId(expectedValue);
        Integer actualValue = Deencapsulation.getField(integrationProfileFormat, "integrationProfileId");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getFormatId() {
        Integer expectedValue = 200;
        integrationProfileFormat.setFormatId(expectedValue);
        assertEquals(expectedValue, integrationProfileFormat.getFormatId());
    }

    @Test
    public void setFormatId() {
        Integer expectedValue = 200;
        integrationProfileFormat.setFormatId(expectedValue);
        Integer actualValue = Deencapsulation.getField(integrationProfileFormat, "formatId");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getTransformer() {
        String expectedValue = "transformer";
        integrationProfileFormat.setTransformer(expectedValue);
        assertEquals(expectedValue, integrationProfileFormat.getTransformer());
    }

    @Test
    public void setTransformer() {
        String expectedValue = "transformer";
        integrationProfileFormat.setTransformer(expectedValue);
        String actualValue = Deencapsulation.getField(integrationProfileFormat, "transformer");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void isActive() {
        boolean expectedValue = false;
        integrationProfileFormat.setActive(expectedValue);
        assertEquals(expectedValue, integrationProfileFormat.isActive());
    }

    @Test
    public void setActive() {
        boolean expectedValue = false;
        integrationProfileFormat.setActive(expectedValue);
        boolean actualValue = Deencapsulation.getField(integrationProfileFormat, "active");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getIntegrationProfileFormatAttributes() {
        List<IntegrationProfileFormatAttribute> expectedValue = new ArrayList<>();
        expectedValue.add(new IntegrationProfileFormatAttribute());
        integrationProfileFormat.setIntegrationProfileFormatAttributes(expectedValue);
        assertEquals(expectedValue, integrationProfileFormat.getIntegrationProfileFormatAttributes());
    }

    @Test
    public void setIntegrationProfileFormatAttributes() {
        List<IntegrationProfileFormatAttribute> expectedValue = new ArrayList<>();
        expectedValue.add(new IntegrationProfileFormatAttribute());
        integrationProfileFormat.setIntegrationProfileFormatAttributes(expectedValue);
        List<IntegrationProfileFormatAttribute> actualValue = Deencapsulation.getField(integrationProfileFormat, "integrationProfileFormatAttributes");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getCreatedBy() {
        String expectedValue = "Created";
        integrationProfileFormat.setCreatedBy(expectedValue);
        assertEquals(expectedValue, integrationProfileFormat.getCreatedBy());
    }

    @Test
    public void setCreatedBy() {
        String expectedValue = "Created";
        integrationProfileFormat.setCreatedBy(expectedValue);
        String actualValue = Deencapsulation.getField(integrationProfileFormat, "createdBy");
        assertEquals(expectedValue, actualValue);
    }


    @Test
    public void getCreatedDateUtc() {
        String expectedValue = "Created";
        integrationProfileFormat.setCreatedDateUtc(expectedValue);
        assertEquals(expectedValue, integrationProfileFormat.getCreatedDateUtc());
    }

    @Test
    public void setCreatedDateUtc() {
        String expectedValue = "Created";
        integrationProfileFormat.setCreatedDateUtc(expectedValue);
        String actualValue = Deencapsulation.getField(integrationProfileFormat, "createdDateUtc");
        assertEquals(expectedValue, actualValue);
    }


    @Test
    public void getLastModifiedBy() {
        String expectedValue = "LastModified";
        integrationProfileFormat.setLastModifiedBy(expectedValue);
        assertEquals(expectedValue, integrationProfileFormat.getLastModifiedBy());
    }

    @Test
    public void setLastModifiedBy() {
        String expectedValue = "LastModified";
        integrationProfileFormat.setLastModifiedBy(expectedValue);
        String actualValue = Deencapsulation.getField(integrationProfileFormat, "lastModifiedBy");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void getLastModifiedByDateUtc() {
        String expectedValue = "LastModified";
        integrationProfileFormat.setLastModifiedByDateUtc(expectedValue);
        assertEquals(expectedValue, integrationProfileFormat.getLastModifiedByDateUtc());
    }

    @Test
    public void setLastModifiedByDateUtc() {
        String expectedValue = "LastModified";
        integrationProfileFormat.setLastModifiedByDateUtc(expectedValue);
        String actualValue = Deencapsulation.getField(integrationProfileFormat, "lastModifiedByDateUtc");
        assertEquals(expectedValue, actualValue);
    }

    @Test
    public void testEquals() {
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("key1", "value1");
        attributes.put("key2", "value2");

        List<IntegrationProfileFormatAttribute> integrationProfileFormatAttributes = new ArrayList<>();
        integrationProfileFormatAttributes.add(new IntegrationProfileFormatAttribute());

        integrationProfileFormat.setIntegrationProfileFormatId(100);
        integrationProfileFormat.setIntegrationProfileId(200);
        integrationProfileFormat.setFormatId(300);
        integrationProfileFormat.setTransformer("t1");
        integrationProfileFormat.setActive(true);
        integrationProfileFormat.setCreatedBy("createdBy");
        integrationProfileFormat.setCreatedDateUtc("createDateUtc");
        integrationProfileFormat.setLastModifiedBy("lastModifiedBy");
        integrationProfileFormat.setLastModifiedByDateUtc("lastModifiedDate");
        integrationProfileFormat.setIntegrationProfileFormatAttributes(integrationProfileFormatAttributes);
        integrationProfileFormat.setAdditionalProperties(attributes);

        IntegrationProfileFormat integrationProfileFormat2 = new IntegrationProfileFormat();
        integrationProfileFormat2.setIntegrationProfileFormatId(100);
        integrationProfileFormat2.setIntegrationProfileId(200);
        integrationProfileFormat2.setFormatId(300);
        integrationProfileFormat2.setTransformer("t1");
        integrationProfileFormat2.setActive(true);
        integrationProfileFormat2.setCreatedBy("createdBy");
        integrationProfileFormat2.setCreatedDateUtc("createDateUtc");
        integrationProfileFormat2.setLastModifiedBy("lastModifiedBy");
        integrationProfileFormat2.setLastModifiedByDateUtc("lastModifiedDate");
        integrationProfileFormat2.setIntegrationProfileFormatAttributes(integrationProfileFormatAttributes);
        integrationProfileFormat2.setAdditionalProperties(attributes);

        assertTrue(integrationProfileFormat.equals(integrationProfileFormat2));

        integrationProfileFormatAttributes.add(new IntegrationProfileFormatAttribute());
        attributes.put("key3", "value3");
        integrationProfileFormat2.setIntegrationProfileFormatId(102);
        integrationProfileFormat2.setIntegrationProfileId(202);
        integrationProfileFormat2.setFormatId(302);
        integrationProfileFormat2.setTransformer("t2");
        integrationProfileFormat2.setActive(false);
        integrationProfileFormat2.setCreatedBy("createdBy2");
        integrationProfileFormat2.setCreatedDateUtc("createDateUtc2");
        integrationProfileFormat2.setLastModifiedBy("lastModifiedBy2");
        integrationProfileFormat2.setLastModifiedByDateUtc("lastModifiedDate2");
        integrationProfileFormat2.setIntegrationProfileFormatAttributes(integrationProfileFormatAttributes);
        integrationProfileFormat2.setAdditionalProperties(attributes);
        assertFalse(integrationProfileFormat.equals(integrationProfileFormat2));
    }

    @Test
    public void testHashCode() {
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("key1", "value1");
        attributes.put("key2", "value2");

        List<IntegrationProfileFormatAttribute> integrationProfileFormatAttributes = new ArrayList<>();
        integrationProfileFormatAttributes.add(new IntegrationProfileFormatAttribute());

        integrationProfileFormat.setIntegrationProfileFormatId(100);
        integrationProfileFormat.setIntegrationProfileId(200);
        integrationProfileFormat.setFormatId(300);
        integrationProfileFormat.setTransformer("t1");
        integrationProfileFormat.setActive(true);
        integrationProfileFormat.setCreatedBy("createdBy");
        integrationProfileFormat.setCreatedDateUtc("createDateUtc");
        integrationProfileFormat.setLastModifiedBy("lastModifiedBy");
        integrationProfileFormat.setLastModifiedByDateUtc("lastModifiedDate");
        integrationProfileFormat.setIntegrationProfileFormatAttributes(integrationProfileFormatAttributes);
        integrationProfileFormat.setAdditionalProperties(attributes);
        Integer hashCode = integrationProfileFormat.hashCode();

        IntegrationProfileFormat integrationProfileFormat2 = new IntegrationProfileFormat();
        integrationProfileFormat2.setIntegrationProfileFormatId(100);
        integrationProfileFormat2.setIntegrationProfileId(200);
        integrationProfileFormat2.setFormatId(300);
        integrationProfileFormat2.setTransformer("t1");
        integrationProfileFormat2.setActive(true);
        integrationProfileFormat2.setCreatedBy("createdBy");
        integrationProfileFormat2.setCreatedDateUtc("createDateUtc");
        integrationProfileFormat2.setLastModifiedBy("lastModifiedBy");
        integrationProfileFormat2.setLastModifiedByDateUtc("lastModifiedDate");
        integrationProfileFormat2.setIntegrationProfileFormatAttributes(integrationProfileFormatAttributes);
        integrationProfileFormat2.setAdditionalProperties(attributes);
        Integer hashCode2 = integrationProfileFormat2.hashCode();
        assertEquals(hashCode, hashCode2);

        integrationProfileFormatAttributes.add(new IntegrationProfileFormatAttribute());
        attributes.put("key3", "value3");
        integrationProfileFormat2.setIntegrationProfileFormatId(102);
        integrationProfileFormat2.setIntegrationProfileId(202);
        integrationProfileFormat2.setFormatId(302);
        integrationProfileFormat2.setTransformer("t2");
        integrationProfileFormat2.setActive(false);
        integrationProfileFormat2.setCreatedBy("createdBy2");
        integrationProfileFormat2.setCreatedDateUtc("createDateUtc2");
        integrationProfileFormat2.setLastModifiedBy("lastModifiedBy2");
        integrationProfileFormat2.setLastModifiedByDateUtc("lastModifiedDate2");
        integrationProfileFormat2.setIntegrationProfileFormatAttributes(integrationProfileFormatAttributes);
        integrationProfileFormat2.setAdditionalProperties(attributes);
        hashCode2 = integrationProfileFormat2.hashCode();
        assertNotEquals(hashCode, hashCode2);
    }
}