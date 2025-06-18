package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class DateValidationsTest {

    DateValidations dateValidations;


    @BeforeEach
    public void setUp() {
        dateValidations = new DateValidations();
    }


    @Test
    public void testValidLocationDateValue(){
        LocationDate locationDate = new LocationDate();
        locationDate.setDateFormat(DateFormat.CCYYMMDD);
        locationDate.setDateValue("20241220");
        boolean result = dateValidations.isValidDateValue(locationDate);
        Assertions.assertTrue(result);

    }

    @Test
    public void testValidLocationDateInvalidValue(){
        LocationDate locationDate = new LocationDate();
        locationDate.setDateFormat(DateFormat.CCYYMMDD);
        locationDate.setDateValue("20241220230000");
        boolean result = dateValidations.isValidDateValue(locationDate);
        Assertions.assertFalse(result);

    }

    @Test
    void testIsValidDateValue_LocationDate_Exception() {
        LocationDate locationDate = mock(LocationDate.class);
        when(locationDate.getLocalDateTime()).thenThrow(new DateTimeParseException("Invalid", "2024", 0));
        assertFalse(dateValidations.isValidDateValue(locationDate));
    }

    @Test
    void testIsValidDateValue_Date_Exception() {
        Date date = mock(Date.class);
        when(date.getLocalDateTime()).thenThrow(new DateTimeParseException("Invalid", "2024", 0));
        assertFalse(dateValidations.isValidDateValue(date));
    }


    @Test
    void testIsDateWithinRange_Date_Exception() {
        Date date = mock(Date.class);
        when(date.getLocalDateTime()).thenThrow(new DateTimeParseException("Invalid", "2024", 0));
        assertFalse(dateValidations.isDateWithinRange(date));
    }

   
}
