package com.inttra.mercury.blfeed.util;

import org.hibernate.validator.internal.engine.constraintvalidation.ConstraintValidatorContextImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StringListPatternTest {

    @Mock
    private StringListPattern stringListPattern;

    @Mock
    private ConstraintValidatorContextImpl context;

    private StringListPattern.Validator validator;

    @BeforeEach
    void setUp() {
        validator = new StringListPattern.Validator();
    }

    @Test
    void testInitialize_shouldSetMaxAndMessage() {
        // Given
        when(stringListPattern.max()).thenReturn(10);
        when(stringListPattern.message()).thenReturn("Custom error message");

        // When
        validator.initialize(stringListPattern);

        // Then
        assertThat(validator.max).isEqualTo(10);
        assertThat(validator.message).isEqualTo("Custom error message");
    }

    @Test
    void testIsValid_withNullList_shouldReturnTrue() {
        // Given
        when(stringListPattern.max()).thenReturn(10);
        validator.initialize(stringListPattern);

        // When
        boolean result = validator.isValid(null, context);

        // Then
        assertThat(result).isTrue();
        verify(context, never()).addExpressionVariable(anyString(), anyString());
    }

    @Test
    void testIsValid_withOneItemExceedingMaxLength_shouldReturnFalse() {
        // Given
        when(stringListPattern.max()).thenReturn(5);
        validator.initialize(stringListPattern);
        List<String> items = Arrays.asList("short", "this is too long");

        // When
        boolean result = validator.isValid(items, context);

        // Then
        assertThat(result).isFalse();
        verify(context).addExpressionVariable(eq("invalidValue"), eq("this is too long"));
    }

    @Test
    void testIsValid_shouldStopAtFirstInvalidItem() {
        // Given
        when(stringListPattern.max()).thenReturn(5);
        validator.initialize(stringListPattern);
        List<String> items = Arrays.asList("ok", "firstinvalid", "secondinvalid");

        // When
        boolean result = validator.isValid(items, context);

        // Then
        assertThat(result).isFalse();
        // Should only add the first invalid item
        verify(context, times(1)).addExpressionVariable(eq("invalidValue"), eq("firstinvalid"));
    }

    @Test
    void testIsValid_withMaxLengthZero_shouldReturnFalseForNonEmpty() {
        // Given
        when(stringListPattern.max()).thenReturn(0);
        validator.initialize(stringListPattern);
        List<String> items = Collections.singletonList("a");

        // When
        boolean result = validator.isValid(items, context);

        // Then
        assertThat(result).isFalse();
        verify(context).addExpressionVariable(eq("invalidValue"), eq("a"));
    }

}
