package com.inttra.mercury.booking.model.INTTRACommon.Types;

public enum ChargePartyRoleType {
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

    private ChargePartyRoleType(PartyRole masterPartyRole) {
        this.masterPartyRole = masterPartyRole;
    }

    public PartyRole getValue() {
        return this.masterPartyRole;
    }
}
