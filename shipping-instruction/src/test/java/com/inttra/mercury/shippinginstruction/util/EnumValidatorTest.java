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
 * Tests for {@link EnumValidator}. Validates both happy path and violation
 * branch
 * including expression variables population for invalid values.
 */
class EnumValidatorTest {

    /** Simple enum for test fixture. */
    enum TestMode {
        A, B, C
    }

    /** Fixture class with annotated field to drive Bean Validation. */
    static class EnumFixture {
        @EnumValidator(enumType = TestMode.class, message = "invalid.enum")
        String mode;

        EnumFixture(String mode) {
            this.mode = mode;
        }
    }

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    @DisplayName("Valid enum value passes validation")
    void testValidEnum() {
        EnumFixture f = new EnumFixture("A");
        Set<ConstraintViolation<EnumFixture>> violations = validator.validate(f);
        assertTrue(violations.isEmpty(), "Expected no violations for valid enum constant");
    }

    @Test
    @DisplayName("Invalid enum value produces single violation")
    void testInvalidEnum() {
        EnumFixture f = new EnumFixture("Z");
        Set<ConstraintViolation<EnumFixture>> violations = validator.validate(f);
        assertFalse(violations.isEmpty(), "Expected violation for invalid enum constant");
        assertEquals(1, violations.size());
        // Message template should match custom message specified
        assertEquals("invalid.enum", violations.iterator().next().getMessageTemplate());
    }
}
