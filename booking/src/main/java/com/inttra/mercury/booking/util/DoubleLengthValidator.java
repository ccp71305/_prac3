package com.inttra.mercury.booking.util;

import org.hibernate.validator.internal.engine.constraintvalidation.ConstraintValidatorContextImpl;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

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
            NumberFormat format = new DecimalFormat("0", DecimalFormatSymbols.getInstance(Locale.ENGLISH));
            // set maximum digits of fraction part - takes minimum of provided value and 15
            format.setMaximumFractionDigits(15);
            if(value != null) {
                String doubleString = format.format(value);
                if (doubleString.length() > max) {
                    ((ConstraintValidatorContextImpl) ctx).addExpressionVariable("invalidValue", doubleString);
                    return false;
                }
            }
            return true;
        }
    }
}
