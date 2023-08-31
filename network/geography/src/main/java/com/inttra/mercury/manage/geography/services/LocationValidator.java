package com.inttra.mercury.manage.geography.services;

import com.google.inject.Inject;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.manage.geography.model.Constants;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailDao;
import lombok.extern.slf4j.Slf4j;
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
        Optional<Location> location = getLocation(detail);
        switch (detail.getGeographyActionType()) {
            case ADD:
                if(location.isPresent() && detail.matches(location.get(), detail.getGeographyActionType())) {
                    detail.setImportStatus(GeographyImportStatus.FAILED);
                    detail.setImportStatusReason(Constants.FAILED_REASON_DUPLICATE_DATA_MASTER_DB);
                }
                break;

            case UPDATE:
                if(location.isPresent() && detail.matches(location.get(), detail.getGeographyActionType())) {
                    detail.setImportStatus(GeographyImportStatus.FAILED);
                    detail.setImportStatusReason(Constants.FAILED_REASON_DUPLICATE_DATA_MASTER_DB);
                }
                else if(location.isEmpty()) {
                    detail.setImportStatus(GeographyImportStatus.FAILED);
                    detail.setImportStatusReason(Constants.FAILED_REASON_ENTITY_NOT_FOUND);
                }
                break;

            case DELETE:
                if(location.isEmpty()) {
                    detail.setImportStatus(GeographyImportStatus.FAILED);
                    detail.setImportStatusReason(Constants.FAILED_REASON_ENTITY_NOT_FOUND);
                }
                break;
        }
        return !detail.importFailed();
    }

    private Optional<Location> getLocation(GeographyStagingDetail detail) {
        Optional<Location> location = Optional.empty();
        try {
            if (detail.getLocationId() != null) {
                location = Optional.ofNullable(locationDao.getLocationById(detail.getLocationId()));
            }

            if(location.isEmpty()) {
                Location searchRequest = Location.builder()
                        .standardName(detail.getStandardName())
                        .countryReference(detail.getCountryId())
                        .subdivisionReference(detail.getSubdivisionId())
                        .identifiers(detail.getGeographyIdentifier().stream().map(identifier ->
                                (com.inttra.mercury.geography.model.GeographyIdentifier<LocationIdentifierType>) identifier)
                                .collect(Collectors.toList()))
                        .build();
                location = locationDao.getLocation(searchRequest).stream().findFirst();
            }
        }
        catch (Exception ex) {
            location = Optional.empty();
        }
        return location;
    }

    @Override
    protected boolean validateAutomaticRules(GeographyStagingDetail detail) {
        // to be implemented
        return !detail.importFailed();
    }
}
