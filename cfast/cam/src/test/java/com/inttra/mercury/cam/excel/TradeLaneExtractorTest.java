package com.inttra.mercury.cam.excel;

import com.inttra.atlantida.helper.ErrorString;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class TradeLaneExtractorTest {
    private TradeLaneExtractor tradeLaneExtractor = new TradeLaneExtractor();

    @Test
    public void shouldFailOnNullValue() {
        //given
        final List<ErrorString> errors = new ArrayList<>();
        final String tradelane = null;

        //when //then
        assertThat(tradeLaneExtractor.extract(tradelane, errors)).isEmpty();
        assertThat(errors).isNotEmpty();
        assertThat(errors.get(0).asString()).isEqualTo("Trade Lane cannot be empty");
    }

    @Test
    public void shouldFailOnEmptyValue() {
        //given
        final List<ErrorString> errors = new ArrayList<>();
        final String tradelane = "";

        //when //then
        assertThat(tradeLaneExtractor.extract(tradelane, errors)).isEmpty();
        assertThat(errors).isNotEmpty();
        assertThat(errors.get(0).asString()).isEqualTo("Trade Lane cannot be empty");
    }

    @Test
    public void shouldExtractIntraContinentsCorrectly() {
        //given
        List<ErrorString> errors = new ArrayList<>();
        String tradelane = "Intra-Australia / Oceania";
        String extractedValue = "OC-OC";

        //when //then
        assertThat(tradeLaneExtractor.extract(tradelane, errors)).hasValue(extractedValue);
    }


    @Test
    public void shouldExtractContinentsCorrectly() {
        //given
        List<ErrorString> errors = new ArrayList<>();
        String tradelane = "Australia / Oceania - South America";
        String extractedValue = "OC-SA";

        //when //then
        assertThat(tradeLaneExtractor.extract(tradelane, errors)).hasValue(extractedValue);
    }

    @Test
    public void shouldFailExtractionWithOneContinent() {
        //given
        List<ErrorString> errors = new ArrayList<>();
        String tradelane = "Africa";
        String errorMessage = "Invalid trade lane 'Africa'.";

        //when //then
        assertThat(tradeLaneExtractor.extract(tradelane, errors)).isEmpty();
        assertThat(errors).isNotEmpty();
        assertThat(errors.get(0).asString()).isEqualTo(errorMessage);
    }

    @Test
    public void shouldFailExtractionWithMoreThanTwoContinents() {
        //given
        List<ErrorString> errors = new ArrayList<>();
        String tradelane = "Africa - Europe - Asia";
        String errorMessage = "Invalid trade lane 'Africa - Europe - Asia'.";

        //when //then
        assertThat(tradeLaneExtractor.extract(tradelane, errors)).isEmpty();
        assertThat(errors).isNotEmpty();
        assertThat(errors.get(0).asString()).isEqualTo(errorMessage);
    }

    @Test
    public void shouldFailExtractionNotKnownContinent() {
        //given
        List<ErrorString> errors = new ArrayList<>();
        String tradelane = "Africa - Laplandia";
        String errorMessage = "Invalid trade lane 'Africa - Laplandia'.";

        //when //then
        assertThat(tradeLaneExtractor.extract(tradelane, errors)).isEmpty();
        assertThat(errors).isNotEmpty();
        assertThat(errors.get(0).asString()).isEqualTo(errorMessage);
    }
}