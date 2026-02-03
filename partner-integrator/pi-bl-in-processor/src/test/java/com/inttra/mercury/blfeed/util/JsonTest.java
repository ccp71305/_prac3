package com.inttra.mercury.blfeed.util;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.core.type.TypeReference;
import org.junit.jupiter.api.Test;

import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JsonTest {

    // Test POJO for serialization/deserialization
    static class TestObject {
        private String name;
        private int value;

        public TestObject() {
        }

        public TestObject(String name, int value) {
            this.name = name;
            this.value = value;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            TestObject that = (TestObject) o;
            return value == that.value && Objects.equals(name, that.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, value);
        }
    }

    // Test POJO with LocalDateTime
    static class TestObjectWithDateTime {
        private String name;
        
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss.SS")
        private LocalDateTime timestamp;

        public TestObjectWithDateTime() {
        }

        public TestObjectWithDateTime(String name, LocalDateTime timestamp) {
            this.name = name;
            this.timestamp = timestamp;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public LocalDateTime getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            TestObjectWithDateTime that = (TestObjectWithDateTime) o;
            return Objects.equals(name, that.name) && Objects.equals(timestamp, that.timestamp);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, timestamp);
        }
    }

    @Test
    void testToJsonString_withNullObject_shouldReturnEmptyObject() {
        // When
        String result = Json.toJsonString(null);

        // Then
        assertThat(result).isEqualTo("{}");
    }

    @Test
    void testToJsonString_withValidObject_shouldReturnJsonString() {
        // Given
        TestObject obj = new TestObject("test", 123);

        // When
        String result = Json.toJsonString(obj);

        // Then
        assertThat(result).contains("\"name\":\"test\"");
        assertThat(result).contains("\"value\":123");
    }

    @Test
    void testToJsonString_withEmptyObject_shouldReturnEmptyJsonObject() {
        // Given
        TestObject obj = new TestObject();

        // When
        String result = Json.toJsonString(obj);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).contains("\"name\":null");
        assertThat(result).contains("\"value\":0");
    }

    @Test
    void testToJsonStringPretty_withNullObject_shouldReturnEmptyObject() {
        // When
        String result = Json.toJsonStringPretty(null);

        // Then
        assertThat(result).isEqualTo("{}");
    }

    @Test
    void testToJsonStringPretty_withValidObject_shouldReturnPrettyJsonString() {
        // Given
        TestObject obj = new TestObject("test", 456);

        // When
        String result = Json.toJsonStringPretty(obj);

        // Then
        assertThat(result).contains("\"name\" : \"test\"");
        assertThat(result).contains("\"value\" : 456");
        assertThat(result).contains("\n"); // Should have newlines for pretty printing
    }

    @Test
    void testToJsonStringPretty_shouldFormatWithIndentation() {
        // Given
        TestObject obj = new TestObject("pretty", 789);

        // When
        String result = Json.toJsonStringPretty(obj);

        // Then
        assertThat(result).contains("\"name\" : \"pretty\"");
        assertThat(result).contains("\"value\" : 789");
    }

    @Test
    void testFromJsonString_withNullString_shouldThrowIllegalArgumentException() {
        // When/Then
        assertThatThrownBy(() -> Json.fromJsonString(null, TestObject.class))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Empty JSON content not allowed");
    }

    @Test
    void testFromJsonString_withEmptyString_shouldThrowIllegalArgumentException() {
        // When/Then
        assertThatThrownBy(() -> Json.fromJsonString("", TestObject.class))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Empty JSON content not allowed");
    }

    @Test
    void testFromJsonString_withValidJson_shouldReturnObject() {
        // Given
        String json = "{\"name\":\"test\",\"value\":123}";

        // When
        TestObject result = Json.fromJsonString(json, TestObject.class);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("test");
        assertThat(result.getValue()).isEqualTo(123);
    }

    @Test
    void testFromJsonString_withInvalidJson_shouldThrowUncheckedIOException() {
        // Given
        String invalidJson = "{invalid json}";

        // When/Then
        assertThatThrownBy(() -> Json.fromJsonString(invalidJson, TestObject.class))
                .isInstanceOf(UncheckedIOException.class);
    }

    @Test
    void testFromJsonArrayString_withNullString_shouldThrowIllegalArgumentException() {
        // When/Then
        assertThatThrownBy(() -> Json.fromJsonArrayString(null, new TypeReference<List<TestObject>>() {}))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Empty JSON content not allowed");
    }

    @Test
    void testFromJsonArrayString_withEmptyString_shouldThrowIllegalArgumentException() {
        // When/Then
        assertThatThrownBy(() -> Json.fromJsonArrayString("", new TypeReference<List<TestObject>>() {}))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Empty JSON content not allowed");
    }

    @Test
    void testFromJsonArrayString_withValidJsonArray_shouldReturnList() {
        // Given
        String jsonArray = "[{\"name\":\"test1\",\"value\":123},{\"name\":\"test2\",\"value\":456}]";

        // When
        List<TestObject> result = Json.fromJsonArrayString(jsonArray, new TypeReference<List<TestObject>>() {});

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("test1");
        assertThat(result.get(0).getValue()).isEqualTo(123);
        assertThat(result.get(1).getName()).isEqualTo("test2");
        assertThat(result.get(1).getValue()).isEqualTo(456);
    }

    @Test
    void testFromJsonArrayString_withEmptyArray_shouldReturnEmptyList() {
        // Given
        String emptyArray = "[]";

        // When
        List<TestObject> result = Json.fromJsonArrayString(emptyArray, new TypeReference<List<TestObject>>() {});

        // Then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    @Test
    void testRoundTrip_toJsonStringAndFromJsonString_shouldPreserveData() {
        // Given
        TestObject original = new TestObject("roundtrip", 999);

        // When
        String json = Json.toJsonString(original);
        TestObject deserialized = Json.fromJsonString(json, TestObject.class);

        // Then
        assertThat(deserialized).isEqualTo(original);
    }

    @Test
    void testRoundTrip_arrayToJsonAndFromJson_shouldPreserveData() {
        // Given
        List<TestObject> originalList = Arrays.asList(
                new TestObject("item1", 100),
                new TestObject("item2", 200)
        );
        String json = Json.toJsonString(originalList);

        // When
        List<TestObject> deserializedList = Json.fromJsonArrayString(json, new TypeReference<List<TestObject>>() {});

        // Then
        assertThat(deserializedList).hasSize(2);
        assertThat(deserializedList).containsExactlyElementsOf(originalList);
    }

    @Test
    void testLocalDateTimeDeserialization_withCustomFormat_shouldDeserializeCorrectly() {
        // Given
        String json = "{\"name\":\"test\",\"timestamp\":\"2024-01-15 10:30:45.12\"}";

        // When
        TestObjectWithDateTime result = Json.fromJsonString(json, TestObjectWithDateTime.class);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("test");
        assertThat(result.getTimestamp()).isNotNull();
        assertThat(result.getTimestamp().getYear()).isEqualTo(2024);
        assertThat(result.getTimestamp().getMonthValue()).isEqualTo(1);
        assertThat(result.getTimestamp().getDayOfMonth()).isEqualTo(15);
        assertThat(result.getTimestamp().getHour()).isEqualTo(10);
        assertThat(result.getTimestamp().getMinute()).isEqualTo(30);
        assertThat(result.getTimestamp().getSecond()).isEqualTo(45);
    }

    @Test
    void testLocalDateTimeSerialization_shouldUseCustomFormat() {
        // Given
        LocalDateTime dateTime = LocalDateTime.of(2024, 1, 15, 10, 30, 45, 120000000);
        TestObjectWithDateTime obj = new TestObjectWithDateTime("test", dateTime);

        // When
        String json = Json.toJsonString(obj);

        // Then
        assertThat(json).contains("\"timestamp\"");
        assertThat(json).contains("2024-01-15");
    }

    @Test
    void testDateFormatter_shouldHaveCorrectPattern() {
        // When
        String pattern = Json.DATE_FORMATTER.toString();

        // Then
        assertThat(Json.DEFAULT_DATE_TIME_PATTERN).isEqualTo("yyyy-MM-dd HH:mm:ss.SS");
        assertThat(pattern).isNotBlank();
    }

    @Test
    void testEmptyObjConstant_shouldBeEmptyJsonObject() {
        // Then
        assertThat(Json.EMPTY_OBJ).isEqualTo("{}");
    }
}
