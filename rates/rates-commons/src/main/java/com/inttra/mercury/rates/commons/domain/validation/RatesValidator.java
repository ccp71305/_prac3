package com.inttra.mercury.rates.commons.domain.validation;

import com.codahale.metrics.annotation.Timed;
import com.google.common.collect.Streams;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.MoveType;
import com.inttra.mercury.rates.commons.domain.validation.validators.CarrierValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.ContainerTypeValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.EffectiveDatesValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.LocationValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.MoneyValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.MoveTypeValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.RateOwnerValidator;
import com.inttra.mercury.rates.commons.infrastructure.external.containertype.ContainerType;
import com.inttra.mercury.rates.commons.infrastructure.external.geography.Geography;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipant;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Arrays.asList;

@Slf4j
@Singleton
public class RatesValidator implements Validator<CanonicalRate, RateDataValidated> {
    private final RateOwnerValidator rateOwnerValidator;
    private final CarrierValidator carrierValidator;
    private final EffectiveDatesValidator effectiveDatesValidator;
    private final LocationValidator locationValidator;
    private final ContainerTypeValidator containerTypeValidator;
    private final MoneyValidator moneyValidator;
    private final MoveTypeValidator moveTypeValidator;

    @Inject
    public RatesValidator(RateOwnerValidator rateOwnerValidator, CarrierValidator carrierValidator,
                          EffectiveDatesValidator effectiveDatesValidator, LocationValidator locationValidator,
                          ContainerTypeValidator containerTypeValidator, MoneyValidator moneyValidator,
                          MoveTypeValidator moveTypeValidator) {
        this.containerTypeValidator = containerTypeValidator;
        this.rateOwnerValidator = rateOwnerValidator;
        this.carrierValidator = carrierValidator;
        this.effectiveDatesValidator = effectiveDatesValidator;
        this.locationValidator = locationValidator;
        this.moneyValidator = moneyValidator;
        this.moveTypeValidator = moveTypeValidator;
    }

    @Timed
    @Override
    public Result<RateDataValidated> validate(CanonicalRate value) {
        Result<NetworkParticipant> rateOwnerResult = rateOwnerValidator.validate(value.getRateOwner());
        Result<NetworkParticipant> carrierResult = carrierValidator.validate(value.getCarrier());
        Result<Geography> originResult = locationValidator.validate(value.getOrigin());
        Result<Geography> destinationResult = locationValidator.validate(value.getDestination());
        Result<ContainerType> containerTypeResult = containerTypeValidator.validate(value.getContainerType());
        Result<Void> effectivePeriod = effectiveDatesValidator.validate(value);
        Result<MoveType> moveTypeResult = moveTypeValidator.validate(value.getMoveType());

        List<Result<Void>> chargesResults = Collections.emptyList();
        if (value.getCharges() != null) {
            chargesResults = value.getCharges().stream()
                    .map(CanonicalCharge::getCost)
                    .map(moneyValidator::validate)
                    .collect(Collectors.toList());
        }

        List<Result<?>> allResults = asList(rateOwnerResult, carrierResult, originResult,
                destinationResult, containerTypeResult, effectivePeriod, moveTypeResult);
        boolean valid = Streams.concat(allResults.stream(), chargesResults.stream())
                .allMatch(Result::isSuccess);
        if (valid) {
            RateDataValidated rateDataValidated = RateDataValidated.builder()
                    .rateOwner(rateOwnerResult.get())
                    .carrier(carrierResult.get())
                    .origin(originResult.get())
                    .containerType(containerTypeResult.get())
                    .destination(destinationResult.get())
                    .moveType(moveTypeResult.get())
                    .build();
            return Result.success(rateDataValidated);
        }
        List<String> allErrors = allResults.stream()
                .flatMap(result -> result.getErrors().stream())
                .collect(Collectors.toList());
        return Result.failure(allErrors);
    }
}
