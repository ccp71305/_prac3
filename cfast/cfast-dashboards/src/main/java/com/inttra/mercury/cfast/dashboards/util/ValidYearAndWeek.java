package com.inttra.mercury.cfast.dashboards.util;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.PARAMETER, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = YearAndWeekValidator.class)
public @interface ValidYearAndWeek {
        String INVALID_MESSAGE = "is not correct. Should be valid year and week in format YYYYWW, like 201735";

        String message() default INVALID_MESSAGE;
        Class<?>[] groups() default {};
        Class<? extends Payload>[] payload() default {};
}
