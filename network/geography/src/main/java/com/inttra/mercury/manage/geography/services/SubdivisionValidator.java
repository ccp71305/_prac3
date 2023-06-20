package com.inttra.mercury.manage.geography.services;

import com.inttra.mercury.manage.geography.model.Constants;
import com.inttra.mercury.manage.geography.model.GeographyActionType;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetails;
import com.inttra.mercury.manage.geography.model.GeographyType;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailDao;

public class SubdivisionValidator {

    public static void validateGeographyStagingDetail(GeographyStagingDetail detail,
                                                      GeographyStagingDetailDao geographyStagingDetailDao) {
        validateCellMissingValues(detail);
        validateDuplicateDetails(detail, geographyStagingDetailDao);
        validateAutomaticRules(detail);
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

    private static void validateDuplicateDetails(GeographyStagingDetail detail,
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
