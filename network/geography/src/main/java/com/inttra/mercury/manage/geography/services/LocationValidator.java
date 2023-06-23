package com.inttra.mercury.manage.geography.services;

import com.google.inject.Inject;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.manage.geography.model.Constants;
import com.inttra.mercury.manage.geography.model.GeographyActionType;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetails;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailDao;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public class LocationValidator {


    private final LocationDao locationDao;
    private final GeographyStagingDetailDao geographyStagingDetailDao;

    @Inject
    LocationValidator(LocationDao locationDao, GeographyStagingDetailDao geographyStagingDetailDao) {
        this.locationDao = locationDao;
        this.geographyStagingDetailDao = geographyStagingDetailDao;
    }

    public void validateGeographyStagingDetail(GeographyStagingDetail detail) {
        validateCellMissingValues(detail);
        validateStagingDuplicateDetails(detail);
        validateMasterDuplicateDetails(detail);
        validateAutomaticRules(detail);
    }

    private void validateMasterDuplicateDetails(GeographyStagingDetail detail) {
        try {
            Location location = locationDao.getLocationById(detail.getLocationId());
            if (detail.getGeographyActionType().equals(GeographyActionType.ADD) && location != null) {
                detail.setImportStatus(GeographyImportStatus.FAILED);
                detail.setImportStatusReason(Constants.FAILED_REASON_DUPLICATE_DATA_MASTER_DB);
            } else if (detail.getGeographyActionType().equals(GeographyActionType.DELETE) && location == null) {
                detail.setImportStatus(GeographyImportStatus.FAILED);
                detail.setImportStatusReason(Constants.FAILED_REASON_INVALID_DATA);
            } else if (detail.getGeographyActionType().equals(GeographyActionType.UPDATE) && location != null) {
                if (isDuplicateLocationData(detail, location)) {
                    detail.setImportStatus(GeographyImportStatus.FAILED);
                    detail.setImportStatusReason(Constants.FAILED_REASON_DUPLICATE_DATA_MASTER_DB);
                }
            }
        } catch (IOException e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean isDuplicateLocationData(GeographyStagingDetail detail, Location location) {
        AtomicInteger identifierCount = new AtomicInteger();
        location.getIdentifiers().stream().forEach(locationIdentifier -> {
            detail.getIdentifiers().stream().forEach(detailIdentifier -> {
                if(locationIdentifier.getType().toString().equals(detailIdentifier.getType())
                        && locationIdentifier.getValue().equals(detailIdentifier.getValue())) {
                    identifierCount.getAndIncrement();
                }
            });
        });

        return detail.getStandardName().equals(location.getStandardName()) &&
                (location.getIdentifiers().size() == detail.getIdentifiers().size() && location.getIdentifiers().size() == identifierCount.get()) &&
                (!location.getAka().isEmpty() && detail.getAlternateNames().equals(location.getAka().get(0)));

    }

    private void validateCellMissingValues(GeographyStagingDetail detail) {
        if(detail.getLocationId() != null
                && detail.getCountryId() != null
                && detail.getStandardName() != null
                && detail.getGeographyActionType() != null) {
            return;
        }
        detail.setImportStatus(GeographyImportStatus.FAILED);
        detail.setImportStatusReason(Constants.FAILED_REASON_MISSING_DATA);
    }

    private void validateStagingDuplicateDetails(GeographyStagingDetail detail) {
        GeographyStagingDetails details = geographyStagingDetailDao.getGeographyLocationStagingDetails(detail.getGeographyActionType(),
                                                                                                       detail.getLocationId());

        if (!details.getResults().isEmpty()) {
            if ((detail.getGeographyActionType().equals(
                    GeographyActionType.ADD) || detail.getGeographyActionType().equals(GeographyActionType.DELETE))) {
                detail.setImportStatus(GeographyImportStatus.FAILED);
                detail.setImportStatusReason(Constants.FAILED_REASON_DUPLICATE_DATA);
            } else if (detail.getGeographyActionType().equals(GeographyActionType.UPDATE)) {
                boolean isDuplicate = details.getResults().stream().anyMatch(d -> isDuplicateGeographyDetails(d, detail));
                if (isDuplicate) {
                    detail.setImportStatus(GeographyImportStatus.FAILED);
                    detail.setImportStatusReason(Constants.FAILED_REASON_DUPLICATE_DATA);
                }
            }
        }
    }

    private boolean isDuplicateGeographyDetails(GeographyStagingDetail d, GeographyStagingDetail detail) {
        return d.getLocationId().equals(detail.getLocationId())
                && d.getCountryId().equals(detail.getCountryId())
                && d.getStandardName().equals(detail.getStandardName())
                && d.getIdentifiers().equals(detail.getIdentifiers());
    }

    private void validateAutomaticRules(GeographyStagingDetail detail) {
        // Todo: to be implemented
    }
}
