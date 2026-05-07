package com.inttra.mercury.booking.dynamodb.converter;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.dynamodb.OffsetDateTimeTypeConverter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

/**
 * Tests verifying that AuditAttributeConverter produces DynamoDB-stored timestamps
 * in a format compatible with ALL consumers:
 * <ul>
 *   <li>Visibility module (SDK v1 OffsetDateTimeTypeConverter from booking:2.1.8.M) — needs "Z" or "+00:00"</li>
 *   <li>Booking module (SDK v2 OffsetDateTimeTypeConverter) — handles all formats</li>
 *   <li>REST API / ETL — reads via @JsonFormat("SSSZ") which produces "+0000" independently</li>
 * </ul>
 *
 * The key requirement: DynamoDB stored value MUST end with "Z" (literal) for UTC timestamps,
 * matching pre-upgrade production format. This ensures visibility's old converter can parse it.
 *
 * REST API format is controlled separately by @JsonFormat on Audit.java and is NOT affected
 * by changes to DynamoDB serialization.
 */
@DisplayName("AuditAttributeConverter — Visibility Compatibility")
class AuditAttributeConverterVisibilityCompatibilityTest {

    private AuditAttributeConverter converter;

    @BeforeEach
    void setUp() {
        converter = new AuditAttributeConverter();
    }

    @Nested
    @DisplayName("DynamoDB storage format must use Z suffix for visibility compatibility")
    class DynamoDbStorageFormat {

        @Test
        @DisplayName("createdDateUtc should be stored with Z suffix in DynamoDB (not +0000)")
        void createdDateUtcShouldEndWithZ() {
            OffsetDateTime date = OffsetDateTime.of(2026, 5, 6, 12, 47, 47, 44000000, ZoneOffset.UTC);
            Audit audit = Audit.builder()
                    .createdBy("testUser")
                    .createdDateUtc(date)
                    .build();

            AttributeValue av = converter.transformFrom(audit);

            String dateStr = av.m().get("createdDateUtc").s();
            // MUST end with Z for visibility compatibility
            // The old OffsetDateTimeTypeConverter.unconvert() in booking:2.1.8.M
            // uses ISO_OFFSET_DATE_TIME which accepts Z but NOT +0000
            assertThat(dateStr).endsWith("Z");
            assertThat(dateStr).doesNotEndWith("+0000");
        }

        @Test
        @DisplayName("lastModifiedDateUtc should be stored with Z suffix in DynamoDB (not +0000)")
        void lastModifiedDateUtcShouldEndWithZ() {
            OffsetDateTime date = OffsetDateTime.of(2026, 5, 5, 15, 19, 27, 210000000, ZoneOffset.UTC);
            Audit audit = Audit.builder()
                    .createdBy("testUser")
                    .lastModifiedDateUtc(date)
                    .build();

            AttributeValue av = converter.transformFrom(audit);

            String dateStr = av.m().get("lastModifiedDateUtc").s();
            assertThat(dateStr).endsWith("Z");
            assertThat(dateStr).doesNotEndWith("+0000");
        }

        @Test
        @DisplayName("DynamoDB format should match production pre-upgrade format: ISO_DATE_TIME with nanoseconds and Z")
        void shouldMatchProductionFormat() {
            // Production data: "2026-05-05T15:19:27.210972723Z" (ISO_DATE_TIME format)
            OffsetDateTime date = OffsetDateTime.of(2026, 5, 5, 15, 19, 27, 210972723, ZoneOffset.UTC);
            Audit audit = Audit.builder()
                    .createdBy("Shana Woolfork")
                    .createdById("CU2100")
                    .createdDateUtc(date)
                    .build();

            AttributeValue av = converter.transformFrom(audit);

            String dateStr = av.m().get("createdDateUtc").s();
            // ISO_DATE_TIME preserves full precision and uses Z for UTC
            assertThat(dateStr).isEqualTo("2026-05-05T15:19:27.210972723Z");
        }

        @Test
        @DisplayName("DynamoDB format should preserve nanosecond precision like production")
        void shouldPreserveNanosecondPrecision() {
            OffsetDateTime date = OffsetDateTime.of(2020, 11, 30, 4, 23, 30, 153845000, ZoneOffset.UTC);
            Audit audit = Audit.builder()
                    .createdBy("testUser")
                    .createdDateUtc(date)
                    .build();

            AttributeValue av = converter.transformFrom(audit);

            String dateStr = av.m().get("createdDateUtc").s();
            // ISO_DATE_TIME preserves all significant digits
            assertThat(dateStr).isEqualTo("2020-11-30T04:23:30.153845Z");
        }

