package com.inttra.mercury.eblproviders.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.constraints.NotNull;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.Set;

class PreferredEblCodeTypeTest {

    private static final ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
    private static final Validator validator = factory.getValidator();

    @ParameterizedTest
    @EnumSource(PreferredEblCodeType.class)
    @DisplayName("All enum values are valid")
    void allEnumValuesAreValid(PreferredEblCodeType type) {
        assertNotNull(type);
        assertTrue(type == PreferredEblCodeType.INTTRA || type == PreferredEblCodeType.DCSA);
    }

    @Test
    @DisplayName("Null enum value fails validation")
    void nullEnumFailsValidation() {
        class Dummy {
            @NotNull
            PreferredEblCodeType type;
        }
        Dummy d = new Dummy();
        Set<ConstraintViolation<Dummy>> violations = validator.validate(d);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("type")));
    }

    @Test
    @DisplayName("Invalid enum value throws IllegalArgumentException")
    void invalidEnumThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> PreferredEblCodeType.valueOf("INVALID"));
    }
}
