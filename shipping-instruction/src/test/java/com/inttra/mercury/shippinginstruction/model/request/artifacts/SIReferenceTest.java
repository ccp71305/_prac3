package com.inttra.mercury.shippinginstruction.model.request.artifacts;

import com.inttra.mercury.shippinginstruction.model.Common.Types.DateFormat;
import com.inttra.mercury.shippinginstruction.model.request.types.SIReferenceType;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Comprehensive test for SIReference class.
 * Covers constructors, builder, field validation, enum, business logic, and edge cases.
 */
public class SIReferenceTest {
    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private SIReference createValidReference() {
        return SIReference.builder()
                .referenceType(SIReferenceType.BookingNumber)
                .referenceValue("REF123")
                    .dateFormat(DateFormat.CCYYMMDD)
                .issueDate("20240101")
                .expiryDate("20241231")
                .build();
    }

    @Test
    @DisplayName("Test all-args constructor and getters")
    void testAllArgsConstructorAndGetters() {
        SIReference ref = new SIReference(SIReferenceType.BookingNumber, "REF456");
        assertEquals(SIReferenceType.BookingNumber, ref.getReferenceType());
        assertEquals("REF456", ref.getReferenceValue());
    }

    @Test
    @DisplayName("Test builder pattern")
    void testBuilderPattern() {
        SIReference ref = createValidReference();
        assertEquals(SIReferenceType.BookingNumber, ref.getReferenceType());
        assertEquals("REF123", ref.getReferenceValue());
            assertEquals(DateFormat.CCYYMMDD, ref.getDateFormat());
        assertEquals("20240101", ref.getIssueDate());
        assertEquals("20241231", ref.getExpiryDate());
    }

    @ParameterizedTest
    @EnumSource(SIReferenceType.class)
    @DisplayName("Test all SIReferenceType enum values")
    void testAllReferenceTypeEnumValues(SIReferenceType type) {
        SIReference ref = createValidReference();
        ref.setReferenceType(type);
        assertEquals(type, ref.getReferenceType());
    }

    @Test
    @DisplayName("Test issueDate and expiryDate max length validation")
    void testDateFieldsMaxLength() {
        String longDate = "1".repeat(36);
        SIReference ref = createValidReference();
        ref.setIssueDate(longDate);
        ref.setExpiryDate(longDate);
        Set<ConstraintViolation<SIReference>> violations = validator.validate(ref);
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("issueDate")));
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("expiryDate")));
    }

    @Test
    @DisplayName("Test valid SIReference passes validation")
    void testValidReferencePassesValidation() {
        SIReference ref = createValidReference();
        Set<ConstraintViolation<SIReference>> violations = validator.validate(ref);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Test null fields allowed except size-constrained")
    void testNullFieldsAllowed() {
        SIReference ref = new SIReference(null, null);
        ref.setDateFormat(null);
        ref.setIssueDate(null);
        ref.setExpiryDate(null);
        Set<ConstraintViolation<SIReference>> violations = validator.validate(ref);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Test equals, hashCode, toString")
    void testObjectMethods() {
        SIReference r1 = createValidReference();
        SIReference r2 = createValidReference();
        assertEquals(r1, r2);
        assertEquals(r1.hashCode(), r2.hashCode());
        assertTrue(r1.toString().contains("REF123"));
    }

    @Test
    @DisplayName("Test getIssueDateLocalDateTime and getExpiryDateLocalDateTime")
    void testDateConversionMethods() {
        SIReference ref = createValidReference();
        LocalDateTime issue = ref.getIssueDateLocalDateTime();
        LocalDateTime expiry = ref.getExpiryDateLocalDateTime();
        assertNotNull(issue);
        assertNotNull(expiry);
    }

    @Test
    @DisplayName("Test getIssueDateLocalDateTime and getExpiryDateLocalDateTime with nulls")
    void testDateConversionNulls() {
        SIReference ref = createValidReference();
        ref.setDateFormat(null);
        assertNull(ref.getIssueDateLocalDateTime());
        assertNull(ref.getExpiryDateLocalDateTime());
        ref.setDateFormat(DateFormat.CCYYMMDD);
        ref.setIssueDate(null);
        ref.setExpiryDate(null);
        assertNull(ref.getIssueDateLocalDateTime());
        assertNull(ref.getExpiryDateLocalDateTime());
    }

    @ParameterizedTest
    @ValueSource(strings = {"A", "1", "@", "#", " Test ", "\tTest\t", "Test\n", "Información español", "Information français", "情報日本語", "信息中文", "Informação português", "Bilgi türkçe"})
    @DisplayName("Test referenceValue with special/edge characters and languages")
    void testReferenceValueSpecialCharacters(String value) {
        SIReference ref = createValidReference();
        ref.setReferenceValue(value);
        Set<ConstraintViolation<SIReference>> violations = validator.validate(ref);
        assertTrue(violations.isEmpty());
    }
}
