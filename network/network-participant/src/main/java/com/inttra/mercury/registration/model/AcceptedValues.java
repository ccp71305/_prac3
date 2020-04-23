package com.inttra.mercury.registration.model;

import javax.validation.Constraint;
import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import javax.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Arrays;
import java.util.Objects;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = { AcceptedValues.Validator.class })
@Documented
public @interface AcceptedValues {
    String message() default "{com.inttra.mercury.registration.model.AcceptedValues}";
    boolean isCaseSensitive() default false;
    String[] acceptedValues() default {};
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<AcceptedValues, String> {

        String message;
        boolean isCaseSensitive;
        String[] acceptedValues;
        /**
         * Initializes the validator in preparation for
         * {@link #isValid(Object, ConstraintValidatorContext)} calls.
         * The constraint annotation for a given constraint declaration
         * is passed.
         * <p/>
         * This method is guaranteed to be called before any use of this instance for
         * validation.
         *
         * @param constraintAnnotation annotation instance for a given constraint declaration
         */
        @Override
        public void initialize(AcceptedValues constraintAnnotation) {
            this.message = constraintAnnotation.message();
            this.isCaseSensitive = constraintAnnotation.isCaseSensitive();
            this.acceptedValues = constraintAnnotation.acceptedValues();
        }

        /**
         * Implements the validation logic.
         * The state of {@code value} must not be altered.
         * <p/>
         * This method can be accessed concurrently, thread-safety must be ensured
         * by the implementation.
         *
         * @param value   object to validate
         * @param context context in which the constraint is evaluated
         * @return {@code false} if {@code value} does not pass the constraint
         */
        @Override
        public boolean isValid(String value, ConstraintValidatorContext context) {
            if (acceptedValues == null || acceptedValues.length == 0) {
                return true;
            }

            return Arrays.stream(acceptedValues).filter(Objects::nonNull).anyMatch(acceptedValue ->
                    ((isCaseSensitive) && acceptedValue.equals(value)) || ((!isCaseSensitive) && acceptedValue.equalsIgnoreCase(value)));
        }
    }
}
