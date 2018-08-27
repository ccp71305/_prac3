package com.inttra.mercury.rates.api.application.validation.validators;

import com.google.inject.Singleton;
import com.inttra.mercury.rates.api.application.validation.Result;
import com.inttra.mercury.rates.api.application.validation.Validator;
import com.inttra.mercury.rates.api.domain.model.CanonicalRate;

@Singleton
public class EffectiveDatesValidator implements Validator<CanonicalRate, Void> {
    @Override
    public Result<Void> validate(CanonicalRate value) {
        if (value.getEffectiveFrom() == null || value.getEffectiveUntil() == null) {
            return Result.failure("Effectiveness dates cannot be blank");
        }
        return Result.success();
    }
}
