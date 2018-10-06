package com.inttra.mercury.rates.commons.domain.validation.validators;

import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import com.inttra.mercury.rates.commons.domain.validation.Validator;
import com.inttra.mercury.rates.commons.infrastructure.CountryClient;
import com.inttra.mercury.rates.commons.infrastructure.GeographyClient;
import com.inttra.mercury.rates.commons.infrastructure.external.country.Country;
import com.inttra.mercury.rates.commons.infrastructure.external.country.CountryNotFoundException;
import com.inttra.mercury.rates.commons.infrastructure.external.geography.Geography;
import com.inttra.mercury.rates.commons.infrastructure.external.geography.GeographyNotFoundException;

import javax.inject.Inject;
import java.util.Optional;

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
            return getGeographyResult(value.getUnloCode());
        } catch (GeographyNotFoundException ex) {
            return Result.failure("Cannot resolve unloCode: " + value.getUnloCode());
        } catch (CountryNotFoundException ex) {
            return Result.failure("Cannot resolve country for: " + value.getUnloCode());
        }
    }

    private Result<Geography> getGeographyResult(String unloCode) throws GeographyNotFoundException {
        Optional<Geography> optionalGeography = geographyClient.getByUnlocCode(unloCode);
        if (optionalGeography.isPresent()) {
            Geography geography = optionalGeography.get();
            Optional<Country> optionalCountry = countryClient.getByCountryId(geography.getCountryId());
            if (optionalCountry.isPresent()) {
                Country country = optionalCountry.get();
                geography.setCountryCode(country.getAlphaCode().orElse(null));
                return Result.success(geography);
            } else {
                return Result.failure("Cannot resolve country with id: " + geography.getCountryId());
            }
        } else {
            return Result.failure("Cannot resolve unloCode: " + unloCode);
        }
    }
}
