package com.inttra.mercury.rates.commons.domain.validation.validators;

import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import com.inttra.mercury.rates.commons.domain.validation.Validator;

import java.util.HashSet;

@Singleton
public class UniqueChargesValidator implements Validator<CanonicalRate, Void> {
    private static final String ERROR_MESSAGE = "A rate can have a single charge type only once";

    @Override
    public Result<Void> validate(CanonicalRate value) {
        return value.getCharges().stream().allMatch(new HashSet<>()::add)
                ? Result.success()
                : Result.failure(ERROR_MESSAGE);
    }
}
