package com.inttra.mercury.booking.dynamodb.converter;

import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("EnrichedAttributesConverter")
class EnrichedAttributesConverterTest {

    private EnrichedAttributesConverter converter;

    @BeforeEach
    void setUp() {
        converter = new EnrichedAttributesConverter();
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
        @DisplayName("should serialize EnrichedAttributes to DynamoDB Map")
        void validEnrichedAttributes() {
            EnrichedAttributes attrs = EnrichedAttributes.builder()
                    .bookingWithMigratedParties(true)
                    .transactionPartyList(new ArrayList<>())
                    .transactionLocationInfoList(new ArrayList<>())
                    .packageTypeList(new ArrayList<>())
                    .containerTypeList(new ArrayList<>())
                    .build();

            AttributeValue result = converter.transformFrom(attrs);

            assertThat(result.hasM()).isTrue();
            assertThat(result.m()).containsKey("bookingWithMigratedParties");
        }
    }

    @Nested
    @DisplayName("transformTo")
    class TransformTo {

        @Test
        @DisplayName("should return null for null attribute")
        void nullAttribute() {
            assertThat(converter.transformTo(null)).isNull();
        }

        @Test
        @DisplayName("should return null for nul attribute")
        void nulAttribute() {
            AttributeValue av = AttributeValue.builder().nul(true).build();
            assertThat(converter.transformTo(av)).isNull();
        }

        @Test
        @DisplayName("should return null for empty string")
        void emptyString() {
            AttributeValue av = AttributeValue.builder().s("").build();
            assertThat(converter.transformTo(av)).isNull();
        }

        @Test
        @DisplayName("should deserialize JSON to EnrichedAttributes")
        void validJson() {
            String json = "{\"bookingWithMigratedParties\":true,\"transactionPartyList\":[],\"transactionLocationInfoList\":[]}";
            AttributeValue av = AttributeValue.builder().s(json).build();

            EnrichedAttributes result = converter.transformTo(av);

            assertThat(result).isNotNull();
            assertThat(result.isBookingWithMigratedParties()).isTrue();
            assertThat(result.getTransactionPartyList()).isEmpty();
        }

        @Test
        @DisplayName("should ignore unknown properties")
        void unknownProperties() {
            String json = "{\"bookingWithMigratedParties\":false,\"unknownField\":\"value\"}";
            AttributeValue av = AttributeValue.builder().s(json).build();

            EnrichedAttributes result = converter.transformTo(av);

            assertThat(result).isNotNull();
            assertThat(result.isBookingWithMigratedParties()).isFalse();
        }
    }

    @Nested
    @DisplayName("round-trip")
    class RoundTrip {

        @Test
        @DisplayName("should preserve data through serialize/deserialize cycle")
        void roundTrip() {
            EnrichedAttributes original = EnrichedAttributes.builder()
                    .bookingWithMigratedParties(true)
                    .transactionPartyList(new ArrayList<>())
                    .transactionLocationInfoList(new ArrayList<>())
                    .packageTypeList(new ArrayList<>())
                    .containerTypeList(new ArrayList<>())
                    .build();

            AttributeValue av = converter.transformFrom(original);
            EnrichedAttributes restored = converter.transformTo(av);

            assertThat(restored.isBookingWithMigratedParties()).isEqualTo(original.isBookingWithMigratedParties());
            assertThat(restored.getTransactionPartyList()).isEqualTo(original.getTransactionPartyList());
        }
    }

    @Nested
    @DisplayName("type and attributeValueType")
    class TypeInfo {

        @Test
        @DisplayName("should return EnrichedAttributes enhanced type")
        void type() {
            assertThat(converter.type()).isEqualTo(EnhancedType.of(EnrichedAttributes.class));
        }

        @Test
        @DisplayName("should return Map attribute value type")
        void attributeValueType() {
            assertThat(converter.attributeValueType()).isEqualTo(AttributeValueType.M);
        }
    }

    @Nested
    @DisplayName("backward compatibility - boolean fields stored as DynamoDB Number")
    class BooleanBackwardCompatibility {

