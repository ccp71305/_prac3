package com.inttra.mercury.rates.commons.domain.validation;

import com.codahale.metrics.annotation.Timed;
import com.google.common.collect.ImmutableList;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.network.containertype.ContainerType;
import com.inttra.atlantida.network.geography.Geography;
import com.inttra.atlantida.network.participant.NetworkParticipant;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.model.MoveType;
import com.inttra.mercury.rates.commons.domain.validation.validators.CarrierValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.ChargeValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.CommodityCategoryValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.ContainerTypeValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.EffectiveDatesValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.LocationCombinationValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.LocationValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.MoveTypeValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.RateOwnerValidator;
import com.inttra.mercury.rates.commons.domain.validation.validators.UniqueChargesValidator;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;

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
    private final LocationCombinationValidator locationCombinationValidator;
    private final UniqueChargesValidator uniqueChargesValidator;

    @Inject
    public RatesValidator(RateOwnerValidator rateOwnerValidator, CarrierValidator carrierValidator,
                          EffectiveDatesValidator effectiveDatesValidator, LocationValidator locationValidator,
                          ContainerTypeValidator containerTypeValidator, ChargeValidator chargeValidator,
                          MoveTypeValidator moveTypeValidator, CommodityCategoryValidator commodityValidator,
                          LocationCombinationValidator locationCombinationValidator,
                          UniqueChargesValidator uniqueChargesValidator) {
        this.containerTypeValidator = containerTypeValidator;
        this.rateOwnerValidator = rateOwnerValidator;
        this.carrierValidator = carrierValidator;
        this.effectiveDatesValidator = effectiveDatesValidator;
        this.locationValidator = locationValidator;
        this.chargeValidator = chargeValidator;
        this.moveTypeValidator = moveTypeValidator;
        this.commodityValidator = commodityValidator;
        this.locationCombinationValidator = locationCombinationValidator;
        this.uniqueChargesValidator = uniqueChargesValidator;
    }

    @Timed
    @Override
    public Result<RateDataValidated> validate(CanonicalRate value) {
        Result<NetworkParticipant> rateOwnerResult = rateOwnerValidator.validate(value.getRateOwner());
        Result<NetworkParticipant> carrierResult = carrierValidator.validate(value.getCarrier());
        Result<Geography> originResult = locationValidator.validate(value.getOrigin());
        Result<Geography> destinationResult = locationValidator.validate(value.getDestination());
        Result<Geography> portOfLoadResult = value.getPortOfLoad() != null
                ? locationValidator.validate(value.getPortOfLoad()) : Result.success();
        Result<Geography> portOfDischargeResult = value.getPortOfDischarge() != null
                ? locationValidator.validate(value.getPortOfDischarge()) : Result.success();
        Result<ContainerType> containerTypeResult = containerTypeValidator.validate(value.getContainerType());
        Result<Void> effectivePeriod = effectiveDatesValidator.validate(value);
        Result<MoveType> moveTypeResult = moveTypeValidator.validate(value.getMoveType());
        Result<Void> commodityResult = commodityValidator.validate(value);
        Result<Void> locationCombinationResult = locationCombinationValidator.validate(value);
        Result<Void> uniqueChargesResult = uniqueChargesValidator.validate(value);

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
                .add(rateOwnerResult, carrierResult, originResult, commodityResult)
                .add(portOfLoadResult, destinationResult, containerTypeResult, effectivePeriod)
                .add(locationCombinationResult, moveTypeResult, portOfDischargeResult, uniqueChargesResult)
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
                    .portOfDischarge(portOfDischargeResult.get())
                    .portOfLoad(portOfLoadResult.get())
                    .build();
            return Result.success(rateDataValidated);
        }
        List<String> allErrors = allResults.stream()
                .flatMap(result -> result.getErrors().stream())
                .collect(toList());
        return Result.failure(allErrors);
    }
}
