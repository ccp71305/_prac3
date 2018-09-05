package com.inttra.mercury.rates.commons.domain.validation.validators;

import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.Currency;
import com.inttra.mercury.rates.commons.domain.model.Money;
import com.inttra.mercury.rates.commons.domain.validation.Result;
import com.inttra.mercury.rates.commons.domain.validation.Validator;
import lombok.extern.slf4j.Slf4j;

import static org.apache.commons.lang3.StringUtils.isBlank;

@Slf4j
@Singleton
public class MoneyValidator implements Validator<Money, Void> {
    @Override
    public Result<Void> validate(Money value) {
        if (value == null) {
            return Result.failure("Cost cannot be empty");
        }

        if (value.getAmount() < 0) {
            return Result.failure("Cost cannot be negative");
        }

        if (isBlank(value.getCurrency())) {
            return Result.failure("Currency cannot be blank");
        }

        try {
            Currency.valueOf(value.getCurrency());
            return Result.success();
        } catch (IllegalArgumentException e) {
            log.error("Cannot parse currency", e);
            return Result.failure("Invalid currency " + value.getCurrency());
        }
    }
}
