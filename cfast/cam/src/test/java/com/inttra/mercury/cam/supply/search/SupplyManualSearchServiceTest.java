package com.inttra.mercury.cam.supply.search;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.core.model.CarrierServicePort;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.service.external.CachingCarrierServicePortsService;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import org.junit.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

public class SupplyManualSearchServiceTest {
    private CachingCarrierServicePortsService cachingCarrierServicePortsService = mock(CachingCarrierServicePortsService.class);
    private SupplyManualSearchService manualSearchService = new SupplyManualSearchService(cachingCarrierServicePortsService);

    private final Supply supply1 = Supply.builder()
            .details(SupplyDetails.builder()
                    .carrierParticipantId(120)
                    .contractId("190|ABC||")
                    .serviceId(365)
                    .supplyBy(SupplyBy.PORT)
                    .build())
            .globalParticipantId(190)
            .rateType(RateType.FAK)
            .yearAndWeek(201747)
            .port(new Seaport(10000))
            .build();

    private final Supply supply2 = Supply.builder()
            .details(SupplyDetails.builder()
                    .carrierParticipantId(124)
                    .contractId("190|XYZ||")
                    .serviceId(500)
                    .supplyBy(SupplyBy.PORT)
                    .build())
            .globalParticipantId(190)
            .rateType(RateType.NAC)
            .yearAndWeek(201747)
            .port(new Seaport(99999))
            .build();

    private final List<Supply> supplies = ImmutableList.of(supply1, supply2);

    @Test
    public void shouldReturnAllSuppliesIfNoCriteria() {
        //given
        //when
        List<Supply> result = manualSearchService.search(supplies,
                ManualSearchCriteria.builder().build());

        //then
        assertThat(result).containsExactly(supply1, supply2);
    }

    @Test
    public void shouldReturnPortMatchingSupplies() {
        //given
        //when
        List<Supply> result = manualSearchService.search(supplies,
                ManualSearchCriteria.builder()
                        .portOfLoadLocationId(10000)
                        .build());

        //then
        assertThat(result).containsExactly(supply1);
    }

    @Test
    public void shouldReturnRateTypeMatchingSupplies() {
        //given
        //when
        List<Supply> result = manualSearchService.search(supplies,
                ManualSearchCriteria.builder()
                        .rateType(RateType.NAC)
                        .build());

        //then
        assertThat(result).containsExactly(supply2);
    }

    @Test
    public void shouldReturnContractIdMatchingSupplies() {
        //given
        //when
        List<Supply> result = manualSearchService.search(supplies,
                ManualSearchCriteria.builder()
                        .contractId("190|ABC||")
                        .build());

        //then
        assertThat(result).containsExactly(supply1);
    }

    @Test
    public void shouldReturnCarrierIdMatchingSupplies() {
        //given
        //when
        List<Supply> result = manualSearchService.search(supplies,
                ManualSearchCriteria.builder()
                        .carrierId(124)
                        .build());

        //then
        assertThat(result).containsExactly(supply2);
    }

    @Test
    public void shouldReturnCarrierServiceMatchingSupplies() {
        //given
        //when
        List<Supply> result = manualSearchService.search(supplies,
                ManualSearchCriteria.builder()
                        .carrierServiceId(500)
                        .build());

        //then
        assertThat(result).containsExactly(supply2);
    }

    @Test
    public void shouldMatchMultipleCriteria() {
        //given
        //when
        List<Supply> result = manualSearchService.search(supplies,
                ManualSearchCriteria.builder()
                        .portOfLoadLocationId(99999)
                        .rateType(RateType.NAC)
                        .carrierId(124)
                        .contractId("190|XYZ||")
                        .carrierServiceId(500)
                        .build());

        //then
        assertThat(result).containsExactly(supply2);
    }

    @Test
    public void shouldMatchPartialCriteria() {
        //given
        //when
        List<Supply> result = manualSearchService.search(supplies,
                ManualSearchCriteria.builder()
                        .portOfLoadLocationId(99999)
                        .carrierServiceId(500)
                        .build());

        //then
        assertThat(result).containsExactly(supply2);
    }

    @Test
    public void shouldSearchSupplyByServicePortInclusion() {
        //given
        given(cachingCarrierServicePortsService.getPorts(100))
                .willReturn(ImmutableList.of(
                        new CarrierServicePort(100, 10),
                        new CarrierServicePort(100, 20),
                        new CarrierServicePort(100, 30)
                ));
        Supply supply = Supply.builder()
                .details(SupplyDetails.builder()
                        .supplyBy(SupplyBy.SERVICE)
                        .serviceId(100)
                        .tradeLane("AS-AF")
                        .build())
                .build();

        //when
        List<Supply> result = manualSearchService.search(ImmutableList.of(supply, supply1, supply2),
                ManualSearchCriteria.builder()
                        .portOfLoadLocationId(20)
                        .portOfDischargeLocationId(30)
                        .tradeLane("AS-AF")
                        .build());

        //then
        assertThat(result).containsOnly(supply);
        verify(cachingCarrierServicePortsService, times(2)).getPorts(100);
    }
}
