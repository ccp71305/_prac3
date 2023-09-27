package com.inttra.mercury.manage.geography.services;

import com.google.inject.Inject;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.manage.geography.model.Constants;
import com.inttra.mercury.manage.geography.model.GeographyActionType;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailDao;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
public class LocationValidator extends GeographyValidator {

    private final LocationDao locationDao;
    private final GeographyStagingDetailDao geographyStagingDetailDao;

    @Inject
    public LocationValidator(LocationDao locationDao, GeographyStagingDetailDao geographyStagingDetailDao) {
        super(geographyStagingDetailDao);
        this.locationDao = locationDao;
        this.geographyStagingDetailDao = geographyStagingDetailDao;
    }


    @Override
    protected boolean validateMasterDetails(GeographyStagingDetail detail) {
        List<Location> matchingLocations = getMatchingLocations(detail);
        switch (detail.getGeographyActionType()) {
            case ADD:
                /*
                    During Add, Make sure no Locations are present with
                        1. Same ID
                        2. Same Standard Name (with same subdivision & country
                        3. At least one matching identifier
                 */

                if(matchingLocations != null && !matchingLocations.isEmpty()) {
                    detail.setImportStatus(GeographyImportStatus.FAILED);
                    detail.setImportStatusReason(Constants.FAILED_REASON_DUPLICATE_DATA_MASTER_DB);
                }
                break;

            case UPDATE:

                /*
                    During Update - Make sure
                    1. Location with the same ID exists
                    2. No Other Location exists with same name (with same Subdivision & Country) & at least one matching identifier (update request)
                 */

                if(!matchingLocations.stream().anyMatch(matchingLocation -> detail.hasSameGeographyEntityId(matchingLocation))) {
                    detail.setImportStatus(GeographyImportStatus.FAILED);
                    detail.setImportStatusReason(Constants.FAILED_REASON_ENTITY_NOT_FOUND);
                }else {
                    List<Location> otherMatchedLocations = matchingLocations.stream()
                            .filter(matchedLocation -> !detail.hasSameGeographyEntityId(matchedLocation))
                            .collect(Collectors.toList());

                    if(otherMatchedLocations.stream().anyMatch(otherMatchedLocation ->
                            detail.hasSameGeographyStandardName(otherMatchedLocation))) {
                        detail.setImportStatus(GeographyImportStatus.FAILED);
                        detail.setImportStatusReason(Constants.FAILED_REASON_DUPLICATE_DATA_MASTER_DB_NAME);
                    }

                    if(otherMatchedLocations.stream().anyMatch(otherMatchedLocation ->
                                    detail.hasAtleastOneMatchingIdentifier(otherMatchedLocation))) {
                        detail.setImportStatus(GeographyImportStatus.FAILED);
                        detail.setImportStatusReason(Constants.FAILED_REASON_DUPLICATE_DATA_MASTER_DB_IDENTIFIER);
                    }
                }
                break;
            case DELETE:
                if(!matchingLocations.stream().anyMatch(matchingLocation -> detail.hasSameGeographyEntityId(matchingLocation))) {
                    detail.setImportStatus(GeographyImportStatus.FAILED);
                    detail.setImportStatusReason(Constants.FAILED_REASON_ENTITY_NOT_FOUND);
                }
                break;
        }
        return !detail.importFailed();
    }

    private List<Location> getMatchingLocations(GeographyStagingDetail detail) {
        Map<Integer, Location> matchingLocations = new HashMap<>();
        try {
            if (detail.getLocationId() != null && detail.getLocationId() > 0) {
                Optional.ofNullable(locationDao.getLocationById(detail.getLocationId()))
                        .ifPresent(matchedLocation -> matchingLocations.put(matchedLocation.getId(), matchedLocation));
            }

            // if Action is DELETE than do not need to check further for duplicate standard name and identifier
            if (!GeographyActionType.DELETE.equals(detail.getGeographyActionType())) {
                Location locationSearchRequests = Location.builder()
                        .standardName(detail.getStandardName())
                        .countryReference(detail.getCountryId())
                        .subdivisionReference(detail.getSubdivisionId())
                        .build();
                locationDao.getLocation(locationSearchRequests).stream()
                        .filter(Objects::nonNull).filter(location -> !matchingLocations.containsKey(location.getId()))
                        .forEach(location -> matchingLocations.put(location.getId(), location));

                if(detail.getGeographyIdentifier() != null) {
                    for (GeographyIdentifier identifier: detail.getGeographyIdentifier()) {
                        Location locationSearchByIdentifier = Location.builder()
                                .identifiers(Collections.singletonList(identifier))
                                .build();
                        locationDao.getLocation(locationSearchByIdentifier).stream()
                                .filter(Objects::nonNull).filter(location -> !matchingLocations.containsKey(location.getId()))
                                .forEach(location -> matchingLocations.put(location.getId(), location));
                    }
                }
            }
        }
        catch (Exception ex) {
            log.error("Error while fetching matching locations", ex);
        }
        return matchingLocations.values().stream().collect(Collectors.toList());
    }

    @Override
    protected boolean validateAutomaticRules(GeographyStagingDetail detail) {
        // to be implemented
        return !detail.importFailed();
    }
}
