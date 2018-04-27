package com.inttra.mercury.carrierservice;

import com.inttra.mercury.carrierservice.model.Continent;
import com.inttra.mercury.carrierservice.model.TradeLane;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class TradeLaneTest {
    @Test
    public void shouldGetOrigin() {
        assertThat(TradeLane.getOrigin("INCORRECT")).isNull();
        assertThat(TradeLane.getOrigin("AS-AF")).isEqualTo(Continent.AS);
        assertThat(TradeLane.getOrigin("NA-NA")).isEqualTo(Continent.NA);
        assertThat(TradeLane.getOrigin("EU-SA")).isEqualTo(Continent.EU);
        assertThat(TradeLane.getOrigin("OC-AS")).isEqualTo(Continent.OC);
    }

    @Test
    public void shouldGetDestination() {
        assertThat(TradeLane.getDestination("INCORRECT")).isNull();
        assertThat(TradeLane.getDestination("AS-AF")).isEqualTo(Continent.AF);
        assertThat(TradeLane.getDestination("NA-NA")).isEqualTo(Continent.NA);
        assertThat(TradeLane.getDestination("EU-SA")).isEqualTo(Continent.SA);
        assertThat(TradeLane.getDestination("OC-AS")).isEqualTo(Continent.AS);
    }
}
