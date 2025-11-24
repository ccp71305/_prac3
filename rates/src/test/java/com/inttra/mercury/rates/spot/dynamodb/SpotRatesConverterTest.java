package com.inttra.mercury.rates.spot.dynamodb;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.inttra.mercury.rates.spot.model.canonical.SpotRates;

class SpotRatesConverterTest {

    private SpotRatesConverter converter;

    @BeforeEach
    void setUp() {
        converter = new SpotRatesConverter();
    }

    @Test
    void convert_shouldReturnUncompressedString_whenDataIsBelowMaxSize() {
        // Given
        SpotRates spotRates = SpotRates.builder()
                .spotRateId("SR123")
                .carrierScac("MAEU")
                .carrierName("Maersk Line")
                .originUnloc("USNYC")
                .originDisplayName("New York")
                .destinationUnloc("CNSHA")
                .destinationDisplayName("Shanghai")
                .validFromDate(new Date())
                .validToDate(new Date())
                .scheduleRates(new ArrayList<>())
                .termsAndConditionsUrl("http://example.com/terms")
                .customerSupportUrl("http://example.com/support")
                .build();

        // When
        String result = converter.convert(spotRates);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).startsWith("com.inttra.mercury.rates.spot.model.canonical.SpotRates:");
        assertThat(result).contains("SR123");
        assertThat(result).contains("MAEU");
        assertThat(result).doesNotContain("|"); // Not compressed
    }

    @Test
    void convert_shouldReturnCompressedString_whenDataExceedsMaxSize() {
        // Given - Create large object by adding many schedule rates
        SpotRates spotRates = SpotRates.builder()
                .spotRateId("SR123")
                .carrierScac("MAEU")
                .carrierName("Maersk Line")
                .originUnloc("USNYC")
                .originDisplayName("New York")
                .destinationUnloc("CNSHA")
                .destinationDisplayName("Shanghai")
                .validFromDate(new Date())
                .validToDate(new Date())
                .scheduleRates(new ArrayList<>())
                .termsAndConditionsUrl("http://example.com/terms" + "x".repeat(350000)) // Make it large
                .customerSupportUrl("http://example.com/support")
                .build();

        // When
        String result = converter.convert(spotRates);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).contains("|"); // Compressed format
        assertThat(result).contains("com.inttra.mercury.rates.spot.model.canonical.SpotRates:");
        String[] parts = result.split(":", 2);
        assertThat(parts[0]).contains("|");
        String[] sizeParts = parts[0].split("\\|");
        assertThat(Integer.parseInt(sizeParts[0])).isGreaterThan(300 * 1024); // Original size > 300KB
    }

    @Test
    void convert_shouldThrowException_whenSerializationFails() {
        // Given - SpotRates is null
        SpotRates spotRates = null;

        // When/Then
        assertThatThrownBy(() -> converter.convert(spotRates))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void unconvert_shouldDeserializeUncompressedString() {
        // Given
        SpotRates original = SpotRates.builder()
                .spotRateId("SR456")
                .carrierScac("MSCU")
                .carrierName("MSC")
                .originUnloc("DEHAM")
                .originDisplayName("Hamburg")
                .destinationUnloc("USNYC")
                .destinationDisplayName("New York")
                .validFromDate(new Date())
                .validToDate(new Date())
                .scheduleRates(new ArrayList<>())
                .termsAndConditionsUrl("http://example.com/terms")
                .customerSupportUrl("http://example.com/support")
                .build();
        String serialized = converter.convert(original);

        // When
        SpotRates result = converter.unconvert(serialized);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getSpotRateId()).isEqualTo("SR456");
        assertThat(result.getCarrierScac()).isEqualTo("MSCU");
        assertThat(result.getCarrierName()).isEqualTo("MSC");
        assertThat(result.getOriginUnloc()).isEqualTo("DEHAM");
        assertThat(result.getDestinationUnloc()).isEqualTo("USNYC");
    }


    @Test
    void unconvert_shouldThrowException_whenStringIsInvalid() {
        // Given
        String invalidString = "invalid:data";

        // When/Then
        assertThatThrownBy(() -> converter.unconvert(invalidString))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void unconvert_shouldThrowException_whenClassNotFound() {
        // Given
        String invalidClassString = "com.invalid.NonExistentClass:{\"spotRateId\":\"SR123\"}";

        // When/Then
        assertThatThrownBy(() -> converter.unconvert(invalidClassString))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void unconvert_shouldThrowException_whenJsonIsInvalid() {
        // Given
        String invalidJsonString = "com.inttra.mercury.rates.spot.model.canonical.SpotRates:{invalid json}";

        // When/Then
        assertThatThrownBy(() -> converter.unconvert(invalidJsonString))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void unconvert_shouldThrowException_whenCompressedDataIsCorrupted() {
        // Given
        String corruptedCompressed = "12345|com.inttra.mercury.rates.spot.model.canonical.SpotRates:notBase64Data!!!";

        // When/Then
        assertThatThrownBy(() -> converter.unconvert(corruptedCompressed))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void roundTrip_shouldPreserveData_forSmallObject() {
        // Given
        SpotRates original = SpotRates.builder()
                .spotRateId("SR999")
                .carrierScac("HLCU")
                .carrierName("Hapag-Lloyd")
                .originUnloc("NLRTM")
                .originDisplayName("Rotterdam")
                .destinationUnloc("BRSSZ")
                .destinationDisplayName("Santos")
                .validFromDate(new Date(1700000000000L))
                .validToDate(new Date(1800000000000L))
                .scheduleRates(new ArrayList<>())
                .termsAndConditionsUrl("http://example.com/terms")
                .customerSupportUrl("http://example.com/support")
                .build();

        // When
        String serialized = converter.convert(original);
        SpotRates deserialized = converter.unconvert(serialized);

        // Then
        assertThat(deserialized.getSpotRateId()).isEqualTo(original.getSpotRateId());
        assertThat(deserialized.getCarrierScac()).isEqualTo(original.getCarrierScac());
        assertThat(deserialized.getCarrierName()).isEqualTo(original.getCarrierName());
        assertThat(deserialized.getOriginUnloc()).isEqualTo(original.getOriginUnloc());
        assertThat(deserialized.getDestinationUnloc()).isEqualTo(original.getDestinationUnloc());
        assertThat(deserialized.getTermsAndConditionsUrl()).isEqualTo(original.getTermsAndConditionsUrl());
    }
    @Test
    void convert_shouldHandleNullFields() {
        // Given
        SpotRates spotRates = SpotRates.builder()
                .spotRateId("SR111")
                .carrierScac(null)
                .carrierName(null)
                .originUnloc(null)
                .destinationUnloc(null)
                .build();

        // When
        String result = converter.convert(spotRates);

        // Then
        assertThat(result).isNotNull();
        SpotRates deserialized = converter.unconvert(result);
        assertThat(deserialized.getSpotRateId()).isEqualTo("SR111");
        assertThat(deserialized.getCarrierScac()).isNull();
        assertThat(deserialized.getCarrierName()).isNull();
    }
}
