package com.inttra.mercury.manage.geography.services;

import com.google.inject.Inject;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyType;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

@Slf4j
public class ImportValidator {

    private CountryValidator countryValidator;
    private SubdivisionValidator subdivisionValidator;
    private LocationValidator locationValidator;

    private final Map<GeographyType,GeographyValidator> geographyValidatorMap;

    @Inject
    public ImportValidator(CountryValidator countryValidator,
                           SubdivisionValidator subdivisionValidator,
                           LocationValidator locationValidator) {
        this.countryValidator = countryValidator;
        this.locationValidator = locationValidator;
        this.subdivisionValidator = subdivisionValidator;

        geographyValidatorMap = new HashMap<>();
        geographyValidatorMap.put(GeographyType.Country, countryValidator);
        geographyValidatorMap.put(GeographyType.Subdivision, subdivisionValidator);
        geographyValidatorMap.put(GeographyType.Location, locationValidator);
    }

    public boolean validate(GeographyStagingDetail geographyStagingDetail) {
        return geographyValidatorMap.get(geographyStagingDetail.getGeographyType()).validateGeographyStagingDetail(geographyStagingDetail);
    }
}
