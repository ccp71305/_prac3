package com.inttra.mercury.booking.model.INTTRABookingRequest.Types;

import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;

public enum BRTransactionPartyRole {
    Carrier(PartyRole.Carrier),
    Consignee(PartyRole.Consignee),
    ContractParty(PartyRole.ContractParty),
    Forwarder(PartyRole.Forwarder),
    FreightPayer(PartyRole.FreightPayer),
    Booker(PartyRole.Booker),
    Requestor(PartyRole.Requestor),
    Shipper(PartyRole.Shipper),
    MessageRecipient(PartyRole.MessageRecipient),
    MainNotifyParty(PartyRole.MainNotifyParty),
    FirstAdditionalNotifyParty(PartyRole.FirstAdditionalNotifyParty),
    SecondAdditionalNotifyParty(PartyRole.SecondAdditionalNotifyParty),
    Exporter(PartyRole.Exporter),
    UltimateConsignee(PartyRole.UltimateConsignee),
    ShipFromDoor(PartyRole.ShipFromDoor),
    ShipToDoor(PartyRole.ShipToDoor),
    ShipAgentParty(PartyRole.ShipAgentParty);

    private PartyRole masterPartyRole;

    private BRTransactionPartyRole(PartyRole masterPartyRole) {
        this.masterPartyRole = masterPartyRole;
    }

    public PartyRole getValue() {
        return this.masterPartyRole;
    }
}
