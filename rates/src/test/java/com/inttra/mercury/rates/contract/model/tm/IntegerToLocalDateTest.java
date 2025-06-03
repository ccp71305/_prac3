package com.inttra.mercury.rates.contract.model.tm;

import org.junit.Test;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import static org.junit.Assert.assertEquals;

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

    @Test(expected = DateTimeParseException.class)
    public void inValidIntegerToLocalDate() {
        Integer dateValue = 20200155;
        testClass.integerToLocalDate(dateValue);
    }
}