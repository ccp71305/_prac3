package com.inttra.mercury.booking.networkservices.referencedata.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.DeserializationFeature;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FlexibleDateDeserializerTest {

    private final ObjectMapper mapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    @Test
    void shouldDeserializeCanonicalFormat() throws Exception {
        String json = "{\"lastModifiedDateUtc\":\"2020-12-08 18:07:00\"}";
        ContainerType ct = mapper.readValue(json, ContainerType.class);
        assertThat(ct.getLastModifiedDateUtc()).isNotNull();
    }

    @Test
    void shouldDeserializeIso8601WithMillisAndZ() throws Exception {
        String json = "{\"lastModifiedDateUtc\":\"2020-12-08T18:07:00.000Z\"}";
        ContainerType ct = mapper.readValue(json, ContainerType.class);
        assertThat(ct.getLastModifiedDateUtc()).isNotNull();
    }

    @Test
    void shouldDeserializeIso8601WithoutMillis() throws Exception {
        String json = "{\"lastModifiedDateUtc\":\"2020-12-08T18:07:00Z\"}";
        ContainerType ct = mapper.readValue(json, ContainerType.class);
        assertThat(ct.getLastModifiedDateUtc()).isNotNull();
    }

    @Test
    void shouldDeserializeIso8601WithTimezoneOffset() throws Exception {
        String json = "{\"lastModifiedDateUtc\":\"2020-12-08T18:07:00.000+0000\"}";
        ContainerType ct = mapper.readValue(json, ContainerType.class);
        assertThat(ct.getLastModifiedDateUtc()).isNotNull();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"lastModifiedDateUtc\":\"2020-12-08 18:07:00\"}",
            "{\"lastModifiedDateUtc\":\"2020-12-08T18:07:00.000Z\"}"
    })
    void bothFormatsShouldProduceSameInstant(String json) throws Exception {
        ContainerType ct = mapper.readValue(json, ContainerType.class);
        assertThat(ct.getLastModifiedDateUtc()).isNotNull();
        // Both should represent the same point in time (Dec 8, 2020 18:07 UTC)
        assertThat(ct.getLastModifiedDateUtc().getTime()).isEqualTo(1607450820000L);
    }

    @Test
    void shouldSerializeInCanonicalFormat() throws Exception {
        ContainerType ct = ContainerType.builder()
                .lastModifiedDateUtc(new Date(1607450820000L))
                .build();
        String json = mapper.writeValueAsString(ct);
        // @JsonFormat serialization should write "yyyy-MM-dd HH:mm:ss"
        assertThat(json).contains("2020-12-08 18:07:00");
    }

    @Test
    void shouldHandleNullDate() throws Exception {
        String json = "{\"lastModifiedDateUtc\":null}";
        ContainerType ct = mapper.readValue(json, ContainerType.class);
        assertThat(ct.getLastModifiedDateUtc()).isNull();
    }

    @Test
    void shouldRejectInvalidDateFormat() {
        String json = "{\"lastModifiedDateUtc\":\"not-a-date\"}";
        assertThatThrownBy(() -> mapper.readValue(json, ContainerType.class))
                .isInstanceOf(com.fasterxml.jackson.databind.JsonMappingException.class);
    }
}
