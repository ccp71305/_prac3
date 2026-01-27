package com.inttra.mercury.eblproviders.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class EBLProviderInfoTest {
    private static final ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
    private static final Validator validator = factory.getValidator();

    @Test
    @DisplayName("Valid EBLProviderInfo passes validation")
    void validEBLProviderInfo_passesValidation() {
        EBLProviderInfo provider = EBLProviderInfo.builder()
                .name("WaveBL")
                .inttraCode("WL")
                .dcsaCode("DCSA-WL")
                .preferredEblCodeType(PreferredEblCodeType.DCSA)
                .build();
        Set<ConstraintViolation<EBLProviderInfo>> violations = validator.validate(provider);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Null name fails validation")
    void nullName_failsValidation() {
        EBLProviderInfo provider = EBLProviderInfo.builder()
                .name(null)
                .inttraCode("WL")
                .dcsaCode("DCSA-WL")
                .preferredEblCodeType(PreferredEblCodeType.DCSA)
                .build();
        Set<ConstraintViolation<EBLProviderInfo>> violations = validator.validate(provider);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("name")));
    }

    @Test
    @DisplayName("Null inttraCode fails validation")
    void nullInttraCode_failsValidation() {
        EBLProviderInfo provider = EBLProviderInfo.builder()
                .name("WaveBL")
                .inttraCode(null)
                .dcsaCode("DCSA-WL")
                .preferredEblCodeType(PreferredEblCodeType.DCSA)
                .build();
        Set<ConstraintViolation<EBLProviderInfo>> violations = validator.validate(provider);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("inttraCode")));
    }

    @Test
    @DisplayName("Null dcsaCode fails validation")
    void nullDcsaCode_failsValidation() {
        EBLProviderInfo provider = EBLProviderInfo.builder()
                .name("WaveBL")
                .inttraCode("WL")
                .dcsaCode(null)
                .preferredEblCodeType(PreferredEblCodeType.DCSA)
                .build();
        Set<ConstraintViolation<EBLProviderInfo>> violations = validator.validate(provider);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("dcsaCode")));
    }

    @Test
    @DisplayName("Null preferredEblCodeType fails validation")
    void nullPreferredEblCodeType_failsValidation() {
        EBLProviderInfo provider = EBLProviderInfo.builder()
                .name("WaveBL")
                .inttraCode("WL")
                .dcsaCode("DCSA-WL")
                .preferredEblCodeType(null)
                .build();
        Set<ConstraintViolation<EBLProviderInfo>> violations = validator.validate(provider);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("preferredEblCodeType")));
    }
}
