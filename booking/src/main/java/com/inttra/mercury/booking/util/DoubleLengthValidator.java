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
            if (value != null) {
                String stringDouble =
                        BigDecimal.valueOf(Double.parseDouble(value.toString().split("E")[0])
                                * Math.pow(10,Double.parseDouble(value.toString().split("E")[1])))
                                .toString();
                if (stringDouble.length() > max) {
                    ((ConstraintValidatorContextImpl) ctx).addExpressionVariable("invalidValue", stringDouble);
                    return false;
                }
            }
            return true;
        }
    }
}
