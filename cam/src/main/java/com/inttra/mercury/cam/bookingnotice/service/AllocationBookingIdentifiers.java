package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.allocation.model.Allocation;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
class AllocationBookingIdentifiers {
    private final String freightForwarderReferenceNumber;
    private final String allocationId;
    private final Allocation allocation;
    private String carrierReferenceNumber;
    private String inttraReferenceNumber;
}