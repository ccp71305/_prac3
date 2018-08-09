package com.inttra.mercury.rates.infrastructure.validation;

import com.inttra.mercury.rates.domain.model.CanonicalRate;
import com.inttra.mercury.rates.infrastructure.Validator;

public class RatesValidator extends Validator {
    @Override
    public Result validate(Object value) {
        Result result = super.validate(value);

        ((CanonicalRate) value).setValid(result.isValid());
        ((CanonicalRate) value).setErrors(result.getErrorMessagesAsString());

        return result;
    }

}
