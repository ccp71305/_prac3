package com.inttra.mercury.rates.application.validation;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.application.validation.validators.ContainerTypeValidator;
import com.inttra.mercury.rates.application.validation.validators.EffectiveDatesValidator;
import com.inttra.mercury.rates.domain.model.CanonicalRate;
import com.inttra.mercury.rates.infrastructure.external.ContainerType;
import com.inttra.mercury.rates.infrastructure.external.Geography;
import com.inttra.mercury.rates.application.validation.validators.CarrierValidator;
import com.inttra.mercury.rates.application.validation.validators.LocationValidator;
import com.inttra.mercury.rates.application.validation.validators.RateOwnerValidator;
import com.inttra.mercury.rates.infrastructure.external.NetworkParticipant;
import lombok.extern.slf4j.Slf4j;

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

    @Inject
    public RatesValidator(RateOwnerValidator rateOwnerValidator, CarrierValidator carrierValidator,
                          EffectiveDatesValidator effectiveDatesValidator, LocationValidator locationValidator, ContainerTypeValidator containerTypeValidator) {
        this.containerTypeValidator = containerTypeValidator;
        this.rateOwnerValidator = rateOwnerValidator;
        this.carrierValidator = carrierValidator;
        this.effectiveDatesValidator = effectiveDatesValidator;
        this.locationValidator = locationValidator;
    }

    @Override
    public Result<RateDataValidated> validate(CanonicalRate value) {
        Result<NetworkParticipant> rateOwnerResult = rateOwnerValidator.validate(value.getRateOwner());
        Result<NetworkParticipant> carrierResult = carrierValidator.validate(value.getCarrier());
        Result<Geography> originResult = locationValidator.validate(value.getOrigin());
        Result<Geography> destinationResult = locationValidator.validate(value.getDestination());
        Result<ContainerType> containerTypeResult = containerTypeValidator.validate(value.getContainerType());
        Result<Void> effectivePeriod = effectiveDatesValidator.validate(value);

        List<Result<?>> allResults = asList(rateOwnerResult, carrierResult, originResult, destinationResult, containerTypeResult, effectivePeriod);
        boolean valid = allResults.stream()
                .allMatch(Result::isSuccess);
        if (valid) {
            RateDataValidated rateDataValidated = RateDataValidated.builder()
                    .rateOwner(rateOwnerResult.get())
                    .carrier(carrierResult.get())
                    .origin(originResult.get())
                    .containerType(containerTypeResult.get())
                    .destination(destinationResult.get())
                    .build();
            return Result.success(rateDataValidated);
        }
        List<String> allErrors = allResults.stream()
                .flatMap(result -> result.getErrors().stream())
                .collect(Collectors.toList());
        return Result.failure(allErrors);
    }
}
