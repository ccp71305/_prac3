package com.inttra.mercury.shippinginstruction.util;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link DoubleLengthValidator}. Exercises both valid and invalid
 * branches
 * ensuring length limit logic produces a violation for numbers whose string
 * representation
 * exceeds the configured max.
 */
class DoubleLengthValidatorTest {

    /** Fixture with annotated field (max length 5). */
    static class DoubleFixture {
        @DoubleLengthValidator(max = 5, message = "double.length.exceeded")
        Double value;

        DoubleFixture(Double value) {
            this.value = value;
        }
    }

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    @DisplayName("Value within length limit passes validation")
    void testValidLength() {
        DoubleFixture f = new DoubleFixture(123.0); // "123" length 3 <= 5
        Set<ConstraintViolation<DoubleFixture>> violations = validator.validate(f);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Value exceeding length limit triggers violation")
    void testInvalidLength() {
        DoubleFixture f = new DoubleFixture(123456.0); // "123456" length 6 > 5
        Set<ConstraintViolation<DoubleFixture>> violations = validator.validate(f);
        assertFalse(violations.isEmpty());
        assertEquals(1, violations.size());
        // The message template should equal the literal provided in the annotation
        assertEquals("double.length.exceeded", violations.iterator().next().getMessageTemplate());
    }
}
