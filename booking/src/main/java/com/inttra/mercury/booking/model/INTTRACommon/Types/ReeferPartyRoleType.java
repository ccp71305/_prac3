package com.inttra.mercury.booking.model.INTTRACommon.Types;

public enum ReeferPartyRoleType {
    ReeferSubcontractor(PartyRole.ReeferSubcontractor);

    private PartyRole masterPartyRole;

    private ReeferPartyRoleType(PartyRole masterPartyRole) {
        this.masterPartyRole = masterPartyRole;
    }

    public PartyRole getValue() {
        return this.masterPartyRole;
    }
}
