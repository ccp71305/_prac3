package com.inttra.mercury.cam.core.enricher;

import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import org.junit.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

public class SupplyContractDatesEnricherTest {

    @Test
    public void shouldEnrichSupplyWithContractDatesFromContractId() {
        //given
        Supply supply = Supply.builder()
                .details(SupplyDetails.builder()
                        .contractId("119|CONTRACT112|17178|17543")
                        .build())
                .build();

        //when
        new SupplyContractDatesEnricher().enrich(supply);

        //then
        SupplyDetails details = supply.getDetails();
        assertThat(details.getContractFrom()).isEqualTo(LocalDate.ofEpochDay(17178));
        assertThat(details.getContractUntil()).isEqualTo(LocalDate.ofEpochDay(17543));
    }

    @Test
    public void shouldEnrichSupplyWithNoDates() {
        //given
        Supply supply = Supply.builder()
                .details(SupplyDetails.builder()
                        .contractId("119|CONTRACT112||")
                        .build())
                .build();

        //when
        new SupplyContractDatesEnricher().enrich(supply);

        //then
        SupplyDetails details = supply.getDetails();
        assertThat(details.getContractFrom()).isNull();
        assertThat(details.getContractUntil()).isNull();
    }
}
