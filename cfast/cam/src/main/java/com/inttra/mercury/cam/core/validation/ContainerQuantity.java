package com.inttra.mercury.cam.core.validation;

import org.hibernate.validator.constraints.Range;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.PARAMETER, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = {})
@Range(min = ContainerQuantity.MIN, max = ContainerQuantity.MAX, message = ContainerQuantity.MESSAGE)
public @interface ContainerQuantity {
    int MIN = 1;
    int MAX = 9999;
    String MESSAGE = "must be a positive non-zero number, and no larger than 4 digits.";

    String message() default MESSAGE;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

