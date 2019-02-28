package com.inttra.mercury.rates.commons.application.aliasing.configlookup;

import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.rates.commons.application.aliasing.ChargeCodeToDescriptionLookup;
import com.inttra.mercury.rates.commons.application.aliasing.config.ChargeCodeDescriptionConfig;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class ConfigChargeCodeToDescriptionLookupTest {
    private ChargeCodeToDescriptionLookup chargeCodeLookup;

    @Before
    public void setUp() {
        ChargeCodeDescriptionConfig config = new ChargeCodeDescriptionConfig();
        config.setChargeCodeToDescription(ImmutableMap.of("ASO", "Algerian Stamp Origin"));

        chargeCodeLookup = new ConfigChargeCodeToDescriptionLookup(config);
    }

    @Test
    public void shouldReturnDescriptionForExistingChargeCode() {
        //given
        //when
        Optional<String> chargeCodeDescription = chargeCodeLookup.lookupChargeCodeDescription("ASO");

        //then
        assertThat(chargeCodeDescription).hasValue("Algerian Stamp Origin");
    }

    @Test
    public void shouldReturnEmptyDescriptionForNonExistingChargeCode() {
        //given
        //when
        Optional<String> chargeCodeDescription = chargeCodeLookup.lookupChargeCodeDescription("ABC");

        //then
        assertThat(chargeCodeDescription).isEmpty();
    }

    @Test
    public void shouldReturnEmptyDescriptionForNull() {
        //given
        //when
        Optional<String> chargeCodeDescription = chargeCodeLookup.lookupChargeCodeDescription(null);

        //then
        assertThat(chargeCodeDescription).isEmpty();
    }
}
