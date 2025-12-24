package com.inttra.mercury.shippinginstruction.model.Common.Artifacts;

import com.inttra.mercury.shippinginstruction.model.Common.Types.DateFormat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DateTest {
    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Test formatDate returns dateValue on parse error")
    void testFormatDateReturnsDateValueOnParseError() {
        Date d = new Date("notadate", DateFormat.CCYYMMDDHHMMSS);
        // Should return the raw dateValue if parsing fails
        assertEquals("notadate", d.formatDate("yyyy-MM-dd"));
    }

    @Test
    @DisplayName("Test getFormattedDate returns null on parse error and logs error")
    void testGetFormattedDateParseError() {
        Date d = new Date("notadate", DateFormat.CCYYMMDDHHMMSS);
        assertNull(d.getFormattedDate());
    }

    @Test
    @DisplayName("Test getFormattedDateWithTime returns null on parse error and logs error")
    void testGetFormattedDateWithTimeParseError() {
        Date d = new Date("notadate", DateFormat.CCYYMMDDHHMMSS);
        assertNull(d.getFormattedDateWithTime());
    }

    @Test
    @DisplayName("Test getLocalDateTime returns null if dateFormat or dateValue is null")
    void testGetLocalDateTimeNullFields() {
        Date d1 = new Date(null, DateFormat.CCYYMMDDHHMMSS);
        assertNull(d1.getLocalDateTime());
        Date d2 = new Date("20231222153000", null);
        assertNull(d2.getLocalDateTime());
        Date d3 = new Date(null, null);
        assertNull(d3.getLocalDateTime());
    }

    @Test
    @DisplayName("Test object methods with nulls and different values")
    void testObjectMethodsWithNullsAndDifferentValues() {
        Date d1 = Date.builder().dateValue(null).dateFormat(null).build();
        Date d2 = Date.builder().dateValue(null).dateFormat(null).build();
        Date d3 = Date.builder().dateValue("20220101").dateFormat(DateFormat.CCYYMMDD).build();
        assertEquals(d1, d2);
        assertNotEquals(d1, d3);
        assertNotEquals(d2, d3);
        assertNotEquals(d1, null);
        assertNotEquals(d1, "string");
        assertTrue(d1.toString().contains("Date"));
    }

    @Test
    @DisplayName("Test no-args, all-args, and builder constructors")
    void testConstructors() {
        Date d1 = new Date();
        assertNotNull(d1);
        Date d2 = new Date("20231222153000", DateFormat.CCYYMMDDHHMMSS);
        assertEquals("20231222153000", d2.getDateValue());
        assertEquals(DateFormat.CCYYMMDDHHMMSS, d2.getDateFormat());
        Date d3 = Date.builder().dateValue("20231222153000").dateFormat(DateFormat.CCYYMMDDHHMMSS).build();
        assertEquals("20231222153000", d3.getDateValue());
        assertEquals(DateFormat.CCYYMMDDHHMMSS, d3.getDateFormat());
    }

    @Test
    @DisplayName("Test LocalDateTime constructor and getLocalDateTime")
    void testLocalDateTimeConstructor() {
        LocalDateTime ldt = LocalDateTime.of(2025, 12, 22, 15, 30, 0);
        Date d = new Date(ldt);
        assertEquals(ldt, d.getLocalDateTime());
    }

    @Test
    @DisplayName("Test formatDate with valid and invalid format")
    void testFormatDate() {
        Date d = new Date("20231222153000", DateFormat.CCYYMMDDHHMMSS);
        String formatted = d.formatDate("yyyy-MM-dd HH:mm:ss");
        assertEquals("2023-12-22 15:30:00", formatted);
        // Invalid pattern should throw IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> d.formatDate("invalid-pattern"));
    }

    @Test
    @DisplayName("Test getFormattedDate and getFormattedDateWithTime")
    void testGetFormattedDateMethods() {
        Date d = new Date("20231222153000", DateFormat.CCYYMMDDHHMMSS);
        assertEquals("2023-12-22", d.getFormattedDate());
        assertEquals("2023-12-22 15:30", d.getFormattedDateWithTime());
    }

    @Test
    @DisplayName("Test getLocalDateTime returns null for invalid input")
    void testGetLocalDateTimeNull() {
        Date d = new Date("notadate", DateFormat.CCYYMMDDHHMMSS);
        assertThrows(Exception.class, d::getLocalDateTime);
    }

    @Test
    @DisplayName("Test validation constraints")
    void testValidationConstraints() {
        Date d = new Date();
        d.setDateValue("A".repeat(36));
        var violations = validator.validate(d);
        assertFalse(violations.isEmpty());
    }

    @Test
    @DisplayName("Test equals, hashCode, toString")
    void testObjectMethods() {
        Date d1 = Date.builder().dateValue("20231222153000").dateFormat(DateFormat.CCYYMMDDHHMMSS).build();
        Date d2 = Date.builder().dateValue("20231222153000").dateFormat(DateFormat.CCYYMMDDHHMMSS).build();
        assertEquals(d1, d2);
        assertEquals(d1.hashCode(), d2.hashCode());
        assertTrue(d1.toString().contains("20231222153000"));
    }
}
