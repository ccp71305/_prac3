package com.inttra.mercury.manage.geography.services;

import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.manage.geography.model.Constants;
import com.inttra.mercury.manage.geography.model.GeographyActionType;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetails;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailDao;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

@Slf4j
public class CountryValidator {

    public static void validateGeographyStagingDetail(GeographyStagingDetail detail,
                                                      GeographyStagingDetailDao geographyStagingDetailDao,
                                                      CountryDao countryDao) {
        validateCellMissingValues(detail);
        validateStagingDuplicateDetails(detail, geographyStagingDetailDao);
        validateMasterDuplicateDetails(detail, countryDao);
        validateAutomaticRules(detail);
    }

    private static void validateCellMissingValues(GeographyStagingDetail detail) {
        if(detail.getCountryId() != null && detail.getStandardName() != null && detail.getGeographyActionType() != null) {
            return;
        }
        detail.setImportStatus(GeographyImportStatus.FAILED);
        detail.setImportStatusReason(Constants.FAILED_REASON_MISSING_DATA);
    }

    private static void validateStagingDuplicateDetails(GeographyStagingDetail detail,
                                                        GeographyStagingDetailDao geographyStagingDetailDao) {
        GeographyStagingDetails details = geographyStagingDetailDao.getGeographyCountryStagingDetails(detail.getGeographyActionType(),
                                                                                                      detail.getCountryId());

        if (!details.getResults().isEmpty()) {
            if ((detail.getGeographyActionType().equals(GeographyActionType.ADD) || detail.getGeographyActionType().equals(GeographyActionType.DELETE))) {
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

    private static void validateMasterDuplicateDetails(GeographyStagingDetail detail, CountryDao countryDao) {
        try {
            Country country = countryDao.getCountryById(detail.getCountryId());
            if (detail.getGeographyActionType().equals(GeographyActionType.ADD) && country != null) {
                detail.setImportStatus(GeographyImportStatus.FAILED);
                detail.setImportStatusReason(Constants.FAILED_REASON_DUPLICATE_DATA_MASTER_DB);
            } else if (detail.getGeographyActionType().equals(GeographyActionType.DELETE) && country == null) {
                detail.setImportStatus(GeographyImportStatus.FAILED);
                detail.setImportStatusReason(Constants.FAILED_REASON_INVALID_DATA);
            } else if (detail.getGeographyActionType().equals(GeographyActionType.UPDATE) && country != null) {
                if (isDuplicateCountryData(detail, country)) {
                    detail.setImportStatus(GeographyImportStatus.FAILED);
                    detail.setImportStatusReason(Constants.FAILED_REASON_DUPLICATE_DATA_MASTER_DB);
                }
            }
        } catch (IOException e) {
            log.error(e.getMessage());
            e.printStackTrace();
        }
    }

    private static boolean isDuplicateCountryData(GeographyStagingDetail detail, Country country) {
        return detail.getStandardName().equals(country.getStandardName());
    }

    private static boolean isDuplicateGeographyDetails(GeographyStagingDetail d, GeographyStagingDetail detail) {
        return d.getCountryId().equals(detail.getCountryId())
                && d.getStandardName().equals(detail.getStandardName())
                && d.getIdentifiers().equals(detail.getIdentifiers()) ;
    }

    private static void validateAutomaticRules(GeographyStagingDetail detail) {
        // Todo: to be implemented
    }

}
