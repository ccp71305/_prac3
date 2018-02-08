package com.inttra.mercury.cam.supply.service;

import com.inttra.mercury.cam.core.model.CarrierServicePort;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.LocationIdentifierAssociation;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.service.external.CachingCarrierServicePortsService;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static java.util.Arrays.asList;
import static org.assertj.core.api.Java6Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class LocationHelperTest {

    @Mock
    private CachingCarrierServicePortsService cachingCarrierServicePortsServiceMock;

    @Mock
    private GeographyClient geographyClientMock;

    @InjectMocks
    private LocationHelper testInstance;

    @Test
    public void shouldReturnForecastPortsOfLoad() {
        //given
        int portOfLoadLocationId = 42;
        Geography portOfLoadGeography = createGeographyWithAssociations(portOfLoadLocationId,
                asList(
                        new LocationIdentifierAssociation("", 1, true),
                        new LocationIdentifierAssociation("", 2, true)
                ));
        given(geographyClientMock.getGeographyById(portOfLoadLocationId)).willReturn(Optional.of(portOfLoadGeography));

        //when
        Forecast forecast = createForecast(portOfLoadLocationId);
        Set<Integer> portOfLoadLocations = testInstance.getPortOfLoadLocations(forecast);

        //then
        assertThat(portOfLoadLocations).containsExactlyInAnyOrder(42, 1, 2);
    }

    @Test
    public void shouldReturnForecastPortsOfLoadExcludingInactiveLocations() {
        //given
        int portOfLoadLocationId = 42;
        Geography portOfLoadGeography = createGeographyWithAssociations(portOfLoadLocationId,
                asList(
                        new LocationIdentifierAssociation("", 1, false),
                        new LocationIdentifierAssociation("", 2, true)
                ));
        given(geographyClientMock.getGeographyById(portOfLoadLocationId)).willReturn(Optional.of(portOfLoadGeography));

        //when
        Forecast forecast = createForecast(portOfLoadLocationId);
        Set<Integer> portOfLoadLocations = testInstance.getPortOfLoadLocations(forecast);

        //then
        assertThat(portOfLoadLocations).containsExactlyInAnyOrder(42, 2);
    }

    @Test
    public void shouldReturnSupplyPortOfLoadsByService() {
        //given
        int serviceId = 1;
        String tradeLane = "AF-EU";
        Supply supply = createSupply();
        supply.getDetails().setSupplyBy(SupplyBy.SERVICE);
        supply.getDetails().setServiceId(serviceId);
        supply.getDetails().setTradeLane(tradeLane);

        List<CarrierServicePort> ports = asList(
                new CarrierServicePort(serviceId, 1),
                new CarrierServicePort(serviceId, 2));

        given(cachingCarrierServicePortsServiceMock.getPorts(serviceId, tradeLane)).willReturn(ports);

        //when
        Set<Integer> portOfLoadLocations = testInstance.getPortOfLoadLocations(supply);

        //then
        assertThat(portOfLoadLocations).containsExactlyInAnyOrder(1, 2);
    }

    @Test
    public void shouldReturnSupplyPortOfLoad() {
        //given
        Supply supply = createSupply();
        supply.setPort(Seaport.builder().locationId(1).build());
        supply.getDetails().setSupplyBy(SupplyBy.PORT);

        //when
        Set<Integer> portOfLoadLocations = testInstance.getPortOfLoadLocations(supply);

        //then
        assertThat(portOfLoadLocations).containsExactly(1);
    }

    private Supply createSupply() {
        Supply supply = new Supply();
        supply.setDetails(new SupplyDetails());
        return supply;
    }

    private Forecast createForecast(int portOfLoadLocationId) {
        Forecast forecast = new Forecast();
        forecast.setDetails(new ForecastDetails());
        forecast.getDetails().setPortOfLoad(Seaport.builder().locationId(portOfLoadLocationId).build());
        return forecast;
    }

    private Geography createGeographyWithAssociations(Integer locationId, List<LocationIdentifierAssociation> associations) {
        Geography geography = new Geography();
        geography.setLocationId(locationId);
        geography.setIdentifierAssociations(associations);
        return geography;
    }
}