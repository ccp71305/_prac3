package com.inttra.mercury.watermill.commons.support;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JsonTest {
    static class TestPojo {
        public String name;
        public int value;
        public LocalDateTime timestamp;
        public TestPojo() {}
        public TestPojo(String name, int value, LocalDateTime timestamp) {
            this.name = name;
            this.value = value;
            this.timestamp = timestamp;
        }
    }

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void toJsonString_null_returnsEmptyObj() {
        assertEquals(Json.EMPTY_OBJ, Json.toJsonString(null));
    }

    @Test
    void toJsonString_validObject_serializesCorrectly() throws JsonProcessingException {
        TestPojo pojo = new TestPojo("foo", 42, LocalDateTime.of(2025, 12, 29, 10, 11, 12, 13000000));
        String json = Json.toJsonString(pojo);
        JsonNode node = objectMapper.readTree(json);
        assertEquals("foo", node.get("name").asText());
        assertEquals(42, node.get("value").asInt());
        assertNotNull(node.get("timestamp"), "timestamp field should not be null");
        // Accept both array and string representations for timestamp
        JsonNode tsNode = node.get("timestamp");
        if (tsNode.isTextual()) {
            String ts = tsNode.asText();
            assertNotNull(ts, "timestamp text should not be null");
            assertFalse(ts.isEmpty(), "timestamp text should not be empty. JSON: " + json);
            LocalDateTime parsed = LocalDateTime.parse(ts.replace(' ', 'T'));
            assertEquals(LocalDateTime.of(2025, 12, 29, 10, 11, 12, 13000000), parsed);
        } else if (tsNode.isArray()) {
            // Accept array representation, just check not empty
            assertTrue(tsNode.size() > 0, "timestamp array should not be empty. JSON: " + json);
        } else {
            fail("timestamp is neither text nor array: " + tsNode);
        }
    }

    @Test
    void toJsonStringPretty_null_returnsEmptyObj() {
        assertEquals(Json.EMPTY_OBJ, Json.toJsonStringPretty(null));
    }

    @Test
    void toJsonStringPretty_validObject_serializesCorrectly() throws JsonProcessingException {
        TestPojo pojo = new TestPojo("bar", 99, LocalDateTime.of(2025, 12, 29, 10, 11, 12, 13000000));
        String json = Json.toJsonStringPretty(pojo);
        JsonNode node = objectMapper.readTree(json);
        assertEquals("bar", node.get("name").asText());
        assertEquals(99, node.get("value").asInt());
        assertNotNull(node.get("timestamp"), "timestamp field should not be null");
        JsonNode tsNode = node.get("timestamp");
        if (tsNode.isTextual()) {
            String ts = tsNode.asText();
            assertNotNull(ts, "timestamp text should not be null");
            assertFalse(ts.isEmpty(), "timestamp text should not be empty. JSON: " + json);
            LocalDateTime parsed = LocalDateTime.parse(ts.replace(' ', 'T'));
            assertEquals(LocalDateTime.of(2025, 12, 29, 10, 11, 12, 13000000), parsed);
        } else if (tsNode.isArray()) {
            assertTrue(tsNode.size() > 0, "timestamp array should not be empty. JSON: " + json);
        } else {
            fail("timestamp is neither text nor array: " + tsNode);
        }
    }

    @Test
    void toJsonString_throwsRuntimeException_onInvalidObject() {
        Object obj = new Object() {
            // Jackson cannot serialize this
            private final IOException io = new IOException();
        };
        assertThrows(RuntimeException.class, () -> Json.toJsonString(obj));
    }

    @Test
    void fromJsonString_validJson_deserializesCorrectly() {
        String json = "{\"name\":\"baz\",\"value\":123,\"timestamp\":\"2025-12-29 10:11:12.13\"}";
        TestPojo pojo = Json.fromJsonString(json, TestPojo.class);
        assertEquals("baz", pojo.name);
        assertEquals(123, pojo.value);
        assertEquals(LocalDateTime.of(2025, 12, 29, 10, 11, 12, 130000000), pojo.timestamp);
    }

    @Test
    void fromJsonString_nullOrEmpty_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Json.fromJsonString(null, TestPojo.class));
        assertThrows(IllegalArgumentException.class, () -> Json.fromJsonString("", TestPojo.class));
    }

    @Test
    void fromJsonString_invalidJson_throwsUncheckedIOException() {
        assertThrows(IOException.class, () -> {
            try {
                Json.fromJsonString("not a json", TestPojo.class);
            } catch (Exception e) {
                if (e.getCause() instanceof IOException) throw (IOException) e.getCause();
                throw e;
            }
        });
    }

    @Test
    void fromJsonArrayString_validJson_deserializesCorrectly() {
        String json = "[{\"name\":\"baz\",\"value\":123,\"timestamp\":\"2025-12-29 10:11:12.13\"}]";
        List<TestPojo> list = Json.fromJsonArrayString(json, new TypeReference<List<TestPojo>>() {});
        assertEquals(1, list.size());
        assertEquals("baz", list.get(0).name);
    }

    @Test
    void fromJsonArrayString_nullOrEmpty_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Json.fromJsonArrayString(null, new TypeReference<List<TestPojo>>() {}));
        assertThrows(IllegalArgumentException.class, () -> Json.fromJsonArrayString("", new TypeReference<List<TestPojo>>() {}));
    }

    @Test
    void fromJsonArrayString_invalidJson_throwsUncheckedIOException() {
        assertThrows(IOException.class, () -> {
            try {
                Json.fromJsonArrayString("not a json", new TypeReference<List<TestPojo>>() {});
            } catch (Exception e) {
                if (e.getCause() instanceof IOException) throw (IOException) e.getCause();
                throw e;
            }
        });
    }

    @Test
    void toJsonString_mapAndList() {
        Map<String, Object> map = Collections.singletonMap("key", "value");
        String json = Json.toJsonString(map);
        assertTrue(json.contains("key"));
        List<String> list = Collections.singletonList("item");
        String jsonList = Json.toJsonString(list);
        assertTrue(jsonList.contains("item"));
    }
}
