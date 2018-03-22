package com.inttra.mercury.carrierservice;

import com.inttra.mercury.carrierservice.model.CarrierService;
import com.inttra.mercury.carrierservice.model.Continent;
import com.inttra.mercury.carrierservice.model.Direction;
import com.inttra.mercury.carrierservice.model.ServicePort;
import com.inttra.mercury.carrierservice.model.TradeLane;
import com.inttra.mercury.carrierservice.persistence.CarrierServiceDao;
import com.inttra.mercury.carrierservice.resources.TradeLaneResource;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class TradeLaneResourceTest {
    @Mock
    private CarrierServiceDao carrierServiceDao;

    @InjectMocks
    private TradeLaneResource tradeLaneResource;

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

    @Test
    public void shouldGetTradeLaneByServiceAndPort() {
        //given
        ArrayList<ServicePort> ports = new ArrayList<>();
        ports.add(new ServicePort(10, 1000, 100, Direction.X, 1, 1, Continent.AF));
        ports.add(new ServicePort(10, 1000, 200, Direction.X, 2, 1, Continent.AF));
        ports.add(new ServicePort(10, 1000, 300, Direction.X, 3, 33, Continent.AS));
        CarrierService service = new CarrierService(10, "Name", 1, ports);
        given(carrierServiceDao.getCarrierServiceById(10)).willReturn(service);

        //when
        Optional<TradeLane> tradeLane = tradeLaneResource.getTradeLane(10, 100);

        //then
        assertThat(tradeLane).isPresent()
                .hasValue(new TradeLane(Continent.AF, Continent.AS));
    }

    @Test
    public void shouldGetTradeLaneByService() {
        //given
        ArrayList<ServicePort> ports = new ArrayList<>();
        ports.add(new ServicePort(10, 1000, 100, Direction.X, 1, 1, Continent.EU));
        ports.add(new ServicePort(10, 1000, 300, Direction.X, 3, 33, Continent.NA));
        CarrierService service = new CarrierService(10, "Name", 1, ports);
        given(carrierServiceDao.getCarrierServiceById(10)).willReturn(service);

        //when
        Optional<TradeLane> tradeLane = tradeLaneResource.getTradeLane(10, null);

        //then
        assertThat(tradeLane).isPresent()
                .hasValue(new TradeLane(Continent.EU, Continent.NA));
    }
}
