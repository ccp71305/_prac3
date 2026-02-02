package com.inttra.mercury.eblproviders.model;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CarrierEblProviderConnectionRequestTest {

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
    void validRequest_passesValidation() {
        CarrierEblProviderConnectionRequest r = CarrierEblProviderConnectionRequest.builder()
            .carrierNetworkParticipantId(10L)
            .eblProviderId(20L)
            .preferredEBLProviderCodeId(30L)
            .build();

        Set<ConstraintViolation<CarrierEblProviderConnectionRequest>> violations = validator.validate(r);
        assertTrue(violations.isEmpty(), () -> "Expected no violations but got: " + violations);
    }

    @Test
    void nullOrNegativeIds_failValidation() {
        CarrierEblProviderConnectionRequest r1 = new CarrierEblProviderConnectionRequest();
        Set<ConstraintViolation<CarrierEblProviderConnectionRequest>> v1 = validator.validate(r1);
        assertFalse(v1.isEmpty());

        CarrierEblProviderConnectionRequest r2 = CarrierEblProviderConnectionRequest.builder()
            .carrierNetworkParticipantId(-1L)
            .eblProviderId(0L)
            .preferredEBLProviderCodeId(-5L)
            .build();
        Set<ConstraintViolation<CarrierEblProviderConnectionRequest>> v2 = validator.validate(r2);
        assertFalse(v2.isEmpty());
        assertTrue(v2.stream().anyMatch(vi -> vi.getPropertyPath().toString().equals("carrierNetworkParticipantId")));
        assertTrue(v2.stream().anyMatch(vi -> vi.getPropertyPath().toString().equals("eblProviderId")));
    }
}
