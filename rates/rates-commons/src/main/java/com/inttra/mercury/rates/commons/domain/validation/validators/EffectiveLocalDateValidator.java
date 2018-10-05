package com.inttra.mercury.rates.commons.domain.validation.validators;

import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import com.inttra.mercury.rates.commons.domain.validation.Validator;

import java.time.LocalDate;

@Singleton
public class EffectiveLocalDateValidator implements Validator<LocalDate, Void> {
    @Override
    public Result<Void> validate(LocalDate value) {
        if (value == null) {
            return Result.failure("Effective date cannot be blank");
        }
        return Result.success();
    }
}
