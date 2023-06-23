package com.inttra.mercury.manage.geography.services;

import com.google.inject.Inject;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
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
public class SubdivisionValidator {

    private final SubdivisionDao subdivisionDao;
    private final GeographyStagingDetailDao geographyStagingDetailDao;

    @Inject
    SubdivisionValidator(SubdivisionDao subdivisionDao, GeographyStagingDetailDao geographyStagingDetailDao) {
        this.subdivisionDao = subdivisionDao;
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
            Subdivision subdivision = subdivisionDao.getSubdivisionById(detail.getSubdivisionId());
            if (detail.getGeographyActionType().equals(GeographyActionType.ADD) && subdivision != null) {
                detail.setImportStatus(GeographyImportStatus.FAILED);
                detail.setImportStatusReason(Constants.FAILED_REASON_DUPLICATE_DATA_MASTER_DB);
            } else if (detail.getGeographyActionType().equals(GeographyActionType.DELETE) && subdivision == null) {
                detail.setImportStatus(GeographyImportStatus.FAILED);
                detail.setImportStatusReason(Constants.FAILED_REASON_INVALID_DATA);
            } else if (detail.getGeographyActionType().equals(GeographyActionType.UPDATE) && subdivision != null) {
                if (isDuplicateSubdivisionData(detail, subdivision)) {
                    detail.setImportStatus(GeographyImportStatus.FAILED);
                    detail.setImportStatusReason(Constants.FAILED_REASON_DUPLICATE_DATA_MASTER_DB);
                }
            }
        } catch (IOException e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean isDuplicateSubdivisionData(GeographyStagingDetail detail, Subdivision subdivision) {
        AtomicInteger identifierCount = new AtomicInteger();
        subdivision.getIdentifiers().stream().forEach(subdivisionIdentifier -> {
            detail.getIdentifiers().stream().forEach(detailIdentifier -> {
                if(subdivisionIdentifier.getType().toString().equals(detailIdentifier.getType())
                        && subdivisionIdentifier.getValue().equals(detailIdentifier.getValue())) {
                    identifierCount.getAndIncrement();
                }
            });
        });

        return detail.getStandardName().equals(subdivision.getStandardName()) &&
                (subdivision.getIdentifiers().size() == detail.getIdentifiers().size()
                        && subdivision.getIdentifiers().size() == identifierCount.get());
    }

    private void validateCellMissingValues(GeographyStagingDetail detail) {
        if(detail.getSubdivisionId() != null
                && detail.getCountryId() != null
                && detail.getStandardName() != null
                && detail.getGeographyActionType() != null) {
            return;
        }
        detail.setImportStatus(GeographyImportStatus.FAILED);
        detail.setImportStatusReason(Constants.FAILED_REASON_MISSING_DATA);
    }

    private void validateStagingDuplicateDetails(GeographyStagingDetail detail) {
        GeographyStagingDetails details = geographyStagingDetailDao.getGeographySubdivisionStagingDetails(detail.getGeographyActionType(),
                                                                                                          detail.getSubdivisionId());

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
        return d.getSubdivisionId().equals(detail.getSubdivisionId())
                && d.getCountryId().equals(detail.getCountryId())
                && d.getStandardName().equals(detail.getStandardName())
                && d.getIdentifiers().equals(detail.getIdentifiers());
    }

    private void validateAutomaticRules(GeographyStagingDetail detail) {
        // Todo: to be implemented
    }
}
