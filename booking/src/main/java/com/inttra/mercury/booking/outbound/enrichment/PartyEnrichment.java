package com.inttra.mercury.booking.outbound.enrichment;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.networkservices.alias.ParticipantsAliasService;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifier;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.services.ServiceHelper;
import com.mysql.cj.util.StringUtils;

import jakarta.inject.Inject;
import java.util.List;
import java.util.Optional;

public class PartyEnrichment {

    private NetworkParticipantService networkParticipantService;
    private ParticipantsAliasService participantsAliasService;
    private GeographyService geographyService;
    final String STR_EMPTY = "";

    @Inject
    public PartyEnrichment(NetworkParticipantService networkParticipantService,
                           ParticipantsAliasService participantsAliasService,
                           GeographyService geographyService) {
        this.networkParticipantService = networkParticipantService;
        this.participantsAliasService = participantsAliasService;
        this.geographyService =  geographyService;
    }

    public void enrichTransactionParties(
        Contract contract, EnrichedAttributes enrichedAttributes, Integer ownerNetworkParticipantId, boolean resolvePartyAlias) {
        try {

            for (int index = 0; index < contract.getTransactionParties().size(); index++) {
                contract
                    .getTransactionParties()
                    .set(
                        index,
                        enrichParty(
                            contract.getTransactionParties().get(index),
                            enrichedAttributes,
                            ownerNetworkParticipantId, resolvePartyAlias));
            }
        } catch (Exception ex) {
            throw ex;
        }
    }

    public void enrichHaulageParties(
    		Contract contract, EnrichedAttributes enrichedAttributes, Integer ownerNetworkParticipantId, boolean resolvePartyAlias) {
    	contract.calcEquipment().forEach(equipment -> {
    		if (equipment.getHaulage() != null && equipment.getHaulage().getPoints() != null) {
    			equipment.getHaulage().getPoints().forEach(haulagePoint -> {
    				if (haulagePoint.getHaulageParty() != null) {
    					haulagePoint.setHaulageParty(
    							enrichParty(
    									haulagePoint.getHaulageParty(),
    									enrichedAttributes,
    									ownerNetworkParticipantId, resolvePartyAlias));
    				}
    			});
    		}
    	});
    }

    private TransactionParty enrichParty(TransactionParty party, EnrichedAttributes enrichedAttributes,
        Integer ownerNetworkParticipantId, boolean resolvePartyAlias) {
        Optional<TransactionParty> resolvedParty = ServiceHelper.getResolvedPartyByRole(enrichedAttributes, party.calcPartyRole());

        // Commenting the below since IB resolution is not completed -- hemanth
        /*if (!resolvedParty.isPresent()) {
            // Todo: Need review on error message.
            throw new IllegalArgumentException("Not able to resolve " + party.getPartyRole());
        }*/

        if(resolvedParty.isPresent()) {
            // Party Literal Supplementation.
            // All details except party identifier should be empty.
            if (isPartyDetailsEmpty(party)) {
                party.setPartyName1(resolvedParty.get().getPartyName1());
                party.setPartyName2(resolvedParty.get().getPartyName2());
                party.setAddress(resolvedParty.get().getAddress());
            }

            if (StringUtils.isNullOrEmpty(party.getPartyScac())) {
                party.setPartyScac(resolvedParty.get().getPartyScac());
            }

            if (StringUtils.isNullOrEmpty(party.getPartyINTTRACompanyId())
                    && !StringUtils.isNullOrEmpty(party.getPartyAlias())) {
                party.setPartyINTTRACompanyId(resolvedParty.get().getPartyINTTRACompanyId());
            }

            if (!StringUtils.isNullOrEmpty(party.getPartyINTTRACompanyId()) || !StringUtils.isNullOrEmpty(party.getPartyAlias())) {
                if (resolvePartyAlias) {
                    party.setPartyResolvedAlias(getPartyAlias(resolvedParty.get(), ownerNetworkParticipantId));
                }
            }

            //Set Scac All the times
            setCarrierScac(party, resolvedParty.get().getPartyINTTRACompanyId());
        } else { // Alias resolution for Supplemented Parties. Supplementation of coded parties should always happen from enriched Attributes
            if (resolvePartyAlias && !StringUtils.isNullOrEmpty(party.getPartyINTTRACompanyId())) {
                party.setPartyResolvedAlias(getPartyAlias(party, ownerNetworkParticipantId));
            }
            removeInvalidPartyIdentifier(party);
        }
        //ION-13748
        if(party.getAddress() != null && party.getAddress().getCity() != null && party.getAddress().getCity().length() > 35) {
            party.getAddress().setCity(party.getAddress().getCity().substring(0,35));
        }
        //resolves country code for both coded and non coded parties
        setCountryCode(party);
        return party;
    }