        @Test
        @DisplayName("should deserialize displayFlag stored as N(1) in legacy DynamoDB records")
        void displayFlagAsNumberOne() {
            // Simulate old record where boolean was stored as DynamoDB Number
            AttributeValue containerType = AttributeValue.builder().m(Map.of(
                "typeCode", AttributeValue.builder().s("22G1").build(),
                "displayFlag", AttributeValue.builder().n("1").build(),
                "oogFlag", AttributeValue.builder().n("0").build(),
                "spareIndicator", AttributeValue.builder().n("0").build(),
                "id", AttributeValue.builder().n("42").build(),
                "teu", AttributeValue.builder().n("1.0").build()
            )).build();
            AttributeValue enrichedMap = AttributeValue.builder().m(Map.of(
                "bookingWithMigratedParties", AttributeValue.builder().bool(true).build(),
                "containerTypeList", AttributeValue.builder().l(List.of(containerType)).build(),
                "transactionPartyList", AttributeValue.builder().l(List.of()).build(),
                "transactionLocationInfoList", AttributeValue.builder().l(List.of()).build(),
                "packageTypeList", AttributeValue.builder().l(List.of()).build()
            )).build();

            EnrichedAttributes result = converter.transformTo(enrichedMap);

            assertThat(result).isNotNull();
            assertThat(result.getContainerTypeList()).hasSize(1);
            assertThat(result.getContainerTypeList().get(0).isDisplayFlag()).isTrue();
            assertThat(result.getContainerTypeList().get(0).isOogFlag()).isFalse();
            assertThat(result.getContainerTypeList().get(0).isSpareIndicator()).isFalse();
        }

        @Test
        @DisplayName("should deserialize displayFlag stored as BOOL(true) in newer DynamoDB records")
        void displayFlagAsBoolean() {
            AttributeValue containerType = AttributeValue.builder().m(Map.of(
                "typeCode", AttributeValue.builder().s("22G1").build(),
                "displayFlag", AttributeValue.builder().bool(true).build(),
                "id", AttributeValue.builder().n("42").build(),
                "teu", AttributeValue.builder().n("1.0").build()
            )).build();
            AttributeValue enrichedMap = AttributeValue.builder().m(Map.of(
                "bookingWithMigratedParties", AttributeValue.builder().bool(false).build(),
                "containerTypeList", AttributeValue.builder().l(List.of(containerType)).build(),
                "transactionPartyList", AttributeValue.builder().l(List.of()).build(),
                "transactionLocationInfoList", AttributeValue.builder().l(List.of()).build(),
                "packageTypeList", AttributeValue.builder().l(List.of()).build()
            )).build();

            EnrichedAttributes result = converter.transformTo(enrichedMap);

            assertThat(result).isNotNull();
            assertThat(result.getContainerTypeList()).hasSize(1);
            assertThat(result.getContainerTypeList().get(0).isDisplayFlag()).isTrue();
        }
    }

    @Nested
    @DisplayName("ContainerType.lastModifiedDateUtc — ISO format for SDK v1 visibility compatibility")
    class ContainerTypeDateFormat {

        @Test
        @DisplayName("should serialize ContainerType.lastModifiedDateUtc in ISO format with T separator")
        void shouldSerializeDateInIsoFormat() {
            // 2018-02-27T16:59:38.000Z — production format from SDK v1
            Date date = new Date(1519750778000L); // 2018-02-27T16:59:38.000Z

            ContainerType containerType = ContainerType.builder()
                    .typeCode("22G1")
                    .id(42)
                    .teu(1.0)
                    .lastModifiedDateUtc(date)
                    .build();
            EnrichedAttributes attrs = EnrichedAttributes.builder()
                    .containerTypeList(List.of(containerType))
                    .transactionPartyList(new ArrayList<>())
                    .transactionLocationInfoList(new ArrayList<>())
                    .packageTypeList(new ArrayList<>())
                    .build();

            AttributeValue av = converter.transformFrom(attrs);

            assertThat(av.hasM()).isTrue();
            AttributeValue containerListAv = av.m().get("containerTypeList");
            assertThat(containerListAv.hasL()).isTrue();
            AttributeValue containerAv = containerListAv.l().get(0);
            String dateStr = containerAv.m().get("lastModifiedDateUtc").s();
            // Must contain T separator and Z timezone — SDK v1 DateUtils.parseISO8601Date() requires it
            assertThat(dateStr).contains("T");
            assertThat(dateStr).endsWith("Z");
            assertThat(dateStr).doesNotContain(" ");
        }

