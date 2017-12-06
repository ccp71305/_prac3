package com.inttra.mercury.cam.readytobook;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.cam.HttpResponse;
import com.inttra.mercury.cam.readytobook.model.AllocationDetails;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import org.junit.Test;

import javax.ws.rs.client.Entity;
import java.util.Collections;
import java.util.List;

import static com.inttra.mercury.cam.TestUtil.executeRequest;
import static com.inttra.mercury.cam.TestUtil.fromJson;
import static org.assertj.core.api.Assertions.assertThat;

public class ReadyToBookServiceFunctionalTest extends ReadyToBookServiceTestFixture {

    @Test
    public void shouldAllocateAndRetrieveAllocations() throws Exception {
        //given
        Forecast forecast1 = createNewForecast();
        Forecast forecast2 = createNewForecast();
        Forecast forecast3 = createNewForecast();
        forecastService.save(user, forecast1);
        forecastService.save(user, forecast2);
        forecastService.save(user, forecast3);

        Supply supply1 = createNewSupply();
        Supply supply2 = createNewSupply();
        Supply supply3 = createNewSupply();
        supplyService.save(user, supply1);
        supplyService.save(user, supply2);
        supplyService.save(user, supply3);

        final int quantity = 100;

        //when
        HttpResponse allocationResponse = executeRequest(() -> resources.target("/allocations/allocate-teu")
                .queryParam("forecastId", forecast2.getUniqueId())
                .queryParam("supplyId", supply3.getUniqueId())
                .queryParam("quantity", quantity)
                .request()
                .header("Authorization", "Bearer TOKEN")
                .put(Entity.json("")));

        HttpResponse readyToBookResponse = executeRequest(() -> resources.target("/readytobook")
                .queryParam("from", YEARANDWEEK)
                .queryParam("to", YEARANDWEEK + 1)
                .request()
                .header("Authorization", "Bearer TOKEN")
                .get());

        //then
        assertThat(allocationResponse.getStatus()).isEqualTo(200);
        assertThat(readyToBookResponse.getStatus()).isEqualTo(200);

        List<AllocationDetails> allocationDetailsList = fromJson(readyToBookResponse.getBody(), new TypeReference<List<AllocationDetails>>() {
        });


        //then
        assertThat(allocationDetailsList).isNotEmpty().hasSize(1);
        AllocationDetails allocationDetails = allocationDetailsList.get(0);
        assertThat(allocationDetails.getTeuQuantity()).isEqualTo(quantity);
        assertThat(allocationDetails.getAudit()).isNotNull();

        assertThat(allocationDetails.getForecastId()).isEqualTo(forecast2.getUniqueId());
        assertThat(allocationDetails.getYearAndWeek()).isEqualTo(YEARANDWEEK);

        assertThat(allocationDetails.getSupplyId()).isEqualTo(supply3.getUniqueId());
        assertThat(allocationDetails.getYearAndWeek()).isEqualTo(YEARANDWEEK);
    }

    private Supply createNewSupply() {
        return Supply.builder()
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
    }

    private Forecast createNewForecast() {
        return Forecast.builder()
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
    }
}
