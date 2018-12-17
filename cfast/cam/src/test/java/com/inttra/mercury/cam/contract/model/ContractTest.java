package com.inttra.mercury.cam.contract.model;

import com.inttra.mercury.cam.supply.model.SupplyBooking;
import org.junit.Test;

import java.time.LocalDate;
import java.util.Optional;

import static java.time.temporal.ChronoUnit.DAYS;
import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;

public class ContractTest {

    private LocalDate now = LocalDate.now();

    @Test
    public void shouldExtractDatesFromUniqueId() {
        LocalDate from = now.minus(1, DAYS);
        LocalDate to = now.plus(1, DAYS);
        Contract contract = Contract.builder()
                .carrierParticipantId(1)
                .contractNumber("ABC")
                .effectiveFrom(from)
                .effectiveUntil(to)
                .build();

        String primaryKey = contract.constructPrimaryKey();

        Optional<LocalDate> effectiveFrom = Contract.getEffectiveFrom(primaryKey);
        Optional<LocalDate> effectiveUntil = Contract.getEffectiveUntil(primaryKey);

        assertThat(effectiveFrom).isPresent().hasValue(from);
        assertThat(effectiveUntil).isPresent().hasValue(to);
    }

    @Test
    public void shouldExtractDatesFromNoDatesContractId() {
        Contract contract = Contract.builder()
                .carrierParticipantId(1)
                .contractNumber("ABC")
                .build();

        String primaryKey = contract.constructPrimaryKey();

        Optional<LocalDate> effectiveFrom = Contract.getEffectiveFrom(primaryKey);
        Optional<LocalDate> effectiveUntil = Contract.getEffectiveUntil(primaryKey);

        assertThat(effectiveFrom).isEmpty();
        assertThat(effectiveUntil).isEmpty();
    }

    @Test
    public void shouldHandleNullsExtractingDateFromId() {
        Optional<LocalDate> effectiveFrom = Contract.getEffectiveFrom(null);
        Optional<LocalDate> effectiveUntil = Contract.getEffectiveUntil(null);

        assertThat(effectiveFrom).isEmpty();
        assertThat(effectiveUntil).isEmpty();
    }

    @Test
    public void shouldReturnBookedTeuTotal() {
        //given
        Contract contract = Contract.builder()
                .bookings(singletonList(AllocationBooking.builder().bookedTeu(5).build()))
                .supplyBookings(singletonList(SupplyBooking.builder().bookedTeu(5).build()))
                .build();

        //when
        int totalBookedTeu = contract.totalBookedTeu();

        //then
        assertThat(totalBookedTeu).isEqualTo(10);
    }

    @Test
    public void shouldReturnZeroBookedTeuTotal() {
        //given
        Contract contract = Contract.builder()
                .bookings(null)
                .supplyBookings(null)
                .build();

        //when
        int totalBookedTeu = contract.totalBookedTeu();

        //then
        assertThat(totalBookedTeu).isZero();
    }
}