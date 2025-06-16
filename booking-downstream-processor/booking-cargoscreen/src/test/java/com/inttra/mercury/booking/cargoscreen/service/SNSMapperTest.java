package com.inttra.mercury.booking.cargoscreen.service;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonTokenId;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;

@ExtendWith(MockitoExtension.class)
class SNSMapperTest {

    @Mock
    JsonParser p;

    @Test
    void testGetObjectMapper() {
        ObjectMapper objectMapper = SNSMapper.getObjectMapper();
        assertThat(objectMapper).isNotNull().isInstanceOf(ObjectMapper.class);
        assertThat(objectMapper.getRegisteredModuleIds()).isNotNull().isNotEmpty();
    }

    @Test
    void testFromJsonString() {
        ObjectMapper mapper = SNSMapper.getObjectMapper();
        assertThrows(IllegalArgumentException.class, () -> SNSMapper.fromJsonString(null, Dummy.class));
        assertThrows(IllegalArgumentException.class, () -> SNSMapper.fromJsonString("", Dummy.class));
        assertThrows(UncheckedIOException.class, () -> SNSMapper.fromJsonString("input", Dummy.class));
        Dummy dummy = SNSMapper.fromJsonString("{\"key\":\"dummyKey\", \"value\":\"dummyValue\"}", Dummy.class);
        assertThat(dummy.getKey()).isEqualTo("dummyKey");
        assertThat(dummy.getValue()).isEqualTo("dummyValue");
    }

    @Test
    public void testDeserialize() throws IOException {
        Date now = new Date();
        doReturn(JsonTokenId.ID_NUMBER_INT).when(p).getCurrentTokenId();
        doReturn("" + now.getTime()).when(p).getText();
        SNSMapper.LongDateDeserializer deserializer = new SNSMapper.LongDateDeserializer();
        assertThat(deserializer.deserialize(p, null)).isEqualTo(now);

        doReturn(JsonTokenId.ID_NUMBER_FLOAT).when(p).getCurrentTokenId();
        assertThat(deserializer.deserialize(p, null)).isEqualTo(now);

        doReturn(JsonTokenId.ID_FALSE).when(p).getCurrentTokenId();
        assertThat(deserializer.deserialize(p, null)).isNull();
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    private static class Dummy {
        private String value;
        private String key;
    }
}