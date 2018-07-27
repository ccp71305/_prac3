package com.inttra.mercury.booking.outbound.enrichment;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifier;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import java.util.Optional;
import javax.inject.Inject;

public class LocationEnrichment {

    private GeographyService geographyService;
    private final String STR_EMPTY = "";

    @Inject
    public LocationEnrichment(GeographyService geographyService) {
        this.geographyService = geographyService;
    }

    public void enrichTransactionLocations(
        Contract contract, EnrichedAttributes enrichedAttributes, Integer ownerNetworkParticipantId, boolean needAliasResolution) {
        try {

            if (contract.getTransactionLocations() != null) {
                for (int index = 0; index < contract.getTransactionLocations().size(); index++) {
                    contract
                        .getTransactionLocations()
                        .set(
                            index,
                            enrichLocation(
                                contract.getTransactionLocations().get(index),
                                enrichedAttributes,
                                ownerNetworkParticipantId,
                                needAliasResolution));
                }
            }
        } catch (Exception ex) {
            throw ex;
        }
    }

    public void enrichTransportLegLocations(Contract contract, EnrichedAttributes enrichedAttributes,
                                            Integer ownerNetworkParticipantId, boolean needAliasResolution) {
        contract.calcTrasnportLegs().forEach(
                transportLeg -> {
                    enrichLocation(transportLeg.getStartLocation(),enrichedAttributes, ownerNetworkParticipantId, needAliasResolution);
                    enrichLocation(transportLeg.getEndLocation(), enrichedAttributes, ownerNetworkParticipantId, needAliasResolution);
                });
    }

    public void enrichChargeLocations(Contract contract, EnrichedAttributes enrichedAttributes,
                                      Integer ownerNetworkParticipantId, boolean needAliasResolution) {
        contract.getTransactionParties().forEach(transactionParty -> {
            if(transactionParty.getCharges() != null){
                transactionParty.getCharges().forEach(charge -> {
                    enrichLocation(charge.getChargeLocation(),enrichedAttributes,ownerNetworkParticipantId, needAliasResolution);
                });
            }
        });

    }

    private Location enrichLocation(
        Location location, EnrichedAttributes enrichedAttributes, Integer ownerNetworkParticipantId, boolean needAliasResolution) {
        if(location != null) {
            LocationAdditionalInfo locationAdditionalInfo = enrichedAttributes.getLocationAdditionalInfoForLocation(location).orElse(null);
            if (locationAdditionalInfo != null && locationAdditionalInfo.isResolved()) {
                // override with enriched UNLOC
                location.setIdentifierType(LocationIdentifierType.UNLOC);
                location.setIdentifierValue(locationAdditionalInfo.getGeography().getUnLocode());
                
                if (isLocationDetailsEmpty(location)) {
                    location.setCity(locationAdditionalInfo.getGeography().getLocationName());
                    location.setSubdivision(locationAdditionalInfo.getGeography().getSubdivisionName());
                    location.setCountry(getCountryFromGeography(locationAdditionalInfo.getGeography()));
                }

                if(needAliasResolution) {
                    location.setLocationResolvedAlias(getLocationAlias(locationAdditionalInfo, ownerNetworkParticipantId));
                }
            }
        }
        return location;
    }

    private Country getCountryFromGeography(Geography geography) {
        Optional<com.inttra.mercury.booking.networkservices.geography.model.Country> country = geographyService.getCountryById(geography.getCountryId());
        if(country.isPresent()) {
            Optional<CountryIdentifier> countryIdentifier = country.get().getIdentifiers()
                .stream().filter(cIdentifier ->
                    CountryIdentifierType.ISOAlpha2.equals(cIdentifier.getType())).findFirst();
            if (countryIdentifier.isPresent()) {
                return Country.builder()
                    .countryCodeType(CountryCodeType.ISO)
                    .countryCodeValue(countryIdentifier.get().getValue())
                    .countryName(country.get().getStandardName())
                    .build();
            }
        }
        return null;
    }

    private Boolean isLocationDetailsEmpty(Location location) {
        Optional<Country> country = Optional.of(location).map(Location::getCountry);
        if (Strings.isNullOrEmpty(location.getCity())
            && Strings.isNullOrEmpty(location.getSubdivision())
            && Strings.isNullOrEmpty(country.map(Country::getCountryCodeValue).orElse(STR_EMPTY))
            && Strings.isNullOrEmpty(country.map(Country::getCountryName).orElse(STR_EMPTY))) {
            return true;
        }
        return false;
    }

    private String getLocationAlias(
        LocationAdditionalInfo locationAdditionalInfo,
        Integer ownerNetworkParticipantId) {
        Optional<Alias> alias =
            geographyService.findAlias(
                locationAdditionalInfo.getGeography().getLocationId(), ownerNetworkParticipantId);
        return alias.map(Alias::getAlias).orElse(null);
    }
}
