package com.inttra.mercury.rates.commons.domain.validation.validators;

import com.google.inject.Singleton;
import com.inttra.atlantida.network.country.Country;
import com.inttra.atlantida.network.country.CountryClient;
import com.inttra.atlantida.network.country.CountryNotFoundException;
import com.inttra.atlantida.network.geography.Geography;
import com.inttra.atlantida.network.geography.GeographyClient;
import com.inttra.atlantida.network.geography.GeographyNotFoundException;
import com.inttra.atlantida.network.geography.SimpleGeography;
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import com.inttra.mercury.rates.commons.domain.validation.Validator;

import javax.inject.Inject;

import static org.apache.commons.lang3.StringUtils.isBlank;

@Singleton
public class LocationValidator implements Validator<CanonicalLocation, Geography> {
    private final GeographyClient geographyClient;
    private final CountryClient countryClient;

    @Inject
    public LocationValidator(GeographyClient geographyClient, CountryClient countryClient) {
        this.geographyClient = geographyClient;
        this.countryClient = countryClient;
    }

    @Override
    public Result<Geography> validate(CanonicalLocation value) {
        if (value == null || isBlank(value.getUnloCode())) {
            return Result.failure("Geography unloCode cannot be blank");
        }
        try {
            Geography geography = geographyClient.getByUnloCode(value.getUnloCode());
            Country country = countryClient.getByCountryId(geography.getCountryId());

            SimpleGeography simpleGeography = SimpleGeography.builder()
                    .locationId(geography.getLocationId())
                    .locationName(geography.getLocationName())
                    .unLocode(geography.getUnLocode())
                    .subdivisionName(geography.getSubdivisionName())
                    .countryName(geography.getCountryName())
                    .countryId(geography.getCountryId())
                    .countryCode(country.getAlphaCode().orElse(null))
                    .build();
            return Result.success(simpleGeography);
        } catch (GeographyNotFoundException ex) {
            return Result.failure("Cannot resolve unloCode: " + value.getUnloCode());
        } catch (CountryNotFoundException ex) {
            return Result.failure("Cannot resolve country for: " + value.getUnloCode());
        }
    }
}
