package com.inttra.mercury.cam.supply.model;

import org.junit.Test;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

public class SupplyTest {
    @Test
    public void shouldReturnTotalBookedTeu() {
        //given
        final SupplyBooking supplyBooking1 = createSupplyBooking(12);
        final SupplyBooking supplyBooking2 = createSupplyBooking(5);
        final SupplyBooking supplyBooking3 = createSupplyBooking(19);
        final Supply supply = Supply.builder()
                .bookings(Arrays.asList(supplyBooking1, supplyBooking2, supplyBooking3))
                .build();

        //when
        final double totalBookedTeu = supply.getTeuBooked();

        //then
        assertThat(totalBookedTeu).isEqualTo(supplyBooking1.getBookedTeu() +
                supplyBooking2.getBookedTeu() + supplyBooking3.getBookedTeu());
    }

    @Test
    public void shouldReturnZeroTotalBookedTeuIfNoBookings() {
        //given
        final Supply supply = Supply.builder()
                .bookings(null)
                .build();

        //when
        final double totalBookedTeu = supply.getTeuBooked();

        //then
        assertThat(totalBookedTeu).isEqualTo(0);
    }

    private SupplyBooking createSupplyBooking(int bookedTeu) {
        return SupplyBooking.builder()
                .bookedTeu(bookedTeu)
                .fFReferenceNumber("HOE_GAAT_HET")
                .inttraReferenceNumber("MET_JOU?")
                .build();
    }
}
