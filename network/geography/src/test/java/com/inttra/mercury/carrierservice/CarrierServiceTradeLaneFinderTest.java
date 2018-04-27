package com.inttra.mercury.carrierservice;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.carrierservice.model.Continent;
import com.inttra.mercury.carrierservice.model.Direction;
import com.inttra.mercury.carrierservice.model.ServicePort;
import com.inttra.mercury.carrierservice.model.TradeLane;
import org.junit.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class CarrierServiceTradeLaneFinderTest {
    private final List<ServicePort> ports_AF_AS_AF_OC = ImmutableList.of(
            createPort(10, Continent.AF, 1),
            createPort(20, Continent.AF, 2),
            createPort(30, Continent.AS, 3),
            createPort(40, Continent.AS, 4),
            createPort(50, Continent.AF, 5),
            createPort(60, Continent.AF, 6),
            createPort(70, Continent.OC, 7),
            createPort(80, Continent.OC, 8)
    );

    @Test
    public void shouldDefineTradeLaneByPort() {
        //given
        CarrierServiceTradeLaneFinder tradeLaneFinder = new CarrierServiceTradeLaneFinder(ports_AF_AS_AF_OC);

        //when
        Optional<TradeLane> afToOcTradeLane = tradeLaneFinder.getTradeLane(60);
        Optional<TradeLane> intraOcTradeLane = tradeLaneFinder.getTradeLane(70);

        //then
        assertThat(afToOcTradeLane).isPresent()
                .hasValue(new TradeLane(Continent.AF, Continent.OC));

        assertThat(intraOcTradeLane).isPresent()
                .hasValue(new TradeLane(Continent.OC, Continent.OC));
    }

    @Test
    public void shouldDefineMostWideTradeLaneForNoPort() {
        //given
        CarrierServiceTradeLaneFinder tradeLaneFinder = new CarrierServiceTradeLaneFinder(ports_AF_AS_AF_OC);

        //when
        Optional<TradeLane> mostWideTradeLane = tradeLaneFinder.getTradeLane();

        //then
        assertThat(mostWideTradeLane).isPresent()
                .hasValue(new TradeLane(Continent.AF, Continent.OC));
    }

    @Test
    public void shouldFindNoTradeLaneForNotIncludedPort() {
        //given
        CarrierServiceTradeLaneFinder tradeLaneFinder = new CarrierServiceTradeLaneFinder(ports_AF_AS_AF_OC);

        //when
        Optional<TradeLane> mostWideTradeLane = tradeLaneFinder.getTradeLane(999);

        //then
        assertThat(mostWideTradeLane).isEmpty();
    }

    @Test
    public void shouldFindNoTradeLaneForNoServicePorts() {
        //given
        CarrierServiceTradeLaneFinder tradeLaneFinder = new CarrierServiceTradeLaneFinder(null);

        //when
        Optional<TradeLane> mostWideTradeLane = tradeLaneFinder.getTradeLane(10);

        //then
        assertThat(mostWideTradeLane).isEmpty();
    }

    private ServicePort createPort(int locationId, Continent continent, int portOrder) {
        return new ServicePort(1, 100, locationId, Direction.X, portOrder, -1, continent);
    }
}
