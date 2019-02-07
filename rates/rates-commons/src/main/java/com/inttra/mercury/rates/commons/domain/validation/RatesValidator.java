package com.inttra.mercury.rates.commons.domain.validation;

import com.codahale.metrics.annotation.Timed;
import com.google.common.collect.ImmutableList;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.MoveType;
import com.inttra.mercury.rates.commons.domain.validation.validators.CarrierValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.ChargeValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.CommodityCategoryValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.ContainerTypeValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.EffectiveDatesValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.LocationValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.MoveTypeValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.RateOwnerValidator;
import com.inttra.mercury.rates.commons.infrastructure.external.containertype.ContainerType;
import com.inttra.mercury.rates.commons.infrastructure.external.geography.Geography;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipant;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;

import static java.util.Collections.emptyList;
import static java.util.stream.Collectors.toList;

@Slf4j
@Singleton
public class RatesValidator implements Validator<CanonicalRate, RateDataValidated> {
    private final RateOwnerValidator rateOwnerValidator;
    private final CarrierValidator carrierValidator;
    private final EffectiveDatesValidator effectiveDatesValidator;
    private final LocationValidator locationValidator;
    private final ContainerTypeValidator containerTypeValidator;
    private final ChargeValidator chargeValidator;
    private final MoveTypeValidator moveTypeValidator;
    private final CommodityCategoryValidator commodityValidator;

    @Inject
    public RatesValidator(RateOwnerValidator rateOwnerValidator, CarrierValidator carrierValidator,
                          EffectiveDatesValidator effectiveDatesValidator, LocationValidator locationValidator,
                          ContainerTypeValidator containerTypeValidator, ChargeValidator chargeValidator,
                          MoveTypeValidator moveTypeValidator, CommodityCategoryValidator commodityValidator) {
        this.containerTypeValidator = containerTypeValidator;
        this.rateOwnerValidator = rateOwnerValidator;
        this.carrierValidator = carrierValidator;
        this.effectiveDatesValidator = effectiveDatesValidator;
        this.locationValidator = locationValidator;
        this.chargeValidator = chargeValidator;
        this.moveTypeValidator = moveTypeValidator;
        this.commodityValidator = commodityValidator;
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
        Result<Void> commodityResult = commodityValidator.validate(value);
        List<Result<Geography>> routingResults = validateRouting(value.getRouting());

        List<Result<Void>> chargesResults;
        if (value.getCharges() != null && !value.getCharges().isEmpty()) {
            chargesResults = value.getCharges().stream()
                    .map(chargeValidator::validate)
                    .collect(toList());
        } else {
            chargesResults = Collections.singletonList(Result.failure("Charges cannot be blank."));
        }

        List<Result<?>> allResults = ImmutableList.<Result<?>>builder()
                .addAll(chargesResults)
                .addAll(routingResults)
                .add(rateOwnerResult, carrierResult, originResult, commodityResult)
                .add(destinationResult, containerTypeResult, effectivePeriod, moveTypeResult)
                .build();
        boolean valid = allResults.stream()
                .allMatch(Result::isSuccess);
        if (valid) {
            RateDataValidated rateDataValidated = RateDataValidated.builder()
                    .rateOwner(rateOwnerResult.get())
                    .carrier(carrierResult.get())
                    .origin(originResult.get())
                    .containerType(containerTypeResult.get())
                    .destination(destinationResult.get())
                    .moveType(moveTypeResult.get())
                    .routing(routingResults.stream().map(Result::get).collect(toList()))
                    .build();
            return Result.success(rateDataValidated);
        }
        List<String> allErrors = allResults.stream()
                .flatMap(result -> result.getErrors().stream())
                .collect(toList());
        return Result.failure(allErrors);
    }

    private List<Result<Geography>> validateRouting(List<CanonicalLocation> routing) {
        if (routing == null) {
            return emptyList();
        }
        return routing.stream().map(locationValidator::validate).collect(toList());
    }
}
