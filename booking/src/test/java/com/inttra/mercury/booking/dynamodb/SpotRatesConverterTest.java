package com.inttra.mercury.booking.dynamodb;


import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRates;
import com.inttra.mercury.booking.util.GZip;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.Base64;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class SpotRatesConverterTest {

    @Test
    public void unconvert_returnsSpotRatesForValidCompressedInput() throws IOException {
        String compressedData = "100|com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRates:compressedBase64Data";
        byte[] compressedBytes = GZip.compress("{\"spotRateId\":\"100\"}".getBytes(Charset.forName("UTF-8")));
        String base64Compressed = Base64.getEncoder().encodeToString(compressedBytes);
        String input = compressedData.replace("compressedBase64Data", base64Compressed);

        SpotRates result = new SpotRatesConverter().unconvert(input);

        Assertions.assertThat(result).isNotNull();
        Assertions.assertThat(result.getSpotRateId()).isEqualTo("100");
    }

    @Test
    public void unconvert_returnsSpotRatesForValidUncompressedInput() {
        String input = "com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRates:{\"spotRateId\":\"200\"}";

        SpotRates result = new SpotRatesConverter().unconvert(input);

        Assertions.assertThat(result).isNotNull();
        Assertions.assertThat(result.getSpotRateId()).isEqualTo("200");
    }

    @Test
    public void unconvert_throwsExceptionForInvalidInputFormat() {
        String invalidInput = "invalidFormat";

        Assertions.assertThatThrownBy(() -> new SpotRatesConverter().unconvert(invalidInput))
                .isInstanceOf(IllegalArgumentException.class);
    }

    
    @Test
    public void convert_returnsUncompressedStringWhenDataWithinMaxSize() {
        SpotRates spotRates = new SpotRates();
        spotRates.setSpotRateId("100");

        String result = new SpotRatesConverter().convert(spotRates);

        Assertions.assertThat(result).doesNotContain("|");
        Assertions.assertThat(result).contains(":");
    }

    @Test
    public void convert_throwsExceptionForSerializationError() {
        SpotRates spotRates = mock(SpotRates.class);
        when(spotRates.getSpotRateId()).thenThrow(new RuntimeException("Serialization error"));

        Assertions.assertThatThrownBy(() -> new SpotRatesConverter().convert(spotRates))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
