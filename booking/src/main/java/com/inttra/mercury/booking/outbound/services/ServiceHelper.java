package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import java.util.Optional;

public class ServiceHelper {

    public static Optional<Party> getResolvedParty(EnrichedAttributes resolvedAttributes, Party party) {
        return resolvedAttributes
            .getTransactionPartyList()
            .stream()
            .filter(
                resolvedParty ->
                    resolvedParty.getPartyRole() == party.getPartyRole()
                        && resolvedParty.getPartyId().equalsIgnoreCase(party.getPartyId()))
            .findFirst();
    }
}
