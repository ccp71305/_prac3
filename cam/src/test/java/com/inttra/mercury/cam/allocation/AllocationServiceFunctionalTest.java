package com.inttra.mercury.cam.allocation;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.cam.HttpResponse;
import com.inttra.mercury.cam.allocation.model.RichAllocation;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static com.inttra.mercury.cam.TestUtil.executeRequest;
import static com.inttra.mercury.cam.TestUtil.fromJson;
import static org.assertj.core.api.Assertions.assertThat;

public class AllocationServiceFunctionalTest extends AllocationServiceTestFixture {

    @Test
    public void shouldSaveAndRetrieveAllocations() throws Exception {
        //given
        Forecast forecast = Forecast.builder()
                .yearAndWeek(YEARANDWEEK)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .quantity(10)
                .details(ForecastDetails.builder()
                        .containerType("42R1")
                        .portOfLoad(new Seaport(1))
                        .portOfDischarge(new Seaport(2))
                        .customerParticipantId(CUSTOMER_PARTICIPANT_1_ID)
                        .allocationPreferences(Collections.singletonList(
                                AllocationPreference.builder()
                                .rateType(RateType.FAK)
                                .build()))
                        .build())
                .build();
        forecastService.save(user, forecast);

        Supply supply = Supply.builder()
                .port(new Seaport(1))
                .rateType(RateType.FAK)
                .teuQuantity(100)
                .yearAndWeek(YEARANDWEEK)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .details(SupplyDetails.builder()
                        .supplyBy(SupplyBy.PORT)
                        .contractId("190|123||")
                        .serviceId(MAERSK_SERVICE_ID)
                        .carrierParticipantId(MAERSK_PARTICIPANT_ID)
                        .tradeLane("AS-AF")
                        .build())
                .build();
        supplyService.save(user, supply);

        final int quantity = 100;
        allocationService.updateAllocationsQuantity(forecast.getUniqueId(), supply.getUniqueId(), quantity, user);

        //when
        HttpResponse response = executeRequest(() -> resources.target("/allocations")
                .queryParam("from", YEARANDWEEK)
                .queryParam("to", YEARANDWEEK + 1)
                .queryParam("pol", 1)
                .queryParam("carrierId", MAERSK_PARTICIPANT_ID)
                .queryParam("customerId", CUSTOMER_PARTICIPANT_1_ID)
                .request()
                .header("Authorization", "Bearer TOKEN")
                .get());

        //then
        assertThat(response.getStatus()).isEqualTo(200);

        List<RichAllocation> richAllocations = fromJson(response.getBody(), new TypeReference<List<RichAllocation>>() {
        });


        //then
        assertThat(richAllocations).isNotEmpty();
        RichAllocation richAllocation = richAllocations.get(0);
        assertThat(richAllocation.getAllocation().getQuantity()).isEqualTo(quantity);
        assertThat(richAllocation.getAllocation().getAudit()).isNotNull();

        assertThat(richAllocation.getForecast().getUniqueId()).isEqualTo(forecast.getUniqueId());
        assertThat(richAllocation.getForecast().getYearAndWeek()).isEqualTo(YEARANDWEEK);

        assertThat(richAllocation.getSupply().getUniqueId()).isEqualTo(supply.getUniqueId());
        assertThat(richAllocation.getSupply().getYearAndWeek()).isEqualTo(YEARANDWEEK);
    }
}
