package com.inttra.mercury.booking.model.INTTRABookingConfirmation.Types;

import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;

public enum BCTransactionPartyRole {
    BookingOffice(PartyRole.BookingOffice),
    Carrier(PartyRole.Carrier),
    Consignee(PartyRole.Consignee),
    ContractParty(PartyRole.ContractParty),
    Forwarder(PartyRole.Forwarder),
    FreightPayer(PartyRole.FreightPayer),
    Booker(PartyRole.Booker),
    Shipper(PartyRole.Shipper),
    MessageRecipient(PartyRole.MessageRecipient),
    MainNotifyParty(PartyRole.MainNotifyParty),
    FirstAdditionalNotifyParty(PartyRole.FirstAdditionalNotifyParty),
    SecondAdditionalNotifyParty(PartyRole.SecondAdditionalNotifyParty);

    private PartyRole masterPartyRole;

    private BCTransactionPartyRole(PartyRole masterPartyRole) {
        this.masterPartyRole = masterPartyRole;
    }

    public PartyRole getValue() {
        return this.masterPartyRole;
    }
}