        @ParameterizedTest
        @ValueSource(strings = {
                "2018-02-27T16:59:38.000Z",   // SDK v1 production format
                "2018-02-27 16:59:38",          // space format (interim)
                "2018-02-27T16:59:38Z",         // ISO without millis
                "2018-02-27T16:59:38.000+0000"  // ISO with offset
        })
        @DisplayName("should deserialize ContainerType.lastModifiedDateUtc from various legacy formats")
        void shouldDeserializeVariousDateFormats(String dateStr) {
            Map<String, AttributeValue> containerMap = new HashMap<>();
            containerMap.put("typeCode", AttributeValue.builder().s("22G1").build());
            containerMap.put("id", AttributeValue.builder().n("42").build());
            containerMap.put("teu", AttributeValue.builder().n("1.0").build());
            containerMap.put("lastModifiedDateUtc", AttributeValue.builder().s(dateStr).build());

            Map<String, AttributeValue> enrichedMap = new HashMap<>();
            enrichedMap.put("bookingWithMigratedParties", AttributeValue.builder().bool(false).build());
            enrichedMap.put("containerTypeList", AttributeValue.builder().l(
                    List.of(AttributeValue.builder().m(containerMap).build())).build());
            enrichedMap.put("transactionPartyList", AttributeValue.builder().l(List.of()).build());
            enrichedMap.put("transactionLocationInfoList", AttributeValue.builder().l(List.of()).build());
            enrichedMap.put("packageTypeList", AttributeValue.builder().l(List.of()).build());

            AttributeValue av = AttributeValue.builder().m(enrichedMap).build();
            EnrichedAttributes result = converter.transformTo(av);

            assertThat(result).isNotNull();
            assertThat(result.getContainerTypeList()).hasSize(1);
            assertThat(result.getContainerTypeList().get(0).getLastModifiedDateUtc()).isNotNull();
        }

        @Test
        @DisplayName("round-trip should produce ISO format matching SDK v1 DateUtils.formatISO8601Date output")
        void roundTripShouldProduceIsoFormat() {
            Date date = new Date(1519750778000L); // 2018-02-27T16:59:38.000Z

            ContainerType containerType = ContainerType.builder()
                    .typeCode("22G1")
                    .id(42)
                    .teu(1.0)
                    .lastModifiedDateUtc(date)
                    .build();
            EnrichedAttributes original = EnrichedAttributes.builder()
                    .containerTypeList(List.of(containerType))
                    .transactionPartyList(new ArrayList<>())
                    .transactionLocationInfoList(new ArrayList<>())
                    .packageTypeList(new ArrayList<>())
                    .build();

            AttributeValue av = converter.transformFrom(original);
            EnrichedAttributes restored = converter.transformTo(av);

            assertThat(restored.getContainerTypeList()).hasSize(1);
            assertThat(restored.getContainerTypeList().get(0).getLastModifiedDateUtc())
                    .isCloseTo(date, 1000L); // within 1 second tolerance
        }
    }

    @Nested
    @DisplayName("PackageType.lastModifiedDateUtc — ISO format for SDK v1 visibility compatibility")
    class PackageTypeDateFormat {

        @Test
        @DisplayName("should serialize PackageType.lastModifiedDateUtc in ISO format with T separator")
        void shouldSerializeDateInIsoFormat() {
            Date date = new Date(1519750778000L); // 2018-02-27T16:59:38.000Z

            PackageType packageType = PackageType.builder()
                    .id(10)
                    .standardName("BOX")
                    .lastModifiedDateUtc(date)
                    .build();
            EnrichedAttributes attrs = EnrichedAttributes.builder()
                    .packageTypeList(List.of(packageType))
                    .containerTypeList(new ArrayList<>())
                    .transactionPartyList(new ArrayList<>())
                    .transactionLocationInfoList(new ArrayList<>())
                    .build();

            AttributeValue av = converter.transformFrom(attrs);

            assertThat(av.hasM()).isTrue();
            AttributeValue packageListAv = av.m().get("packageTypeList");
            assertThat(packageListAv.hasL()).isTrue();
            AttributeValue packageAv = packageListAv.l().get(0);
            String dateStr = packageAv.m().get("lastModifiedDateUtc").s();
            // Must contain T separator and Z timezone
            assertThat(dateStr).contains("T");
            assertThat(dateStr).endsWith("Z");
            assertThat(dateStr).doesNotContain(" ");
        }
    }
}
