package com.inttra.mercury.booking.enrichment;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.Common.Artifacts.Charge;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifier;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;

import jakarta.inject.Inject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public class LocationEnrichment {

    private GeographyService geographyService;
    private NetworkParticipantService networkParticipantService;

    private static final String DEFAULT_INTTRA_COMPANY_ID = "1000";

    @Inject
    public LocationEnrichment(GeographyService geographyService, NetworkParticipantService participantService) {
        this.geographyService = geographyService;
        this.networkParticipantService = participantService;
    }


    public List<LocationAdditionalInfo> enrichTransactionLocation(Contract contract, String ownerInttraCompanyId, String carrierId, String bookerId) {
        // Get networkParticipantID
        Optional<NetworkParticipant> networkParticipantOptional = networkParticipantService.getByInttraCompanyId(ownerInttraCompanyId);
        if (!networkParticipantOptional.isPresent()) {
            throw new RuntimeException("Invalid ownercompanyId :" + ownerInttraCompanyId);
        }
        List<LocationAdditionalInfo> locationAdditionalInfos = new ArrayList<>();
        Integer ownerNetworkId = networkParticipantOptional.get().getId();

        // enrich HeaderLocations
        for (Location headerLocation : getHeaderLocations(contract)) {
            locationAdditionalInfos.add(getEnrichedLocation(headerLocation, ownerNetworkId, carrierId, bookerId));
        }

        // enrichLegLocations
        for (Location legLocation : getLegLocations(contract)) {
            locationAdditionalInfos.add(getEnrichedLocation(legLocation, ownerNetworkId, carrierId, bookerId));
        }

        // enrich ChargeLocations
        for (Location chargeLocation : getChargedLocations(contract)) {
            locationAdditionalInfos.add(getEnrichedLocation(chargeLocation, ownerNetworkId, carrierId, bookerId));
        }

        return locationAdditionalInfos;
    }

    private List<Location> getHeaderLocations(Contract contract) {
        if (contract.getTransactionLocations() != null) {
            return contract.getTransactionLocations().stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    public Optional<Country> getCountryByName(String standardName) {
        return geographyService.getCountryByName(standardName);
    }

    private List<Location> getChargedLocations(Contract contract) {
        return contract.getTransactionParties().stream()
                .map(TransactionParty::getCharges)
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .filter(Objects::nonNull)
                .map(Charge::getChargeLocation)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private List<Location> getLegLocations(Contract contract) {
        List<Location> transportLocations = new ArrayList<>();
        List<TransportLeg> transportLegs = contract.calcTrasnportLegs();
        if(transportLegs != null) {
            //collect all locations for all legs
            for (TransportLeg transportLeg : transportLegs){
                transportLocations.add(transportLeg.getStartLocation());
                transportLocations.add(transportLeg.getEndLocation());
                if(transportLeg.getVesselFlagCountry() != null) {
                    transportLocations.add(Location.builder().country(transportLeg.getVesselFlagCountry()).build());
                }
            }
        }
        return transportLocations.stream().filter(Objects::nonNull).collect(Collectors.toList());
    }

    private LocationAdditionalInfo getEnrichedLocation(Location location, Integer ownerId, String carrierId, String bookerId) {
        Optional<Geography> geo = getGeography(location, ownerId, carrierId, bookerId);
        Optional<Country> country = geo.map(x -> geographyService.getCountryById(x.getCountryId()))
                .orElse(getCountry(location));
        String countryCodeValue = null;
        // if we've resolved a country use its country code in preference to the one
        // supplied in the location object
        if (country.isPresent()) {
            countryCodeValue = country.get()
                    .getIdentifiers()
                    .stream()
                    .filter(x -> x.getType() == CountryIdentifierType.ISOAlpha2)
                    .findFirst()
                    .map(x -> x.getValue())
                    .orElse(null);
        }
        if (countryCodeValue == null && location.getCountry() != null) {
            countryCodeValue = location.getCountry().getCountryCodeValue();
        }

        return LocationAdditionalInfo.builder()
                .locationType(location.getLocationType())
                .geography(geo.orElse(null))
                .country(country.orElse(null))
                .identifierValue(location.getIdentifierValue())
                .countryIdentifierValue(countryCodeValue)
                .locationIdentifierType(location.getIdentifierType())
                .build();
    }

    private Optional<Country> getCountry(String countryCodeType, String countryCodeValue) {
        if(!Strings.isNullOrEmpty(countryCodeValue) && CountryCodeType.ISO.toString().equalsIgnoreCase(countryCodeType)) {
            return geographyService.getCountryByISOCode(countryCodeValue);
        }
        return Optional.empty();
    }

    private Optional<Country> getCountry(Location location){
         return Optional.of(location)
            .map(Location::getCountry)
            .filter(country -> CountryCodeType.ISO == country.getCountryCodeType())
            .flatMap(country -> geographyService.getCountryByISOCode(country.getCountryCodeValue()));

    }

    private Optional<Geography> getGeography(Location location, Integer ownerId, String carrierId, String bookerId) {
        Optional<Geography> geography = Optional.empty();

        if (location.getIdentifierType() != null && !Strings.isNullOrEmpty(location.getIdentifierValue())) {
            if (LocationIdentifierType.UNLOC.equals(location.getIdentifierType())) {
                geography = geographyService.getByLocationCode(location.getIdentifierValue());

                if(!geography.isPresent()) {
                    geography = getPartnerCustomGeography(carrierId, bookerId, location.getIdentifierValue());
                }

            } else if (LocationIdentifierType.PartnerAlias.equals(location.getIdentifierType())) {
                geography = geographyService.getByAlias(location.getIdentifierValue(), ownerId);
            }
        }

        if(geography.isPresent()){
            geography.get().setCountryCode(getCountryCodeFromGeography(geography.get()));
        }
        return geography;
    }

    private String getCountryCodeFromGeography(Geography geography) {
        if(geography != null) {
            Country country = geographyService.getCountryById(geography.getCountryId()).orElse(null);
            if(country != null && country.getIdentifiers() != null) {
                return country.getIdentifiers().stream().filter(x -> CountryIdentifierType.ISOAlpha2.equals(x.getType()))
                    .map(CountryIdentifier::getValue).findFirst().orElse("");
            }
        }
        return null;
    }

    private Optional<Geography> getPartnerCustomGeography(String carrierId, String bookerId, String unlocCode) {
        List<String> partnerCompanyIdList = Arrays.asList(DEFAULT_INTTRA_COMPANY_ID, carrierId, bookerId)
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        for (String partnerId : partnerCompanyIdList) {
            Optional<Geography> geography = geographyService.getPartnerCustomGeography(partnerId, unlocCode);
            if(geography.isPresent()) {
                return geography;
            }
        }
        return Optional.empty();
    }
}
