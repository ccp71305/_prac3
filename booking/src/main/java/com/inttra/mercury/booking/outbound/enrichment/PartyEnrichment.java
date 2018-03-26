package com.inttra.mercury.booking.outbound.enrichment;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.services.ServiceHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.inject.Inject;

public class PartyEnrichment {

    private NetworkParticipantServiceImpl networkParticipantService;
    final String STR_EMPTY = "";

    @Inject
    public PartyEnrichment(NetworkParticipantServiceImpl networkParticipantService) {
        this.networkParticipantService = networkParticipantService;
    }

    public void enrichTransactionParties(
        Contract contract, EnrichedAttributes enrichedAttributes, Integer ownerNetworkParticipantId) {
        try {

            for (int index = 0; index < contract.getTransactionParties().size(); index++) {
                contract
                    .getTransactionParties()
                    .set(
                        index,
                        enrichParty(
                            contract.getTransactionParties().get(index),
                            enrichedAttributes,
                            ownerNetworkParticipantId));
            }
        } catch (Exception ex) {
            throw ex;
        }
    }

    private TransactionParty enrichParty(
        TransactionParty party,
        EnrichedAttributes enrichedAttributes,
        Integer ownerNetworkParticipantId) {
        Optional<Party> resolvedParty = ServiceHelper.getResolvedPartyByRole(enrichedAttributes, party.getPartyRole());

        if (!resolvedParty.isPresent()) {
            // Todo: Need review on error message.
            throw new IllegalArgumentException("Not able to resolve " + party.getPartyRole());
        }

        // Party Literal Supplementation.
        // All details except party identifier should be empty.
        if (isPartyDetailsEmpty(party) && resolvedParty.isPresent()) {

            String inttraCompanyId = resolvedParty.get().getPartyId();
            Optional<NetworkParticipant> networkParticipant =
                networkParticipantService.getByInttraCompanyId(inttraCompanyId);
            if (networkParticipant.isPresent()) {
                party.setPartyName(networkParticipant.get().getName());
                Optional<Address> addressFromNetwork = getNetworkAddress(networkParticipant.get());
                if (addressFromNetwork.isPresent()) {
                    party.setAddress(addressFromNetwork.get());
                }
            }
        }

        party.setPartyResolvedAlias(getPartyAlias(resolvedParty.get().getPartyId(), ownerNetworkParticipantId));

        return party;
    }

    private Optional<Address> getNetworkAddress(NetworkParticipant participant) {

        List<Address> addressList = new ArrayList<>();
        participant
            .getAddress()
            .forEach(
                address ->
                    addressList.add(
                        Address.builder()
                            .city(address.getCity())
                            .postalCode(address.getPostalCode())
                            .state(address.getSubdivision())
                            .street01(address.getStreet1())
                            .street02(address.getStreet2())
                            .country(Country.builder().countryName(address.getCountry()).build())
                            .build()));

        return addressList.stream().findFirst();
    }

    private String getPartyAlias(String inttraCompanyId, Integer ownerNetworkId) {

        Optional<NetworkParticipant> participant = networkParticipantService.getByInttraCompanyId(inttraCompanyId);
        if(participant.isPresent()){
            Optional<Alias> alias = networkParticipantService.findAlias(participant.get().getId(),ownerNetworkId);
            return alias.isPresent()? alias.get().getAlias(): null;
        }
        return null;
    }



    private Boolean isPartyDetailsEmpty(TransactionParty party) {

        if (Strings.isNullOrEmpty(party.getPartyName()) &&
            Strings.isNullOrEmpty(party.getDunsNumber()) &&
            Strings.isNullOrEmpty(party.getPassThroughCode()) &&
            isAddressEmpty(Optional.of(party).map(TransactionParty::getAddress))) {
            return  true;
        }

        return false;
    }

    private Boolean isAddressEmpty(Optional<Address> address) {

        if (!address.isPresent()) {
            return true;
        }

        if (Strings.isNullOrEmpty(address.map(Address::getCity).orElse(STR_EMPTY))
            && Strings.isNullOrEmpty(address.map(Address::getPostalCode).orElse(STR_EMPTY))
            && Strings.isNullOrEmpty(address.map(Address::getState).orElse(STR_EMPTY))
            && Strings.isNullOrEmpty(address.map(Address::getStreet01).orElse(STR_EMPTY))
            && Strings.isNullOrEmpty(address.map(Address::getStreet02).orElse(STR_EMPTY))
            && Strings.isNullOrEmpty(address.map(Address::getUnstructuredAddress01).orElse(STR_EMPTY))
            && Strings.isNullOrEmpty(address.map(Address::getUnstructuredAddress02).orElse(STR_EMPTY))
            && Strings.isNullOrEmpty(address.map(Address::getUnstructuredAddress03).orElse(STR_EMPTY))
            && Strings.isNullOrEmpty(address.map(Address::getUnstructuredAddress04).orElse(STR_EMPTY))
            && Strings.isNullOrEmpty(
            address.map(Address::getCountry).map(Country::getCountryCodeValue).orElse(STR_EMPTY))
            && Strings.isNullOrEmpty(
            address.map(Address::getCountry).map(Country::getCountryCodeType).orElse(STR_EMPTY))
            && Strings.isNullOrEmpty(
            address.map(Address::getCountry).map(Country::getCountryName).orElse(STR_EMPTY))) {
            return true;
        }

        return false;
    }
}
