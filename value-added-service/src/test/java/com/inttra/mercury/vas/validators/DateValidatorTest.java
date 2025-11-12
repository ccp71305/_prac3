package com.inttra.mercury.vas.validators;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

public class DateValidatorTest {

    private DateValidator dateValidator;
    private List<String> errorMessages;

    @BeforeEach
    public void setUp() {
        dateValidator = new DateValidator();
        errorMessages = new ArrayList<>();
    }

    @Test
    public void testDate() {

        dateValidator.validateDate(null, errorMessages);
    assertTrue(errorMessages.isEmpty());

        dateValidator.validateDate(null, "Date of Departure", errorMessages);
    assertTrue(errorMessages.isEmpty());

        dateValidator.validateDate("abcd", errorMessages);
    assertEquals(Integer.valueOf(1), Integer.valueOf(errorMessages.size()));
    assertTrue(errorMessages.contains(String.format(DateValidator.DATE_VALUE_IS_INVALID, "abcd",
        "Text 'abcd' could not be parsed at index 0")));

        errorMessages.clear();
        dateValidator.validateDate("abcd", "Date of Departure", errorMessages);
    assertEquals(Integer.valueOf(1), Integer.valueOf(errorMessages.size()));
    assertTrue(errorMessages.contains(String.format(DateValidator.INVALID_DATE, "abcd",
        "Date of Departure", "Text 'abcd' could not be parsed at index 0")));
    }
}
