package com.inttra.mercury.booking.util;

import javax.validation.Constraint;
import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import javax.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = { StringListPattern.Validator.class })
@Documented
public @interface StringListPattern {
    int max();
    String message() default "{javax.validation.constraints.Size.message}";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<StringListPattern, Iterable<String>> {
        int max;
        String message;

        @Override
        public void initialize(StringListPattern stringListPattern) {
            this.max = stringListPattern.max();
            this.message = stringListPattern.message();
        }

        @Override
        public boolean isValid(Iterable<String> items, ConstraintValidatorContext ctx) {
            if (items != null) {

                for (String item : items) {
                    if (item.length() > max) {
                        return false;
                    }
                }
            }

            return true;
        }
    }
}
