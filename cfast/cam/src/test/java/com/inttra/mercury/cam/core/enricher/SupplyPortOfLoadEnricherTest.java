package com.inttra.mercury.cam.core.enricher;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.core.model.CarrierServicePort;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.service.external.CachingCarrierServicePortsService;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

@RunWith(MockitoJUnitRunner.class)
public class SupplyPortOfLoadEnricherTest {
    @Mock
    private CachingCarrierServicePortsService servicePortsService;

    @InjectMocks
    private SupplyPortOfLoadEnricher supplyPortOfLoadEnricher;

    @Test
    public void shouldEnrichSupplyWithPorts() {
        //given
        given(servicePortsService.getPorts(100))
                .willReturn(ImmutableList.of(
                        new CarrierServicePort(100, 1),
                        new CarrierServicePort(100, 1),
                        new CarrierServicePort(100, 2),
                        new CarrierServicePort(100, 3)));
        Supply supply = Supply.builder()
                .details(SupplyDetails.builder()
                        .supplyBy(SupplyBy.SERVICE)
                        .serviceId(100)
                        .tradeLane("AS-AF")
                        .build())
                .build();

        //when
        supplyPortOfLoadEnricher.enrich(supply);

        //then
        assertThat(supply.getPortsOfLoad()).contains(1, 2, 3);
        verify(servicePortsService).getPorts(100);
    }

    @Test
    public void shouldIgnoreSupplyWithSupplyByPort() {
        //given
        Supply supply = Supply.builder()
                .details(SupplyDetails.builder()
                        .supplyBy(SupplyBy.PORT)
                        .serviceId(100)
                        .tradeLane("AS-AF")
                        .build())
                .port(new Seaport(1000))
                .build();

        //when
        supplyPortOfLoadEnricher.enrich(supply);

        //then
        assertThat(supply.getPortsOfLoad()).isNull();
        verifyZeroInteractions(servicePortsService);
    }
}
