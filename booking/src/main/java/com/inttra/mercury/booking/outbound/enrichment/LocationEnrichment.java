package com.inttra.mercury.booking.outbound.enrichment;

import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import java.util.Optional;
import javax.inject.Inject;

public class LocationEnrichment {

    private GeographyService geographyService;

    @Inject
    public LocationEnrichment(GeographyService geographyService) {
        this.geographyService = geographyService;
    }

    public void enrichTransactionLocations(
        Contract contract, EnrichedAttributes enrichedAttributes, Integer ownerNetworkParticipantId) {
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
                                ownerNetworkParticipantId));
                }
            }
        } catch (Exception ex) {
            throw ex;
        }
    }

    private Location enrichLocation(
        Location location,
        EnrichedAttributes enrichedAttributes,
        Integer ownerNetworkParticipantId) {

        String locationAlias =
            getLocationAlias(location, enrichedAttributes, ownerNetworkParticipantId);
        location.setLocationResolvedAlias(locationAlias);
        return location;
    }

    private String getLocationAlias(
        Location location,
        EnrichedAttributes enrichedAttributes,
        Integer ownerNetworkParticipantId) {
        LocationAdditionalInfo locationAdditionalInfo =
            getSingleLocationAdditionalInfo(location, enrichedAttributes);
        Optional<Alias> alias =
            geographyService.findAlias(
                locationAdditionalInfo.getGeography().getLocationId(), ownerNetworkParticipantId);
        return alias.map(Alias::getAlias).orElse(null);
    }

    private LocationAdditionalInfo getSingleLocationAdditionalInfo(
        Location location, EnrichedAttributes enrichedAttributes) {

        return enrichedAttributes
            .getTransactionLocationInfoList()
            .stream()
            .filter(
                locationAdditionalInfo ->
                    locationAdditionalInfo.getIdentifierValue().equalsIgnoreCase(location.getIdentifierValue())
                        && locationAdditionalInfo.getLocationType() == location.getLocationType()
                        && locationAdditionalInfo.isResolved())
            .findFirst()
            .orElse(null);
    }
}
