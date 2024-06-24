package com.inttra.mercury.bkfeed.service;

import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.common.networkservices.alias.ParticipantsAliasService;
import com.inttra.mercury.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.common.networkservices.participant.model.NetworkParticipant;
import org.apache.commons.lang3.StringUtils;

import jakarta.inject.Inject;
import java.util.Objects;
import java.util.Optional;

import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Carrier;

public class PartyLocator {

    private NetworkParticipantService networkParticipantService;
    private ParticipantsAliasService aliasService;

    @Inject
    public PartyLocator(NetworkParticipantService participantService, ParticipantsAliasService aliasService) {
        this.networkParticipantService = participantService;
        this.aliasService = aliasService;
    }

    public Optional<NetworkParticipant> findNetworkParticipant(String inttraCompanyId) {
        return networkParticipantService.getByInttraCompanyId(inttraCompanyId);
    }

    public TransactionParty resolveParty(Party party, String ownerId) {
        if (party == null) {
            return null;
        }

        if (StringUtils.isNotBlank(party.getPartyId())) {
            return resolveInttraCompanyId(party.calcPartyRole(), party.getPartyId());
        } else if (StringUtils.isNotBlank(party.getPartyAlias())) { // added if missed condition.
            if (party.calcPartyRole() == Carrier) {
                TransactionParty resolvedParty = resolveCarrierScac(party.getPartyAlias());
                if (resolvedParty == null) {
                    resolvedParty = resolveAlias(Carrier, party.getPartyAlias(), ownerId);
                }
                return resolvedParty;
            } else {
                return resolveAlias(party.calcPartyRole(), party.getPartyAlias(), ownerId);
            }
        }
        return null;
    }

    public TransactionParty resolveInttraCompanyId(PartyRole partyRole, String inttraCompanyId) {
        final Optional<NetworkParticipant> networkParticipantOptional = networkParticipantService.getByInttraCompanyId(inttraCompanyId);
        return networkParticipantOptional
                .map(networkParticipant ->
                        TransactionParty.builder()
                                .partyRole(partyRole.toString())
                                .partyINTTRACompanyId(networkParticipant.getInttraCompanyId())
                                .partyName1(networkParticipant.getName1())
                                .partyName2(networkParticipant.getName2())
                                .partyScac(networkParticipant.getScacCode())
                                .address(getFirstAddressFromNetwork(networkParticipant))
                                .build())
                .orElse(null);
    }

    private TransactionParty resolveCarrierScac(String scac) {
        final Optional<NetworkParticipant> networkParticipant = networkParticipantService.getByScacCode(scac);

        return networkParticipant.map(x -> TransactionParty.builder()
                .partyRole(Carrier.toString())
                .partyINTTRACompanyId(x.getInttraCompanyId())
                .partyName1(x.getName1())
                .partyName2(x.getName2())
                .partyScac(x.getScacCode())
                .address(getFirstAddressFromNetwork(x))
                .build())
                .orElse(null);
    }

    private TransactionParty resolveAlias(PartyRole partyRole, String alias, String ownerId) {
        final Optional<NetworkParticipant> networkParticipant = networkParticipantService
                .getByInttraCompanyId(ownerId);

        return networkParticipant
                .map(aliasOwner -> aliasService.getByAliasName(alias, aliasOwner.getId()).orElse(null))
                .map(a -> networkParticipantService.getByNetworkParticipantId(a.getRefId()).orElse(null))
                .map(x -> TransactionParty.builder()
                        .partyRole(partyRole.toString())
                        .partyINTTRACompanyId(x.getInttraCompanyId())
                        .partyName1(x.getName1())
                        .partyName2(x.getName2())
                        .partyScac(x.getScacCode())
                        .address(getFirstAddressFromNetwork(x))
                        .build())
                .orElse(null);

    }

    /*
    public NetworkParticipant resolvePartyAlias(String aliasOwnerInttraId, String aliasName) {
        final Optional<NetworkParticipant> networkParticipant = networkParticipantService
                .getByInttraCompanyId(aliasOwnerInttraId);

        return networkParticipant.map(aliasOwner -> aliasService.getByAliasName(aliasName, aliasOwner.getId())
                .map(alias -> networkParticipantService.getByNetworkParticipantId(alias.getRefId())
                        .orElseThrow(() -> new IllegalStateException()))
                .orElse(null))
                .orElse(null);
    }
    */

    private Address getFirstAddressFromNetwork(NetworkParticipant networkParticipant) {
        if(networkParticipant != null && networkParticipant.getAddress() != null) {
            return networkParticipant.getAddress().stream().filter(Objects::nonNull)
                    .findFirst().map(nwAddress -> Address.builder().city(nwAddress.getCity())
                            .postalCode(nwAddress.getPostalCode())
                            .state(nwAddress.getSubdivision())
                            .unstructuredAddress01(nwAddress.getStreet1())
                            .unstructuredAddress02(nwAddress.getStreet2())
                            .unstructuredAddress03(nwAddress.getStreet3())
                            .country(Country.builder().countryName(nwAddress.getCountry()).build()).build()).orElse(null);
        }
        return null;
    }
}
