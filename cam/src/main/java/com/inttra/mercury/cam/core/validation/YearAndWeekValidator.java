package com.inttra.mercury.cam.core.validation;

import com.inttra.mercury.cam.core.model.YearAndWeek;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class YearAndWeekValidator implements ConstraintValidator<ValidYearAndWeek, Integer> {

    @Override
    public void initialize(ValidYearAndWeek constraintAnnotation) {
    }

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        return value != null && YearAndWeek.isValid(value);
    }
}
