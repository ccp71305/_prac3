package com.inttra.mercury.booking.networkservices.integrationprofile;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IntegrationProfileAttributeTest {

    @Test
    void testNoArgsConstructorAndSetters() {
        IntegrationProfileAttribute attr = new IntegrationProfileAttribute();
        attr.setIntegrationProfileAttributeId(10);
        attr.setCode("CODE");
        attr.setValue("VAL");
        attr.setCreatedBy("creator");
        attr.setCreatedDateUtc("2024-01-01T00:00:00Z");
        attr.setLastModifiedBy("modifier");
        attr.setLastModifiedByDateUtc("2024-01-02T00:00:00Z");

        assertEquals(10, attr.getIntegrationProfileAttributeId());
        assertEquals("CODE", attr.getCode());
        assertEquals("VAL", attr.getValue());
        assertEquals("creator", attr.getCreatedBy());
        assertEquals("2024-01-01T00:00:00Z", attr.getCreatedDateUtc());
        assertEquals("modifier", attr.getLastModifiedBy());
        assertEquals("2024-01-02T00:00:00Z", attr.getLastModifiedByDateUtc());
    }

    @Test
    void testAdditionalProperties() {
        IntegrationProfileAttribute attr = new IntegrationProfileAttribute();
        assertTrue(attr.getAdditionalProperties().isEmpty());
        attr.setAdditionalProperty("foo", 123);
        assertEquals(123, attr.getAdditionalProperties().get("foo"));

        Map<String, Object> map = new HashMap<>();
        map.put("bar", "baz");
        attr.getAdditionalProperties().putAll(map);
        assertEquals("baz", attr.getAdditionalProperties().get("bar"));
    }

    @Test
    void testEqualsAndHashCode() {
        IntegrationProfileAttribute a1 = new IntegrationProfileAttribute();
        a1.setIntegrationProfileAttributeId(1);
        IntegrationProfileAttribute a2 = new IntegrationProfileAttribute();
        a2.setIntegrationProfileAttributeId(1);
        assertEquals(a1, a2);
        assertEquals(a1.hashCode(), a2.hashCode());
    }

    @Test
    void testToString() {
        IntegrationProfileAttribute attr = new IntegrationProfileAttribute();
        attr.setCode("C");
        String str = attr.toString();
        assertTrue(str.contains("C"));
    }
}