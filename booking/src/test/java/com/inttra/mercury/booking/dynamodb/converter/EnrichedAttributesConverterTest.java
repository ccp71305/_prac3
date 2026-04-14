package com.inttra.mercury.booking.dynamodb.converter;

import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.ArrayList;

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
}
