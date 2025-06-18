package com.inttra.mercury.booking.networkservices.integrationprofileformat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IntegrationProfileFormatTest {

    private IntegrationProfileFormat integrationProfileFormat;

    @BeforeEach
    void setUp() {
        integrationProfileFormat = new IntegrationProfileFormat();
    }

    @Test
    void testGettersAndSetters() {
        integrationProfileFormat.setIntegrationProfileFormatId(1);
        integrationProfileFormat.setIntegrationProfileId(2);
        integrationProfileFormat.setFormatId(3);
        integrationProfileFormat.setTransformer("Transformer");
        integrationProfileFormat.setActive(true);
        integrationProfileFormat.setCreatedBy("User1");
        integrationProfileFormat.setCreatedDateUtc("2023-01-01T00:00:00Z");
        integrationProfileFormat.setLastModifiedBy("User2");
        integrationProfileFormat.setLastModifiedByDateUtc("2023-01-02T00:00:00Z");

        assertEquals(1, integrationProfileFormat.getIntegrationProfileFormatId());
        assertEquals(2, integrationProfileFormat.getIntegrationProfileId());
        assertEquals(3, integrationProfileFormat.getFormatId());
        assertEquals("Transformer", integrationProfileFormat.getTransformer());
        assertTrue(integrationProfileFormat.isActive());
        assertEquals("User1", integrationProfileFormat.getCreatedBy());
        assertEquals("2023-01-01T00:00:00Z", integrationProfileFormat.getCreatedDateUtc());
        assertEquals("User2", integrationProfileFormat.getLastModifiedBy());
        assertEquals("2023-01-02T00:00:00Z", integrationProfileFormat.getLastModifiedByDateUtc());
    }

    @Test
    void testAdditionalProperties() {
        Map<String, Object> additionalProperties = new HashMap<>();
        additionalProperties.put("key1", "value1");
        additionalProperties.put("key2", 123);

        integrationProfileFormat.setAdditionalProperty("key1", "value1");
        integrationProfileFormat.setAdditionalProperty("key2", 123);

        assertEquals(additionalProperties, integrationProfileFormat.getAdditionalProperties());
        assertEquals("value1", integrationProfileFormat.getAdditionalProperties().get("key1"));
        assertEquals(123, integrationProfileFormat.getAdditionalProperties().get("key2"));
    }

    @Test
    void testIntegrationProfileFormatAttributes() {
        assertNull(integrationProfileFormat.getIntegrationProfileFormatAttributes());
        integrationProfileFormat.setIntegrationProfileFormatAttributes(null);
        assertNull(integrationProfileFormat.getIntegrationProfileFormatAttributes());
    }

    @Test
    void testDefaultValues() {
        assertFalse(integrationProfileFormat.isActive());
        assertNotNull(integrationProfileFormat.getAdditionalProperties());
        assertTrue(integrationProfileFormat.getAdditionalProperties().isEmpty());
    }
}