package com.inttra.mercury.booking.dynamodb.converter;

import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRates;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.Collections;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("SpotRatesAttributeConverter")
class SpotRatesAttributeConverterTest {

    private SpotRatesAttributeConverter converter;

    @BeforeEach
    void setUp() {
        converter = new SpotRatesAttributeConverter();
    }

    private SpotRates sampleSpotRates() {
        return SpotRates.builder()
                .spotRateId("SR-001")
                .carrierScac("MAEU")
                .carrierName("Maersk")
                .originUnloc("USNYC")
                .originDisplayName("New York")
                .destinationUnloc("GBLON")
                .destinationDisplayName("London")
                .validFromDate(new Date(1700000000000L))
                .validToDate(new Date(1700100000000L))
                .scheduleRates(Collections.emptyList())
                .termsAndConditionsUrl("https://example.com/terms")
                .customerSupportUrl("https://example.com/support")
                .build();
    }

    @Nested
    @DisplayName("transformFrom")
    class TransformFrom {

        @Test
        @DisplayName("should return nul attribute for null input")
        void nullInput() {
            AttributeValue result = converter.transformFrom(null);
            assertThat(result.nul()).isTrue();
        }

        @Test
        @DisplayName("should serialize SpotRates with className prefix")
        void validSpotRates() {
            SpotRates rates = sampleSpotRates();

            AttributeValue result = converter.transformFrom(rates);

            assertThat(result.s()).isNotNull();
            assertThat(result.s()).startsWith(SpotRates.class.getName() + ":");
        }

        @Test
        @DisplayName("should contain JSON data after className prefix")
        void containsJsonData() {
            SpotRates rates = sampleSpotRates();

            AttributeValue result = converter.transformFrom(rates);
            String s = result.s();
            String jsonPart = s.substring(s.indexOf(':') + 1);

            assertThat(jsonPart).contains("\"spotRateId\"");
            assertThat(jsonPart).contains("SR-001");
            assertThat(jsonPart).contains("MAEU");
        }

        @Test
        @DisplayName("should compress when payload exceeds 300KB")
        void compressLargePayload() {
            // Build a SpotRates with a very long field to exceed 300KB
            String longString = "x".repeat(350_000);
            SpotRates rates = SpotRates.builder()
                    .spotRateId(longString)
                    .build();

            AttributeValue result = converter.transformFrom(rates);
            String s = result.s();

            // Compressed format: "size|className:base64data"
            assertThat(s).contains("|");
            String[] parts = s.split(":", 2);
            assertThat(parts[0]).contains("|");
            assertThat(parts[0]).contains(SpotRates.class.getName());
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
        @DisplayName("should deserialize className:json format")
        void validClassNameJson() {
            String json = "{\"spotRateId\":\"SR-001\",\"carrierScac\":\"MAEU\"}";
            String s = SpotRates.class.getName() + ":" + json;
            AttributeValue av = AttributeValue.builder().s(s).build();

            SpotRates result = converter.transformTo(av);

            assertThat(result).isNotNull();
            assertThat(result.getSpotRateId()).isEqualTo("SR-001");
            assertThat(result.getCarrierScac()).isEqualTo("MAEU");
        }

        @Test
        @DisplayName("should ignore unknown JSON properties")
        void unknownProperties() {
            String json = "{\"spotRateId\":\"SR-001\",\"unknownField\":\"value\"}";
            String s = SpotRates.class.getName() + ":" + json;
            AttributeValue av = AttributeValue.builder().s(s).build();

            SpotRates result = converter.transformTo(av);

            assertThat(result).isNotNull();
            assertThat(result.getSpotRateId()).isEqualTo("SR-001");
        }

        @Test
        @DisplayName("should throw for malformed data")
        void malformedData() {
            AttributeValue av = AttributeValue.builder().s("invalidformat").build();

            assertThatThrownBy(() -> converter.transformTo(av))
                    .isInstanceOf(Exception.class);
        }
    }

    @Nested
    @DisplayName("round-trip")
    class RoundTrip {

        @Test
        @DisplayName("should preserve data through serialize/deserialize cycle")
        void roundTrip() {
            SpotRates original = sampleSpotRates();

            AttributeValue av = converter.transformFrom(original);
            SpotRates restored = converter.transformTo(av);

            assertThat(restored.getSpotRateId()).isEqualTo(original.getSpotRateId());
            assertThat(restored.getCarrierScac()).isEqualTo(original.getCarrierScac());
            assertThat(restored.getOriginUnloc()).isEqualTo(original.getOriginUnloc());
            assertThat(restored.getDestinationUnloc()).isEqualTo(original.getDestinationUnloc());
            assertThat(restored.getValidFromDate()).isEqualTo(original.getValidFromDate());
            assertThat(restored.getValidToDate()).isEqualTo(original.getValidToDate());
        }

        @Test
        @DisplayName("should preserve data through compressed round-trip")
        void compressedRoundTrip() {
            String longString = "x".repeat(350_000);
            SpotRates original = SpotRates.builder()
                    .spotRateId(longString)
                    .carrierScac("HLCU")
                    .build();

            AttributeValue av = converter.transformFrom(original);
            SpotRates restored = converter.transformTo(av);

            assertThat(restored.getSpotRateId()).isEqualTo(original.getSpotRateId());
            assertThat(restored.getCarrierScac()).isEqualTo(original.getCarrierScac());
        }
    }

    @Nested
    @DisplayName("type and attributeValueType")
    class TypeInfo {

        @Test
        @DisplayName("should return SpotRates enhanced type")
        void type() {
            assertThat(converter.type()).isEqualTo(EnhancedType.of(SpotRates.class));
        }

        @Test
        @DisplayName("should return String attribute value type")
        void attributeValueType() {
            assertThat(converter.attributeValueType()).isEqualTo(AttributeValueType.S);
        }
    }
}
