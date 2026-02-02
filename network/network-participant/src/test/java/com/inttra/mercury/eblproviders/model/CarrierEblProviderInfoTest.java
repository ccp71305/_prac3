package com.inttra.mercury.eblproviders.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CarrierEblProviderInfoTest {
    private static final ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
    private static final Validator validator = factory.getValidator();

    @Test
    @DisplayName("Valid CarrierEblProviderInfo passes validation")
    void validCarrierEblProviderInfo_passesValidation() {
        EBLProviderInfo provider = EBLProviderInfo.builder()
                .name("WaveBL")
                .inttraCode("WL")
                .dcsaCode("DCSA-WL")
                .preferredEblCodeType(PreferredEblCodeType.DCSA)
                .build();
        CarrierEblProviderInfo info = CarrierEblProviderInfo.builder()
                .carrierScac("MAEU")
                .eblProviders(Collections.singletonList(provider))
                .build();
        Set<ConstraintViolation<CarrierEblProviderInfo>> violations = validator.validate(info);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Null carrierScac fails validation")
    void nullCarrierScac_failsValidation() {
        CarrierEblProviderInfo info = CarrierEblProviderInfo.builder()
                .carrierScac(null)
                .eblProviders(List.of())
                .build();
        Set<ConstraintViolation<CarrierEblProviderInfo>> violations = validator.validate(info);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("carrierScac")));
    }

    @Test
    @DisplayName("Null eblProviders fails validation")
    void nullEblProviders_failsValidation() {
        CarrierEblProviderInfo info = CarrierEblProviderInfo.builder()
                .carrierScac("MAEU")
                .eblProviders(null)
                .build();
        Set<ConstraintViolation<CarrierEblProviderInfo>> violations = validator.validate(info);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("eblProviders")));
    }
}
