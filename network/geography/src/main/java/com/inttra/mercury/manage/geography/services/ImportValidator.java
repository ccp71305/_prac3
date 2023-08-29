package com.inttra.mercury.manage.geography.services;

import com.google.inject.Inject;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyType;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

@Slf4j
public class ImportValidator {

    private final Map<GeographyType,GeographyValidator> geographyValidatorMap;

    @Inject
    public ImportValidator(CountryValidator countryValidator,
                           SubdivisionValidator subdivisionValidator,
                           LocationValidator locationValidator) {
        geographyValidatorMap = new HashMap<>();
        geographyValidatorMap.put(GeographyType.Country, countryValidator);
        geographyValidatorMap.put(GeographyType.Subdivision, subdivisionValidator);
        geographyValidatorMap.put(GeographyType.Location, locationValidator);
    }

    public boolean validate(GeographyStagingDetail geographyStagingDetail) {
        GeographyValidator validator = geographyValidatorMap.get(geographyStagingDetail.getGeographyType());
        return validator.validateGeographyStagingDetail(geographyStagingDetail);
    }
}
