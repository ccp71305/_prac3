package com.inttra.mercury.booking.model.INTTRABookingConfirmation.Types;

import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;

public enum BCHaulagePartyType {
    ShipFromDoor(PartyRole.ShipFromDoor),
    ShipToDoor(PartyRole.ShipToDoor),
    IntermediateStopOff(PartyRole.IntermediateStopOff),
    EmptyPickUp(PartyRole.EmptyPickUp),
    FullDropOFF(PartyRole.FullDropOFF);

    private PartyRole masterPartyRole;

    private BCHaulagePartyType(PartyRole masterPartyRole) {
        this.masterPartyRole = masterPartyRole;
    }

    public PartyRole getValue() {
        return this.masterPartyRole;
    }
}
