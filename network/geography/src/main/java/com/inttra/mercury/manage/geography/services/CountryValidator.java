package com.inttra.mercury.manage.geography.services;

import com.google.inject.Inject;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.manage.geography.model.Constants;
import com.inttra.mercury.manage.geography.model.GeographyActionType;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailDao;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
        List<Country> matchingCountries = getMatchingCountries(detail);
        switch (detail.getGeographyActionType()) {
            case ADD:

                /*
                    During Add, Make sure no countries are present with
                        1. Same ID
                        2. Same Standard Name
                        3. At least one matching identifier
                 */

                if(matchingCountries != null && !matchingCountries.isEmpty()) {
                    detail.setImportStatus(GeographyImportStatus.FAILED);
                    detail.setImportStatusReason(Constants.FAILED_REASON_DUPLICATE_DATA_MASTER_DB);
                }
                break;

            case UPDATE:

                /*
                    During Update - Make sure
                    1. Country with the same ID exists
                    2. No Other country exists with same name (update request)
                    3. No Other country exists with at least one matching identifier
                 */

                if(!matchingCountries.stream().anyMatch(matchingCountry -> detail.hasSameGeographyEntityId(matchingCountry))) {
                    detail.setImportStatus(GeographyImportStatus.FAILED);
                    detail.setImportStatusReason(Constants.FAILED_REASON_ENTITY_NOT_FOUND);
                }
                else {
                    List<Country> otherMatchedCountries = matchingCountries.stream()
                            .filter(matchingCountry -> !detail.hasSameGeographyEntityId(detail))
                            .collect(Collectors.toList());

                    if(otherMatchedCountries.stream().anyMatch(otherMatchedCountry -> detail.hasSameGeographyStandardName(otherMatchedCountry))) {
                        detail.setImportStatus(GeographyImportStatus.FAILED);
                        detail.setImportStatusReason(Constants.FAILED_REASON_DUPLICATE_DATA_MASTER_DB_NAME);
                    }

                    if(otherMatchedCountries.stream().anyMatch(otherMatchedCountry -> detail.hasAtleastOneMatchingIdentifier(otherMatchedCountry))) {
                        detail.setImportStatus(GeographyImportStatus.FAILED);
                        detail.setImportStatusReason(Constants.FAILED_REASON_DUPLICATE_DATA_MASTER_DB_IDENTIFIER);
                    }
                }

                break;
            case DELETE:

                /*
                    During Delete - Make sure
                    1. Country with the same ID exists
                 */
                if(!matchingCountries.stream().anyMatch(matchingCountry -> detail.hasSameGeographyEntityId(detail))) {
                    detail.setImportStatus(GeographyImportStatus.FAILED);
                    detail.setImportStatusReason(Constants.FAILED_REASON_ENTITY_NOT_FOUND);
                }
                break;
        }
        return !detail.importFailed();
    }



    private List<Country> getMatchingCountries(GeographyStagingDetail detail) {
        Map<Integer, Country> matchingCountries = new HashMap<>();
        try {
            if (detail.getCountryId() != null && detail.getCountryId() > 0) {
                Optional.ofNullable(countryDao.getCountryById(detail.getCountryId()))
                        .ifPresent(country -> matchingCountries.put(country.getId(), country));
            }

            // if Action is DELETE than do not need to check further for duplicate standard name and identifier
            if (!GeographyActionType.DELETE.equals(detail.getGeographyActionType())) {
                // Add countries matches by Standard Name
                Country searchRequestByStandardName = Country.builder()
                        .standardName(detail.getStandardName())
                        .build();
                countryDao.getCountry(searchRequestByStandardName).stream().filter(Objects::nonNull)
                        .filter(country -> !matchingCountries.containsKey(country.getId()))
                        .forEach(country -> matchingCountries.put(country.getId(), country));


                if (detail.getIdentifiers() != null) {
                    for (GeographyIdentifier identifier : detail.getGeographyIdentifier()) {
                        Country searchRequestByIdentifier = Country.builder()
                                .identifiers(Collections.singletonList(identifier))
                                .build();
                        countryDao.getCountry(searchRequestByIdentifier).stream().filter(Objects::nonNull)
                                .filter(country -> !matchingCountries.containsKey(country.getId()))
                                .forEach(country -> matchingCountries.put(country.getId(), country));

                    }
                }
            }
        } catch (IOException e) {
            log.error("Error while fetching matching countries", e);
        }

        return matchingCountries.values().stream().collect(Collectors.toList());
    }

    @Override
    protected boolean validateAutomaticRules(GeographyStagingDetail detail) {
        // Todo: to be implemented

        return !detail.importFailed();
    }

}
