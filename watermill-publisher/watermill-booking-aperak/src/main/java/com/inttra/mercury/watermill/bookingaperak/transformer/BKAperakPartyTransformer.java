package com.inttra.mercury.watermill.bookingaperak.transformer;

import com.e2open.watermill.proto.logistics.BookingAperak;
import com.e2open.watermill.proto.logistics.BookingParties;
import com.e2open.watermill.proto.logistics.Party;
import com.e2open.watermill.proto.logistics.PartyDetails;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.watermill.bookingaperak.type.PartyTypeMap;

import java.util.List;

public class BKAperakPartyTransformer {
    public void transform(BookingAperak.Builder bookingAperakBuilder,
                          List<TransactionParty> parties) {
        for (TransactionParty transactionParty : parties) {
            PartyDetails partyDetails = TransformerHelper.buildPartyDetails(transactionParty);
            Party party = Party.newBuilder()
                    .setParty(partyDetails)
                    .setPartyType(PartyTypeMap.resolve(transactionParty.getPartyRole()))
                    .build();
            bookingAperakBuilder.addParties(party);
        }
    }

}