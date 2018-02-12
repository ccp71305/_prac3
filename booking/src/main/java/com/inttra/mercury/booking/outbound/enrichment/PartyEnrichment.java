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
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.service.PlatformService;
import java.util.Optional;
import javax.inject.Inject;

public class PartyEnrichment {

    private NetworkParticipantServiceImpl networkParticipantService;

    @Inject
    public PartyEnrichment(NetworkParticipantServiceImpl networkParticipantService) {
        this.networkParticipantService = networkParticipantService;
    }

    public void enrichTransactionParties(
        Contract contract, EnrichedAttributes enrichedAttributes, NetworkParticipant carrier) {
        try {

            for (int index = 0; index < contract.getTransactionParties().size(); index++) {
                contract
                    .getTransactionParties()
                    .set(
                        index,
                        enrichParty(
                            contract.getTransactionParties().get(index),
                            enrichedAttributes,
                            carrier.getId()));
            }
        } catch (Exception ex) {
            //Todo: Need exceptionHandling mechanism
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

        NetworkParticipant participant = networkParticipantService.getByInttraCompanyId(inttraCompanyId).orElse(null);
        if(participant != null){
            Optional<Alias> alias = networkParticipantService.findAlias(participant.getId(),ownerNetworkId);
            return alias.isPresent()? alias.get().getAlias(): null;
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
            return networkParticipantService
                .getByInttraCompanyId(carrierParty.getPartyId())
                .orElse(null);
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
                        && resolvedParty.getPartyId() == party.getPartyId())
            .findFirst()
            .orElse(null);
    }
}
