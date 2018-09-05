package com.inttra.mercury.rates.commons.domain.validation.validators;

import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import com.inttra.mercury.rates.commons.domain.validation.Validator;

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
