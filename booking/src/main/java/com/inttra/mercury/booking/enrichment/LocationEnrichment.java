package com.inttra.mercury.booking.enrichment;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.Common.Artifacts.LocationNetworkInfo;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.Common.Artifacts.Charge;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.inject.Inject;
import org.apache.commons.lang3.StringUtils;

public class LocationEnrichment {

    private GeographyService geographyService;
    private NetworkParticipantService networkParticipantService;

    @Inject
    public LocationEnrichment(GeographyService geographyService, NetworkParticipantServiceImpl participantService) {
        this.geographyService = geographyService;
        this.networkParticipantService = participantService;
    }

    // TODO: Will be removed in future.
    public List<LocationAdditionalInfo> enrichTransactionLocation(Contract contract, String ownerInttraCompanyId) {
        // Get networkParticipantID
        Optional<NetworkParticipant> networkParticipantOptional = networkParticipantService
                .getByInttraCompanyId(ownerInttraCompanyId);
        List<LocationAdditionalInfo> locationAdditionalInfos = new ArrayList<>();
        networkParticipantOptional.ifPresent(networkParticipant -> {
                locationAdditionalInfos.addAll(enrichTransactionLocation(contract.getTransactionLocations(), networkParticipant.getId()));
                locationAdditionalInfos.addAll(enrichLegLocations(contract, networkParticipant.getId()));
                locationAdditionalInfos.addAll(enrichChargeLocations(contract, networkParticipant.getId()));
            });
        return locationAdditionalInfos;
    }


    public LocationNetworkInfo enrichTransactionLocation2(Contract contract, String ownerInttraCompanyId) {

        LocationNetworkInfo locationNetworkInfo = new LocationNetworkInfo();
        // Get networkParticipantID
        Optional<NetworkParticipant> networkParticipantOptional = networkParticipantService
            .getByInttraCompanyId(ownerInttraCompanyId);
        networkParticipantOptional.ifPresent(networkParticipant -> {
            enrichTransactionLocation(contract.getTransactionLocations(), networkParticipant.getId(), locationNetworkInfo);
            enrichLegLocations(contract, networkParticipant.getId(), locationNetworkInfo);
            enrichChargeLocations(contract, networkParticipant.getId(), locationNetworkInfo);
        });
        return locationNetworkInfo;
    }

    // TODO: Will be removed in future.
    private List<LocationAdditionalInfo> enrichChargeLocations(Contract contract, Integer ownerId) {
        List<Location> chargeLocationList = contract.getTransactionParties().stream()
                .map(TransactionParty::getCharges).filter(Objects::nonNull)
                .flatMap(List::stream).map(Charge::getChargeLocation).collect(Collectors.toList());

        return enrichTransactionLocation(chargeLocationList.stream().filter(Objects::nonNull)
            .collect(Collectors.toList()), ownerId);
    }

