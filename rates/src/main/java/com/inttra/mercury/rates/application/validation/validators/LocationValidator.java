package com.inttra.mercury.rates.application.validation.validators;

import com.google.inject.Singleton;
import com.inttra.mercury.rates.domain.model.Location;
import com.inttra.mercury.rates.infrastructure.GeographyClient;
import com.inttra.mercury.rates.application.validation.Validator;
import com.inttra.mercury.rates.infrastructure.external.Geography;
import com.inttra.mercury.rates.application.validation.Result;

import javax.inject.Inject;
import java.util.Optional;

import static org.apache.commons.lang3.StringUtils.isBlank;

@Singleton
public class LocationValidator implements Validator<Location, Geography> {
    private final GeographyClient geographyClient;

    @Inject
    public LocationValidator(GeographyClient geographyClient) {
        this.geographyClient = geographyClient;
    }

    @Override
    public Result<Geography> validate(Location value) {
        if (value == null || isBlank(value.getUnloCode())) {
            return Result.failure("Geography unloCode cannot be blank");
        }
        Optional<Geography> optionalGeography = geographyClient.getByUnlocCode(value.getUnloCode());
        return optionalGeography
                .map(Result::success)
                .orElseGet(() -> Result.failure("Cannot resolve unloCode: " + value.getUnloCode()));
    }
}
