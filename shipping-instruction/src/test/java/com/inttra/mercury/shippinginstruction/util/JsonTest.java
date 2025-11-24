package com.inttra.mercury.shippinginstruction.util;

import com.fasterxml.jackson.core.type.TypeReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link Json} utility covering serialization and deserialization
 * paths.
 */
class JsonTest {

    /** Simple record used for JSON round-trip tests. */
    record Dummy(int id, String name) {
    }

    @Test
    @DisplayName("toJsonString returns '{}' for null input")
    void testToJsonStringNullReturnsEmptyObj() {
        assertEquals(Json.EMPTY_OBJ, Json.toJsonString(null));
    }

    @Test
    @DisplayName("toJsonStringPretty returns '{}' for null input")
    void testToJsonStringPrettyNullReturnsEmptyObj() {
        assertEquals(Json.EMPTY_OBJ, Json.toJsonStringPretty(null));
    }

    @Test
    @DisplayName("toJsonString serializes non-null object")
    void testToJsonStringSimpleObject() {
        String json = Json.toJsonString(new Dummy(7, "Alpha"));
        assertTrue(json.contains("\"id\":7"));
        assertTrue(json.contains("\"name\":\"Alpha\""));
    }

    @Test
    @DisplayName("fromJsonString deserializes valid JSON")
    void testFromJsonStringValid() {
        Dummy d = Json.fromJsonString("{\"id\":3,\"name\":\"Beta\"}", Dummy.class);
        assertEquals(3, d.id());
        assertEquals("Beta", d.name());
    }

    @Test
    @DisplayName("fromJsonString throws on empty input")
    void testFromJsonStringEmptyThrows() {
        assertThrows(IllegalArgumentException.class, () -> Json.fromJsonString("", Dummy.class));
    }

    @Test
    @DisplayName("fromJsonArrayString deserializes valid JSON array")
    void testFromJsonArrayStringValid() {
        List<Dummy> list = Json.fromJsonArrayString("[{\"id\":1,\"name\":\"One\"},{\"id\":2,\"name\":\"Two\"}]",
                new TypeReference<List<Dummy>>() {
                });
        assertEquals(2, list.size());
        assertEquals("Two", list.get(1).name());
    }

    @Test
    @DisplayName("fromJsonArrayString throws on empty input")
    void testFromJsonArrayStringEmptyThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> Json.fromJsonArrayString("", new TypeReference<List<Dummy>>() {
                }));
    }
}
