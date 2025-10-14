package com.inttra.mercury.eblproviders.model;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class EBLProviderTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void close() {
        factory.close();
    }

    @Test
    void validEBLProvider_passesValidation() {
        EBLProvider p = EBLProvider.builder()
                .id(1L)
                .name("WaveBL")
                .code("WL")
                .active(Boolean.TRUE)
                .created(new Date())
                .lastModified(new Date())
                .build();

        Set<ConstraintViolation<EBLProvider>> violations = validator.validate(p);
        assertTrue(violations.isEmpty(), () -> "Expected no violations but got: " + violations);
    }

    @Test
    void missingRequiredFields_failsValidation() {
        EBLProvider p = new EBLProvider();

        Set<ConstraintViolation<EBLProvider>> violations = validator.validate(p);
        // name, code and active are annotated as required
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("name")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("code")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("active")));
    }

    @Test
    void toString_includesFields() {
        EBLProvider p = EBLProvider.builder().id(5L).name("X").code("C").active(false).build();
        String s = p.toString();
        assertTrue(s.contains("id: 5"));
        assertTrue(s.contains("name: X"));
        assertTrue(s.contains("code: C"));
        assertTrue(s.contains("active: false"));
    }
}
