package com.inttra.mercury.blfeed.util;

import org.hibernate.validator.internal.engine.constraintvalidation.ConstraintValidatorContextImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnumValidatorTest {

    @Mock
    private EnumValidator enumValidator;

    @Mock
    private ConstraintValidatorContextImpl context;

    private EnumValidator.Validator validator;

    // Test enum for validation testing
    enum TestEnum {
        VALUE_ONE,
        VALUE_TWO,
        VALUE_THREE
    }

    // Another test enum for different scenarios
    enum StatusEnum {
        ACTIVE,
        INACTIVE,
        PENDING
    }

    @BeforeEach
    void setUp() {
        validator = new EnumValidator.Validator();
    }

    @Test
    void testInitialize_shouldSetEnumTypeAndMessage() {
        // Given
        when(enumValidator.enumType()).thenReturn((Class) TestEnum.class);
        when(enumValidator.message()).thenReturn("Custom error message");

        // When
        validator.initialize(enumValidator);

        // Then
        assertThat(validator.enumType).isEqualTo(TestEnum.class);
        assertThat(validator.message).isEqualTo("Custom error message");
    }

    @Test
    void testIsValid_withNullValue_shouldReturnFalse() {
        // Given
        when(enumValidator.enumType()).thenReturn((Class) TestEnum.class);
        when(enumValidator.message()).thenReturn("error");
        validator.initialize(enumValidator);

        // When
        boolean result = validator.isValid(null, context);

        // Then - EnumUtils.isValidEnum returns false for null
        assertThat(result).isFalse();
        verify(context).addExpressionVariable(eq("invalidValue"), isNull());
        verify(context).addExpressionVariable(eq("expectedValues"), eq("VALUE_ONE, VALUE_TWO, VALUE_THREE"));
    }

    @Test
    void testIsValid_withInvalidEnumValue_shouldReturnFalse() {
        // Given
        when(enumValidator.enumType()).thenReturn((Class) TestEnum.class);
        validator.initialize(enumValidator);

        // When
        boolean result = validator.isValid("INVALID_VALUE", context);

        // Then
        assertThat(result).isFalse();
        verify(context).addExpressionVariable(eq("invalidValue"), eq("INVALID_VALUE"));
        verify(context).addExpressionVariable(eq("expectedValues"), eq("VALUE_ONE, VALUE_TWO, VALUE_THREE"));
    }

    @Test
    void testIsValid_withDifferentEnumType_shouldValidateAgainstCorrectEnum() {
        // Given
        when(enumValidator.enumType()).thenReturn((Class) StatusEnum.class);
        validator.initialize(enumValidator);

        // When
        boolean result = validator.isValid("ACTIVE", context);

        // Then
        assertThat(result).isTrue();
        verify(context, never()).addExpressionVariable(anyString(), any());
    }

    @Test
    void testIsValid_withDifferentEnumTypeInvalidValue_shouldReturnFalse() {
        // Given
        when(enumValidator.enumType()).thenReturn((Class) StatusEnum.class);
        validator.initialize(enumValidator);

        // When
        boolean result = validator.isValid("VALUE_ONE", context);

        // Then
        assertThat(result).isFalse();
        verify(context).addExpressionVariable(eq("invalidValue"), eq("VALUE_ONE"));
        verify(context).addExpressionVariable(eq("expectedValues"), eq("ACTIVE, INACTIVE, PENDING"));
    }

    @Test
    void testIsValid_shouldGenerateExpectedValuesString() {
        // Given
        when(enumValidator.enumType()).thenReturn((Class) StatusEnum.class);
        validator.initialize(enumValidator);

        // When
        boolean result = validator.isValid("UNKNOWN", context);

        // Then
        assertThat(result).isFalse();
        verify(context).addExpressionVariable(eq("invalidValue"), eq("UNKNOWN"));
        verify(context).addExpressionVariable(eq("expectedValues"), eq("ACTIVE, INACTIVE, PENDING"));
    }
}
