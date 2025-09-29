package com.inttra.mercury.booking.bridge.util;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.type.TypeReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Json Utility Tests")
class JsonTest {

    @Nested
    @DisplayName("toJsonString")
    class ToJsonStringTests {
        @Test
        void returnsEmptyObjectForNull() {
            assertEquals(Json.EMPTY_OBJ, Json.toJsonString(null));
        }

        @Test
        void serializesSimpleObject() {
            Map<String, String> map = Collections.singletonMap("key", "value");
            assertEquals("{\"key\":\"value\"}", Json.toJsonString(map));
        }

        @Test
        void serializesComplexObject() {
            TestPojo pojo = new TestPojo("test", 123);
            String result = Json.toJsonString(pojo);
            assertTrue(result.contains("\"name\":\"test\""));
            assertTrue(result.contains("\"value\":123"));
        }

        @Test
        void throwsRuntimeExceptionOnJsonProcessingException() {
            Object circularRef = new Object() {
                @SuppressWarnings("unused")
                public Object getSelf() {
                    return this;
                }
            };
            assertThrows(RuntimeException.class, () -> Json.toJsonString(circularRef));
        }
    }

    @Nested
    @DisplayName("toJsonStringPretty")
    class ToJsonStringPrettyTests {
        @Test
        void returnsEmptyObjectForNull() {
            assertEquals(Json.EMPTY_OBJ, Json.toJsonStringPretty(null));
        }

        @Test
        void serializesSimpleObjectPretty() {
            Map<String, String> map = Collections.singletonMap("key", "value");
            String pretty = Json.toJsonStringPretty(map);
            assertTrue(pretty.contains("\"key\""));
            assertTrue(pretty.contains("\"value\""));
            assertTrue(pretty.contains("\n"));
        }

        @Test
        void throwsRuntimeExceptionOnJsonProcessingException() {
            Object circularRef = new Object() {
                @SuppressWarnings("unused")
                public Object getSelf() {
                    return this;
                }
            };
            assertThrows(RuntimeException.class, () -> Json.toJsonStringPretty(circularRef));
        }
    }

    @Nested
    @DisplayName("fromJsonString")
    class FromJsonStringTests {
        @Test
        void deserializesValidJson() {
            String json = "{\"name\":\"test\",\"value\":123}";
            TestPojo result = Json.fromJsonString(json, TestPojo.class);
            assertEquals("test", result.getName());
            assertEquals(123, result.getValue());
        }

        @Test
        void throwsIllegalArgumentExceptionForNull() {
            assertThrows(IllegalArgumentException.class, () -> Json.fromJsonString(null, Map.class));
        }

        @Test
        void throwsIllegalArgumentExceptionForEmpty() {
            assertThrows(IllegalArgumentException.class, () -> Json.fromJsonString("", Map.class));
        }

        @Test
        void throwsUncheckedIOExceptionOnInvalidJson() {
            assertThrows(UncheckedIOException.class, () -> Json.fromJsonString("{invalid json}", Map.class));
        }

        @Test
        void deserializesWithUnknownProperties() {
            String json = "{\"name\":\"test\",\"value\":123,\"unknown\":\"ignored\"}";
            TestPojo result = Json.fromJsonString(json, TestPojo.class);
            assertEquals("test", result.getName());
            assertEquals(123, result.getValue());
        }
    }

    @Nested
    @DisplayName("fromJsonArrayString")
    class FromJsonArrayStringTests {
        @Test
        void deserializesValidJsonArray() {
            String json = "[{\"name\":\"test1\",\"value\":1},{\"name\":\"test2\",\"value\":2}]";
            TypeReference<List<TestPojo>> type = new TypeReference<List<TestPojo>>() {};
            List<TestPojo> result = Json.fromJsonArrayString(json, type);
            assertEquals(2, result.size());
            assertEquals("test1", result.get(0).getName());
            assertEquals("test2", result.get(1).getName());
        }

        @Test
        void throwsIllegalArgumentExceptionForNull() {
            TypeReference<List<TestPojo>> type = new TypeReference<List<TestPojo>>() {};
            assertThrows(IllegalArgumentException.class, () -> Json.fromJsonArrayString(null, type));
        }

        @Test
        void throwsIllegalArgumentExceptionForEmpty() {
            TypeReference<List<TestPojo>> type = new TypeReference<List<TestPojo>>() {};
            assertThrows(IllegalArgumentException.class, () -> Json.fromJsonArrayString("", type));
        }

        @Test
        void throwsUncheckedIOExceptionOnInvalidJson() {
            TypeReference<List<TestPojo>> type = new TypeReference<List<TestPojo>>() {};
            assertThrows(UncheckedIOException.class, () -> Json.fromJsonArrayString("[invalid]", type));
        }
    }

    @Nested
    @DisplayName("LocalDateTime handling")
    class LocalDateTimeTests {
        @Test
        void deserializesLocalDateTime() {
            String json = "{\"date\":\"2023-01-02 03:04:05.06\"}";
            DateWrapper result = Json.fromJsonString(json, DateWrapper.class);
            LocalDateTime dateTime = result.getDate();
            assertEquals(2023, dateTime.getYear());
            assertEquals(1, dateTime.getMonthValue());
            assertEquals(2, dateTime.getDayOfMonth());
        }
    }

    @Test
    void constantsHaveExpectedValues() {
        assertEquals("yyyy-MM-dd HH:mm:ss.SS", Json.DEFAULT_DATE_TIME_PATTERN);
        assertEquals("{}", Json.EMPTY_OBJ);
        assertNotNull(Json.DATE_FORMATTER);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class TestPojo {
        private String name;
        private int value;

        public TestPojo() {}

        public TestPojo(String name, int value) {
            this.name = name;
            this.value = value;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public int getValue() { return value; }
        public void setValue(int value) { this.value = value; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class DateWrapper {
        private LocalDateTime date;

        public DateWrapper() {}

        public DateWrapper(LocalDateTime date) {
            this.date = date;
        }

        public LocalDateTime getDate() { return date; }
        public void setDate(LocalDateTime date) { this.date = date; }
    }
}
