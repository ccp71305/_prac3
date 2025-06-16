package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.Common.Types.DimensionType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidationHelperTest {

    @Test
    void testConvertToFeet() {
        // Inch to Feet
        assertEquals(1.0, ValidationHelper.convertToFeet(DimensionType.Inch, 12.0));

        // Centimeter to Feet
        assertEquals(1.0, ValidationHelper.convertToFeet(DimensionType.Centimeter, 30.48));

        // Meter to Feet (Custom Conversion)
        assertEquals(830.0, ValidationHelper.convertToFeet(DimensionType.Meter, 253.0));

        // Meter to Feet (Standard Conversion)
        assertEquals(3.28084, ValidationHelper.convertToFeet(DimensionType.Meter, 1.0));

      
    }

    @Test
    void testConvertToMetre() {
        // Feet to Meter (Custom Conversion)
        assertEquals(253.0, ValidationHelper.convertToMetre(DimensionType.Feet, 830.0));

        // Feet to Meter (Standard Conversion)
        assertEquals(0.3048, ValidationHelper.convertToMetre(DimensionType.Feet, 1.0));

        // Centimeter to Meter
        assertEquals(1.0, ValidationHelper.convertToMetre(DimensionType.Centimeter, 100.0));

        // Inch to Meter
        assertEquals(0.0254, ValidationHelper.convertToMetre(DimensionType.Inch, 1.0));

    }

    @Test
    void testCheckForFourDecimalPoint_ValidInput() {
        ValidationHelper validationHelper = new ValidationHelper();
        assertTrue(validationHelper.checkForFourDecimalPoint("123.4567")); // Valid with 4 decimal points
        assertTrue(validationHelper.checkForFourDecimalPoint("0.1234"));   // Valid with leading zero
        assertFalse(validationHelper.checkForFourDecimalPoint("123"));      // Valid integer
    }
}