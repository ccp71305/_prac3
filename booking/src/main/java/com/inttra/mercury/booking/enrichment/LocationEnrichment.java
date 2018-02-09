package com.inttra.mercury.booking.enrichment;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import javax.inject.Inject;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationIdentifier;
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

        if (contract.getTransactionLocationIdentifiers() != null && networkParticipant != null) {
        	return enrichTransactionLocation(contract.getTransactionLocationIdentifiers(), networkParticipant.getId());
        } else {
        	return Collections.emptyList();
        }
        
    }
    
    List<LocationAdditionalInfo> enrichTransactionLocation(List<LocationIdentifier> locs, Integer ownerId) {

    	List<LocationAdditionalInfo> additional = new ArrayList<LocationAdditionalInfo>();

    	for (LocationIdentifier loc : locs) {
    		Optional<Geography> geo = getGeography(loc, ownerId);
    		if (geo.isPresent()) {
    			Optional<Country> country = geo.flatMap(x -> geographyService.getCountryById(x.getCountryId()));
    			additional.add(new LocationAdditionalInfo(loc.getLocationType(), geo.orElse(null), country.orElse(null),loc.getIdentifierValue()));
    		}
    	}
    	
    	return additional;
    }

    private Optional<Geography> getGeography(LocationIdentifier locationIdentifier, Integer ownerId) {
        if (locationIdentifier.getIdentifierType().equals(LocationIdentifierType.UNLOC)) {
            return geographyService.getByLocationCode(locationIdentifier.getIdentifierValue());
        } else if (locationIdentifier.getIdentifierType().equals(LocationIdentifierType.PartnerAlias)) {
            return geographyService.getByAlias(locationIdentifier.getIdentifierValue(), ownerId)
                    .flatMap(alias -> geographyService.getGeographyById(alias.getRefId()));
        } else {
        	return Optional.empty();
        }
    }
}
