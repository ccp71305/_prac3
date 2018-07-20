package com.inttra.mercury.booking.outbound.enrichment;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.services.ServiceHelper;
import com.mysql.jdbc.StringUtils;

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

    public void enrichHaulageParties(
    		Contract contract, EnrichedAttributes enrichedAttributes, Integer ownerNetworkParticipantId) {
    	contract.calcEquipment().forEach(equipment -> {
    		if (equipment.getHaulage() != null && equipment.getHaulage().getPoints() != null) {
    			equipment.getHaulage().getPoints().forEach(haulagePoint -> {
    				if (haulagePoint.getHaulageParty() != null) {
    					haulagePoint.setHaulageParty(
    							enrichParty(
    									haulagePoint.getHaulageParty(),
    									enrichedAttributes,
    									ownerNetworkParticipantId));
    				}
    			});
    		}
    	});
    }

    private TransactionParty enrichParty(
        TransactionParty party,
        EnrichedAttributes enrichedAttributes,
        Integer ownerNetworkParticipantId) {
        Optional<TransactionParty> resolvedParty = ServiceHelper.getResolvedPartyByRole(enrichedAttributes, party.calcPartyRole());

        // Commenting the below since IB resolution is not completed -- hemanth
        /*if (!resolvedParty.isPresent()) {
            // Todo: Need review on error message.
            throw new IllegalArgumentException("Not able to resolve " + party.getPartyRole());
        }*/

        // Party Literal Supplementation.
        // All details except party identifier should be empty.
        if (isPartyDetailsEmpty(party) && resolvedParty.isPresent()) {

            String inttraCompanyId = resolvedParty.get().getPartyId();
            Optional<NetworkParticipant> networkParticipant =
                networkParticipantService.getByInttraCompanyId(inttraCompanyId);
            if (networkParticipant.isPresent()) {
                party.setPartyName1(networkParticipant.get().getName1());
                party.setPartyName2(networkParticipant.get().getName2());
                Optional<Address> addressFromNetwork = getNetworkAddress(networkParticipant.get());
                if (addressFromNetwork.isPresent()) {
                    party.setAddress(addressFromNetwork.get());
                }
            }
        }

        if(resolvedParty.isPresent()) {
            party.setPartyResolvedAlias(getPartyAlias(resolvedParty.get(), ownerNetworkParticipantId));
            if (StringUtils.isNullOrEmpty(party.getPartyScac())) {
                party.setPartyScac(resolvedParty.get().getPartyScac());
            }
        }

        return party;
    }

    private Optional<Address> getNetworkAddress(NetworkParticipant participant) {

        List<Address> addressList = new ArrayList<>();
        participant.getAddress().forEach(address ->
                    addressList.add(Address.builder()
                            .city(address.getCity())
                            .postalCode(address.getPostalCode())
                            .state(address.getSubdivision())
                            .street01(address.getStreet1())
                            .street02(address.getStreet2())
                            .country(Country.builder().countryName(address.getCountry()).build())
                            .build()));

        return addressList.stream().findFirst();
    }

    private String getPartyAlias(Party party, Integer ownerNetworkId) {
        Optional<NetworkParticipant> participant = networkParticipantService.getByInttraCompanyId(party.getPartyId());
        if(participant.isPresent()) {
            Optional<Alias> alias = networkParticipantService.findAlias(participant.get().getId(), ownerNetworkId);
            if(alias.isPresent()) {
                return alias.get().getAlias();
            }//TODO remove this by updatiing outbound map. 
            else if(PartyRole.Carrier.equals(party.calcPartyRole())) {
                return participant.get().getScacCode();
            }
        }
        return null;
    }

    private Boolean isPartyDetailsEmpty(TransactionParty party) {

        if (Strings.isNullOrEmpty(party.getPartyName()) &&
            Strings.isNullOrEmpty(party.getDunsNumber()) &&
            Strings.isNullOrEmpty(party.getPassThroughCode()) &&
            isAddressEmpty(party.getAddress())) {
            return  true;
        }

        return false;
    }

    private Boolean isAddressEmpty(Address address) {

        if (address == null) {
            return true;
        }

        if (Strings.isNullOrEmpty(address.getCity())
            && Strings.isNullOrEmpty(address.getPostalCode())
            && Strings.isNullOrEmpty(address.getState())
            && Strings.isNullOrEmpty(address.getStreet01())
            && Strings.isNullOrEmpty(address.getStreet02())
            && Strings.isNullOrEmpty(address.getUnstructuredAddress01())
            && Strings.isNullOrEmpty(address.getUnstructuredAddress02())
            && Strings.isNullOrEmpty(address.getUnstructuredAddress03())
            && Strings.isNullOrEmpty(address.getUnstructuredAddress04())
            && Strings.isNullOrEmpty(Optional.of(address)
                                .map(Address::getCountry)
                                .map(Country::getCountryCodeValue)
                                .orElse(STR_EMPTY))
            && Strings.isNullOrEmpty(Optional.of(address)
                                .map(Address::getCountry)
                                .map(Country::getCountryCodeType)
                                .orElse(STR_EMPTY))
            && Strings.isNullOrEmpty(Optional.of(address)
                                .map(Address::getCountry)
                                .map(Country::getCountryName)
                                .orElse(STR_EMPTY))) {
            return true;
        }

        return false;
    }
}
