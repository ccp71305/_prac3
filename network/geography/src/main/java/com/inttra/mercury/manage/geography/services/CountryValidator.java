package com.inttra.mercury.manage.geography.services;

import com.google.inject.Inject;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.manage.geography.model.Constants;
import com.inttra.mercury.manage.geography.model.GeographyActionType;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetails;
import com.inttra.mercury.manage.geography.model.GeographyType;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailDao;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public class CountryValidator extends GeographyImportValidator {

    private final CountryDao countryDao;
    private final GeographyStagingDetailDao geographyStagingDetailDao;

    @Inject
    public CountryValidator(CountryDao countryDao, GeographyStagingDetailDao geographyStagingDetailDao) {
        super(geographyStagingDetailDao);
        this.countryDao = countryDao;
        this.geographyStagingDetailDao = geographyStagingDetailDao;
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
