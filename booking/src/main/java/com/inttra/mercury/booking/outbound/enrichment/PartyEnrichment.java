package com.inttra.mercury.booking.outbound.enrichment;

import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.networkservices.alias.AliasService;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.alias.model.OwnerEntityType;
import com.inttra.mercury.booking.networkservices.alias.model.ReferencedEntityType;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.service.PlatformService;
import javax.inject.Inject;

public class PartyEnrichment {

    private PlatformService platformService;
    private AliasService aliasService;

    @Inject
    public PartyEnrichment(PlatformService platformService, AliasService aliasService) {
        this.platformService = platformService;
        this.aliasService = aliasService;
    }

    public void enrichTransactionParties(
        Contract contract,
        EnrichedAttributes enrichedAttributes,
        Integer carrierNetworkParticipantId) {
        try {

            for (int index = 0; index < contract.getTransactionParties().size(); index++) {
                contract.getTransactionParties().set(index, contract.getTransactionParties().get(index));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private TransactionParty enrichParty(
        TransactionParty party,
        EnrichedAttributes enrichedAttributes,
        Integer carrierNetworkParticipantId) {
        Party resolvedParty = getSingleParty(enrichedAttributes, party);

        if (resolvedParty == null) {
            // Todo: Need review on error message.
            throw new IllegalArgumentException("Not able to resolve " + party.getPartyRole().toString());
        }

        party.setPartyResolvedAlias(getPartyAlias(party.getPartyId(), carrierNetworkParticipantId));

        return party;
    }

    private String getPartyAlias(String inttraCompanyId, Integer ownerNetworkId) {

        NetworkParticipant participant = platformService.resolveInttraId(inttraCompanyId);
        Alias alias =
            aliasService.getAliasBetween(
                OwnerEntityType.PARTICIPANT,
                ownerNetworkId,
                ReferencedEntityType.PARTICIPANT,
                participant.getId());
        if (alias != null) {
            return alias.getAlias();
        }

        return null;
    }

    public NetworkParticipant getCarrierNetworkParticipant(EnrichedAttributes resolvedAttributes) {
        Party carrierParty =
            resolvedAttributes
                .getTransactionPartyList()
                .stream()
                .filter(party -> party.getPartyRole() == PartyRole.Carrier)
                .findFirst()
                .orElse(null);

        if (carrierParty != null) {
            return platformService.resolveInttraId(carrierParty.getPartyId());
        }

        return null;
    }

    private Party getSingleParty(EnrichedAttributes resolvedAttributes, Party party) {
        return resolvedAttributes
            .getTransactionPartyList()
            .stream()
            .filter(
                resolvedParty ->
                    resolvedParty.getPartyRole() == party.getPartyRole()
                        && resolvedParty.getPartyId() == party.getPartyId()
                        && resolvedParty.getPartyAlias() == party.getPartyAlias()
                        && resolvedParty.getPartyName() == party.getPartyName())
            .findFirst()
            .orElse(null);
    }
}
