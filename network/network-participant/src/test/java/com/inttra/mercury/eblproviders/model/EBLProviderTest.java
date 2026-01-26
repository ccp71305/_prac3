package com.inttra.mercury.eblproviders.model;

import com.inttra.mercury.audittrail.model.AuditTrail;
import com.inttra.mercury.auth.model.InttraPrincipal;
import jakarta.validation.ConstraintViolation;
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
 * Comprehensive unit tests for EBLProvider model class.
 * Tests cover validation constraints (@NotBlank, @Size), audit trail
 * functionality,
 * object methods, edge cases, boundary conditions, performance, and thread
 * safety.
 */
@Slf4j
@Execution(ExecutionMode.CONCURRENT)
class EBLProviderTest {


    // ========== CONSTRUCTOR TESTS ==========

    @Test
    @DisplayName("Test no-args constructor")
    void testNoArgsConstructor() {
        log.debug("Testing no-args constructor creates empty object");
        EBLProvider provider = new EBLProvider();

        assertAll(
                () -> assertNotNull(provider),
                () -> assertNull(provider.getId()),
                () -> assertNull(provider.getName()),
                () -> assertNull(provider.getCode()),
                () -> assertNull(provider.getActive()));
    }

    @Test
    @DisplayName("Test all-args constructor")
    void testAllArgsConstructor() {
        log.debug("Testing all-args constructor with all fields populated");
        Date now = new Date();
        EBLProvider provider = EBLProvider.builder()
                .id(1L)
                .name("WaveBL")
                .code("WL")
                .dcsaCode("DCSA1")
                .active(true)
                .created(now)
                .lastModified(now)
                .build();

        assertAll(
                () -> assertEquals(1L, provider.getId()),
                () -> assertEquals("WaveBL", provider.getName()),
                () -> assertEquals("WL", provider.getCode()),
                () -> assertTrue(provider.getActive()),
                () -> assertEquals(now, provider.getCreated()),
                () -> assertEquals(now, provider.getLastModified()));
    }

    // ========== FIELD VALIDATION TESTS ==========

    @Test
    @DisplayName("Valid EBL provider passes validation")
    void validEBLProvider_passesValidation() {
        log.debug("Testing valid EBL provider with all required fields");
        EBLProvider p = EBLProvider.builder()
                .id(1L)
                .name("WaveBL")
                .code("WL")
                .dcsaCode("DCSA1")
                .active(Boolean.TRUE)
                .created(new Date())
                .lastModified(new Date())
                .build();

        Set<ConstraintViolation<EBLProvider>> violations = p.validate();
        assertTrue(violations.isEmpty(), () -> "Expected no violations but got: " + violations);
    }