        @Test
        @DisplayName("DynamoDB format should handle zero nanoseconds correctly")
        void shouldHandleZeroNanoseconds() {
            OffsetDateTime date = OffsetDateTime.of(2026, 1, 15, 10, 30, 0, 0, ZoneOffset.UTC);
            Audit audit = Audit.builder()
                    .createdBy("testUser")
                    .createdDateUtc(date)
                    .build();

            AttributeValue av = converter.transformFrom(audit);

            String dateStr = av.m().get("createdDateUtc").s();
            // ISO_DATE_TIME for whole seconds produces no fractional part
            assertThat(dateStr).isEqualTo("2026-01-15T10:30:00Z");
        }

        @Test
        @DisplayName("DynamoDB format should handle millisecond precision")
        void shouldHandleMillisecondPrecision() {
            OffsetDateTime date = OffsetDateTime.of(2026, 5, 4, 6, 29, 32, 691000000, ZoneOffset.UTC);
            Audit audit = Audit.builder()
                    .createdBy("CU2100")
                    .createdDateUtc(date)
                    .build();

            AttributeValue av = converter.transformFrom(audit);

            String dateStr = av.m().get("createdDateUtc").s();
            // ISO_DATE_TIME with millis: removes trailing zeros from nanos → 3 digits
            assertThat(dateStr).isEqualTo("2026-05-04T06:29:32.691Z");
        }
    }

    @Nested
    @DisplayName("Simulating visibility SDK v1 OffsetDateTimeTypeConverter.unconvert()")
    class VisibilitySimulation {

