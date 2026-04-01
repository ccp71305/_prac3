package com.inttra.mercury.optionalvalidations.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

/**
 * Tests for Audit date serialization/deserialization.
 * Verifies fix for ION-15098: dates with nanosecond precision from DynamoDB
 * must be correctly deserialized when the UI echoes them back in a PUT request.
 */
@DisplayName("Audit Date Serialization - ION-15098")
class AuditDateSerializationTest {

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @ParameterizedTest
    @DisplayName("should deserialize dates with varying fractional second precision")
    @ValueSource(strings = {
            "2025-12-11T13:46:27.348382207Z",
            "2025-12-03T14:49:38.561366Z",
            "2025-12-11T13:46:27.348Z",
            "2025-12-11T13:46:27Z",
            "2025-12-03T14:49:38.5613668Z",
            "2026-03-12T07:10:47.402961767+00:00"
    })
    void shouldDeserializeDatesWithVaryingPrecision(String dateValue) throws Exception {
        String json = String.format(
                "{\"createdDateUtc\":\"%s\",\"createdBy\":\"test@example.com\"}", dateValue);

        assertThatCode(() -> objectMapper.readValue(json, Audit.class))
                .doesNotThrowAnyException();

        Audit audit = objectMapper.readValue(json, Audit.class);
        assertThat(audit.getCreatedDateUtc()).isNotNull();
        assertThat(audit.getCreatedBy()).isEqualTo("test@example.com");
    }

    @Test
    @DisplayName("should deserialize the exact payload from the ION-15098 bug report")
    void shouldDeserializeExactBugReportPayload() throws Exception {
        String bugReportJson = "{" +
                "\"createdById\":\"112474\"," +
                "\"createdByType\":\"User\"," +
                "\"createdBy\":\"qacloud2+apitsuitrunadmin1@inttra.com\"," +
                "\"createdByChannel\":\"WEB\"," +
                "\"createdDateUtc\":\"2025-12-11T13:46:27.348382207Z\"," +
                "\"lastModifiedById\":null," +
                "\"lastModifiedByType\":null," +
                "\"lastModifiedBy\":null," +
                "\"lastModifiedByChannel\":null," +
                "\"lastModifiedDateUtc\":null" +
                "}";

        Audit audit = objectMapper.readValue(bugReportJson, Audit.class);

        assertThat(audit.getCreatedDateUtc()).isNotNull();
        assertThat(audit.getCreatedDateUtc().getYear()).isEqualTo(2025);
        assertThat(audit.getCreatedDateUtc().getMonthValue()).isEqualTo(12);
        assertThat(audit.getCreatedDateUtc().getDayOfMonth()).isEqualTo(11);
        assertThat(audit.getCreatedDateUtc().getHour()).isEqualTo(13);
        assertThat(audit.getCreatedDateUtc().getMinute()).isEqualTo(46);
        assertThat(audit.getCreatedDateUtc().getSecond()).isEqualTo(27);
        assertThat(audit.getCreatedDateUtc().getNano()).isEqualTo(348382207);
        assertThat(audit.getLastModifiedDateUtc()).isNull();
    }

    @Test
    @DisplayName("should deserialize both date fields with nanosecond precision")
    void shouldDeserializeBothDateFields() throws Exception {
        String json = "{" +
                "\"createdDateUtc\":\"2025-12-03T14:49:38.5613668Z\"," +
                "\"lastModifiedDateUtc\":\"2026-03-12T07:10:47.402961767Z\"" +
                "}";

        Audit audit = objectMapper.readValue(json, Audit.class);

        assertThat(audit.getCreatedDateUtc()).isNotNull();
        assertThat(audit.getLastModifiedDateUtc()).isNotNull();
        assertThat(audit.getLastModifiedDateUtc().getYear()).isEqualTo(2026);
        assertThat(audit.getLastModifiedDateUtc().getNano()).isEqualTo(402961767);
    }

