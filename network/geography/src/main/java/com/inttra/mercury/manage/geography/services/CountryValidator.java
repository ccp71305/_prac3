package com.inttra.mercury.manage.geography.services;

import com.google.inject.Inject;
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
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public class CountryValidator {

    private final CountryDao countryDao;
    private final GeographyStagingDetailDao geographyStagingDetailDao;

    @Inject
    CountryValidator(CountryDao countryDao, GeographyStagingDetailDao geographyStagingDetailDao) {
        this.countryDao = countryDao;
        this.geographyStagingDetailDao = geographyStagingDetailDao;
    }

    public void validateGeographyStagingDetail(GeographyStagingDetail detail) {
        validateCellMissingValues(detail);
        validateStagingDuplicateDetails(detail);
        validateMasterDuplicateDetails(detail);
        validateAutomaticRules(detail);
    }

    private void validateCellMissingValues(GeographyStagingDetail detail) {
        if(detail.getCountryId() != null && detail.getStandardName() != null && detail.getGeographyActionType() != null) {
            return;
        }
        detail.setImportStatus(GeographyImportStatus.FAILED);
        detail.setImportStatusReason(Constants.FAILED_REASON_MISSING_DATA);
    }

    private void validateStagingDuplicateDetails(GeographyStagingDetail detail) {
        GeographyStagingDetails details = this.geographyStagingDetailDao.getGeographyCountryStagingDetails(detail.getGeographyActionType(),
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

    private void validateMasterDuplicateDetails(GeographyStagingDetail detail) {
        try {
            Country country = this.countryDao.getCountryById(detail.getCountryId());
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

    private boolean isDuplicateCountryData(GeographyStagingDetail detail, Country country) {
        AtomicInteger identifierCount = new AtomicInteger();
        country.getIdentifiers().stream().forEach(countryIdentifier -> {
            detail.getIdentifiers().stream().forEach(detailIdentifier -> {
                if(countryIdentifier.getType().toString().equals(detailIdentifier.getType())
                    && countryIdentifier.getValue().equals(detailIdentifier.getValue())) {
                    identifierCount.getAndIncrement();
                }
            });
        });

        return detail.getStandardName().equals(country.getStandardName()) &&
                (country.getIdentifiers().size() == detail.getIdentifiers().size()
                        && country.getIdentifiers().size() == identifierCount.get());
    }

    private boolean isDuplicateGeographyDetails(GeographyStagingDetail d, GeographyStagingDetail detail) {
        return d.getCountryId().equals(detail.getCountryId())
                && d.getStandardName().equals(detail.getStandardName())
                && d.getIdentifiers().equals(detail.getIdentifiers()) ;
    }

    private void validateAutomaticRules(GeographyStagingDetail detail) {
        // Todo: to be implemented
    }

}
