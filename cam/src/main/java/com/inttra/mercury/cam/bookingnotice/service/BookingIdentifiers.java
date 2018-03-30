package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.supply.model.Supply;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@RequiredArgsConstructor
class BookingIdentifiers {
    private final String freightForwarderReferenceNumber;
    private String carrierReferenceNumber;
    private String inttraReferenceNumber;

    private final String allocationId;
    private final Allocation allocation;

    private final String supplyId;
    private final Supply supply;

}