    @Test
    @DisplayName("should serialize dates in ISO format with full precision")
    void shouldSerializeDatesInIsoFormat() throws Exception {
        Audit audit = Audit.builder()
                .createdBy("test@example.com")
                .createdDateUtc(OffsetDateTime.of(2025, 12, 11, 13, 46, 27, 348382207, ZoneOffset.UTC))
                .build();

        String json = objectMapper.writeValueAsString(audit);

        assertThat(json).contains("2025-12-11T13:46:27.348382207Z");
    }

    @Test
    @DisplayName("should preserve nanosecond precision through serialize-deserialize round trip")
    void shouldPreserveNanosecondPrecisionRoundTrip() throws Exception {
        OffsetDateTime originalDate = OffsetDateTime.of(2025, 12, 11, 13, 46, 27, 348382207, ZoneOffset.UTC);
        Audit original = Audit.builder()
                .createdById("112474")
                .createdByType("User")
                .createdBy("qacloud2+apitsuitrunadmin1@inttra.com")
                .createdByChannel("WEB")
                .createdDateUtc(originalDate)
                .build();

        String json = objectMapper.writeValueAsString(original);
        Audit deserialized = objectMapper.readValue(json, Audit.class);

        assertThat(deserialized.getCreatedDateUtc()).isEqualTo(originalDate);
        assertThat(deserialized.getCreatedDateUtc().getNano()).isEqualTo(348382207);
        assertThat(deserialized.getCreatedBy()).isEqualTo("qacloud2+apitsuitrunadmin1@inttra.com");
    }

    @Test
    @DisplayName("should handle full OptionalValidation payload round-trip with nanosecond dates")
    void shouldHandleFullPayloadRoundTrip() throws Exception {
        String fullPayload = "{" +
                "\"hashKey\":\"1ce3b279-8017-4b65-be26-29602c6d0882\"," +
                "\"inttraCompanyId\":1002354," +
                "\"moduleType\":\"Booking\"," +
                "\"ruleName\":\"HS Code required\"," +
                "\"version\":1," +
                "\"audit\":{" +
                "\"createdById\":\"112474\"," +
                "\"createdByType\":\"User\"," +
                "\"createdBy\":\"qacloud2+apitsuitrunadmin1@inttra.com\"," +
                "\"createdByChannel\":\"WEB\"," +
                "\"createdDateUtc\":\"2025-12-11T13:46:27.348382207Z\"," +
                "\"lastModifiedById\":null," +
                "\"lastModifiedByType\":null," +
                "\"lastModifiedBy\":null," +
                "\"lastModifiedByChannel\":null," +
                "\"lastModifiedDateUtc\":null" +
                "}," +
                "\"conditions\":[{\"targetType\":\"PLACE_OF_RECEIPT\",\"operator\":\"IN\",\"valueType\":\"UNLOC\",\"values\":[\"INBOM\"]}]," +
                "\"conditionOperator\":\"AND\"," +
                "\"ruleParameters\":null," +
                "\"activeFlag\":false," +
                "\"validationType\":\"error\"" +
                "}";

        OptionalValidation ov = objectMapper.readValue(fullPayload, OptionalValidation.class);

        assertThat(ov.getAudit()).isNotNull();
        assertThat(ov.getAudit().getCreatedDateUtc()).isNotNull();
        assertThat(ov.getAudit().getCreatedDateUtc().getNano()).isEqualTo(348382207);
        assertThat(ov.getHashKey()).isEqualTo("1ce3b279-8017-4b65-be26-29602c6d0882");
        assertThat(ov.getInttraCompanyId()).isEqualTo(1002354);

        // Re-serialize and deserialize (simulating UI echo)
        String reSerializedJson = objectMapper.writeValueAsString(ov);
        OptionalValidation roundTripped = objectMapper.readValue(reSerializedJson, OptionalValidation.class);

        assertThat(roundTripped.getAudit().getCreatedDateUtc())
                .isEqualTo(ov.getAudit().getCreatedDateUtc());
    }
}
