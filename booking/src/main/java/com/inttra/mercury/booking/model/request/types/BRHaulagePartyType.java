package com.inttra.mercury.booking.model.request.types;

import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;

public enum BRHaulagePartyType {
    ShipFromDoor(PartyRole.ShipFromDoor),
    ShipToDoor(PartyRole.ShipToDoor),
    IntermediateStopOff(PartyRole.IntermediateStopOff),
    ReeferSubcontractor(PartyRole.ReeferSubcontractor),
    EmptyPickUp(PartyRole.EmptyPickUp);

    private PartyRole masterPartyRole;

    private BRHaulagePartyType(PartyRole masterPartyRole) {
        this.masterPartyRole = masterPartyRole;
    }

    public PartyRole getValue() {
        return this.masterPartyRole;
    }
}
