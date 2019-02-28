package com.inttra.mercury.rates.commons.application.aliasing.configlookup;

import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.rates.commons.application.aliasing.RateBasisToInttraLookup;
import com.inttra.mercury.rates.commons.application.aliasing.config.RateBasisToInttraConfig;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class ConfigRateBasisToInttraLookupTest {
    private RateBasisToInttraLookup rateBasisLookup;

    @Before
    public void setUp() {
        RateBasisToInttraConfig config = new RateBasisToInttraConfig();
        config.setRateBasisToInttra(ImmutableMap.of("PER_CONTAINER", "PER_CONTAINER"));

        rateBasisLookup = new ConfigRateBasisToInttraLookup(config);
    }

    @Test
    public void shouldReturnInttraRateBasisForExistingRateBasis() {
        //given
        //when
        Optional<String> rateBasis = rateBasisLookup.lookupInttraRateBasis("PER_CONTAINER");

        //then
        assertThat(rateBasis).hasValue("PER_CONTAINER");
    }

    @Test
    public void shouldReturnEmptyInttraRateBasisForNonExistingRateBasis() {
        //given
        //when
        Optional<String> rateBasis = rateBasisLookup.lookupInttraRateBasis("ABC");

        //then
        assertThat(rateBasis).isEmpty();
    }

    @Test
    public void shouldReturnEmptyInttraRateBasisForNull() {
        //given
        //when
        Optional<String> rateBasis = rateBasisLookup.lookupInttraRateBasis(null);

        //then
        assertThat(rateBasis).isEmpty();
    }
}