    // TODO: Will be removed in future
    private List<LocationAdditionalInfo> enrichLegLocations(Contract contract,Integer ownerId) {
        List<Location> transportLocations = new ArrayList<>();
        List<TransportLeg> transportLegs = contract.calcTrasnportLegs();
        if(transportLegs != null) {
            //collect all locations for all legs
            for (TransportLeg transportLeg : transportLegs){
                transportLocations.add(transportLeg.getStartLocation());
                transportLocations.add(transportLeg.getEndLocation());
            }
        }
        return enrichTransactionLocation(
            transportLocations.stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList()),
            ownerId);
    }

    // enrich charge locations.
    void enrichChargeLocations(Contract contract, Integer ownerId, LocationNetworkInfo locationNetworkInfo) {
        List<Location> chargeLocationList = contract.getTransactionParties().stream()
            .map(TransactionParty::getCharges).filter(Objects::nonNull)
            .flatMap(List::stream).map(Charge::getChargeLocation).collect(Collectors.toList());
        enrichTransactionLocation(chargeLocationList.stream().filter(Objects::nonNull)
            .collect(Collectors.toList()), ownerId, locationNetworkInfo);
    }

    // enrich leg locations
    void enrichLegLocations(Contract contract,Integer ownerId, LocationNetworkInfo locationNetworkInfo) {
        contract.calcTrasnportLegs().stream().filter(Objects::nonNull)
            .forEach(transportLeg -> {
                Arrays.asList(transportLeg.getStartLocation(),transportLeg.getEndLocation())
                    .stream().filter(Objects::nonNull).forEach(location -> {
                    enrichTransactionLocation(Arrays.asList(location), ownerId, locationNetworkInfo);
                });

                // enrich Leg Vessel Flag Country
                if(transportLeg.getVesselFlagCountry() != null){
                    Optional<Country> countryOptional = getCountry(transportLeg.getVesselFlagCountry().getCountryCodeType(),
                        transportLeg.getVesselFlagCountry().getCountryCodeValue());
                    countryOptional.ifPresent(country -> {
                        locationNetworkInfo.getResolvedCountryList()
                            .putIfAbsent(String.format(KEY_STR, transportLeg.getVesselFlagCountry().getCountryCodeType(),
                                transportLeg.getVesselFlagCountry().getCountryCodeValue()), country);
                    });
                }
            });

    }



    // Todo : Will be removed in future.
    List<LocationAdditionalInfo> enrichTransactionLocation(List<Location> locs, Integer ownerId) {
        List<LocationAdditionalInfo> additional = new ArrayList<>();
        if (locs != null) {
            for (Location loc : locs) {
                Optional<Geography> geo = getGeography(loc, ownerId);
                Optional<Country> country = geo.map(x -> geographyService.getCountryById(x.getCountryId()))
                		.orElse(getCountry(loc));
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
                if (countryCodeValue == null && loc.getCountry() != null) {
                	countryCodeValue = loc.getCountry().getCountryCodeValue();
                }
                additional.add(new LocationAdditionalInfo(loc.getLocationType(), geo.orElse(null), country.orElse(null), loc.getIdentifierValue(),countryCodeValue));
            }
        }
        return additional;
    }

    // New Method
    void enrichTransactionLocation(List<Location> locs, Integer ownerId, LocationNetworkInfo locationNetworkInfo) {
        if (locs != null) {
            for (Location loc : locs) {
                Optional<Geography> geo = getGeography(loc, ownerId);
                Optional<Country> country = getCountry(loc);
                geo.ifPresent(geography -> {
                    locationNetworkInfo.addToResolvedGeographyList(loc.getIdentifierType().toString(),
                        loc.getIdentifierValue(), geography);
                });
                country.ifPresent(cntry -> {
                    locationNetworkInfo.addToResolvedCountryList(loc.getCountry().getCountryCodeType(),
                        loc.getCountry().getCountryCodeValue(), cntry);
                });
            }
        }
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
            .filter(country -> CountryCodeType.ISO.toString().equalsIgnoreCase(country.getCountryCodeType()))
            .flatMap(country -> geographyService.getCountryByISOCode(country.getCountryCodeValue()));

    }

    private Optional<Geography> getGeography(Location location, Integer ownerId) {
        if (location.getIdentifierType() != null && !StringUtils.isEmpty(location.getIdentifierValue()) && location.getIdentifierType().equals(LocationIdentifierType.UNLOC)) {
            return geographyService.getByLocationCode(location.getIdentifierValue());
        } else if (location.getIdentifierType() != null && !StringUtils.isEmpty(location.getIdentifierValue()) && location.getIdentifierType().equals(LocationIdentifierType.PartnerAlias)) {
            return geographyService.getByAlias(location.getIdentifierValue(), ownerId)
                    .flatMap(alias -> geographyService.getGeographyById(alias.getRefId()));
        } else {
        	return Optional.empty();
        }
    }
}
