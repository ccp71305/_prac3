package com.inttra.mercury.manage.geography.services;

import com.inttra.mercury.geography.model.Country;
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

@Slf4j
public class SubdivisionValidator {

    public static void validateGeographyStagingDetail(GeographyStagingDetail detail,
                                                      GeographyStagingDetailDao geographyStagingDetailDao,
                                                      SubdivisionDao subdivisionDao) {
        validateCellMissingValues(detail);
        validateStagingDuplicateDetails(detail, geographyStagingDetailDao);
        validateMasterDuplicateDetails(detail, subdivisionDao);
        validateAutomaticRules(detail);
    }

    private static void validateMasterDuplicateDetails(GeographyStagingDetail detail, SubdivisionDao subdivisionDao) {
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

    private static boolean isDuplicateSubdivisionData(GeographyStagingDetail detail, Subdivision subdivision) {
        return detail.getStandardName().equals(subdivision.getStandardName());
    }

    private static void validateCellMissingValues(GeographyStagingDetail detail) {
        if(detail.getSubdivisionId() != null
                && detail.getCountryId() != null
                && detail.getStandardName() != null
                && detail.getGeographyActionType() != null) {
            return;
        }
        detail.setImportStatus(GeographyImportStatus.FAILED);
        detail.setImportStatusReason(Constants.FAILED_REASON_MISSING_DATA);
    }

    private static void validateStagingDuplicateDetails(GeographyStagingDetail detail,
                                                        GeographyStagingDetailDao geographyStagingDetailDao) {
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

    private static boolean isDuplicateGeographyDetails(GeographyStagingDetail d, GeographyStagingDetail detail) {
        return d.getSubdivisionId().equals(detail.getSubdivisionId())
                && d.getCountryId().equals(detail.getCountryId())
                && d.getStandardName().equals(detail.getStandardName())
                && d.getIdentifiers().equals(detail.getIdentifiers());
    }

    private static void validateAutomaticRules(GeographyStagingDetail detail) {
        // Todo: to be implemented
    }
}
