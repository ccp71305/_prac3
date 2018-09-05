package com.inttra.mercury.cam.supply.model;

import com.inttra.mercury.cam.allocation.model.Allocation;
import org.junit.Test;

import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;

public class SupplyTest {

//    @Test
//    public void shouldReturnTotalBookedTeu() {
//        //given
//        final SupplyBooking supplyBooking = createSupplyBooking(5);
//        final Allocation allocation = Allocation.builder().bookedTeu(5).build();
//
//        final Supply supply = Supply.builder()
//                .bookings(singletonList(supplyBooking))
//                .allocations(singletonList(allocation))
//                .build();
//
//        //when
//        final double totalBookedTeu = supply.getTeuBooked();
//
//        //then
//        assertThat(totalBookedTeu).isEqualTo(10);
//    }

    @Test
    public void shouldReturnZeroTotalBookedTeuIfNoBookings() {
        //given
        final Supply supply = Supply.builder()
                .bookings(null)
                .allocations(null)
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
