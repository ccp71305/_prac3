package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.supply.model.Supply;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public final class AllocationContainerMatch {
    private Allocation allocation;
    private Supply supply;
    private BookingNotice bookingNotice;
    private Container bookingContainer;
    private ContainerType bookingContainerType;
}
