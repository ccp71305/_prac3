package com.inttra.mercury.booking.enrichment;

import com.inttra.mercury.booking.model.Common.Artifacts.LocationAlias;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationIdentifier;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.service.BookerLocator;
import com.inttra.mercury.booking.service.PlatformService;

import javax.inject.Inject;
import java.util.Collections;
import java.util.List;

import static java.util.stream.Collectors.toList;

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
    public List<LocationAdditionalInfo> enrichTransactionLocation(Contract contract) {

    	// XXX should pass in a ValidationContext here instead, since it already has
    	// all of the resolved parties from the current and all previous requests
    	
        // Get Booker Party.
        BookerLocator bookerLocator = new BookerLocator(platformService);
        Party bookerParty = bookerLocator.getParty(contract);

        // Get networkParticipantID
        NetworkParticipant networkParticipant =
            platformService.resolveInttraId(bookerParty.getPartyId());

        if (contract.getTransaction() != null && contract.getTransaction().getTransactionLocationIdentifiers() != null) {
        	List<LocationAdditionalInfo> locationAdditionalInfoList =
        			contract
        			.getTransaction()
        			.getTransactionLocationIdentifiers()
        			.stream()
        			.map(locInfo -> getAdditionalInfo(locInfo, networkParticipant.getId()))
        			.filter(locInfo -> locInfo != null)
        			.collect(toList());
        	return locationAdditionalInfoList;
        }
        else {
        	return Collections.emptyList();
        }
    }

    private LocationAdditionalInfo getAdditionalInfo(LocationIdentifier locationIdentifier, Integer ownerId) {
        if (locationIdentifier.getIdentifierType().equals(LocationIdentifierType.UNLOC)) {
            return geographyService.getByLocationCode(locationIdentifier.getIdentifierValue())
                    .map(l -> new LocationAdditionalInfo(locationIdentifier.getLocationType(), l.getLocationId()))
                    .orElse(null);
        } else if (locationIdentifier.getIdentifierType().equals(LocationIdentifierType.PartnerAlias)) {
            return geographyService.getByAlias(locationIdentifier.getIdentifierValue(), ownerId)
                    .map(alias -> new LocationAdditionalInfo(locationIdentifier.getLocationType(), alias.getRefId()))
                    .orElse(null);
        }
        return null;
    }
}
