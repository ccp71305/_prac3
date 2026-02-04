package com.inttra.mercury.blfeed.util;

import jakarta.validation.ConstraintValidatorContext;
import org.hibernate.validator.internal.engine.constraintvalidation.ConstraintValidatorContextImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DoubleLengthValidatorTest {

    @Mock
    private DoubleLengthValidator doubleLengthValidator;

    @Mock
    private ConstraintValidatorContextImpl context;

    private DoubleLengthValidator.Validator validator;

    @BeforeEach
    void setUp() {
        validator = new DoubleLengthValidator.Validator();
    }

    @Test
    void testInitialize_shouldSetMaxAndMessage() {
        // Given
        when(doubleLengthValidator.max()).thenReturn(10);
        when(doubleLengthValidator.message()).thenReturn("Custom error message");

        // When
        validator.initialize(doubleLengthValidator);

        // Then
        assertThat(validator.max).isEqualTo(10);
        assertThat(validator.message).isEqualTo("Custom error message");
    }

    @Test
    void testIsValid_withNullValue_shouldThrowException() {
        // Given
        when(doubleLengthValidator.max()).thenReturn(10);
        when(doubleLengthValidator.message()).thenReturn("error");
        validator.initialize(doubleLengthValidator);

        // When/Then - null value causes IllegalArgumentException from DecimalFormat
        assertThatThrownBy(() -> validator.isValid(null, context))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void testIsValid_withValueLengthWithinMax_shouldReturnTrue() {
        // Given
        when(doubleLengthValidator.max()).thenReturn(10);
        when(doubleLengthValidator.message()).thenReturn("error");
        validator.initialize(doubleLengthValidator);
        Double value = 123.45; // Length 6 when formatted as "123.45"

        // When
        boolean result = validator.isValid(value, context);

        // Then
        assertThat(result).isTrue();
    }

    @Test
    void testIsValid_withValueLengthGreaterThanMax_shouldReturnFalse() {
        // Given
        when(doubleLengthValidator.max()).thenReturn(5);
        when(doubleLengthValidator.message()).thenReturn("error");
        validator.initialize(doubleLengthValidator);
        Double value = 123456.78; // Length > 5 when formatted

        // When
        boolean result = validator.isValid(value, context);

        // Then
        assertThat(result).isFalse();
        verify(context).addExpressionVariable(eq("invalidValue"), anyString());
    }

    @Test
    void testIsValid_withInvalidValueContext_shouldAddExpressionVariable() {
        // Given
        when(doubleLengthValidator.max()).thenReturn(3);
        when(doubleLengthValidator.message()).thenReturn("error");
        validator.initialize(doubleLengthValidator);
        Double value = 12345.0; // Length 5 when formatted

        // When
        boolean result = validator.isValid(value, context);

        // Then
        assertThat(result).isFalse();
        verify(context).addExpressionVariable(eq("invalidValue"), eq("12345"));
    }
}
