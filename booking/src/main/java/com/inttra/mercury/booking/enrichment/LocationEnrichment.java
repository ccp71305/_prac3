package com.inttra.mercury.booking.enrichment;

import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import javax.inject.Inject;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.service.PlatformService;

public class LocationEnrichment implements Enrichment<LocationAdditionalInfo> {

    private GeographyService geographyService;
    private PlatformService platformService;

    @Inject
    public LocationEnrichment(
            GeographyService geographyService, PlatformService platformService) {
        this.geographyService = geographyService;
        this.platformService = platformService;
    }

    @Override
    public List<LocationAdditionalInfo> enrichTransactionLocation(Contract contract, String ownerInttraCompanyId) {

    	// Get networkParticipantID
        NetworkParticipant networkParticipant =
            platformService.resolveInttraId(ownerInttraCompanyId);

        if (contract.getTransactionLocations() != null && networkParticipant != null) {
        	return enrichTransactionLocation(contract.getTransactionLocations(), networkParticipant.getId());
        } else {
        	return Collections.emptyList();
        }
        
    }
    
    List<LocationAdditionalInfo> enrichTransactionLocation(List<Location> locs, Integer ownerId) {

    	List<LocationAdditionalInfo> additional = new ArrayList<LocationAdditionalInfo>();

    	for (Location loc : locs) {
    		Optional<Geography> geo = getGeography(loc, ownerId);
    		Optional<Country> country = getCountry(loc);
            additional.add(new LocationAdditionalInfo(loc.getLocationType(), geo.orElse(null), country.orElse(null),loc.getIdentifierValue()));
    	}
    	
    	return additional;
    }

    private Optional<Country> getCountry(Location location){
        Optional<com.inttra.mercury.booking.model.Common.Artifacts.Country> requestCountry = Optional.of(location).map(Location::getCountry);
        if(requestCountry.isPresent()){
            if(requestCountry.get().getCountryCodeType().equalsIgnoreCase(CountryCodeType.ISO.toString())){
                return geographyService.getCountryByISOCode(requestCountry.get().getCountryCodeValue());
            }
        }

        return Optional.empty();
    }

    private Optional<Geography> getGeography(Location location, Integer ownerId) {
        if (location.getIdentifierType().equals(LocationIdentifierType.UNLOC)) {
            return geographyService.getByLocationCode(location.getIdentifierValue());
        } else if (location.getIdentifierType().equals(LocationIdentifierType.PartnerAlias)) {
            return geographyService.getByAlias(location.getIdentifierValue(), ownerId)
                    .flatMap(alias -> geographyService.getGeographyById(alias.getRefId()));
        } else {
        	return Optional.empty();
        }
    }
}
