package com.inttra.mercury.cam.core.validation;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class CustomerAliasValidator implements ConstraintValidator<CustomerAlias, String> {
    private static final String TILDE = "~";

    @Override
    public void initialize(CustomerAlias constraintAnnotation) {
    }

    @Override
    public boolean isValid(String alias, ConstraintValidatorContext context) {
        return alias == null || !alias.contains(TILDE);
    }
}
