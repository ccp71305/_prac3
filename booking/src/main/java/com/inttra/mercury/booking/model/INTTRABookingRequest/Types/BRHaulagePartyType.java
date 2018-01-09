package com.inttra.mercury.booking.model.INTTRABookingRequest.Types;

import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;

public enum BRHaulagePartyType {
    ShipFromDoor(PartyRole.ShipFromDoor),
    ShipToDoor(PartyRole.ShipToDoor),
    IntermediateStopOff(PartyRole.IntermediateStopOff),
    EmptyPickUp(PartyRole.EmptyPickUp);

    private PartyRole masterPartyRole;

    private BRHaulagePartyType(PartyRole masterPartyRole) {
        this.masterPartyRole = masterPartyRole;
    }

    public PartyRole getValue() {
        return this.masterPartyRole;
    }
}
