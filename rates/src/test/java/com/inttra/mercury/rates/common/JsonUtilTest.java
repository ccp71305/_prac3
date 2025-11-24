package com.inttra.mercury.rates.common;

import com.fasterxml.jackson.core.type.TypeReference;
import org.junit.jupiter.api.Test;

import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JsonUtilTest {

    static class TestObject {
        private String name;
        private int value;
        private LocalDateTime timestamp;

        public TestObject() {}

        public TestObject(String name, int value) {
            this.name = name;
            this.value = value;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public int getValue() { return value; }
        public void setValue(int value) { this.value = value; }
        public LocalDateTime getTimestamp() { return timestamp; }
        public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    }

    @Test
    void toJsonString_shouldSerializeObject() {
        // Given
        TestObject obj = new TestObject("test", 123);

        // When
        String json = JsonUtil.toJsonString(obj);

        // Then
        assertThat(json).isNotNull();
        assertThat(json).contains("\"name\":\"test\"");
        assertThat(json).contains("\"value\":123");
    }

    @Test
    void toJsonString_shouldReturnEmptyObject_whenNull() {
        // When
        String json = JsonUtil.toJsonString(null);

        // Then
        assertThat(json).isEqualTo(JsonUtil.EMPTY_OBJ);
    }

    @Test
    void toJsonStringPretty_shouldSerializeObjectWithFormatting() {
        // Given
        TestObject obj = new TestObject("test", 123);

        // When
        String json = JsonUtil.toJsonStringPretty(obj);

        // Then
        assertThat(json).isNotNull();
        assertThat(json).contains("\"name\" : \"test\"");
        assertThat(json).contains("\"value\" : 123");
        assertThat(json).contains("\n");
    }

    @Test
    void toJsonStringPretty_shouldReturnEmptyObject_whenNull() {
        // When
        String json = JsonUtil.toJsonStringPretty(null);

        // Then
        assertThat(json).isEqualTo(JsonUtil.EMPTY_OBJ);
    }

    @Test
    void fromJsonString_shouldDeserializeObject() {
        // Given
        String json = "{\"name\":\"test\",\"value\":456}";

        // When
        TestObject obj = JsonUtil.fromJsonString(json, TestObject.class);

        // Then
        assertThat(obj).isNotNull();
        assertThat(obj.getName()).isEqualTo("test");
        assertThat(obj.getValue()).isEqualTo(456);
    }

    @Test
    void fromJsonString_shouldThrowException_whenJsonIsNull() {
        // When/Then
        assertThatThrownBy(() -> JsonUtil.fromJsonString(null, TestObject.class))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Empty JSON content not allowed");
    }

    @Test
    void fromJsonString_shouldThrowException_whenJsonIsEmpty() {
        // When/Then
        assertThatThrownBy(() -> JsonUtil.fromJsonString("", TestObject.class))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Empty JSON content not allowed");
    }

    @Test
    void fromJsonString_shouldThrowException_whenInvalidJson() {
        // Given
        String invalidJson = "{invalid json}";

        // When/Then
        assertThatThrownBy(() -> JsonUtil.fromJsonString(invalidJson, TestObject.class))
                .isInstanceOf(UncheckedIOException.class);
    }

    @Test
    void fromJsonArrayString_shouldDeserializeArray() {
        // Given
        String json = "[{\"name\":\"test1\",\"value\":1},{\"name\":\"test2\",\"value\":2}]";
        TypeReference<List<TestObject>> typeRef = new TypeReference<List<TestObject>>() {};

        // When
        List<TestObject> list = JsonUtil.fromJsonArrayString(json, typeRef);

        // Then
        assertThat(list).isNotNull();
        assertThat(list).hasSize(2);
        assertThat(list.get(0).getName()).isEqualTo("test1");
        assertThat(list.get(1).getName()).isEqualTo("test2");
    }

    @Test
    void fromJsonArrayString_shouldThrowException_whenJsonIsNull() {
        // Given
        TypeReference<List<TestObject>> typeRef = new TypeReference<List<TestObject>>() {};

        // When/Then
        assertThatThrownBy(() -> JsonUtil.fromJsonArrayString(null, typeRef))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Empty JSON content not allowed");
    }

    @Test
    void fromJsonArrayString_shouldThrowException_whenJsonIsEmpty() {
        // Given
        TypeReference<List<TestObject>> typeRef = new TypeReference<List<TestObject>>() {};

        // When/Then
        assertThatThrownBy(() -> JsonUtil.fromJsonArrayString("", typeRef))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Empty JSON content not allowed");
    }

    @Test
    void fromJsonArrayString_shouldThrowException_whenInvalidJson() {
        // Given
        String invalidJson = "[{invalid}]";
        TypeReference<List<TestObject>> typeRef = new TypeReference<List<TestObject>>() {};

        // When/Then
        assertThatThrownBy(() -> JsonUtil.fromJsonArrayString(invalidJson, typeRef))
                .isInstanceOf(UncheckedIOException.class);
    }

    @Test
    void roundTrip_shouldPreserveData() {
        // Given
        TestObject original = new TestObject("roundtrip", 999);

        // When
        String json = JsonUtil.toJsonString(original);
        TestObject deserialized = JsonUtil.fromJsonString(json, TestObject.class);

        // Then
        assertThat(deserialized.getName()).isEqualTo(original.getName());
        assertThat(deserialized.getValue()).isEqualTo(original.getValue());
    }
}
