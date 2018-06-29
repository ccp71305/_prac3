package com.inttra.mercury.booking.util;

import org.hibernate.validator.internal.engine.constraintvalidation.ConstraintValidatorContextImpl;

import javax.validation.Constraint;
import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import javax.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.math.BigDecimal;
import java.util.List;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = { DoubleLengthValidator.Validator.class })
@Documented
public @interface DoubleLengthValidator {
    int max();
    String message() default "{com.inttra.mercury.booking.util.DoubleLengthValidator}";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<DoubleLengthValidator, Double> {
        int max;
        String message;

        @Override
        public void initialize(DoubleLengthValidator doubleLengthValidator) {
            this.max = doubleLengthValidator.max();
            this.message = doubleLengthValidator.message();
        }

        @Override
        public boolean isValid(Double value, ConstraintValidatorContext ctx) {
            if (value != null && value.toString().contains("E")) {
                String[] splitAtExponential = value.toString().split("E");
                // Break exponential value into two double values and multiply to load into BigDecimal
                //and hence converting to non-exponential format.
                String stringValue =
                        BigDecimal.valueOf(Double.parseDouble(splitAtExponential[0]) *
                                Math.pow(10,Double.parseDouble(splitAtExponential[1])))
                                .toString();
                if (stringValue.length() > max) {
                    ((ConstraintValidatorContextImpl) ctx).addExpressionVariable("invalidValue", stringValue);
                    return false;
                }
            }
            return true;
        }
    }
}