    private void removeInvalidPartyIdentifier(TransactionParty party) {
        if (party != null && !StringUtils.isNullOrEmpty(party.getPartyINTTRACompanyId())) {
            Optional<NetworkParticipant> participant = networkParticipantService.getByInttraCompanyId(party.getPartyINTTRACompanyId());
            if (!participant.isPresent()) {
                // the company id is invalid on the party. do not send on outbound
                party.setPassThroughCode(party.getPartyINTTRACompanyId());
                party.setPartyINTTRACompanyId(null);
            }
        } else if (party != null && !StringUtils.isNullOrEmpty(party.getPartyAlias())) {
            // the company id is invalid on the party. do not send on outbound
            party.setPassThroughCode(party.getPartyAlias());
            party.setPartyAlias(null);
        }
    }
    
    private void setCountryCode(TransactionParty party) {
        if (party.getAddress() != null && party.getAddress().getCountry() != null) {
            Country country = party.getAddress().getCountry();
            if (!StringUtils.isNullOrEmpty(country.getCountryName()) && StringUtils.isNullOrEmpty(country.getCountryCodeValue())) {
                 this.geographyService.getCountryByName(country.getCountryName()).ifPresent(
                         c -> party.getAddress().setCountry(getCountry(c))
                 );
            }
        }
    }
    

    private Country getCountry(com.inttra.mercury.booking.networkservices.geography.model.Country country) {
       return Country.builder()
                .countryCodeType(CountryCodeType.ISO)
                .countryName(country.getStandardName())
                .countryCodeValue(getCountryCode(country.getIdentifiers()))
                .build();
    }

    
    private String getCountryCode(List<CountryIdentifier> identifiers) {
        if (identifiers != null) {
            return identifiers.stream()
                    .filter(identifier -> identifier.getType().equals(CountryIdentifierType.ISOAlpha2))
                    .findFirst()
                    .map(CountryIdentifier::getValue)
                    .orElse("");
        }
        return "";
    }
    

    private String getPartyAlias(Party party, Integer ownerNetworkId) {
        Optional<NetworkParticipant> participant = networkParticipantService.getByInttraCompanyId(party.getPartyId());
        if(participant.isPresent()) {
            Optional<Alias> alias = participantsAliasService.getByParticipantId(participant.get().getId(), ownerNetworkId);
            if(alias.isPresent()) {
                return alias.get().getAlias();
            }//TODO remove this by updatiing outbound map. 
            else if(PartyRole.Carrier.equals(party.calcPartyRole())) {
                return participant.get().getScacCode();
            }
        }
        return null;
    }

    private void setCarrierScac(TransactionParty party, String inttraCompanyId) {
        if(PartyRole.Carrier.equals(party.calcPartyRole())) {
            party.setPartyAlias(STR_EMPTY);
            Optional<NetworkParticipant> participant = networkParticipantService.getByInttraCompanyId(inttraCompanyId);
            participant.ifPresent(networkParticipant -> party.setPartyAlias(networkParticipant.getScacCode()));
        }
    }

    private Boolean isPartyDetailsEmpty(TransactionParty party) {

        if (Strings.isNullOrEmpty(party.getPartyName()) &&
            Strings.isNullOrEmpty(party.getDunsNumber()) &&
            Strings.isNullOrEmpty(party.getPassThroughCode()) &&
            isAddressEmpty(party.getAddress())) {
            return true;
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
                                .map(Country::getCountryName)
                                .orElse(STR_EMPTY))) {
            return true;
        }

        return false;
    }
}
