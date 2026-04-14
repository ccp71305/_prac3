package com.inttra.mercury.booking.dynamodb.converter;

import com.inttra.mercury.booking.rapidreservation.model.Range;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("RangeAttributeConverter")
class RangeAttributeConverterTest {

    private RangeAttributeConverter converter;

    @BeforeEach
    void setUp() {
        converter = new RangeAttributeConverter();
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
        @DisplayName("should serialize Range to DynamoDB Map")
        void validRange() {
            Range range = Range.builder()
                    .startingValue(1L)
                    .endingValue(100L)
                    .replenishAt(80L)
                    .build();

            AttributeValue result = converter.transformFrom(range);

            assertThat(result.hasM()).isTrue();
            assertThat(result.m().get("startingValue").n()).isEqualTo("1");
            assertThat(result.m().get("endingValue").n()).isEqualTo("100");
            assertThat(result.m().get("replenishAt").n()).isEqualTo("80");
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
        @DisplayName("should deserialize JSON to Range")
        void validJson() {
            String json = "{\"startingValue\":1,\"endingValue\":100,\"replenishAt\":80}";
            AttributeValue av = AttributeValue.builder().s(json).build();

            Range result = converter.transformTo(av);

            assertThat(result).isNotNull();
            assertThat(result.getStartingValue()).isEqualTo(1L);
            assertThat(result.getEndingValue()).isEqualTo(100L);
            assertThat(result.getReplenishAt()).isEqualTo(80L);
        }

        @Test
        @DisplayName("should ignore unknown properties")
        void unknownProperties() {
            String json = "{\"startingValue\":1,\"unknownField\":\"value\"}";
            AttributeValue av = AttributeValue.builder().s(json).build();

            Range result = converter.transformTo(av);

            assertThat(result).isNotNull();
            assertThat(result.getStartingValue()).isEqualTo(1L);
        }
    }

    @Nested
    @DisplayName("round-trip")
    class RoundTrip {

        @Test
        @DisplayName("should preserve data through serialize/deserialize cycle")
        void roundTrip() {
            Range original = Range.builder()
                    .startingValue(1000L)
                    .endingValue(9999L)
                    .replenishAt(8000L)
                    .build();

            AttributeValue av = converter.transformFrom(original);
            Range restored = converter.transformTo(av);

            assertThat(restored.getStartingValue()).isEqualTo(original.getStartingValue());
            assertThat(restored.getEndingValue()).isEqualTo(original.getEndingValue());
            assertThat(restored.getReplenishAt()).isEqualTo(original.getReplenishAt());
        }
    }

    @Nested
    @DisplayName("type and attributeValueType")
    class TypeInfo {

        @Test
        @DisplayName("should return Range enhanced type")
        void type() {
            assertThat(converter.type()).isEqualTo(EnhancedType.of(Range.class));
        }

        @Test
        @DisplayName("should return String attribute value type")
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
            // Simulate old SDK v1: Range stored as DynamoDB Map (M) via @DynamoDBDocument
            Map<String, AttributeValue> legacyMap = Map.of(
                "startingValue", AttributeValue.builder().n("100").build(),
                "endingValue", AttributeValue.builder().n("999").build(),
                "replenishAt", AttributeValue.builder().n("800").build()
            );
            AttributeValue av = AttributeValue.builder().m(legacyMap).build();

            Range result = converter.transformTo(av);

            assertThat(result).isNotNull();
            assertThat(result.getStartingValue()).isEqualTo(100L);
            assertThat(result.getEndingValue()).isEqualTo(999L);
            assertThat(result.getReplenishAt()).isEqualTo(800L);
        }
    }
}
