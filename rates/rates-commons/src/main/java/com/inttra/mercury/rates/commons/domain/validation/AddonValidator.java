package com.inttra.mercury.rates.commons.domain.validation;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import com.inttra.mercury.rates.commons.domain.validation.validators.ChargeValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.ContainerTypeValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.EffectiveLocalDateValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.LocationValidator;
import com.inttra.mercury.rates.commons.infrastructure.external.containertype.ContainerType;
import com.inttra.mercury.rates.commons.infrastructure.external.geography.Geography;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.Arrays.asList;

@Slf4j
@Singleton
public class AddonValidator implements Validator<CanonicalAddon, AddonDataValidated> {
    private final EffectiveLocalDateValidator effectiveLocalDateValidator;
    private final LocationValidator locationValidator;
    private final ContainerTypeValidator containerTypeValidator;
    private final ChargeValidator chargeValidator;

    @Inject
    public AddonValidator(EffectiveLocalDateValidator effectiveLocalDateValidator, LocationValidator locationValidator,
                          ContainerTypeValidator containerTypeValidator, ChargeValidator chargeValidator) {
        this.containerTypeValidator = containerTypeValidator;
        this.effectiveLocalDateValidator = effectiveLocalDateValidator;
        this.locationValidator = locationValidator;
        this.chargeValidator = chargeValidator;
    }

    @Timed
    @Override
    public Result<AddonDataValidated> validate(CanonicalAddon value) {
        Result<Geography> addonLocationResult = locationValidator.validate(value.getAddOnLocation());
        Result<Geography> portLocationResult = locationValidator.validate(value.getPortLocation());
        Result<ContainerType> containerTypeResult = containerTypeValidator.validate(value.getContainerType());
        Result<Void> effectiveFrom = effectiveLocalDateValidator.validate(value.getEffectiveFrom());
        Result<Void> effectiveUntil = effectiveLocalDateValidator.validate(value.getEffectiveUntil());

        List<Result<Void>> chargesResults;
        if (value.getCharges() != null && !value.getCharges().isEmpty()) {
            chargesResults = value.getCharges().stream()
                    .map(chargeValidator::validate)
                    .collect(Collectors.toList());
        } else {
            chargesResults = Collections.singletonList(Result.failure("Charges cannot be blank."));
        }

        List<Result<?>> allResults = asList(addonLocationResult, portLocationResult,
                containerTypeResult, effectiveFrom, effectiveUntil);
        boolean valid = Stream.concat(allResults.stream(), chargesResults.stream())
                .allMatch(Result::isSuccess);
        if (valid) {
            AddonDataValidated addonDataValidated = AddonDataValidated.builder()
                    .addonLocation(addonLocationResult.get())
                    .containerType(containerTypeResult.get())
                    .portLocation(portLocationResult.get())
                    .build();
            return Result.success(addonDataValidated);
        }

        List<String> allErrors = allResults.stream()
                .flatMap(result -> result.getErrors().stream())
                .collect(Collectors.toList());
        return Result.failure(allErrors);
    }
}
