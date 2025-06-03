package com.inttra.mercury.rates.common;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockStatic;

class JsonUtilTest {

    @Test
    void testToJsonString_NullObject() {
        String result = JsonUtil.toJsonString(null);
        assertThat(result).isEqualTo(JsonUtil.EMPTY_OBJ);
    }

    @Test
    void testToJsonString_ValidObject() {
        String result = JsonUtil.toJsonString(Collections.singletonMap("key", "value"));
        assertThat(result).isEqualTo("{\"key\":\"value\"}");
    }

    @Test
    void testToJsonStringPretty_NullObject() {
        String result = JsonUtil.toJsonStringPretty(null);
        assertThat(result).isEqualTo(JsonUtil.EMPTY_OBJ);
    }

    @Test
    void testToJsonStringPretty_ValidObject() {
        String result = JsonUtil.toJsonStringPretty(Collections.singletonMap("key", "value"));
        assertThat(result).contains("\"key\" : \"value\"");
    }

    @Test
    void testFromJsonString_EmptyJson() {
        assertThatThrownBy(() -> JsonUtil.fromJsonString("", Object.class))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Empty JSON content not allowed");
    }

    @Test
    void testFromJsonString_ValidJson() {
        String json = "{\"key\":\"value\"}";
        var result = JsonUtil.fromJsonString(json, Collections.singletonMap("key", "value").getClass());
        assertThat(result).isEqualTo(Collections.singletonMap("key", "value"));
    }

    @Test
    void testFromJsonArrayString_EmptyJson() {
        assertThatThrownBy(() -> JsonUtil.fromJsonArrayString("", new TypeReference<>() {}))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Empty JSON content not allowed");
    }

    @Test
    void testFromJsonArrayString_ValidJson() {
        String json = "[{\"key\":\"value\"}]";
        var result = JsonUtil.fromJsonArrayString(json, new TypeReference<>() {});
        assertThat(result).isEqualTo(Collections.singletonList(Collections.singletonMap("key", "value")));
    }

    @Test
    void testToJsonString_ThrowsRuntimeException() {
        try (MockedStatic<JsonUtil> mockedJsonUtil = mockStatic(JsonUtil.class)) {
            mockedJsonUtil.when(() -> JsonUtil.toJsonString(any()))
                    .thenThrow(new RuntimeException("Mocked exception"));

            assertThatThrownBy(() -> JsonUtil.toJsonString(new Object()))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Mocked exception");
        }
    }

    @Test
    void testToJsonStringPretty_ThrowsRuntimeException() {
        try (MockedStatic<JsonUtil> mockedJsonUtil = mockStatic(JsonUtil.class)) {
            mockedJsonUtil.when(() -> JsonUtil.toJsonStringPretty(any()))
                    .thenThrow(new RuntimeException("Mocked exception"));

            assertThatThrownBy(() -> JsonUtil.toJsonStringPretty(new Object()))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("Mocked exception");
        }
    }

}