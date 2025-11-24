package com.inttra.mercury.rates.contract.model.tm;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import org.junit.jupiter.api.Test;


public class IntegerToLocalDateTest {
    static class IntegerToLocalDateImplementation implements IntegerToLocalDate {
        public LocalDate testDate(Integer dataValue) {
            return integerToLocalDate(dataValue);
        }
    }
    
    private IntegerToLocalDateImplementation testClass = new IntegerToLocalDateImplementation();
    
    @Test
    public void validIntegerToLocalDate() {
        Integer dateValue = 20200101;
        assertEquals(LocalDate.of(2020,1,1), testClass.integerToLocalDate(dateValue));
    }
    @Test
    public void inValidIntegerToLocalDate() {
        Integer dateValue = 20200155;
        assertThrows(DateTimeParseException.class, () -> testClass.integerToLocalDate(dateValue));
    }
}
