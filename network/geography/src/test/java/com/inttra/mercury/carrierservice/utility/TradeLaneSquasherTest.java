package com.inttra.mercury.carrierservice.utility;

import com.inttra.mercury.geography.model.Continent;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;


public class TradeLaneSquasherTest {

    private final TradeLaneSquasher tradeLaneSquasher = new TradeLaneSquasher();

    @Test
    public void shouldSquashEmptyList() {
        //given
        List<Continent> tradeLane = Collections.emptyList();

        //when
        final List<Continent> squashedTradeLane = tradeLaneSquasher.squash(tradeLane);

        //then
        assertThat(squashedTradeLane).isEmpty();
    }

    @Test
    public void shouldNotSquashStrictlyAlternatingList() {
        //given
        List<Continent> tradeLane = Arrays.asList(Continent.AF, Continent.EU, Continent.AF, Continent.EU, Continent.AF);

        //when
        final List<Continent> squashedTradeLane = tradeLaneSquasher.squash(tradeLane);

        //then
        assertThat(squashedTradeLane).isEqualTo(tradeLane);
    }

    @Test
    public void shouldSquashToDouble() {
        //given
        List<Continent> tradeLane = Arrays.asList(Continent.AF, Continent.AF, Continent.AF, Continent.AF, Continent.AF);

        //when
        final List<Continent> squashedTradeLane = tradeLaneSquasher.squash(tradeLane);

        //then
        assertThat(squashedTradeLane).isEqualTo(Arrays.asList(Continent.AF, Continent.AF));
    }

    @Test
    public void shouldSquash() {
        //given
        List<Continent> tradeLane = Arrays.asList(Continent.AF, Continent.AF, Continent.AF, Continent.EU, Continent.EU,
                Continent.NA, Continent.NA, Continent.NA, Continent.SA);

        //when
        final List<Continent> squashedTradeLane = tradeLaneSquasher.squash(tradeLane);

        //then
        assertThat(squashedTradeLane).isEqualTo(Arrays.asList(
                Continent.AF, Continent.AF, Continent.EU, Continent.EU, Continent.NA, Continent.NA, Continent.SA));
    }
}
