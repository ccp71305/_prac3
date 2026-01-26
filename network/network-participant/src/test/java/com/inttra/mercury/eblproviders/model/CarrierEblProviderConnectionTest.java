package com.inttra.mercury.eblproviders.model;

import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.auth.model.InttraPrincipal;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive unit tests for CarrierEblProviderConnection model class.
 * Tests cover validation constraints, audit trail functionality, object
 * methods,
 * edge cases, boundary conditions, and thread safety.
 */
@Slf4j
@Execution(ExecutionMode.CONCURRENT)
class CarrierEblProviderConnectionTest {
    @Test
    void nullPreferredEBLProviderCodeId_failsValidation() {
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder()
                .carrierNetworkParticipantId(1L)
                .eblProviderId(1L)
                .preferredEBLProviderCodeId(null)
                .active(true)
                .build();
        Set<ConstraintViolation<CarrierEblProviderConnection>> violations = validator.validate(c);
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("preferredEBLProviderCodeId")));
    }

    @Test
    void negativePreferredEBLProviderCodeId_failsValidation() {
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder()
                .carrierNetworkParticipantId(1L)
                .eblProviderId(1L)
                .preferredEBLProviderCodeId(-5L)
                .active(true)
                .build();
        Set<ConstraintViolation<CarrierEblProviderConnection>> violations = validator.validate(c);
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("preferredEBLProviderCodeId")));
    }

    @Test
    void zeroPreferredEBLProviderCodeId_failsValidation() {
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder()
                .carrierNetworkParticipantId(1L)
                .eblProviderId(1L)
                .preferredEBLProviderCodeId(0L)
                .active(true)
                .build();
        Set<ConstraintViolation<CarrierEblProviderConnection>> violations = validator.validate(c);
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("preferredEBLProviderCodeId")));
    }

    @Test
    void validPreferredEBLProviderCodeId_passesValidation() {
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder()
                .carrierNetworkParticipantId(1L)
                .eblProviderId(1L)
                .preferredEBLProviderCodeId(7L)
                .active(true)
                .build();
        Set<ConstraintViolation<CarrierEblProviderConnection>> violations = validator.validate(c);
        assertTrue(violations.stream()
                .noneMatch(v -> v.getPropertyPath().toString().equals("preferredEBLProviderCodeId")));
    }
    @Test
    @DisplayName("validate() throws on invalid and passes on valid connection")
    void testValidateMethod() {
        // Valid case
        CarrierEblProviderConnection valid = CarrierEblProviderConnection.builder()
                .carrierNetworkParticipantId(10L)
                .eblProviderId(20L)
                .preferredEBLProviderCodeId(1L)
                .active(true)
                .build();
        assertTrue(valid.validate().isEmpty(), "Expected no violations for valid object");

        // Null carrierNetworkParticipantId
        CarrierEblProviderConnection nullCarrier = CarrierEblProviderConnection.builder()
                .carrierNetworkParticipantId(null)
                .eblProviderId(20L)
                .preferredEBLProviderCodeId(1L)
                .active(true)
                .build();
        Set<ConstraintViolation<CarrierEblProviderConnection>> nullCarrierViolations = nullCarrier.validate();
        assertTrue(nullCarrierViolations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("carrierNetworkParticipantId")));

        // Negative carrierNetworkParticipantId
        CarrierEblProviderConnection negCarrier = CarrierEblProviderConnection.builder()
                .carrierNetworkParticipantId(-1L)
                .eblProviderId(20L)
                .preferredEBLProviderCodeId(1L)
                .active(true)
                .build();
        Set<ConstraintViolation<CarrierEblProviderConnection>> negCarrierViolations = negCarrier.validate();
        assertTrue(negCarrierViolations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("carrierNetworkParticipantId")));

        // Zero carrierNetworkParticipantId
        CarrierEblProviderConnection zeroCarrier = CarrierEblProviderConnection.builder()
                .carrierNetworkParticipantId(0L)
                .eblProviderId(20L)
                .preferredEBLProviderCodeId(1L)
                .active(true)
                .build();
        Set<ConstraintViolation<CarrierEblProviderConnection>> zeroCarrierViolations = zeroCarrier.validate();
        assertTrue(zeroCarrierViolations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("carrierNetworkParticipantId")));

        // Null eblProviderId
        CarrierEblProviderConnection nullProvider = CarrierEblProviderConnection.builder()
                .carrierNetworkParticipantId(10L)
                .eblProviderId(null)
                .preferredEBLProviderCodeId(1L)
                .active(true)
                .build();
        Set<ConstraintViolation<CarrierEblProviderConnection>> nullProviderViolations = nullProvider.validate();
        assertTrue(nullProviderViolations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("eblProviderId")));

        // Negative eblProviderId
        CarrierEblProviderConnection negProvider = CarrierEblProviderConnection.builder()
                .carrierNetworkParticipantId(10L)
                .eblProviderId(-1L)
                .preferredEBLProviderCodeId(1L)
                .active(true)
                .build();
        Set<ConstraintViolation<CarrierEblProviderConnection>> negProviderViolations = negProvider.validate();
        assertTrue(negProviderViolations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("eblProviderId")));

        // Zero eblProviderId
        CarrierEblProviderConnection zeroProvider = CarrierEblProviderConnection.builder()
                .carrierNetworkParticipantId(10L)
                .eblProviderId(0L)
                .preferredEBLProviderCodeId(1L)
                .active(true)
                .build();
        Set<ConstraintViolation<CarrierEblProviderConnection>> zeroProviderViolations = zeroProvider.validate();
        assertTrue(zeroProviderViolations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("eblProviderId")));
    }
    @Test
    void nullCarrierNetworkParticipantId_failsValidation() {
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder()
                .carrierNetworkParticipantId(null)
                .eblProviderId(1L)
                .preferredEBLProviderCodeId(1L)
                .active(true)
                .build();
        Set<ConstraintViolation<CarrierEblProviderConnection>> violations = validator.validate(c);
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("carrierNetworkParticipantId")));
    }

    @Test
    void negativeCarrierNetworkParticipantId_failsValidation() {
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder()
                .carrierNetworkParticipantId(-1L)
                .eblProviderId(1L)
                .preferredEBLProviderCodeId(1L)
                .active(true)
                .build();
        Set<ConstraintViolation<CarrierEblProviderConnection>> violations = validator.validate(c);
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("carrierNetworkParticipantId")));
    }

    @Test
    void nullEblProviderId_failsValidation() {
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder()
                .carrierNetworkParticipantId(1L)
                .eblProviderId(null)
                .preferredEBLProviderCodeId(1L)
                .active(true)
                .build();
        Set<ConstraintViolation<CarrierEblProviderConnection>> violations = validator.validate(c);
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("eblProviderId")));
    }

    @Test
    void negativeEblProviderId_failsValidation() {
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder()
                .carrierNetworkParticipantId(1L)
                .eblProviderId(-1L)
                .preferredEBLProviderCodeId(1L)
                .active(true)
                .build();
        Set<ConstraintViolation<CarrierEblProviderConnection>> violations = validator.validate(c);
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("eblProviderId")));
    }

    @Test
    void nullActive_passesValidation() {
        log.debug("Testing null active field (no @NotNull constraint, should pass)");
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder()
                .carrierNetworkParticipantId(1L)
                .eblProviderId(2L)
                .preferredEBLProviderCodeId(1L)
                .active(null)
                .build();
        Set<ConstraintViolation<CarrierEblProviderConnection>> violations = validator.validate(c);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Test equals and hashCode generated by @Data annotation")
    void testEqualsAndHashCode() {
        log.debug("Testing equals and hashCode generated by @Data annotation");
        CarrierEblProviderConnection c1 = CarrierEblProviderConnection.builder()
                .id(1L).carrierNetworkParticipantId(2L).eblProviderId(3L).preferredEBLProviderCodeId(1L).active(true).build();
        CarrierEblProviderConnection c2 = CarrierEblProviderConnection.builder()
                .id(1L).carrierNetworkParticipantId(2L).eblProviderId(3L).preferredEBLProviderCodeId(1L).active(true).build();
        CarrierEblProviderConnection c3 = CarrierEblProviderConnection.builder()
                .id(2L).carrierNetworkParticipantId(2L).eblProviderId(3L).preferredEBLProviderCodeId(1L).active(true).build();

        assertAll(
                () -> assertNotNull(c1),
                () -> assertNotNull(c2),
                () -> assertNotNull(c3),
                () -> assertEquals(c1, c2, "Objects with identical fields should be equal"),
                () -> assertEquals(c1.hashCode(), c2.hashCode(), "Equal objects must have same hashCode"),
                () -> assertNotEquals(c1, c3, "Objects with different id should not be equal"),
                () -> assertTrue(c1.toString().contains("id: 1")));
    }

    @Test
    void testToStringWithNulls() {
                CarrierEblProviderConnection c = CarrierEblProviderConnection.builder().preferredEBLProviderCodeId(1L).build();
        String s = c.toString();
        assertTrue(s.contains("id:"));
        assertTrue(s.contains("carrierNetworkParticipantId:"));
        assertTrue(s.contains("eblProviderId:"));
        assertTrue(s.contains("active:"));
    }

    @Test
    void testAuditTrailCreation() {
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder()
                .id(1L).carrierNetworkParticipantId(2L).eblProviderId(3L).preferredEBLProviderCodeId(1L).active(true).build();
        com.inttra.mercury.auth.model.InttraPrincipal principal = new com.inttra.mercury.auth.model.InttraPrincipal();
        principal.setId("123");
        var trails = c.getAuditTrailsOnCreation(principal);
        assertNotNull(trails);
    }

    @Test
    void testAuditTrailUpdate() {
        CarrierEblProviderConnection oldObj = CarrierEblProviderConnection.builder()
                .id(1L).carrierNetworkParticipantId(2L).eblProviderId(3L).preferredEBLProviderCodeId(1L).active(true).build();
        CarrierEblProviderConnection newObj = CarrierEblProviderConnection.builder()
                .id(1L).carrierNetworkParticipantId(2L).eblProviderId(4L).preferredEBLProviderCodeId(1L).active(false).build();
        com.inttra.mercury.auth.model.InttraPrincipal principal = new com.inttra.mercury.auth.model.InttraPrincipal();
        principal.setId("123");
        var trails = oldObj.getAuditTrailsOnUpdate(principal, newObj);
        assertNotNull(trails);
    }

    @Test
    void testAuditTrailDeletion() {
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder()
                .id(1L).carrierNetworkParticipantId(2L).eblProviderId(3L).preferredEBLProviderCodeId(1L).active(true).build();
        com.inttra.mercury.auth.model.InttraPrincipal principal = new com.inttra.mercury.auth.model.InttraPrincipal();
        principal.setId("123");
        var trails = c.getAuditTrailsOnDeletion(principal);
        assertNotNull(trails);
    }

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
                .preferredEBLProviderCodeId(1L)
                .active(true)
                .build();

        Set<ConstraintViolation<CarrierEblProviderConnection>> violations = validator.validate(c);
        assertTrue(violations.isEmpty(), () -> "Expected no violations but got: " + violations);
    }

    @Test
    void missingFields_failValidation() {
        log.debug("Testing validation failure with missing required fields");
        CarrierEblProviderConnection c = new CarrierEblProviderConnection();
        Set<ConstraintViolation<CarrierEblProviderConnection>> violations = validator.validate(c);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("carrierNetworkParticipantId")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("eblProviderId")));
        // Note: active field has no @NotNull constraint, so it won't fail validation
    }

    @Test
    void toString_containsFields() {
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder()
                .id(2L)
                .carrierNetworkParticipantId(10L)
                .eblProviderId(20L)
                .preferredEBLProviderCodeId(1L)
                .active(false)
                .build();
        String s = c.toString();
        assertTrue(s.contains("id: 2"));
        assertTrue(s.contains("carrierNetworkParticipantId: 10"));
        assertTrue(s.contains("eblProviderId: 20"));
        assertTrue(s.contains("active: false"));
    }

    @Test
    @DisplayName("Test audit trails on creation and update with field differences")
    void auditTrails_onCreationAndUpdate() {
        log.debug("Testing audit trails for creation and update scenarios with field differences");
        CarrierEblProviderConnection oldObj = CarrierEblProviderConnection.builder()
                .id(3L)
                .carrierNetworkParticipantId(11L)
                .eblProviderId(22L)
                .preferredEBLProviderCodeId(1L)
                .active(true)
                .build();

        CarrierEblProviderConnection newObj = CarrierEblProviderConnection.builder()
                .id(3L)
                .carrierNetworkParticipantId(11L)
                .eblProviderId(23L)
                .preferredEBLProviderCodeId(1L)
                .active(false)
                .build();

        InttraPrincipal principal = new InttraPrincipal();
        principal.setId("999");

        List<AuditTrail> trails = oldObj.getAuditTrails(principal, oldObj, newObj);
        assertNotNull(trails);
    }

    // ========== BOUNDARY VALUE TESTS ==========

    @Test
    @DisplayName("Test boundary value: carrierNetworkParticipantId = 1 (minimum valid)")
    void testBoundaryCarrierNetworkParticipantId_minimum() {
        log.debug("Testing minimum valid boundary value for carrierNetworkParticipantId");
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder()
                .carrierNetworkParticipantId(1L)
                .eblProviderId(1L)
                .preferredEBLProviderCodeId(1L)
                .active(true)
                .build();
        Set<ConstraintViolation<CarrierEblProviderConnection>> violations = validator.validate(c);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Test boundary value: eblProviderId = 1 (minimum valid)")
    void testBoundaryEblProviderId_minimum() {
        log.debug("Testing minimum valid boundary value for eblProviderId");
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder()
                .carrierNetworkParticipantId(1L)
                .eblProviderId(1L)
                .preferredEBLProviderCodeId(1L)
                .active(true)
                .build();
        Set<ConstraintViolation<CarrierEblProviderConnection>> violations = validator.validate(c);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Test boundary value: carrierNetworkParticipantId = Long.MAX_VALUE")
    void testBoundaryCarrierNetworkParticipantId_maximum() {
        log.debug("Testing maximum boundary value for carrierNetworkParticipantId");
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder()
                .carrierNetworkParticipantId(Long.MAX_VALUE)
                .eblProviderId(1L)
                .preferredEBLProviderCodeId(1L)
                .active(true)
                .build();
        Set<ConstraintViolation<CarrierEblProviderConnection>> violations = validator.validate(c);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Test boundary value: eblProviderId = Long.MAX_VALUE")
    void testBoundaryEblProviderId_maximum() {
        log.debug("Testing maximum boundary value for eblProviderId");
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder()
                .carrierNetworkParticipantId(1L)
                .eblProviderId(Long.MAX_VALUE)
                .preferredEBLProviderCodeId(1L)
                .active(true)
                .build();
        Set<ConstraintViolation<CarrierEblProviderConnection>> violations = validator.validate(c);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Test boundary value: carrierNetworkParticipantId = 0 (invalid)")
    void testBoundaryCarrierNetworkParticipantId_zero() {
        log.debug("Testing zero value for carrierNetworkParticipantId (should fail @Positive)");
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder()
                .carrierNetworkParticipantId(0L)
                .eblProviderId(1L)
                .preferredEBLProviderCodeId(1L)
                .active(true)
                .build();
        Set<ConstraintViolation<CarrierEblProviderConnection>> violations = validator.validate(c);
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("carrierNetworkParticipantId")));
    }

    @Test
    @DisplayName("Test boundary value: eblProviderId = 0 (invalid)")
    void testBoundaryEblProviderId_zero() {
        log.debug("Testing zero value for eblProviderId (should fail @Positive)");
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder()
                .carrierNetworkParticipantId(1L)
                .eblProviderId(0L)
                .preferredEBLProviderCodeId(1L)
                .active(true)
                .build();
        Set<ConstraintViolation<CarrierEblProviderConnection>> violations = validator.validate(c);
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("eblProviderId")));
    }

    // ========== BUILDER PATTERN TESTS ==========

    @Test
    @DisplayName("Test builder with partial data (minimal required fields)")
    void testBuilderWithPartialData_minimal() {
        log.debug("Testing builder pattern with minimal required fields");
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder()
                .carrierNetworkParticipantId(100L)
                .eblProviderId(200L)
                .preferredEBLProviderCodeId(1L)
                .build();

        assertNull(c.getId());
        assertEquals(100L, c.getCarrierNetworkParticipantId());
        assertEquals(200L, c.getEblProviderId());
        assertNull(c.getActive());
    }

    @Test
    @DisplayName("Test builder with all fields populated")
    void testBuilderWithAllFields() {
        log.debug("Testing builder pattern with all fields populated");
        Date now = new Date();
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder()
                .id(1L)
                .carrierNetworkParticipantId(100L)
                .eblProviderId(200L)
                .preferredEBLProviderCodeId(1L)
                .active(true)
                .created(now)
                .lastModified(now)
                .build();

        assertAll(
                () -> assertEquals(1L, c.getId()),
                () -> assertEquals(100L, c.getCarrierNetworkParticipantId()),
                () -> assertEquals(200L, c.getEblProviderId()),
                () -> assertTrue(c.getActive()),
                () -> assertEquals(now, c.getCreated()),
                () -> assertEquals(now, c.getLastModified()));
    }

    // ========== OBJECT METHOD TESTS ==========

    @Test
    @DisplayName("Test equals and hashCode with identical values")
    void testEqualsAndHashCode_identicalValues() {
        log.debug("Testing equals and hashCode with identical field values");
        CarrierEblProviderConnection c1 = CarrierEblProviderConnection.builder()
                .id(1L).carrierNetworkParticipantId(2L).eblProviderId(3L).active(true).build();
        CarrierEblProviderConnection c2 = CarrierEblProviderConnection.builder()
                .id(1L).carrierNetworkParticipantId(2L).eblProviderId(3L).active(true).build();

        assertAll(
                () -> assertNotNull(c1),
                () -> assertNotNull(c2),
                () -> assertEquals(c1, c2, "Objects with identical field values should be equal"),
                () -> assertEquals(c1.hashCode(), c2.hashCode(), "Equal objects must have same hashCode"),
                () -> assertEquals(1L, c1.getId()),
                () -> assertEquals(1L, c2.getId()),
                () -> assertTrue(c1.toString().contains("id: 1")),
                () -> assertTrue(c2.toString().contains("id: 1")));
    }

    @Test
    @DisplayName("Test equals and hashCode with different values")
    void testEqualsAndHashCode_differentValues() {
        log.debug("Testing equals and hashCode with different field values");
        CarrierEblProviderConnection c1 = CarrierEblProviderConnection.builder()
                .id(1L).carrierNetworkParticipantId(2L).eblProviderId(3L).active(true).build();
        CarrierEblProviderConnection c3 = CarrierEblProviderConnection.builder()
                .id(2L).carrierNetworkParticipantId(2L).eblProviderId(3L).active(true).build();

        assertAll(
                () -> assertNotEquals(c1, c3, "Objects with different id should not be equal"),
                () -> assertNotEquals(c1.hashCode(), c3.hashCode(), "Different objects should have different hashCode"),
                () -> assertNotEquals(c1.getId(), c3.getId()));
    }

    @Test
    @DisplayName("Test equals and hashCode with null values")
    void testEqualsAndHashCode_withNulls() {
        log.debug("Testing equals and hashCode with null field values");
        CarrierEblProviderConnection c1 = CarrierEblProviderConnection.builder().build();
        CarrierEblProviderConnection c2 = CarrierEblProviderConnection.builder().build();

        assertAll(
                () -> assertNotNull(c1),
                () -> assertNotNull(c2),
                () -> assertEquals(c1, c2, "Empty objects should be equal"),
                () -> assertEquals(c1.hashCode(), c2.hashCode(), "Equal empty objects must have same hashCode"),
                () -> assertNotNull(c1.toString()),
                () -> assertNotNull(c2.toString()));
    }

    @Test
    @DisplayName("Test equals contract: reflexive, symmetric, transitive, consistent")
    void testEqualsContract() {
        log.debug("Testing equals contract properties");
        CarrierEblProviderConnection c1 = CarrierEblProviderConnection.builder()
                .id(1L).carrierNetworkParticipantId(2L).eblProviderId(3L).active(true).build();
        CarrierEblProviderConnection c2 = CarrierEblProviderConnection.builder()
                .id(1L).carrierNetworkParticipantId(2L).eblProviderId(3L).active(true).build();
        CarrierEblProviderConnection c3 = CarrierEblProviderConnection.builder()
                .id(1L).carrierNetworkParticipantId(2L).eblProviderId(3L).active(true).build();

        assertAll(
                // Reflexive: x.equals(x) should be true
                () -> assertEquals(c1, c1, "Reflexive: object should equal itself"),
                // Symmetric: x.equals(y) == y.equals(x)
                () -> assertEquals(c1, c2, "Symmetric: c1 equals c2"),
                () -> assertEquals(c2, c1, "Symmetric: c2 equals c1"),
                // Transitive: if x.equals(y) and y.equals(z), then x.equals(z)
                () -> assertEquals(c1, c2, "Transitive: c1 equals c2"),
                () -> assertEquals(c2, c3, "Transitive: c2 equals c3"),
                () -> assertEquals(c1, c3, "Transitive: c1 equals c3"),
                // Consistent: multiple calls should return same result
                () -> assertEquals(c1, c2, "Consistent: first call"),
                () -> assertEquals(c1, c2, "Consistent: second call"),
                // Null comparison: x.equals(null) should be false
                () -> assertNotEquals(c1, null, "Object should not equal null"));
    }

    @Test
    @DisplayName("Test hashCode contract: consistency with equals")
    void testHashCodeContract() {
        log.debug("Testing hashCode contract");
        CarrierEblProviderConnection c1 = CarrierEblProviderConnection.builder()
                .id(1L).carrierNetworkParticipantId(2L).eblProviderId(3L).active(true).build();
        CarrierEblProviderConnection c2 = CarrierEblProviderConnection.builder()
                .id(1L).carrierNetworkParticipantId(2L).eblProviderId(3L).active(true).build();
        CarrierEblProviderConnection c3 = CarrierEblProviderConnection.builder()
                .id(2L).carrierNetworkParticipantId(2L).eblProviderId(3L).active(true).build();

        assertAll(
                // Equal objects must have equal hashCodes
                () -> assertEquals(c1.hashCode(), c2.hashCode(),
                        "Equal objects must have same hashCode"),
                // HashCode should be consistent across multiple calls
                () -> assertEquals(c1.hashCode(), c1.hashCode(),
                        "HashCode should be consistent"),
                // Different objects should ideally have different hashCodes (not required but
                // recommended)
                () -> assertNotEquals(c1.hashCode(), c3.hashCode(),
                        "Different objects should have different hashCode"));
    }

    @Test
    @DisplayName("Test toString with null values")
    void testToString_withNullValues() {
        log.debug("Testing toString with null field values");
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder().build();
        String s = c.toString();

        assertAll(
                () -> assertTrue(s.contains("id:")),
                () -> assertTrue(s.contains("carrierNetworkParticipantId:")),
                () -> assertTrue(s.contains("eblProviderId:")),
                () -> assertTrue(s.contains("active:")));
    }

    // ========== AUDIT TRAIL DETAILED TESTS ==========

    @Test
    @DisplayName("Test audit trail on creation with valid principal")
    void testAuditTrail_creationWithValidPrincipal() {
        log.debug("Testing audit trail creation with valid principal");
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder()
                .id(1L).carrierNetworkParticipantId(2L).eblProviderId(3L).active(true).build();
        InttraPrincipal principal = new InttraPrincipal();
        principal.setId("user123");

        List<AuditTrail> trails = c.getAuditTrailsOnCreation(principal);
        assertNotNull(trails);
        assertFalse(trails.isEmpty());
    }

    @Test
    @DisplayName("Test audit trail on update with field changes")
    void testAuditTrail_updateWithFieldChanges() {
        log.debug("Testing audit trail update with field changes");
        CarrierEblProviderConnection oldObj = CarrierEblProviderConnection.builder()
                .id(1L).carrierNetworkParticipantId(2L).eblProviderId(3L).active(true).build();
        CarrierEblProviderConnection newObj = CarrierEblProviderConnection.builder()
                .id(1L).carrierNetworkParticipantId(2L).eblProviderId(4L).active(false).build();
        InttraPrincipal principal = new InttraPrincipal();
        principal.setId("user123");

        List<AuditTrail> trails = oldObj.getAuditTrailsOnUpdate(principal, newObj);
        assertNotNull(trails);
    }

    @Test
    @DisplayName("Test audit trail on update with no changes")
    void testAuditTrail_updateWithNoChanges() {
        log.debug("Testing audit trail update with no field changes (should return empty)");
        CarrierEblProviderConnection oldObj = CarrierEblProviderConnection.builder()
                .id(1L).carrierNetworkParticipantId(2L).eblProviderId(3L).active(true).build();
        CarrierEblProviderConnection newObj = CarrierEblProviderConnection.builder()
                .id(1L).carrierNetworkParticipantId(2L).eblProviderId(3L).active(true).build();
        InttraPrincipal principal = new InttraPrincipal();
        principal.setId("user123");

        List<AuditTrail> trails = oldObj.getAuditTrailsOnUpdate(principal, newObj);
        assertNotNull(trails);
        assertTrue(trails.isEmpty());
    }

    @Test
    @DisplayName("Test audit trail on deletion")
    void testAuditTrail_deletion() {
        log.debug("Testing audit trail deletion");
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder()
                .id(1L).carrierNetworkParticipantId(2L).eblProviderId(3L).active(true).build();
        InttraPrincipal principal = new InttraPrincipal();
        principal.setId("user123");

        List<AuditTrail> trails = c.getAuditTrailsOnDeletion(principal);
        assertNotNull(trails);
        assertFalse(trails.isEmpty());
    }

    // ========== CONSTRAINT VIOLATION DETAILED TESTS ==========

    @Test
    @DisplayName("Test detailed constraint violations for multiple fields")
    void testEnhancedConstraintViolations() {
        log.debug("Testing detailed constraint violations for multiple null fields");
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder().build();
        Set<ConstraintViolation<CarrierEblProviderConnection>> violations = validator.validate(c);

        log.debug("Violations found: {}", violations.size());
        violations.forEach(v -> log.debug("Violation: {} - {}", v.getPropertyPath(), v.getMessage()));

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("carrierNetworkParticipantId")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("eblProviderId")));
    }

    // ========== PERFORMANCE TESTS ==========

    @RepeatedTest(5)
    @DisplayName("Performance test: 1000 validations")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testPerformanceValidation() {
        long startTime = System.currentTimeMillis();
        final int iterations = 1000;
        log.debug("Starting performance test with {} iterations", iterations);

        for (int i = 0; i < iterations; i++) {
            CarrierEblProviderConnection c = createVariedTestObject(i);
            Set<ConstraintViolation<CarrierEblProviderConnection>> violations = validator.validate(c);
            assertTrue(violations.isEmpty());
        }

        long duration = System.currentTimeMillis() - startTime;
        log.info("{} validations completed in {} ms", iterations, duration);
    }

    // ========== THREAD SAFETY TESTS ==========

    @Test
    @DisplayName("Thread safety test: concurrent validation with 15 threads")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void testThreadSafety() throws InterruptedException {
        final int threadCount = 15;
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);

        log.debug("Starting thread safety test with {} threads", threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            new Thread(() -> {
                try {
                    CarrierEblProviderConnection c = createVariedTestObject(threadId);
                    Set<ConstraintViolation<CarrierEblProviderConnection>> violations = validator.validate(c);
                    assertTrue(violations.isEmpty());
                    successCount.incrementAndGet();
                    log.debug("Thread {} completed successfully", threadId);
                } catch (Exception e) {
                    log.error("Thread {} failed", threadId, e);
                } finally {
                    latch.countDown();
                }
            }).start();
        }

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        assertEquals(threadCount, successCount.get());
        log.debug("Thread safety test completed with {}/{} successful threads", successCount.get(), threadCount);
    }

    // ========== STATE-BASED TESTS ==========

    @Test
    @DisplayName("Test minimal valid object state")
    void testMinimalValidState() {
        log.debug("Testing minimal valid object state with only required fields");
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder()
                .carrierNetworkParticipantId(1L)
                .eblProviderId(2L)
                .preferredEBLProviderCodeId(1L)
                .build();

        Set<ConstraintViolation<CarrierEblProviderConnection>> violations = validator.validate(c);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Test complete object state with all fields")
    void testCompleteObjectState() {
        log.debug("Testing complete object state with all fields populated");
        Date now = new Date();
        CarrierEblProviderConnection c = CarrierEblProviderConnection.builder()
                .id(1L)
                .carrierNetworkParticipantId(100L)
                .eblProviderId(200L)
                .preferredEBLProviderCodeId(1L)
                .active(true)
                .created(now)
                .lastModified(now)
                .build();

        Set<ConstraintViolation<CarrierEblProviderConnection>> violations = validator.validate(c);
        assertTrue(violations.isEmpty());
        assertAll(
                () -> assertNotNull(c.getId()),
                () -> assertNotNull(c.getCarrierNetworkParticipantId()),
                () -> assertNotNull(c.getEblProviderId()),
                () -> assertNotNull(c.getActive()),
                () -> assertNotNull(c.getCreated()),
                () -> assertNotNull(c.getLastModified()));
    }

    // ========== HELPER METHODS ==========

    /**
     * Creates a test object with varied data to prevent JVM optimization bias.
     *
     * @param iteration The iteration number to vary the data
     * @return A CarrierEblProviderConnection with varied field values
     */
    private CarrierEblProviderConnection createVariedTestObject(int iteration) {
        return CarrierEblProviderConnection.builder()
                .id((long) (iteration + 1))
                .carrierNetworkParticipantId((long) ((iteration % 100) + 1))
                .eblProviderId((long) ((iteration % 50) + 1))
                .preferredEBLProviderCodeId((long) ((iteration % 10) + 1))
                .active(iteration % 2 == 0)
                .build();
    }
}
