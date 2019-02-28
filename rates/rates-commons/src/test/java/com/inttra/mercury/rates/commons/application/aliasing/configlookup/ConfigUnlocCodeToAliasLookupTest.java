package com.inttra.mercury.rates.commons.application.aliasing.configlookup;

import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.rates.commons.application.aliasing.UnlocCodeToAliasLookup;
import com.inttra.mercury.rates.commons.application.aliasing.config.UnlocCodeToAliasConfig;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class ConfigUnlocCodeToAliasLookupTest {
    private UnlocCodeToAliasLookup unlocCodeLookup;

    @Before
    public void setUp() {
        UnlocCodeToAliasConfig config = new UnlocCodeToAliasConfig();
        config.setUnlocCodeToAlias(ImmutableMap.of("USNWK", "USEWR"));

        unlocCodeLookup = new ConfigUnlocCodeToAliasLookup(config);
    }

    @Test
    public void shouldReturnAliasForExistingUnlocCode() {
        //given
        //when
        Optional<String> alias = unlocCodeLookup.lookupUnlocCodeAlias("USNWK");

        //then
        assertThat(alias).hasValue("USEWR");
    }

    @Test
    public void shouldReturnEmptyAliasForNonExistingUnlocCode() {
        //given
        //when
        Optional<String> alias = unlocCodeLookup.lookupUnlocCodeAlias("ABC");

        //then
        assertThat(alias).isEmpty();
    }

    @Test
    public void shouldReturnEmptyAliasForNull() {
        //given
        //when
        Optional<String> alias = unlocCodeLookup.lookupUnlocCodeAlias(null);

        //then
        assertThat(alias).isEmpty();
    }
}