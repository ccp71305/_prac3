package com.inttra.mercury.manage.geography.services;

import com.google.inject.Inject;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.CountryIdentifierType;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.manage.geography.model.Constants;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailDao;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
public class CountryValidator extends GeographyValidator {

    private final CountryDao countryDao;
    private final GeographyStagingDetailDao geographyStagingDetailDao;

    @Inject
    public CountryValidator(CountryDao countryDao, GeographyStagingDetailDao geographyStagingDetailDao) {
        super(geographyStagingDetailDao);
        this.countryDao = countryDao;
        this.geographyStagingDetailDao = geographyStagingDetailDao;
    }


    @Override
    protected boolean validateMasterDetails(GeographyStagingDetail detail) {
        Optional<Country> countryFromDB = getCountry(detail);
        switch (detail.getGeographyActionType()) {
            case ADD:
                if(countryFromDB.isPresent() && detail.matches(countryFromDB.get(), detail.getGeographyActionType())) {
                    detail.setImportStatus(GeographyImportStatus.FAILED);
                    detail.setImportStatusReason(Constants.FAILED_REASON_DUPLICATE_DATA_MASTER_DB);
                }
                break;
            case UPDATE:
                if(countryFromDB.isPresent() && detail.matches(countryFromDB.get(), detail.getGeographyActionType())) {
                    detail.setImportStatus(GeographyImportStatus.FAILED);
                    detail.setImportStatusReason(Constants.FAILED_REASON_DUPLICATE_DATA_MASTER_DB);
                }
                else if(countryFromDB.isEmpty()) {
                    detail.setImportStatus(GeographyImportStatus.FAILED);
                    detail.setImportStatusReason(Constants.FAILED_REASON_ENTITY_NOT_FOUND);
                }
                break;
            case DELETE:
                if(countryFromDB.isEmpty()) {
                    detail.setImportStatus(GeographyImportStatus.FAILED);
                    detail.setImportStatusReason(Constants.FAILED_REASON_ENTITY_NOT_FOUND);
                }
                break;
        }
        return !detail.importFailed();
    }

    private Optional<Country> getCountry(GeographyStagingDetail detail) {
        Optional<Country> country = Optional.empty();
        try {
            if (detail.getCountryId() != null) {
                country = Optional.ofNullable(countryDao.getCountryById(detail.getCountryId()));
            }

            if(country.isEmpty()) {
                Country searchRequest = Country.builder()
                        .standardName(detail.getStandardName())
                        .identifiers(detail.getGeographyIdentifier().stream().map(identifier ->
                                (com.inttra.mercury.geography.model.GeographyIdentifier<CountryIdentifierType>) identifier)
                                .collect(Collectors.toList()))
                        .build();
                country = countryDao.getCountry(searchRequest).stream().findFirst();
            }
        } catch (IOException e) {
            country = Optional.empty();
        }

        return country;
    }

    @Override
    protected boolean validateAutomaticRules(GeographyStagingDetail detail) {
        // Todo: to be implemented

        return !detail.importFailed();
    }

}