    @Test
    @DisplayName("Missing required fields fails validation")
    void missingRequiredFields_failsValidation() {
        log.debug("Testing validation failure with missing required fields (name and code)");
        EBLProvider p = new EBLProvider();

        Set<ConstraintViolation<EBLProvider>> violations = p.validate();
        // Note: Only name and code have @NotBlank. Active has NO @NotNull constraint
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("name")),
                "Expected validation error for missing name");
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("code")),
                "Expected validation error for missing code");
    }

    @Test
    @DisplayName("Null name fails @NotBlank validation")
    void nullName_failsValidation() {
        log.debug("Testing null name fails @NotBlank validation");
        EBLProvider p = EBLProvider.builder()
                .code("WL")
                .dcsaCode("DCSA1")
                .active(true)
                .build();

        Set<ConstraintViolation<EBLProvider>> violations = p.validate();
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("name")));
    }

    @Test
    @DisplayName("Empty string name fails @NotBlank validation")
    void emptyName_failsValidation() {
        log.debug("Testing empty string name fails @NotBlank validation");
        EBLProvider p = EBLProvider.builder()
                .name("")
                .code("WL")
                .dcsaCode("DCSA1")
                .active(true)
                .build();

        Set<ConstraintViolation<EBLProvider>> violations = p.validate();
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("name")));
    }

    @Test
    @DisplayName("Whitespace-only name fails @NotBlank validation")
    void whitespaceOnlyName_failsValidation() {
        log.debug("Testing whitespace-only name fails @NotBlank validation");
        EBLProvider p = EBLProvider.builder()
                .name("   ")
                .code("WL")
                .dcsaCode("DCSA1")
                .active(true)
                .build();

        Set<ConstraintViolation<EBLProvider>> violations = p.validate();
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("name")));
    }

    @Test
    @DisplayName("Null code fails @NotBlank validation")
    void nullCode_failsValidation() {
        log.debug("Testing null code fails @NotBlank validation");
        EBLProvider p = EBLProvider.builder()
                .name("WaveBL")
                .dcsaCode("DCSA1")
                .active(true)
                .build();

        Set<ConstraintViolation<EBLProvider>> violations = p.validate();
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("code")));
    }

    @Test
    @DisplayName("Empty string code fails @NotBlank validation")
    void emptyCode_failsValidation() {
        log.debug("Testing empty string code fails @NotBlank validation");
        EBLProvider p = EBLProvider.builder()
                .name("WaveBL")
                .code("")
                .dcsaCode("DCSA1")
                .active(true)
                .build();

        Set<ConstraintViolation<EBLProvider>> violations = p.validate();
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("code")));
    }

    @Test
    @DisplayName("Whitespace-only code fails @NotBlank validation")
    void whitespaceOnlyCode_failsValidation() {
        log.debug("Testing whitespace-only code fails @NotBlank validation");
        EBLProvider p = EBLProvider.builder()
                .name("WaveBL")
                .code("   ")
                .dcsaCode("DCSA1")
                .active(true)
                .build();

        Set<ConstraintViolation<EBLProvider>> violations = p.validate();
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("code")));
    }

    @Test
    @DisplayName("Null dcsaCode fails @NotBlank validation")
    void nullDcsaCode_failsValidation() {
        log.debug("Testing null dcsaCode fails @NotBlank validation");
        EBLProvider p = EBLProvider.builder()
                .name("WaveBL")
                .code("WL")
                .active(true)
                .build();

        Set<ConstraintViolation<EBLProvider>> violations = p.validate();
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("dcsaCode")));
    }

    @Test
    @DisplayName("Empty string dcsaCode fails @NotBlank validation")
    void emptyDcsaCode_failsValidation() {
        log.debug("Testing empty string dcsaCode fails @NotBlank validation");
        EBLProvider p = EBLProvider.builder()
                .name("WaveBL")
                .code("WL")
                .dcsaCode("")
                .active(true)
                .build();

        Set<ConstraintViolation<EBLProvider>> violations = p.validate();
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("dcsaCode")));
    }

    @Test
    @DisplayName("Whitespace-only dcsaCode fails @NotBlank validation")
    void whitespaceOnlyDcsaCode_failsValidation() {
        log.debug("Testing whitespace-only dcsaCode fails @NotBlank validation");
        EBLProvider p = EBLProvider.builder()
                .name("WaveBL")
                .code("WL")
                .dcsaCode("   ")
                .active(true)
                .build();

        Set<ConstraintViolation<EBLProvider>> violations = p.validate();
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("dcsaCode")));
    }

    @Test
    @DisplayName("Null active field passes validation (no @NotNull constraint)")
    void nullActive_passesValidation() {
        log.debug("Testing null active field passes validation (no @NotNull constraint)");
        EBLProvider p = EBLProvider.builder()
                .name("WaveBL")
                .code("WL")
                .dcsaCode("DCSA1")
                .active(null)
                .build();

        Set<ConstraintViolation<EBLProvider>> violations = p.validate();
        assertTrue(violations.isEmpty());
    }

    // ========== BOUNDARY VALUE TESTS ==========

    @Test
    @DisplayName("Name with 1 character passes validation (minimum valid)")
    void testBoundaryName_minimum() {
        log.debug("Testing minimum valid boundary value for name (1 character)");
        EBLProvider p = EBLProvider.builder()
                .name("A")
                .code("C")
                .dcsaCode("DCSA1")
                .active(true)
                .build();

        Set<ConstraintViolation<EBLProvider>> violations = p.validate();
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Name with 128 characters passes validation (maximum valid)")
    void testBoundaryName_maximum() {
        log.debug("Testing maximum valid boundary value for name (128 characters)");
        String maxName = "A".repeat(128);
        EBLProvider p = EBLProvider.builder()
                .name(maxName)
                .code("C")
                .dcsaCode("DCSA1")
                .active(true)
                .build();

        Set<ConstraintViolation<EBLProvider>> violations = p.validate();
        assertTrue(violations.isEmpty());
        assertEquals(128, p.getName().length());
    }

    @Test
    @DisplayName("Name with 129 characters fails @Size validation")
    void testBoundaryName_exceeds() {
        log.debug("Testing name exceeding max length (129 characters) fails validation");
        String tooLongName = "A".repeat(129);
        EBLProvider p = EBLProvider.builder()
                .name(tooLongName)
                .code("C")
                .active(true)
                .build();

        Set<ConstraintViolation<EBLProvider>> violations = p.validate();
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("name")));
    }

    @Test
    @DisplayName("Code with 1 character passes validation (minimum valid)")
    void testBoundaryCode_minimum() {
        log.debug("Testing minimum valid boundary value for code (1 character)");
        EBLProvider p = EBLProvider.builder()
                .name("Provider")
                .code("C")
                .dcsaCode("DCSA1")
                .active(true)
                .build();

        Set<ConstraintViolation<EBLProvider>> violations = p.validate();
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Code with 64 characters passes validation (maximum valid)")
    void testBoundaryCode_maximum() {
        log.debug("Testing maximum valid boundary value for code (64 characters)");
        String maxCode = "C".repeat(64);
        EBLProvider p = EBLProvider.builder()
                .name("Provider")
                .code(maxCode)
                .dcsaCode("DCSA1")
                .active(true)
                .build();

        Set<ConstraintViolation<EBLProvider>> violations = p.validate();
        assertTrue(violations.isEmpty());
        assertEquals(64, p.getCode().length());
    }

    @Test
    @DisplayName("Code with 65 characters fails @Size validation")
    void testBoundaryCode_exceeds() {
        log.debug("Testing code exceeding max length (65 characters) fails validation");
        String tooLongCode = "C".repeat(65);
        EBLProvider p = EBLProvider.builder()
                .name("Provider")
                .code(tooLongCode)
                .dcsaCode("DCSA1")
                .active(true)
                .build();

        Set<ConstraintViolation<EBLProvider>> violations = p.validate();
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("code")));
    }

    @Test
    @DisplayName("dcsaCode with 1 character passes validation (minimum valid)")
    void testBoundaryDcsaCode_minimum() {
        log.debug("Testing minimum valid boundary value for dcsaCode (1 character)");
        EBLProvider p = EBLProvider.builder()
                .name("Provider")
                .code("C")
                .dcsaCode("D")
                .active(true)
                .build();

        Set<ConstraintViolation<EBLProvider>> violations = p.validate();
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("dcsaCode with 64 characters passes validation (maximum valid)")
    void testBoundaryDcsaCode_maximum() {
        log.debug("Testing maximum valid boundary value for dcsaCode (64 characters)");
        String maxDcsaCode = "D".repeat(64);
        EBLProvider p = EBLProvider.builder()
                .name("Provider")
                .code("C")
                .dcsaCode(maxDcsaCode)
                .active(true)
                .build();

        Set<ConstraintViolation<EBLProvider>> violations = p.validate();
        assertTrue(violations.isEmpty());
        assertEquals(64, p.getDcsaCode().length());
    }

    @Test
    @DisplayName("dcsaCode with 65 characters fails @Size validation")
    void testBoundaryDcsaCode_exceeds() {
        log.debug("Testing dcsaCode exceeding max length (65 characters) fails validation");
        String tooLongDcsaCode = "D".repeat(65);
        EBLProvider p = EBLProvider.builder()
                .name("Provider")
                .code("C")
                .dcsaCode(tooLongDcsaCode)
                .active(true)
                .build();

        Set<ConstraintViolation<EBLProvider>> violations = p.validate();
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("dcsaCode")));
    }

    // ========== BUILDER PATTERN TESTS ==========

    @Test
    @DisplayName("Builder with minimal required fields")
    void testBuilderWithMinimalFields() {
        log.debug("Testing builder pattern with minimal required fields");
        EBLProvider p = EBLProvider.builder()
                .name("WaveBL")
                .code("WL")
                .build();

        assertAll(
                () -> assertNull(p.getId()),
                () -> assertEquals("WaveBL", p.getName()),
                () -> assertEquals("WL", p.getCode()),
                () -> assertNull(p.getActive()),
                () -> assertNull(p.getCreated()),
                () -> assertNull(p.getLastModified()));
    }

    @Test
    @DisplayName("Builder with all fields populated")
    void testBuilderWithAllFields() {
        log.debug("Testing builder pattern with all fields populated");
        Date now = new Date();
        EBLProvider p = EBLProvider.builder()
                .id(1L)
                .name("WaveBL")
                .code("WL")
                .active(true)
                .created(now)
                .lastModified(now)
                .build();

        assertAll(
                () -> assertEquals(1L, p.getId()),
                () -> assertEquals("WaveBL", p.getName()),
                () -> assertEquals("WL", p.getCode()),
                () -> assertTrue(p.getActive()),
                () -> assertEquals(now, p.getCreated()),
                () -> assertEquals(now, p.getLastModified()));
    }

    // ========== OBJECT METHOD TESTS ==========

    @Test
    @DisplayName("toString includes all fields")
    void toString_includesFields() {
        log.debug("Testing toString includes all fields");
        EBLProvider p = EBLProvider.builder()
                .id(5L)
                .name("X")
                .code("C")
                .active(false)
                .build();

        String s = p.toString();
        assertAll(
                () -> assertTrue(s.contains("id: 5")),
                () -> assertTrue(s.contains("name: X")),
                () -> assertTrue(s.contains("code: C")),
                () -> assertTrue(s.contains("active: false")));
    }

    @Test
    @DisplayName("toString with null values")
    void testToString_withNullValues() {
        log.debug("Testing toString handles null field values");
        EBLProvider p = EBLProvider.builder().build();
        String s = p.toString();

        assertAll(
                () -> assertTrue(s.contains("id:")),
                () -> assertTrue(s.contains("name:")),
                () -> assertTrue(s.contains("code:")),
                () -> assertTrue(s.contains("active:")));
    }

    @Test
    @DisplayName("Test equals and hashCode with identical values")
    void testEqualsAndHashCode_identicalValues() {
        log.debug("Testing equals and hashCode with identical field values");
        EBLProvider p1 = EBLProvider.builder()
                .id(1L).name("WaveBL").code("WL").active(true).build();
        EBLProvider p2 = EBLProvider.builder()
                .id(1L).name("WaveBL").code("WL").active(true).build();

        assertAll(
                () -> assertEquals(p1, p2, "Objects with identical fields should be equal"),
                () -> assertEquals(p1.hashCode(), p2.hashCode(), "Equal objects must have same hashCode"));
    }

    @Test
    @DisplayName("Test equals and hashCode with different values")
    void testEqualsAndHashCode_differentValues() {
        log.debug("Testing equals and hashCode with different field values");
        EBLProvider p1 = EBLProvider.builder()
                .id(1L).name("WaveBL").code("WL").active(true).build();
        EBLProvider p2 = EBLProvider.builder()
                .id(2L).name("IQAX").code("IQ").active(false).build();

        assertAll(
                () -> assertNotEquals(p1, p2, "Objects with different fields should not be equal"),
                () -> assertNotEquals(p1.hashCode(), p2.hashCode(),
                        "Different objects should have different hashCode"));
    }

    @Test
    @DisplayName("Test equals and hashCode with null values")
    void testEqualsAndHashCode_withNulls() {
        log.debug("Testing equals and hashCode with null field values");
        EBLProvider p1 = EBLProvider.builder().build();
        EBLProvider p2 = EBLProvider.builder().build();

        assertAll(
                () -> assertEquals(p1, p2, "Empty objects should be equal"),
                () -> assertEquals(p1.hashCode(), p2.hashCode(), "Equal empty objects must have same hashCode"));
    }

    @Test
    @DisplayName("Test equals contract: reflexive, symmetric, transitive, consistent")
    void testEqualsContract() {
        log.debug("Testing equals contract properties");
        EBLProvider p1 = EBLProvider.builder()
                .id(1L).name("WaveBL").code("WL").active(true).build();
        EBLProvider p2 = EBLProvider.builder()
                .id(1L).name("WaveBL").code("WL").active(true).build();
        EBLProvider p3 = EBLProvider.builder()
                .id(1L).name("WaveBL").code("WL").active(true).build();

        assertAll(
                // Reflexive: x.equals(x) should be true
                () -> assertEquals(p1, p1, "Reflexive: object should equal itself"),
                // Symmetric: x.equals(y) == y.equals(x)
                () -> assertEquals(p1, p2, "Symmetric: p1 equals p2"),
                () -> assertEquals(p2, p1, "Symmetric: p2 equals p1"),
                // Transitive: if x.equals(y) and y.equals(z), then x.equals(z)
                () -> assertEquals(p1, p2, "Transitive: p1 equals p2"),
                () -> assertEquals(p2, p3, "Transitive: p2 equals p3"),
                () -> assertEquals(p1, p3, "Transitive: p1 equals p3"),
                // Consistent: multiple calls should return same result
                () -> assertEquals(p1, p2, "Consistent: first call"),
                () -> assertEquals(p1, p2, "Consistent: second call"),
                // Null comparison: x.equals(null) should be false
                () -> assertNotEquals(p1, null, "Object should not equal null"));
    }

    @Test
    @DisplayName("Test hashCode contract: consistency with equals")
    void testHashCodeContract() {
        log.debug("Testing hashCode contract");
        EBLProvider p1 = EBLProvider.builder()
                .id(1L).name("WaveBL").code("WL").active(true).build();
        EBLProvider p2 = EBLProvider.builder()
                .id(1L).name("WaveBL").code("WL").active(true).build();
        EBLProvider p3 = EBLProvider.builder()
                .id(2L).name("IQAX").code("IQ").active(false).build();

        assertAll(
                // Equal objects must have equal hashCodes
                () -> assertEquals(p1.hashCode(), p2.hashCode(),
                        "Equal objects must have same hashCode"),
                // HashCode should be consistent across multiple calls
                () -> assertEquals(p1.hashCode(), p1.hashCode(),
                        "HashCode should be consistent"),
                // Different objects should ideally have different hashCodes
                () -> assertNotEquals(p1.hashCode(), p3.hashCode(),
                        "Different objects should have different hashCode"));
    }

    // ========== AUDIT TRAIL TESTS ==========

    @Test
    @DisplayName("Test audit trail on creation with valid principal")
    void testAuditTrail_creation() {
        log.debug("Testing audit trail creation with valid principal");
        EBLProvider p = EBLProvider.builder()
                .id(1L).name("WaveBL").code("WL").active(true).build();
        InttraPrincipal principal = new InttraPrincipal();
        principal.setId("user123");
        principal.setCompanyName("Test Company");

        List<AuditTrail> trails = p.getAuditTrailsOnCreation(principal);

        assertAll(
                () -> assertNotNull(trails),
                () -> assertFalse(trails.isEmpty()));
    }

    @Test
    @DisplayName("Test audit trail on update with field changes")
    void testAuditTrail_updateWithChanges() {
        log.debug("Testing audit trail update with field changes");
        EBLProvider oldObj = EBLProvider.builder()
                .id(1L).name("WaveBL").code("WL").active(true).build();
        EBLProvider newObj = EBLProvider.builder()
                .id(1L).name("IQAX").code("IQ").active(false).build();
        InttraPrincipal principal = new InttraPrincipal();
        principal.setId("user123");
        principal.setCompanyName("Test Company");

        List<AuditTrail> trails = oldObj.getAuditTrailsOnUpdate(principal, newObj);

        assertNotNull(trails);
    }

    @Test
    @DisplayName("Test audit trail on update with no changes")
    void testAuditTrail_updateWithNoChanges() {
        log.debug("Testing audit trail update with no field changes (should return empty)");
        EBLProvider oldObj = EBLProvider.builder()
                .id(1L).name("WaveBL").code("WL").active(true).build();
        EBLProvider newObj = EBLProvider.builder()
                .id(1L).name("WaveBL").code("WL").active(true).build();
        InttraPrincipal principal = new InttraPrincipal();
        principal.setId("user123");
        principal.setCompanyName("Test Company");

        List<AuditTrail> trails = oldObj.getAuditTrailsOnUpdate(principal, newObj);

        assertAll(
                () -> assertNotNull(trails),
                () -> assertTrue(trails.isEmpty(), "No changes should result in empty audit trails"));
    }

    @Test
    @DisplayName("Test audit trail on deletion")
    void testAuditTrail_deletion() {
        log.debug("Testing audit trail deletion");
        EBLProvider p = EBLProvider.builder()
                .id(1L).name("WaveBL").code("WL").active(true).build();
        InttraPrincipal principal = new InttraPrincipal();
        principal.setId("user123");
        principal.setCompanyName("Test Company");

        List<AuditTrail> trails = p.getAuditTrailsOnDeletion(principal);

        assertAll(
                () -> assertNotNull(trails),
                () -> assertFalse(trails.isEmpty()));
    }

    // ========== CONSTRAINT VIOLATION DETAILED TESTS ==========

    @Test
    @DisplayName("Test detailed constraint violations for multiple fields")
    void testEnhancedConstraintViolations() {
        log.debug("Testing detailed constraint violations for multiple invalid fields");
        EBLProvider p = EBLProvider.builder()
                .name("") // Empty name
                .code("") // Empty code
                .build();

        Set<ConstraintViolation<EBLProvider>> violations = p.validate();
        log.debug("Violations found: {}", violations.size());
        violations.forEach(v -> log.debug("Violation: {} - {}", v.getPropertyPath(), v.getMessage()));

        assertAll(
                () -> assertFalse(violations.isEmpty()),
                () -> assertTrue(violations.stream()
                        .anyMatch(v -> v.getPropertyPath().toString().equals("name"))),
                () -> assertTrue(violations.stream()
                        .anyMatch(v -> v.getPropertyPath().toString().equals("code"))));
    }

    // ========== ENHANCED EDGE CASE TESTS ==========

    @Test
    @DisplayName("Test special characters in name field")
    void testSpecialCharactersInName() {
        log.debug("Testing special characters in name field");
        EBLProvider p = EBLProvider.builder()
                .name("Wave@BL #123")
                .code("WL")
                .dcsaCode("DCSA1")
                .active(true)
                .build();

        Set<ConstraintViolation<EBLProvider>> violations = p.validate();
        assertTrue(violations.isEmpty(), "Special characters should be allowed in name");
    }

    @Test
    @DisplayName("Test numeric characters in name field")
    void testNumericCharactersInName() {
        log.debug("Testing numeric characters in name field");
        EBLProvider p = EBLProvider.builder()
                .name("123456")
                .code("WL")
                .dcsaCode("DCSA1")
                .active(true)
                .build();

        Set<ConstraintViolation<EBLProvider>> violations = p.validate();
        assertTrue(violations.isEmpty(), "Numeric characters should be allowed in name");
    }

    @Test
    @DisplayName("Test mixed alphanumeric in code field")
    void testMixedAlphanumericInCode() {
        log.debug("Testing mixed alphanumeric in code field");
        EBLProvider p = EBLProvider.builder()
                .name("Provider")
                .code("ABC123")
                .dcsaCode("DCSA1")
                .active(true)
                .build();

        Set<ConstraintViolation<EBLProvider>> violations = p.validate();
        assertTrue(violations.isEmpty(), "Mixed alphanumeric should be allowed in code");
    }

    @Test
    @DisplayName("Test whitespace variations in name")
    void testWhitespaceVariationsInName() {
        log.debug("Testing whitespace variations in name field");
        EBLProvider p1 = EBLProvider.builder()
                .name(" WaveBL ") // Leading/trailing spaces
                .code("WL")
                .dcsaCode("DCSA1")
                .active(true)
                .build();

        Set<ConstraintViolation<EBLProvider>> violations = p1.validate();
        assertTrue(violations.isEmpty(), "Leading/trailing spaces should be allowed (not just whitespace)");
    }


    // ========== PERFORMANCE TESTS ==========

    @RepeatedTest(5)
    @DisplayName("Performance test: 1000 validations")
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void testPerformanceValidation() {
        long startTime = System.currentTimeMillis();
        final int iterations = 1000;
        log.debug("Starting performance test with {} iterations", iterations);

        for (int i = 0; i < iterations; i++) {
            EBLProvider p = createVariedTestObject(i);
            Set<ConstraintViolation<EBLProvider>> violations = p.validate();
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
                    EBLProvider p = createVariedTestObject(threadId);
                    Set<ConstraintViolation<EBLProvider>> violations = p.validate();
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
        log.debug("Thread safety test completed with {}/{} successful threads",
                successCount.get(), threadCount);
    }

    // ========== HELPER METHODS ==========

    /**
     * Creates a test object with varied data to prevent JVM optimization bias.
     *
     * @param iteration The iteration number to vary the data
     * @return An EBLProvider with varied field values
     */
    private EBLProvider createVariedTestObject(int iteration) {
        String[] providers = { "WaveBL", "IQAX", "CargoX", "TradeLens", "GSBN" };
        String[] codes = { "WL", "IQ", "CX", "TL", "GB" };
        String[] dcsaCodes = { "DCSA1", "DCSA2", "DCSA3", "DCSA4", "DCSA5" };
        return EBLProvider.builder()
                .id((long) (iteration + 1))
                .name(providers[iteration % providers.length] + iteration)
                .code(codes[iteration % codes.length] + (iteration % 10))
                .dcsaCode(dcsaCodes[iteration % dcsaCodes.length] + (iteration % 10))
                .active(iteration % 2 == 0)
                .build();
    }
}