        /**
         * This simulates exactly what the OLD converter in booking:2.1.8.M does:
         * 1. Try ISO_OFFSET_DATE_TIME.parse()
         * 2. Fallback to LocalDate.parse() with ISO_DATE
         *
         * It does NOT have the +0000 normalization step.
         */
        private OffsetDateTime oldConverterUnconvert(String date) {
            try {
                return OffsetDateTime.parse(date, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            } catch (Exception e) {
                return OffsetDateTime.of(
                        java.time.LocalDate.parse(date, DateTimeFormatter.ISO_DATE),
                        java.time.LocalTime.MIDNIGHT, ZoneOffset.UTC);
            }
        }

        @Test
        @DisplayName("visibility old converter should successfully parse DynamoDB stored createdDateUtc")
        void visibilityShouldParseCreatedDateUtc() {
            OffsetDateTime date = OffsetDateTime.of(2026, 5, 6, 12, 47, 47, 44000000, ZoneOffset.UTC);
            Audit audit = Audit.builder()
                    .createdBy("testUser")
                    .createdDateUtc(date)
                    .build();

            AttributeValue av = converter.transformFrom(audit);
            String storedValue = av.m().get("createdDateUtc").s();

            // Visibility's old converter must be able to parse this
            assertThatNoException().isThrownBy(() -> oldConverterUnconvert(storedValue));
            OffsetDateTime parsed = oldConverterUnconvert(storedValue);
            assertThat(parsed).isNotNull();
            assertThat(parsed.toInstant()).isEqualTo(date.toInstant());
        }

        @Test
        @DisplayName("visibility old converter should successfully parse DynamoDB stored lastModifiedDateUtc")
        void visibilityShouldParseLastModifiedDateUtc() {
            OffsetDateTime date = OffsetDateTime.of(2026, 5, 5, 15, 19, 27, 210972723, ZoneOffset.UTC);
            Audit audit = Audit.builder()
                    .createdBy("testUser")
                    .lastModifiedDateUtc(date)
                    .build();

            AttributeValue av = converter.transformFrom(audit);
            String storedValue = av.m().get("lastModifiedDateUtc").s();

            // Visibility's old converter must be able to parse this
            assertThatNoException().isThrownBy(() -> oldConverterUnconvert(storedValue));
            OffsetDateTime parsed = oldConverterUnconvert(storedValue);
            assertThat(parsed).isNotNull();
            assertThat(parsed.toInstant()).isEqualTo(date.toInstant());
        }

        @Test
        @DisplayName("visibility old converter CANNOT parse +0000 format - demonstrates the bug")
        void oldConverterCannotParsePlusZeroFormat() {
            // This demonstrates why +0000 format breaks visibility
            String plusZeroFormat = "2026-05-06T12:47:47.044+0000";

            // The old converter's step 1: ISO_OFFSET_DATE_TIME cannot parse +0000
            org.junit.jupiter.api.Assertions.assertThrows(Exception.class, () ->
                    OffsetDateTime.parse(plusZeroFormat, DateTimeFormatter.ISO_OFFSET_DATE_TIME));

            // The old converter's step 2 fallback: LocalDate.parse fails at index 10
            org.junit.jupiter.api.Assertions.assertThrows(Exception.class, () ->
                    java.time.LocalDate.parse(plusZeroFormat, DateTimeFormatter.ISO_DATE));
        }

        @Test
        @DisplayName("visibility old converter CAN parse Z format - production format")
        void oldConverterCanParseZFormat() {
            String zFormat = "2026-05-05T15:19:27.210972723Z";

            // ISO_OFFSET_DATE_TIME handles Z perfectly
            OffsetDateTime parsed = OffsetDateTime.parse(zFormat, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            assertThat(parsed).isNotNull();
            assertThat(parsed.getYear()).isEqualTo(2026);
            assertThat(parsed.getNano()).isEqualTo(210972723);
        }
    }

    @Nested
    @DisplayName("REST API format is independent (uses @JsonFormat SSSZ → +0000)")
    class RestApiFormat {

        @Test
        @DisplayName("Jackson serialization with @JsonFormat(SSSZ) should produce +0000 for REST API")
        void restApiShouldProducePlusZero() {
            // The REST API uses the Dropwizard/Jackson ObjectMapper which reads @JsonFormat
            ObjectMapper restApiMapper = new ObjectMapper();
            JavaTimeModule module = new JavaTimeModule();
            module.addDeserializer(OffsetDateTime.class, new OffsetDateTimeTypeConverter());
            restApiMapper.registerModule(module);
            restApiMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
            restApiMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

            OffsetDateTime date = OffsetDateTime.of(2026, 5, 5, 15, 19, 27, 210000000, ZoneOffset.UTC);
            Audit audit = Audit.builder()
                    .createdBy("testUser")
                    .createdDateUtc(date)
                    .build();

            // When Jackson serializes to JSON (as it does for REST API responses),
            // @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ") controls the output
            Map<String, Object> jsonMap = restApiMapper.convertValue(audit, Map.class);
            String restApiDateStr = (String) jsonMap.get("createdDateUtc");

            // REST API should produce +0000 for ETL compatibility
            assertThat(restApiDateStr).endsWith("+0000");
            assertThat(restApiDateStr).isEqualTo("2026-05-05T15:19:27.210+0000");
        }

        @Test
        @DisplayName("DynamoDB format (Z) and REST API format (+0000) should be DECOUPLED")
        void dynamoAndRestApiShouldBeDecoupled() {
            OffsetDateTime date = OffsetDateTime.of(2026, 5, 5, 15, 19, 27, 210000000, ZoneOffset.UTC);
            Audit audit = Audit.builder()
                    .createdBy("testUser")
                    .createdDateUtc(date)
                    .build();

            // DynamoDB storage
            AttributeValue av = converter.transformFrom(audit);
            String dynamoDateStr = av.m().get("createdDateUtc").s();

            // REST API (simulated via default Jackson with @JsonFormat)
            ObjectMapper restMapper = new ObjectMapper();
            JavaTimeModule module = new JavaTimeModule();
            module.addDeserializer(OffsetDateTime.class, new OffsetDateTimeTypeConverter());
            restMapper.registerModule(module);
            restMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
            restMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            Map<String, Object> jsonMap = restMapper.convertValue(audit, Map.class);
            String restDateStr = (String) jsonMap.get("createdDateUtc");

            // They should be DIFFERENT — decoupled paths
            assertThat(dynamoDateStr).endsWith("Z");           // For visibility
            assertThat(restDateStr).endsWith("+0000");          // For ETL
            assertThat(dynamoDateStr).isNotEqualTo(restDateStr); // Decoupled
        }
    }

    @Nested
    @DisplayName("Round-trip: write with Z, read back correctly")
    class RoundTripWithZFormat {

        @Test
        @DisplayName("should write Z format and read back preserving timestamp value")
        void roundTripPreservesValue() {
            OffsetDateTime original = OffsetDateTime.of(2026, 5, 6, 12, 47, 47, 44000000, ZoneOffset.UTC);
            Audit audit = Audit.builder()
                    .createdBy("CU2100")
                    .createdById("123")
                    .createdByType("USER")
                    .createdDateUtc(original)
                    .lastModifiedBy("CU2100")
                    .lastModifiedDateUtc(original)
                    .build();

            // Write to DynamoDB
            AttributeValue av = converter.transformFrom(audit);

            // Read back
            Audit restored = converter.transformTo(av);

            assertThat(restored.getCreatedDateUtc().toInstant()).isEqualTo(original.toInstant());
            assertThat(restored.getLastModifiedDateUtc().toInstant()).isEqualTo(original.toInstant());
        }

        @Test
        @DisplayName("should read existing +0000 records (backward compatibility with QA data)")
        void shouldReadExistingPlusZeroRecords() {
            // Records written between 2026-03-27 and fix date have +0000 format
            Map<String, AttributeValue> existingMap = Map.of(
                    "createdBy", AttributeValue.builder().s("user").build(),
                    "createdDateUtc", AttributeValue.builder().s("2026-05-06T12:47:47.044+0000").build(),
                    "lastModifiedDateUtc", AttributeValue.builder().s("2026-05-06T12:48:00.123+0000").build()
            );
            AttributeValue av = AttributeValue.builder().m(existingMap).build();

            Audit result = converter.transformTo(av);

            assertThat(result.getCreatedDateUtc()).isNotNull();
            assertThat(result.getCreatedDateUtc().getYear()).isEqualTo(2026);
            assertThat(result.getCreatedDateUtc().getMinute()).isEqualTo(47);
            assertThat(result.getLastModifiedDateUtc()).isNotNull();
        }

        @Test
        @DisplayName("should read existing Z records (production format)")
        void shouldReadExistingZRecords() {
            Map<String, AttributeValue> existingMap = Map.of(
                    "createdBy", AttributeValue.builder().s("user").build(),
                    "createdDateUtc", AttributeValue.builder().s("2026-05-05T15:19:27.210972723Z").build()
            );
            AttributeValue av = AttributeValue.builder().m(existingMap).build();

            Audit result = converter.transformTo(av);

            assertThat(result.getCreatedDateUtc()).isNotNull();
            assertThat(result.getCreatedDateUtc().getNano()).isEqualTo(210972723);
        }

        @ParameterizedTest
        @ValueSource(strings = {
                "2020-11-30T04:23:30.153845Z",       // 6 fractional digits + Z (production)
                "2020-11-30T04:23:30.153845678Z",    // 9 fractional digits + Z
                "2020-11-30T04:23:30.153Z",          // 3 fractional digits + Z
                "2020-11-30T04:23:30Z",              // no fractional digits + Z
                "2020-11-30T04:23:30.153+00:00",     // 3 digits + ISO offset
                "2020-11-30T04:23:30.153+0000",      // 3 digits + RFC 822 offset (QA data)
                "2020-11-30T04:23:30.153845+00:00"   // 6 digits + ISO offset
        })
        @DisplayName("should read all historical date formats from DynamoDB")
        void shouldReadAllHistoricalFormats(String dateStr) {
            Map<String, AttributeValue> existingMap = Map.of(
                    "createdBy", AttributeValue.builder().s("user").build(),
                    "createdDateUtc", AttributeValue.builder().s(dateStr).build()
            );
            AttributeValue av = AttributeValue.builder().m(existingMap).build();

            Audit result = converter.transformTo(av);

            assertThat(result.getCreatedDateUtc()).isNotNull();
            assertThat(result.getCreatedDateUtc().getYear()).isEqualTo(2020);
        }
    }

    @Nested
    @DisplayName("Complete booking Audit — all fields with full lifecycle")
    class CompleteBookingAudit {

        @Test
        @DisplayName("full Audit object should serialize/deserialize with correct DynamoDB format")
        void fullAuditLifecycle() {
            OffsetDateTime created = OffsetDateTime.of(2026, 5, 5, 15, 19, 27, 210972723, ZoneOffset.UTC);
            OffsetDateTime modified = OffsetDateTime.of(2026, 5, 6, 12, 47, 47, 44000000, ZoneOffset.UTC);

            Audit audit = Audit.builder()
                    .createdBy("Shana Woolfork")
                    .createdById("CU2100")
                    .createdByType("USER")
                    .createdByFullName("Shana Woolfork")
                    .createdByChannel("WEB")
                    .createdDateUtc(created)
                    .lastModifiedBy("System")
                    .lastModifiedDateUtc(modified)
                    .build();

            // Write to DynamoDB
            AttributeValue av = converter.transformFrom(audit);
            Map<String, AttributeValue> map = av.m();

            // Verify all string fields
            assertThat(map.get("createdBy").s()).isEqualTo("Shana Woolfork");
            assertThat(map.get("createdById").s()).isEqualTo("CU2100");
            assertThat(map.get("createdByType").s()).isEqualTo("USER");
            assertThat(map.get("createdByFullName").s()).isEqualTo("Shana Woolfork");
            assertThat(map.get("createdByChannel").s()).isEqualTo("WEB");
            assertThat(map.get("lastModifiedBy").s()).isEqualTo("System");

            // Verify date formats use Z (visibility compatible)
            assertThat(map.get("createdDateUtc").s()).isEqualTo("2026-05-05T15:19:27.210972723Z");
            assertThat(map.get("lastModifiedDateUtc").s()).isEqualTo("2026-05-06T12:47:47.044Z");

            // Read back
            Audit restored = converter.transformTo(av);
            assertThat(restored.getCreatedBy()).isEqualTo("Shana Woolfork");
            assertThat(restored.getCreatedById()).isEqualTo("CU2100");
            assertThat(restored.getCreatedDateUtc().toInstant()).isEqualTo(created.toInstant());
            assertThat(restored.getLastModifiedDateUtc().toInstant()).isEqualTo(modified.toInstant());
        }
    }
}
