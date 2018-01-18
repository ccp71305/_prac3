package com.inttra.mercury.booking.enrichment;

import com.inttra.mercury.booking.model.Common.Artifacts.LocationAlias;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkLocation;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationIdentifier;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.service.BookerLocator;
import com.inttra.mercury.booking.service.PlatformLocationService;
import com.inttra.mercury.booking.service.PlatformService;
import java.util.List;
import javax.inject.Inject;
import static java.util.stream.Collectors.toList;

public class LocationEnrichment implements Enrichment<LocationAdditionalInfo> {

    private PlatformLocationService platformLocationService;
    private PlatformService platformService;

    @Inject
    public LocationEnrichment(
        PlatformLocationService platformLocationService, PlatformService platformService) {
        this.platformLocationService = platformLocationService;
        this.platformService = platformService;
    }

    @Override
    public List<LocationAdditionalInfo> enrich(Contract contract) {

        // Get Booker Party.
        BookerLocator bookerLocator = new BookerLocator(platformService);
        Party bookerParty = bookerLocator.getParty(contract);

        // Get networkParticipantID
        NetworkParticipant networkParticipant =
            platformService.resolveInttraId(bookerParty.getPartyId());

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

    private LocationAdditionalInfo getAdditionalInfo(LocationIdentifier locationIdentifier, Integer ownerId) {
        if (locationIdentifier.getIdentifierType().equals(LocationIdentifierType.UNLOC)) {
            NetworkLocation networkLocation =
                platformLocationService.getLocationFromUNCLocationCode(locationIdentifier.getIdentifierValue());
            if (networkLocation != null) {
                return new LocationAdditionalInfo(
                    locationIdentifier.getIdentifierValue(), networkLocation.getLocationId());
            }
        } else if (locationIdentifier.getIdentifierType().equals(LocationIdentifierType.PartnerAlias)) {

            LocationAlias locationAlias =
                platformLocationService.getAliasForLocation(locationIdentifier.getIdentifierValue(), ownerId);
            if (locationAlias != null) {
                return new LocationAdditionalInfo(
                    locationIdentifier.getIdentifierValue(), locationAlias.getRefId());
            }
        }

        return null;
    }
}
