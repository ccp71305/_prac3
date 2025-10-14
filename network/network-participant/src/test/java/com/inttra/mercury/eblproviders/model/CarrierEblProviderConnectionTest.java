package com.inttra.mercury.eblproviders.model;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CarrierEblProviderConnectionTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setup() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    void validConnection_passesValidation() {
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder()
                .id(1L)
                .carrierNetworkParticipantId(100L)
                .eblProviderId(200L)
                .active(true)
                .build();

        Set<ConstraintViolation<CarrierEblProviderConnection>> violations = validator.validate(c);
        assertTrue(violations.isEmpty(), () -> "Expected no violations but got: " + violations);
    }

    @Test
    void missingFields_failValidation() {
        CarrierEblProviderConnection c = new CarrierEblProviderConnection();
        Set<ConstraintViolation<CarrierEblProviderConnection>> violations = validator.validate(c);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("carrierNetworkParticipantId")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("eblProviderId")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("active")));
    }

    @Test
    void toString_containsFields() {
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder()
                .id(2L)
                .carrierNetworkParticipantId(10L)
                .eblProviderId(20L)
                .active(false)
                .build();
        String s = c.toString();
        assertTrue(s.contains("id: 2"));
        assertTrue(s.contains("carrierNetworkParticipantId: 10"));
        assertTrue(s.contains("eblProviderId: 20"));
        assertTrue(s.contains("active: false"));
    }

    @Test
    void auditTrails_onCreationAndUpdate() {
        CarrierEblProviderConnection oldObj = CarrierEblProviderConnection.builder()
                .id(3L)
                .carrierNetworkParticipantId(11L)
                .eblProviderId(22L)
                .active(true)
                .build();

        CarrierEblProviderConnection newObj = CarrierEblProviderConnection.builder()
                .id(3L)
                .carrierNetworkParticipantId(11L)
                .eblProviderId(23L)
                .active(false)
                .build();

        com.inttra.mercury.auth.model.InttraPrincipal principal = new com.inttra.mercury.auth.model.InttraPrincipal();
        // InttraPrincipal.id is a String in the project model
        principal.setId("999");
        // getName() in the model returns null by default; that's acceptable for this
        // test

        List<?> trails = oldObj.getAuditTrails(principal, oldObj, newObj);
        // because compare looks for field diffs, expect at most one AuditTrail entry
        // when values differ
        assertNotNull(trails);
    }
}
