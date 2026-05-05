package com.inttra.mercury.booking.dynamodb.converter;

import com.inttra.mercury.booking.dynamodb.Audit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("AuditAttributeConverter")
class AuditAttributeConverterTest {

    private AuditAttributeConverter converter;

    @BeforeEach
    void setUp() {
        converter = new AuditAttributeConverter();
    }

    @Nested
    @DisplayName("transformFrom")
    class TransformFrom {

        @Test
        @DisplayName("should return null attribute for null input")
        void nullInput() {
            AttributeValue result = converter.transformFrom(null);
            assertThat(result.nul()).isTrue();
        }

        @Test
        @DisplayName("should serialize Audit to DynamoDB Map attribute")
        void validAudit() {
            Audit audit = Audit.builder()
                    .createdBy("testUser")
                    .createdById("123")
                    .createdByType("USER")
                    .createdByFullName("Test User")
                    .createdDateUtc(OffsetDateTime.now(Clock.systemUTC()))
                    .lastModifiedBy("modUser")
                    .lastModifiedDateUtc(OffsetDateTime.now(Clock.systemUTC()))
                    .build();

            AttributeValue result = converter.transformFrom(audit);

            assertThat(result.hasM()).isTrue();
            assertThat(result.m()).containsKey("createdBy");
            assertThat(result.m().get("createdBy").s()).isEqualTo("testUser");
            assertThat(result.m().get("createdById").s()).isEqualTo("123");
        }

        @Test
        @DisplayName("should serialize Audit with null optional fields")
        void auditWithNullFields() {
            Audit audit = Audit.builder()
                    .createdBy("testUser")
                    .build();

            AttributeValue result = converter.transformFrom(audit);

            assertThat(result.hasM()).isTrue();
            assertThat(result.m().get("createdBy").s()).isEqualTo("testUser");
        }
    }

    @Nested
    @DisplayName("transformTo")
    class TransformTo {

