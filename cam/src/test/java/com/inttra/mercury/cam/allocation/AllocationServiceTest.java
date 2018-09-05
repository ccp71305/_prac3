package com.inttra.mercury.cam.allocation;

import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.model.RichAllocation;
import com.inttra.mercury.cam.allocation.service.AllocationSearchCriteria;
import com.inttra.mercury.cam.allocation.service.AllocationService;
import com.inttra.mercury.cam.allocation.service.ForecastToRichAllocationsMapper;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class AllocationServiceTest {

    private static final String FF_REF = "456";
    private static final int GLOBAL_PARTICIPANT_ID = 123;
    private static final int CARRIER_PARTICIPANT_ID = 456;
    private static final String CONTRACT_NUMBER = "789";
    private static final String CONSIGNEE = "741";
    private static final String CONSIGNOR = "963";
    private static final YearAndWeek SAIL_DATE = YearAndWeek.valueOf(201802);
    private static final String PORT_OF_LOAD = "USNYC";
    private static final String PORT_OF_DISCHARGE = "USMIA";

    @Mock
    private ForecastService forecastService;

    @Mock
    private ForecastToRichAllocationsMapper forecastToRichAllocationsMapper;

    @InjectMocks
    private AllocationService allocationService;

    @Test
    public void shouldMatch() {
        //given
        final Forecast forecast = createForecast();
        final Supply supply = createSupply();
        final Allocation allocation = createAllocation(forecast.getUniqueId(), supply.getUniqueId());
        given(forecastService.findAllocated(eq(GLOBAL_PARTICIPANT_ID), eq(SAIL_DATE), eq(SAIL_DATE)))
                .willReturn(Collections.singletonList(forecast));
        given(forecastToRichAllocationsMapper.apply(eq(forecast)))
                .willAnswer(arguments -> Stream.of(new RichAllocation(allocation, forecast, supply)));
        final AllocationSearchCriteria searchCriteria = createSearchCriteriaBuilder().build();

        //when
        final List<Allocation> allocations = allocationService.findAllocations(FF_REF, searchCriteria);

        //then
        assertThat(allocations).containsExactly(allocation);
    }

    @Test
    public void shouldNotMatchDueToContractNumber() {
        //given
        final Forecast forecast = createForecast();
        final Supply supply = createSupply();
        supply.getDetails().setContractNumber("RANDOM");
        final Allocation allocation = createAllocation(forecast.getUniqueId(), supply.getUniqueId());
        given(forecastService.findAllocated(eq(GLOBAL_PARTICIPANT_ID), eq(SAIL_DATE), eq(SAIL_DATE)))
                .willReturn(Collections.singletonList(forecast));
        given(forecastToRichAllocationsMapper.apply(eq(forecast)))
                .willAnswer(arguments -> Stream.of(new RichAllocation(allocation, forecast, supply)));
        final AllocationSearchCriteria searchCriteria = createSearchCriteriaBuilder().build();

        //when
        final List<Allocation> allocations = allocationService.findAllocations(FF_REF, searchCriteria);

        //then
        assertThat(allocations).isEmpty();
    }

    @Test
    public void shouldNotMatchDueToCarrier() {
        //given
        final Forecast forecast = createForecast();
        final Supply supply = createSupply();
        supply.getDetails().setCarrierParticipantId(945);
        final Allocation allocation = createAllocation(forecast.getUniqueId(), supply.getUniqueId());
        given(forecastService.findAllocated(eq(GLOBAL_PARTICIPANT_ID), eq(SAIL_DATE), eq(SAIL_DATE)))
                .willReturn(Collections.singletonList(forecast));
        given(forecastToRichAllocationsMapper.apply(eq(forecast)))
                .willAnswer(arguments -> Stream.of(new RichAllocation(allocation, forecast, supply)));
        final AllocationSearchCriteria searchCriteria = createSearchCriteriaBuilder().build();

        //when
        final List<Allocation> allocations = allocationService.findAllocations(FF_REF, searchCriteria);

        //then
        assertThat(allocations).isEmpty();
    }

    @Test
    public void shouldNotMatchDueToPortOfLoad() {
        //given
        final Forecast forecast = createForecast();
        forecast.getDetails().setPortOfLoad(Seaport.builder().unlocCode("RANDOM").build());
        final Supply supply = createSupply();
        final Allocation allocation = createAllocation(forecast.getUniqueId(), supply.getUniqueId());
        given(forecastService.findAllocated(eq(GLOBAL_PARTICIPANT_ID), eq(SAIL_DATE), eq(SAIL_DATE)))
                .willReturn(Collections.singletonList(forecast));
        given(forecastToRichAllocationsMapper.apply(eq(forecast)))
                .willAnswer(arguments -> Stream.of(new RichAllocation(allocation, forecast, supply)));
        final AllocationSearchCriteria searchCriteria = createSearchCriteriaBuilder().build();

        //when
        final List<Allocation> allocations = allocationService.findAllocations(FF_REF, searchCriteria);

        //then
        assertThat(allocations).isEmpty();
    }

    @Test
    public void shouldNotMatchDueToPortOfDischarge() {
        //given
        final Forecast forecast = createForecast();
        forecast.getDetails().setPortOfDischarge(Seaport.builder().unlocCode("RANDOM").build());
        given(forecastService.findAllocated(eq(GLOBAL_PARTICIPANT_ID), eq(SAIL_DATE), eq(SAIL_DATE)))
                .willReturn(Collections.singletonList(forecast));
        final AllocationSearchCriteria searchCriteria = createSearchCriteriaBuilder().build();

        //when
        final List<Allocation> allocations = allocationService.findAllocations(FF_REF, searchCriteria);

        //then
        assertThat(allocations).isEmpty();
    }

    @Test
    public void shouldNotMatchDueToParties() {
        //given
        final Forecast forecast = createForecast();
        forecast.getDetails().setCustomerKey("RANDOM");
        given(forecastService.findAllocated(eq(GLOBAL_PARTICIPANT_ID), eq(SAIL_DATE), eq(SAIL_DATE)))
                .willReturn(Collections.singletonList(forecast));
        final AllocationSearchCriteria searchCriteria = createSearchCriteriaBuilder().build();

        //when
        final List<Allocation> allocations = allocationService.findAllocations(FF_REF, searchCriteria);

        //then
        assertThat(allocations).isEmpty();
    }

    @Test
    public void shouldMatchDueToConsignee() {
        //given
        final Forecast forecast = createForecast();
        forecast.getDetails().setCustomerKey("852");
        final Supply supply = createSupply();
        final Allocation allocation = createAllocation(forecast.getUniqueId(), supply.getUniqueId());
        given(forecastService.findAllocated(eq(GLOBAL_PARTICIPANT_ID), eq(SAIL_DATE), eq(SAIL_DATE)))
                .willReturn(Collections.singletonList(forecast));
        given(forecastToRichAllocationsMapper.apply(eq(forecast)))
                .willAnswer(arguments -> Stream.of(new RichAllocation(allocation, forecast, supply)));
        final AllocationSearchCriteria searchCriteria = createSearchCriteriaBuilder()
                .consignee("852")
                .consignor("RANDOM")
                .build();

        //when
        final List<Allocation> allocations = allocationService.findAllocations(FF_REF, searchCriteria);

        //then
        assertThat(allocations).containsExactly(allocation);
    }

    @Test
    public void shouldMatchDueToConsignor() {
        //given
        final Forecast forecast = createForecast();
        forecast.getDetails().setCustomerKey("852");
        final Supply supply = createSupply();
        final Allocation allocation = createAllocation(forecast.getUniqueId(), supply.getUniqueId());
        given(forecastService.findAllocated(eq(GLOBAL_PARTICIPANT_ID), eq(SAIL_DATE), eq(SAIL_DATE)))
                .willReturn(Collections.singletonList(forecast));
        given(forecastToRichAllocationsMapper.apply(eq(forecast)))
                .willAnswer(arguments -> Stream.of(new RichAllocation(allocation, forecast, supply)));
        final AllocationSearchCriteria searchCriteria = createSearchCriteriaBuilder()
                .consignor("852")
                .consignee("RANDOM")
                .build();

        //when
        final List<Allocation> allocations = allocationService.findAllocations(FF_REF, searchCriteria);

        //then
        assertThat(allocations).containsExactly(allocation);
    }

    private AllocationSearchCriteria.AllocationSearchCriteriaBuilder createSearchCriteriaBuilder() {
        return AllocationSearchCriteria.builder()
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .carrierParticipantId(CARRIER_PARTICIPANT_ID)
                .contractNumber(CONTRACT_NUMBER)
                .consignee(CONSIGNEE)
                .consignor(CONSIGNOR)
                .portOfLoadLocationCodes(Collections.singletonList(PORT_OF_LOAD))
                .portOfDischargeLocationCodes(Collections.singletonList(PORT_OF_DISCHARGE))
                .sailDate(SAIL_DATE);
    }

    private Allocation createAllocation(String forecastId, String supplyId) {
        return Allocation.builder()
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .allocationId(UUID.randomUUID().toString())
                .forecastId(forecastId)
                .supplyId(supplyId)
                .build();
    }

    private Forecast createForecast() {
        return Forecast.builder()
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .uniqueId(UUID.randomUUID().toString())
                .details(ForecastDetails.builder()
                        .customerKey(CONSIGNOR)
                        .portOfDischarge(Seaport.builder().unlocCode(PORT_OF_DISCHARGE).build())
                        .portOfLoad(Seaport.builder().unlocCode(PORT_OF_LOAD).build())
                        .build())
                .build();
    }

    private Supply createSupply() {
        return Supply.builder()
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .uniqueId(UUID.randomUUID().toString())
                .details(SupplyDetails.builder()
                        .carrierParticipantId(CARRIER_PARTICIPANT_ID)
                        .contractNumber(CONTRACT_NUMBER)
                        .build())
                .build();
    }
}
