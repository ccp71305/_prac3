package com.inttra.mercury.booking.util;

import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Arrays;
import java.util.stream.Collectors;
import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import org.apache.commons.lang3.EnumUtils;
import org.hibernate.validator.internal.engine.constraintvalidation.ConstraintValidatorContextImpl;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = { EnumValidator.Validator.class })
@Documented
public @interface EnumValidator {
    Class<? extends Enum> enumType();
    String message() default "com.inttra.mercury.booking.util.EnumValidator";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<EnumValidator, String>{
        Class<? extends Enum> enumType;
        String message;

        @Override
        public void initialize(EnumValidator enumValidator) {
            this.enumType = enumValidator.enumType();
            this.message = enumValidator.message();
        }

        @Override
        public boolean isValid(String value, ConstraintValidatorContext constraintValidatorContext) {
            if(!EnumUtils.isValidEnum(enumType, value)) {
                String expectedValues = Arrays.stream(enumType.getEnumConstants()).map(Object::toString).collect(Collectors.joining(", "));
                ((ConstraintValidatorContextImpl) constraintValidatorContext).addExpressionVariable("invalidValue", value);
                ((ConstraintValidatorContextImpl) constraintValidatorContext).addExpressionVariable("expectedValues", expectedValues);
                return false;
            }
            return true;
        }
    }
}
