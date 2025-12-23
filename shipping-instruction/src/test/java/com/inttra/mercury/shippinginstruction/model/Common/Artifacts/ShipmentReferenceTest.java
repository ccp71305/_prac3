package com.inttra.mercury.shippinginstruction.model.Common.Artifacts;

import com.inttra.mercury.shippinginstruction.model.Common.Types.DateFormat;
import com.inttra.mercury.shippinginstruction.model.request.types.SIReferenceType;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShipmentReferenceTest {
    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Test no-args and all-args constructors")
    void testConstructors() {
        ShipmentReference sr1 = new ShipmentReference();
        assertNull(sr1.getReferenceType());
        assertNull(sr1.getReferenceValue());
        assertNull(sr1.getDateFormat());
        assertNull(sr1.getIssueDate());
        assertNull(sr1.getExpiryDate());

        ShipmentReference sr2 = new ShipmentReference(SIReferenceType.BillOfLadingNumber, "BL123");
        assertEquals(SIReferenceType.BillOfLadingNumber, sr2.getReferenceType());
        assertEquals("BL123", sr2.getReferenceValue());
    }

    @ParameterizedTest
    @EnumSource(SIReferenceType.class)
    @DisplayName("Test calcReferenceType for all enum values")
    void testCalcReferenceType(SIReferenceType type) {
        ShipmentReference sr = ShipmentReference.builder().referenceType(type).build();
        assertEquals(type.toString(), sr.calcReferenceType());
    }

    @Test
    @DisplayName("Test calcReferenceType returns null if referenceType is null")
    void testCalcReferenceTypeNull() {
        ShipmentReference sr = new ShipmentReference();
        assertNull(sr.calcReferenceType());
    }

    @Test
    @DisplayName("Test getIssueDateLocalDateTime and getExpiryDateLocalDateTime")
    void testDateLocalDateTimeMethods() {
        String dateStr = "20231222153000";
        ShipmentReference sr = ShipmentReference.builder()
                .dateFormat(DateFormat.CCYYMMDDHHMMSS)
                .issueDate(dateStr)
                .expiryDate(dateStr)
                .build();
        LocalDateTime expected = LocalDateTime.of(2023, 12, 22, 15, 30, 0);
        assertEquals(expected, sr.getIssueDateLocalDateTime());
        assertEquals(expected, sr.getExpiryDateLocalDateTime());
    }

    @Test
    @DisplayName("Test getIssueDateLocalDateTime and getExpiryDateLocalDateTime return null for missing/invalid data")
    void testDateLocalDateTimeNullCases() {
        ShipmentReference sr = new ShipmentReference();
        assertNull(sr.getIssueDateLocalDateTime());
        assertNull(sr.getExpiryDateLocalDateTime());

        sr = ShipmentReference.builder().dateFormat(DateFormat.CCYYMMDDHHMMSS).issueDate("notadate").build();
        assertThrows(Exception.class, sr::getIssueDateLocalDateTime);
    }

    @Test
    @DisplayName("Test validation constraints on issueDate and expiryDate")
    void testValidationConstraints() {
        ShipmentReference sr = new ShipmentReference();
        sr.setIssueDate("A".repeat(36));
        sr.setExpiryDate("B".repeat(36));
        Set violations = validator.validate(sr);
        assertFalse(violations.isEmpty());
    }

    @Test
    @DisplayName("Test builder pattern and object methods")
    void testBuilderAndObjectMethods() {
        ShipmentReference sr1 = ShipmentReference.builder()
                .referenceType(SIReferenceType.BillOfLadingNumber)
                .referenceValue("BL123")
                .dateFormat(DateFormat.CCYYMMDDHHMMSS)
                .issueDate("20231222153000")
                .expiryDate("20231222153000")
                .build();
        ShipmentReference sr2 = ShipmentReference.builder()
                .referenceType(SIReferenceType.BillOfLadingNumber)
                .referenceValue("BL123")
                .dateFormat(DateFormat.CCYYMMDDHHMMSS)
                .issueDate("20231222153000")
                .expiryDate("20231222153000")
                .build();
        assertEquals(sr1, sr2);
        assertEquals(sr1.hashCode(), sr2.hashCode());
        assertTrue(sr1.toString().contains("BL123"));
    }
}
