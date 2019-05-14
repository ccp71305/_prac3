package com.inttra.mercury.bkfeed.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.common.networkservices.participant.model.ParticipantModule;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@NoArgsConstructor
public class MigrationLogic {

    private PartyLocator partyLocator;
    private static final String INTTRA_ID = "1000";
    private static final String BOOKING_MODULE= "Booking";

    @Inject
    public MigrationLogic(PartyLocator partyLocator) {
        this.partyLocator = partyLocator;
    }

    public boolean hasMigratedParties(List<TransactionParty> transactionPartyList) {
        TransactionParty unresolvedCarrier = transactionPartyList.stream().filter(Objects::nonNull)
                .filter(p -> PartyRole.Carrier.equals(p.calcPartyRole())).findFirst().orElse(null);
        if(unresolvedCarrier != null) {
            TransactionParty resolvedCarrier = partyLocator.resolveParty(unresolvedCarrier, INTTRA_ID);
            if(resolvedCarrier != null) {
                List<TransactionParty> headerPartyList = transactionPartyList.stream().filter(Objects::nonNull)
                        .filter(x -> !PartyRole.Carrier.equals(x.calcPartyRole())).collect(Collectors.toList());

                for (TransactionParty unresolvedParty : headerPartyList) {
                    TransactionParty resolvedParty = partyLocator.resolveParty(unresolvedParty, resolvedCarrier.getPartyINTTRACompanyId());
                    if(isParticipantMigrated(resolvedParty)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public boolean isParticipantMigrated(TransactionParty party) {
        if (party != null && !Strings.isNullOrEmpty(party.getPartyId())) {
            List<ParticipantModule> moduleStatus = partyLocator.findNetworkParticipant(party.getPartyId())
                    .map(NetworkParticipant::getModuleStatus)
                    .orElse(Collections.emptyList());

            return moduleStatus.stream()
                    .filter(m -> BOOKING_MODULE.equals(m.getModule()))
                    .findFirst()
                    .map(m -> m.getMigrated()
                            && m.getMigratedDate() != null
                            && new Date().after(m.getMigratedDate()))
                    .orElse(false);
        }
        return false;
    }
}
