package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import java.util.Optional;

public class ServiceHelper {

    public static Optional<TransactionParty> getResolvedPartyByRole(EnrichedAttributes resolvedAttributes, PartyRole partyRole) {
        return resolvedAttributes
            .getTransactionPartyList()
            .stream()
            .filter(
                resolvedParty ->
                    resolvedParty.calcPartyRole() == partyRole)
            .findFirst();
    }
}
