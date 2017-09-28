package com.inttra.mercury.carrierservice;

import com.inttra.mercury.carrierservice.model.Continent;
import com.inttra.mercury.carrierservice.model.TradeLane;
import com.inttra.mercury.carrierservice.resources.TradeLaneResource;
import org.junit.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class TradeLaneResourceTest {
    private TradeLaneResource tradeLaneResource = new TradeLaneResource();

    @Test
    public void shouldReturnAllPossibleTradeLanes() {
        //given
        int continentsCount = Continent.values().length;

        //when
        List<TradeLane> tradeLanes = tradeLaneResource.getTradeLanes();

        //then
        assertThat(tradeLanes).hasSize(continentsCount * continentsCount);
        for (TradeLane lane : tradeLanes) {
            assertThat(lane.getKey()).isNotBlank();
            assertThat(lane.getTitle()).isNotBlank();
        }
    }
}
