package com.inttra.mercury.rates.commons.application.aliasing.configlookup;

import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.rates.commons.application.aliasing.TradeLaneToDescriptionLookup;
import com.inttra.mercury.rates.commons.application.aliasing.config.TradeLaneDescriptionConfig;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class ConfigTradeLaneToDescriptionLookupTest {
    private TradeLaneToDescriptionLookup tradeLaneDescriptionLookup;

    @Before
    public void setUp() {
        TradeLaneDescriptionConfig config = new TradeLaneDescriptionConfig();
        config.setTradeLaneToDescription(ImmutableMap.of("A2S", "FAR EAST (NORTH & CHINA) - OCEANIA (AUSTRALIA & PACIFIC ISLANDS)"));

        tradeLaneDescriptionLookup = new ConfigTradeLaneToDescriptionLookup(config);
    }

    @Test
    public void shouldReturnDescriptionForExistingTradeLane() {
        //given
        //when
        Optional<String> tradeLaneDescription = tradeLaneDescriptionLookup.lookupTradeLaneDescription("A2S");

        //then
        assertThat(tradeLaneDescription).hasValue("FAR EAST (NORTH & CHINA) - OCEANIA (AUSTRALIA & PACIFIC ISLANDS)");
    }

    @Test
    public void shouldReturnDescriptionForExistingTradeLaneWithSpaces() {
        //given
        //when
        Optional<String> tradeLaneDescription = tradeLaneDescriptionLookup.lookupTradeLaneDescription(" A2S ");

        //then
        assertThat(tradeLaneDescription).hasValue("FAR EAST (NORTH & CHINA) - OCEANIA (AUSTRALIA & PACIFIC ISLANDS)");
    }

    @Test
    public void shouldReturnDescriptionForExistingTradeLaneWithInLowerCase() {
        //given
        //when
        Optional<String> tradeLaneDescription = tradeLaneDescriptionLookup.lookupTradeLaneDescription("a2s");

        //then
        assertThat(tradeLaneDescription).hasValue("FAR EAST (NORTH & CHINA) - OCEANIA (AUSTRALIA & PACIFIC ISLANDS)");
    }

    @Test
    public void shouldReturnDescriptionForExistingTradeLaneWithInCamelcase() {
        //given
        //when
        Optional<String> tradeLaneDescription = tradeLaneDescriptionLookup.lookupTradeLaneDescription("A2s");

        //then
        assertThat(tradeLaneDescription).hasValue("FAR EAST (NORTH & CHINA) - OCEANIA (AUSTRALIA & PACIFIC ISLANDS)");
    }

    @Test
    public void shouldReturnEmptyDescriptionForNonExistingTradeLane() {
        //given
        //when
        Optional<String> tradeLaneDescription = tradeLaneDescriptionLookup.lookupTradeLaneDescription("ABC");

        //then
        assertThat(tradeLaneDescription).isEmpty();
    }

    @Test
    public void shouldReturnEmptyDescriptionForNull() {
        //given
        //when
        Optional<String> tradeLaneDescription = tradeLaneDescriptionLookup.lookupTradeLaneDescription(null);

        //then
        assertThat(tradeLaneDescription).isEmpty();
    }
}