        @Test
        @DisplayName("should return null for null attribute")
        void nullAttribute() {
            Audit result = converter.transformTo(null);
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("should return null for nul attribute")
        void nulAttribute() {
            AttributeValue av = AttributeValue.builder().nul(true).build();
            Audit result = converter.transformTo(av);
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("should return null for empty string attribute")
        void emptyStringAttribute() {
            AttributeValue av = AttributeValue.builder().s("").build();
            Audit result = converter.transformTo(av);
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("should deserialize JSON string to Audit")
        void validJson() {
            String json = "{\"createdBy\":\"testUser\",\"createdById\":\"123\",\"createdByType\":\"USER\"}";
            AttributeValue av = AttributeValue.builder().s(json).build();

            Audit result = converter.transformTo(av);

            assertThat(result).isNotNull();
            assertThat(result.getCreatedBy()).isEqualTo("testUser");
            assertThat(result.getCreatedById()).isEqualTo("123");
            assertThat(result.getCreatedByType()).isEqualTo("USER");
        }

        @Test
        @DisplayName("should ignore unknown properties during deserialization")
        void unknownProperties() {
            String json = "{\"createdBy\":\"testUser\",\"unknownField\":\"value\"}";
            AttributeValue av = AttributeValue.builder().s(json).build();

            Audit result = converter.transformTo(av);

            assertThat(result).isNotNull();
            assertThat(result.getCreatedBy()).isEqualTo("testUser");
        }
    }

    @Nested
    @DisplayName("round-trip")
    class RoundTrip {

        @Test
        @DisplayName("should preserve data through serialize/deserialize cycle")
        void roundTrip() {
            Audit original = Audit.builder()
                    .createdBy("testUser")
                    .createdById("123")
                    .createdByType("USER")
                    .createdByFullName("Test User")
                    .createdByChannel("WEB")
                    .createdDateUtc(OffsetDateTime.parse("2026-01-15T10:30:00.000+00:00"))
                    .lastModifiedBy("modUser")
                    .lastModifiedDateUtc(OffsetDateTime.parse("2026-01-15T11:00:00.000+00:00"))
                    .build();

            AttributeValue av = converter.transformFrom(original);
            Audit restored = converter.transformTo(av);

            assertThat(restored.getCreatedBy()).isEqualTo(original.getCreatedBy());
            assertThat(restored.getCreatedById()).isEqualTo(original.getCreatedById());
            assertThat(restored.getCreatedByType()).isEqualTo(original.getCreatedByType());
            assertThat(restored.getCreatedByFullName()).isEqualTo(original.getCreatedByFullName());
            assertThat(restored.getCreatedByChannel()).isEqualTo(original.getCreatedByChannel());
            assertThat(restored.getLastModifiedBy()).isEqualTo(original.getLastModifiedBy());
        }

        @Test
        @DisplayName("should preserve OffsetDateTime through serialize/deserialize cycle")
        void roundTripWithTimestamps() {
            OffsetDateTime createdDate = OffsetDateTime.of(2020, 11, 30, 4, 23, 30, 153000000, ZoneOffset.UTC);
            OffsetDateTime modifiedDate = OffsetDateTime.of(2026, 1, 15, 11, 0, 0, 0, ZoneOffset.UTC);
            Audit original = Audit.builder()
                    .createdBy("testUser")
                    .createdDateUtc(createdDate)
                    .lastModifiedDateUtc(modifiedDate)
                    .build();

            AttributeValue av = converter.transformFrom(original);
            Audit restored = converter.transformTo(av);

            assertThat(restored.getCreatedDateUtc()).isNotNull();
            assertThat(restored.getCreatedDateUtc().truncatedTo(ChronoUnit.MILLIS))
                    .isEqualTo(original.getCreatedDateUtc().truncatedTo(ChronoUnit.MILLIS));
            assertThat(restored.getLastModifiedDateUtc()).isNotNull();
            assertThat(restored.getLastModifiedDateUtc().truncatedTo(ChronoUnit.MILLIS))
                    .isEqualTo(original.getLastModifiedDateUtc().truncatedTo(ChronoUnit.MILLIS));
        }

        @Test
        @DisplayName("should serialize OffsetDateTime with ISO offset format for backward compatibility")
        void timestampSerializationFormat() {
            OffsetDateTime date = OffsetDateTime.of(2020, 11, 30, 4, 23, 30, 153000000, ZoneOffset.UTC);
            Audit audit = Audit.builder()
                    .createdBy("testUser")
                    .createdDateUtc(date)
                    .build();

            AttributeValue av = converter.transformFrom(audit);

            assertThat(av.hasM()).isTrue();
            String dateStr = av.m().get("createdDateUtc").s();
            // Should use RFC 822 offset format (+0000) for UTC — matches production REST API and ETL expectations
            assertThat(dateStr).contains("T");
            assertThat(dateStr).endsWith("+0000");
        }
    }

    @Nested
    @DisplayName("type and attributeValueType")
    class TypeInfo {

        @Test
        @DisplayName("should return Audit enhanced type")
        void type() {
            assertThat(converter.type()).isEqualTo(EnhancedType.of(Audit.class));
        }

        @Test
        @DisplayName("should return Map attribute value type")
        void attributeValueType() {
            assertThat(converter.attributeValueType()).isEqualTo(AttributeValueType.M);
        }
    }

    @Nested
    @DisplayName("legacy DynamoDB Document (Map) format backward compatibility")
    class LegacyMapFormat {

        @Test
        @DisplayName("should deserialize legacy Map format from old @DynamoDBDocument")
        void legacyMapFormat() {
            // Simulate old SDK v1 @DynamoDBDocument format: Audit stored as DynamoDB Map (M)
            Map<String, AttributeValue> legacyMap = Map.of(
                "createdBy", AttributeValue.builder().s("legacyUser").build(),
                "createdById", AttributeValue.builder().s("456").build(),
                "createdByType", AttributeValue.builder().s("SYSTEM").build(),
                "createdByFullName", AttributeValue.builder().s("Legacy User").build(),
                "createdByChannel", AttributeValue.builder().s("EDI").build()
            );
            AttributeValue av = AttributeValue.builder().m(legacyMap).build();

            Audit result = converter.transformTo(av);

            assertThat(result).isNotNull();
            assertThat(result.getCreatedBy()).isEqualTo("legacyUser");
            assertThat(result.getCreatedById()).isEqualTo("456");
            assertThat(result.getCreatedByType()).isEqualTo("SYSTEM");
            assertThat(result.getCreatedByFullName()).isEqualTo("Legacy User");
            assertThat(result.getCreatedByChannel()).isEqualTo("EDI");
        }

        @Test
        @DisplayName("should handle legacy Map with OffsetDateTime string field")
        void legacyMapWithDatetime() {
            Map<String, AttributeValue> legacyMap = Map.of(
                "createdBy", AttributeValue.builder().s("user").build(),
                "createdDateUtc", AttributeValue.builder().s("2026-01-15T10:30:00.000+0000").build()
            );
            AttributeValue av = AttributeValue.builder().m(legacyMap).build();

            Audit result = converter.transformTo(av);

            assertThat(result).isNotNull();
            assertThat(result.getCreatedBy()).isEqualTo("user");
            assertThat(result.getCreatedDateUtc()).isNotNull();
        }

        @Test
        @DisplayName("should handle legacy Map with null attribute values")
        void legacyMapWithNulls() {
            Map<String, AttributeValue> legacyMap = Map.of(
                "createdBy", AttributeValue.builder().s("user").build(),
                "lastModifiedBy", AttributeValue.builder().nul(true).build()
            );
            AttributeValue av = AttributeValue.builder().m(legacyMap).build();

            Audit result = converter.transformTo(av);

            assertThat(result).isNotNull();
            assertThat(result.getCreatedBy()).isEqualTo("user");
            assertThat(result.getLastModifiedBy()).isNull();
        }

        @ParameterizedTest
        @ValueSource(strings = {
            "2020-11-30T04:23:30.153845Z",     // 6 fractional digits + Z (reported bug)
            "2020-11-30T04:23:30.153Z",         // 3 fractional digits + Z
            "2020-11-30T04:23:30Z",             // no fractional digits + Z
            "2020-11-30T04:23:30.153+00:00",    // 3 fractional digits + offset with colon
            "2020-11-30T04:23:30.153+0000",     // 3 fractional digits + offset without colon
            "2020-11-30T04:23:30.153845+00:00"  // 6 fractional digits + offset
        })
        @DisplayName("should deserialize legacy Map with various OffsetDateTime formats")
        void legacyMapWithVariousDateTimeFormats(String dateStr) {
            Map<String, AttributeValue> legacyMap = Map.of(
                "createdBy", AttributeValue.builder().s("user").build(),
                "createdDateUtc", AttributeValue.builder().s(dateStr).build()
            );
            AttributeValue av = AttributeValue.builder().m(legacyMap).build();

            Audit result = converter.transformTo(av);

            assertThat(result).isNotNull();
            assertThat(result.getCreatedBy()).isEqualTo("user");
            assertThat(result.getCreatedDateUtc()).isNotNull();
        }
    }

    @Nested
    @DisplayName("ETL compatibility — serialization format verification")
    class EtlCompatibility {

        @Test
        @DisplayName("should serialize UTC createdDateUtc with +0000 offset (not Z) for Redshift ETL compatibility")
        void createdDateUtcSerializesWithNumericOffset() {
            OffsetDateTime date = OffsetDateTime.of(2026, 5, 4, 6, 29, 32, 691000000, ZoneOffset.UTC);
            Audit audit = Audit.builder()
                    .createdBy("CU2100")
                    .createdDateUtc(date)
                    .build();

            AttributeValue av = converter.transformFrom(audit);

            String dateStr = av.m().get("createdDateUtc").s();
            assertThat(dateStr).isEqualTo("2026-05-04T06:29:32.691+0000");
        }

        @Test
        @DisplayName("should serialize UTC lastModifiedDateUtc with +0000 offset (not Z) for Redshift ETL compatibility")
        void lastModifiedDateUtcSerializesWithNumericOffset() {
            OffsetDateTime date = OffsetDateTime.of(2026, 5, 5, 15, 19, 27, 210000000, ZoneOffset.UTC);
            Audit audit = Audit.builder()
                    .createdBy("testUser")
                    .lastModifiedDateUtc(date)
                    .build();

            AttributeValue av = converter.transformFrom(audit);

            String dateStr = av.m().get("lastModifiedDateUtc").s();
            assertThat(dateStr).isEqualTo("2026-05-05T15:19:27.210+0000");
        }

        @Test
        @DisplayName("should round-trip records originally written with Z suffix (from SSSXXX period)")
        void roundTripZSuffixRecords() {
            // Simulate a record written between 2026-04-17 and the fix, stored with Z suffix
            Map<String, AttributeValue> mapWithZSuffix = Map.of(
                "createdBy", AttributeValue.builder().s("user").build(),
                "createdDateUtc", AttributeValue.builder().s("2026-05-04T06:29:32.691Z").build()
            );
            AttributeValue av = AttributeValue.builder().m(mapWithZSuffix).build();

            // Read the Z-suffix record
            Audit restored = converter.transformTo(av);
            assertThat(restored.getCreatedDateUtc()).isNotNull();

            // Re-serialize — should now write +0000 format
            AttributeValue rewritten = converter.transformFrom(restored);
            String dateStr = rewritten.m().get("createdDateUtc").s();
            assertThat(dateStr).endsWith("+0000");
        }

        @Test
        @DisplayName("should round-trip production records with nanosecond precision and Z suffix")
        void roundTripProductionNanosecondRecords() {
            // Simulate production DynamoDB record: nanosecond precision + Z
            Map<String, AttributeValue> prodMap = Map.of(
                "createdBy", AttributeValue.builder().s("Shana Woolfork").build(),
                "createdDateUtc", AttributeValue.builder().s("2026-05-05T15:19:27.210972723Z").build()
            );
            AttributeValue av = AttributeValue.builder().m(prodMap).build();

            Audit restored = converter.transformTo(av);
            assertThat(restored.getCreatedDateUtc()).isNotNull();
            // Nanosecond precision is preserved in the OffsetDateTime object
            assertThat(restored.getCreatedDateUtc().getNano()).isEqualTo(210972723);

            // Re-serialize — truncated to milliseconds with +0000 offset
            AttributeValue rewritten = converter.transformFrom(restored);
            String dateStr = rewritten.m().get("createdDateUtc").s();
            assertThat(dateStr).isEqualTo("2026-05-05T15:19:27.210+0000");
        }
    }
}
