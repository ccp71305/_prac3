package com.inttra.mercury.watermill.booking.transformer.bookingtransformer;

import com.e2open.watermill.proto.logistics.BookingTransaction;
import com.e2open.watermill.proto.logistics.BookingParties;
import com.e2open.watermill.proto.logistics.PartyDetails;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.watermill.booking.transformer.TransformerHelper;
import com.inttra.mercury.watermill.booking.type.PartyTypeMap;

import java.util.List;

public class BKPartyTransformer {
    public void transform(BookingTransaction.Builder bookingBuilder,
                          List<TransactionParty> parties, List<TransactionParty> notificationParties) {
        for (TransactionParty transactionParty : parties) {
            PartyDetails partyDetails = TransformerHelper.buildPartyDetails(transactionParty);
            BookingTransaction.Party party = BookingTransaction.Party.newBuilder()
                    .setParty(partyDetails)
                    .setPartyType(PartyTypeMap.resolve(transactionParty.getPartyRole()))
                    .build();
            bookingBuilder.putParties(PartyTypeMap.resolve(transactionParty.getPartyRole()).getNumber(), party);
        }
        bookingBuilder.setPartiesWithAccess(buildBookingParties(parties,notificationParties));
    }

    private BookingParties buildBookingParties(List<TransactionParty> parties, List<TransactionParty> notificationParties) {
        BookingParties.Builder partiesWithAccessBuilder =
                BookingParties.newBuilder();
        for (TransactionParty party : parties) {
            if (party.getPartyINTTRACompanyId() != null) {
                if (party.calcPartyRole() == PartyRole.Booker) {
                    partiesWithAccessBuilder.setBooker(party.getPartyINTTRACompanyId());
                } else if (party.calcPartyRole() == PartyRole.Carrier) {
                    partiesWithAccessBuilder.setCarrier(party.getPartyINTTRACompanyId());
                } else if (party.calcPartyRole() == PartyRole.Shipper) {
                    partiesWithAccessBuilder.setShipper(party.getPartyINTTRACompanyId());
                } else if (party.calcPartyRole() == PartyRole.Consignee) {
                    partiesWithAccessBuilder.setConsignee(party.getPartyINTTRACompanyId());
                } else if (party.calcPartyRole() == PartyRole.MessageRecipient) {
                    partiesWithAccessBuilder.setMessageRecipient(party.getPartyINTTRACompanyId());
                } else if (party.calcPartyRole() == PartyRole.MainNotifyParty) {
                    partiesWithAccessBuilder.setMainNotifyParty(party.getPartyINTTRACompanyId());
                } else if (party.calcPartyRole() == PartyRole.FreightPayer) {
                    partiesWithAccessBuilder.setFreightPayer(party.getPartyINTTRACompanyId());
                } else if (party.calcPartyRole() == PartyRole.BookingOffice) {
                    partiesWithAccessBuilder.setBookingOffice(party.getPartyINTTRACompanyId());
                } else if (party.calcPartyRole() == PartyRole.ContractParty) {
                    partiesWithAccessBuilder.setContractParty(party.getPartyINTTRACompanyId());
                } else if (party.calcPartyRole() == PartyRole.FirstAdditionalNotifyParty) {
                    partiesWithAccessBuilder.setFirstAdditionalNotifyParty(party.getPartyINTTRACompanyId());
                } else if (party.calcPartyRole() == PartyRole.Forwarder) {
                    partiesWithAccessBuilder.setForwarder(party.getPartyINTTRACompanyId());
                } else if (party.calcPartyRole() == PartyRole.SecondAdditionalNotifyParty) {
                    partiesWithAccessBuilder.setSecondAdditionalNotifyParty(party.getPartyINTTRACompanyId());
                } else if (party.calcPartyRole() == PartyRole.CustomsBroker) {
                    partiesWithAccessBuilder.setCustomsBroker(party.getPartyINTTRACompanyId());
                }
            }
        }

        if(notificationParties != null) {
            for (TransactionParty nParty : notificationParties) {
                if (nParty.getPartyINTTRACompanyId() != null) {
                    if (nParty.calcPartyRole() == PartyRole.MessageRecipient) {
                        partiesWithAccessBuilder.setMessageRecipient(nParty.getPartyINTTRACompanyId());
                    } else if (nParty.calcPartyRole() == PartyRole.MainNotifyParty) {
                        partiesWithAccessBuilder.setMainNotifyParty(nParty.getPartyINTTRACompanyId());
                    }
                }
            }
        }
        return partiesWithAccessBuilder.build();
    }
}