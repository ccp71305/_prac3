package com.inttra.mercury.booking.networkservices.integrationprofileformat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IntegrationProfileFormatAttributeTest {

    private IntegrationProfileFormatAttribute attribute;

    @BeforeEach
    void setUp() {
        attribute = new IntegrationProfileFormatAttribute();
    }

    @Test
    void testGettersAndSetters() {
        attribute.setIntegrationProfileFormatAttributeId(1);
        attribute.setCode("CODE123");
        attribute.setValue("Value123");
        attribute.setCreatedBy("User1");
        attribute.setCreatedDateUtc("2023-01-01T00:00:00Z");
        attribute.setLastModifiedBy("User2");
        attribute.setLastModifiedByDateUtc("2023-01-02T00:00:00Z");

        assertEquals(1, attribute.getIntegrationProfileFormatAttributeId());
        assertEquals("CODE123", attribute.getCode());
        assertEquals("Value123", attribute.getValue());
        assertEquals("User1", attribute.getCreatedBy());
        assertEquals("2023-01-01T00:00:00Z", attribute.getCreatedDateUtc());
        assertEquals("User2", attribute.getLastModifiedBy());
        assertEquals("2023-01-02T00:00:00Z", attribute.getLastModifiedByDateUtc());
    }

    @Test
    void testAdditionalProperties() {
        Map<String, Object> additionalProperties = new HashMap<>();
        additionalProperties.put("key1", "value1");
        additionalProperties.put("key2", 123);

        attribute.setAdditionalProperty("key1", "value1");
        attribute.setAdditionalProperty("key2", 123);

        assertEquals(additionalProperties, attribute.getAdditionalProperties());
        assertEquals("value1", attribute.getAdditionalProperties().get("key1"));
        assertEquals(123, attribute.getAdditionalProperties().get("key2"));
    }

    @Test
    void testDefaultValues() {
        assertNotNull(attribute.getAdditionalProperties());
        assertTrue(attribute.getAdditionalProperties().isEmpty());
    }
}