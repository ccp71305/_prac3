package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.model.AllocationRef;
import com.inttra.mercury.cam.supply.model.Supply;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@RequiredArgsConstructor
class BookingIdentifiers {
    private final String freightForwarderReferenceNumber;
    private String carrierReferenceNumber;
    private String inttraReferenceNumber;

    private final List<AllocationRef> allocationRefs;
    private final String supplyId;
}