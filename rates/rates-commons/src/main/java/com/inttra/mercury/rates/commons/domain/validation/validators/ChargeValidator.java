package com.inttra.mercury.rates.commons.domain.validation.validators;

import com.google.common.collect.ImmutableList;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalCharge;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import com.inttra.mercury.rates.commons.domain.validation.Validator;

@Singleton
public class ChargeValidator implements Validator<CanonicalCharge, Void> {
    private final MoneyValidator moneyValidator;
    private final RateBasisValidator rateBasisValidator;

    @Inject
    public ChargeValidator(MoneyValidator moneyValidator, RateBasisValidator rateBasisValidator) {
        this.moneyValidator = moneyValidator;
        this.rateBasisValidator = rateBasisValidator;
    }

    @Override
    public Result<Void> validate(CanonicalCharge value) {
        Result<Void> moneyValidationResult;
        if (value.isIncluded() || value.getPercentage() != null) {
            moneyValidationResult = Result.success();
        } else {
            moneyValidationResult = moneyValidator.validate(value.getCost());
        }
        Result<Void> rateBasisResult = rateBasisValidator.validate(value.getRateBasis());

        if (moneyValidationResult.isSuccess() && rateBasisResult.isSuccess()) {
            return Result.success();
        }

        return Result.failure(ImmutableList.<String>builder()
                .addAll(moneyValidationResult.getErrors())
                .addAll(rateBasisResult.getErrors())
                .build());
    }
}
