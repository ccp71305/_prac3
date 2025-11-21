package com.inttra.mercury.rates.spot.dynamodb;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

class DateToEpochSecondTest {

    private DateToEpochSecond converter;

    @BeforeEach
    void setUp() {
        converter = new DateToEpochSecond();
    }

    @Test
    void convert_shouldConvertDateToEpochSeconds() {
        // Given
        Date date = new Date(1700000000000L); // Nov 14, 2023
        Long expectedEpochSeconds = 1700000000L;

        // When
        Long result = converter.convert(date);

        // Then
        assertThat(result).isEqualTo(expectedEpochSeconds);
    }

    @Test
    void unconvert_shouldConvertEpochSecondsToDate() {
        // Given
        Long epochSeconds = 1700000000L;
        Date expectedDate = new Date(1700000000000L);

        // When
        Date result = converter.unconvert(epochSeconds);

        // Then
        assertThat(result).isEqualTo(expectedDate);
    }

    @Test
    void convertAndUnconvert_shouldPreserveDate() {
        // Given
        Date originalDate = new Date(1732176000000L); // Nov 21, 2025

        // When
        Long epochSeconds = converter.convert(originalDate);
        Date result = converter.unconvert(epochSeconds);

        // Then
        assertThat(result).isEqualTo(originalDate);
    }

    @Test
    void convert_shouldHandleEpoch() {
        // Given
        Date epoch = new Date(0L);
        Long expectedEpochSeconds = 0L;

        // When
        Long result = converter.convert(epoch);

        // Then
        assertThat(result).isEqualTo(expectedEpochSeconds);
    }

    @Test
    void unconvert_shouldHandleZeroEpochSeconds() {
        // Given
        Long epochSeconds = 0L;
        Date expectedDate = new Date(0L);

        // When
        Date result = converter.unconvert(epochSeconds);

        // Then
        assertThat(result).isEqualTo(expectedDate);
    }

    @Test
    void convert_shouldHandleCurrentTime() {
        // Given
        Date now = new Date();

        // When
        Long epochSeconds = converter.convert(now);
        Date reconstructed = converter.unconvert(epochSeconds);

        // Then
        // Due to precision loss (milliseconds to seconds), we compare with tolerance
        long diff = Math.abs(now.getTime() - reconstructed.getTime());
        assertThat(diff).isLessThan(1000L); // Within 1 second
    }
}
