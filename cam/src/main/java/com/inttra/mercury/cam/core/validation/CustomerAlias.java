package com.inttra.mercury.cam.core.validation;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.PARAMETER, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = CustomerAliasValidator.class)
public @interface CustomerAlias {
        String INVALID_MESSAGE = "is not correct, ~ is an invalid character.";

        String message() default INVALID_MESSAGE;
        Class<?>[] groups() default {};
        Class<? extends Payload>[] payload() default {};
}
