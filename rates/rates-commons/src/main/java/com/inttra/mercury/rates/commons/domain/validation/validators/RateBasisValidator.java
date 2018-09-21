package com.inttra.mercury.rates.commons.domain.validation.validators;

import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.ChargeRateBasis;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import com.inttra.mercury.rates.commons.domain.validation.Validator;

import java.util.Arrays;

import static org.apache.commons.lang3.StringUtils.isBlank;

@Singleton
public class RateBasisValidator implements Validator<String, Void> {
    @Override
    public Result<Void> validate(String rateBasis) {
        if (isBlank(rateBasis)) {
            return Result.failure("Charge rate basis cannot be blank.");
        }
        try {
            ChargeRateBasis.valueOf(rateBasis);
        } catch (Exception e) {
            return Result.failure("Unsupported charge rate basis: " + rateBasis
                    + ". Supported: " + Arrays.toString(ChargeRateBasis.values()));
        }
        return Result.success();
    }
}
