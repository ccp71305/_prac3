package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.Container;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.supply.model.Supply;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public final class AllocationContainerMatch {
    private final Allocation allocation;
    private final Supply supply;
    private final BookingNotice bookingNotice;
    private final Container bookingContainer;
    private final ContainerType bookingContainerType;
}
