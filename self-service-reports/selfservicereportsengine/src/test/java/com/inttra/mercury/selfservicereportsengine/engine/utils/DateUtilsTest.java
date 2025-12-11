package com.inttra.mercury.selfservicereportsengine.engine.utils;

import org.junit.Test;

import java.text.SimpleDateFormat;
import java.util.Date;

import static org.junit.Assert.*;

public class DateUtilsTest {

    @Test
    public void testConvertDateFormat_StringToString_Success() {
        // Test successful date conversion from one string format to another
        String fromPattern = "yyyy-MM-dd";
        String toPattern = "dd/MM/yyyy";
        String dateStr = "2023-12-25";
        
        String result = DateUtils.convertDateFormat(fromPattern, toPattern, dateStr);
        
        assertEquals("25/12/2023", result);
    }

    @Test
    public void testConvertDateFormat_StringToString_DifferentFormats() {
        // Test conversion with different date formats
        String fromPattern = "MM/dd/yyyy";
        String toPattern = "yyyy-MM-dd HH:mm:ss";
        String dateStr = "12/25/2023";
        
        String result = DateUtils.convertDateFormat(fromPattern, toPattern, dateStr);
        
        assertEquals("2023-12-25 00:00:00", result);
    }

    @Test
    public void testConvertDateFormat_StringToString_TimeIncluded() {
        // Test conversion with time components
        String fromPattern = "yyyy-MM-dd HH:mm:ss";
        String toPattern = "dd-MM-yyyy HH:mm";
        String dateStr = "2023-12-25 14:30:45";
        
        String result = DateUtils.convertDateFormat(fromPattern, toPattern, dateStr);
        
        assertEquals("25-12-2023 14:30", result);
    }

    @Test(expected = RuntimeException.class)
    public void testConvertDateFormat_StringToString_ParseException() {
        // Test that ParseException is wrapped in RuntimeException
        String fromPattern = "yyyy-MM-dd";
        String toPattern = "dd/MM/yyyy";
        String dateStr = "invalid-date";
        
        DateUtils.convertDateFormat(fromPattern, toPattern, dateStr);
    }

    @Test(expected = RuntimeException.class)
    public void testConvertDateFormat_StringToString_WrongFormat() {
        // Test with wrong date format
        String fromPattern = "yyyy-MM-dd";
        String toPattern = "dd/MM/yyyy";
        String dateStr = "25/12/2023"; // Wrong format for fromPattern
        
        DateUtils.convertDateFormat(fromPattern, toPattern, dateStr);
    }

    @Test
    public void testConvertDateFormat_DateToString_Success() {
        // Test successful date conversion from Date object to string
        Date testDate = new Date(1703505600000L); // December 25, 2023 12:00:00 GMT
        String toPattern = "yyyy-MM-dd";
        
        String result = DateUtils.convertDateFormat(toPattern, testDate);
        
        // The exact result depends on timezone, so we check the format structure
        assertTrue(result.matches("\\d{4}-\\d{2}-\\d{2}"));
    }

    @Test
    public void testConvertDateFormat_DateToString_DifferentPattern() {
        // Test with different output pattern
        Date testDate = new Date(1703505600000L); // December 25, 2023 12:00:00 GMT
        String toPattern = "dd/MM/yyyy HH:mm:ss";
        
        String result = DateUtils.convertDateFormat(toPattern, testDate);
        
        // Check the format structure
        assertTrue(result.matches("\\d{2}/\\d{2}/\\d{4} \\d{2}:\\d{2}:\\d{2}"));
    }

    @Test
    public void testConvertDateFormat_DateToString_CustomPattern() {
        // Test with custom pattern
        Date testDate = new Date(1703505600000L);
        String toPattern = "EEE, MMM dd, yyyy";
        
        String result = DateUtils.convertDateFormat(toPattern, testDate);
        
        // Check that it contains expected components
        assertTrue(result.contains(","));
        assertTrue(result.contains("2023"));
    }

    @Test
    public void testConvertDateFormat_DateToString_YearMonthDay() {
        // Test specific date conversion
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {
            Date testDate = sdf.parse("2023-06-15 10:30:45");
            String toPattern = "MM-dd-yyyy";
            
            String result = DateUtils.convertDateFormat(toPattern, testDate);
            
            assertEquals("06-15-2023", result);
        } catch (Exception e) {
            fail("Test setup failed: " + e.getMessage());
        }
    }

    @Test
    public void testConvertDateFormat_StringToString_EdgeCases() {
        // Test leap year date
        String fromPattern = "yyyy-MM-dd";
        String toPattern = "dd/MM/yyyy";
        String dateStr = "2024-02-29"; // Leap year
        
        String result = DateUtils.convertDateFormat(fromPattern, toPattern, dateStr);
        
        assertEquals("29/02/2024", result);
    }

    @Test
    public void testConvertDateFormat_StringToString_MonthNames() {
        // Test with month names
        String fromPattern = "MMM dd, yyyy";
        String toPattern = "yyyy-MM-dd";
        String dateStr = "Jan 01, 2023";
        
        String result = DateUtils.convertDateFormat(fromPattern, toPattern, dateStr);
        
        assertEquals("2023-01-01", result);
    }

    @Test(expected = RuntimeException.class)
    public void testConvertDateFormat_StringToString_NullDateString() {
        // Test with null date string
        String fromPattern = "yyyy-MM-dd";
        String toPattern = "dd/MM/yyyy";
        
        DateUtils.convertDateFormat(fromPattern, toPattern, null);
    }

    @Test(expected = NullPointerException.class)
    public void testConvertDateFormat_StringToString_NullFromPattern() {
        // Test with null from pattern
        DateUtils.convertDateFormat(null, "dd/MM/yyyy", "2023-12-25");
    }

    @Test(expected = NullPointerException.class)
    public void testConvertDateFormat_StringToString_NullToPattern() {
        // Test with null to pattern
        DateUtils.convertDateFormat("yyyy-MM-dd", null, "2023-12-25");
    }

    @Test(expected = NullPointerException.class)
    public void testConvertDateFormat_DateToString_NullDate() {
        // Test behavior with null date
        DateUtils.convertDateFormat("yyyy-MM-dd", null);
    }

    @Test(expected = NullPointerException.class)
    public void testConvertDateFormat_DateToString_NullPattern() {
        // Test behavior with null pattern
        Date testDate = new Date();
        DateUtils.convertDateFormat(null, testDate);
    }

    @Test(expected = RuntimeException.class)
    public void testConvertDateFormat_StringToString_EmptyDateString() {
        // Test with empty date string
        DateUtils.convertDateFormat("yyyy-MM-dd", "dd/MM/yyyy", "");
    }

    @Test(expected = RuntimeException.class)
    public void testConvertDateFormat_StringToString_EmptyFromPattern() {
        // Test with empty from pattern
        DateUtils.convertDateFormat("", "dd/MM/yyyy", "2023-12-25");
    }

    @Test
    public void testConvertDateFormat_StringToString_EmptyToPattern() {
        // Test with empty to pattern - SimpleDateFormat accepts empty pattern
        String result = DateUtils.convertDateFormat("yyyy-MM-dd", "", "2023-12-25");
        assertNotNull(result);
    }

    @Test
    public void testConvertDateFormat_DateToString_EmptyPattern() {
        // Test with empty pattern for Date conversion - SimpleDateFormat accepts empty pattern
        Date testDate = new Date();
        String result = DateUtils.convertDateFormat("", testDate);
        assertNotNull(result);
    }

    @Test
    public void testConvertDateFormat_StringToString_ComplexFormat() {
        // Test with complex date format including day of week
        String fromPattern = "EEEE, MMMM dd, yyyy";
        String toPattern = "yyyy-MM-dd";
        String dateStr = "Monday, January 01, 2024";
        
        String result = DateUtils.convertDateFormat(fromPattern, toPattern, dateStr);
        
        assertEquals("2024-01-01", result);
    }

    @Test
    public void testConvertDateFormat_StringToString_TimeZoneHandling() {
        // Test time format conversion
        String fromPattern = "yyyy-MM-dd'T'HH:mm:ss";
        String toPattern = "dd/MM/yyyy HH:mm";
        String dateStr = "2023-12-25T15:30:00";
        
        String result = DateUtils.convertDateFormat(fromPattern, toPattern, dateStr);
        
        assertEquals("25/12/2023 15:30", result);
    }

    @Test
    public void testConvertDateFormat_StringToString_ShortYear() {
        // Test with 2-digit year
        String fromPattern = "MM/dd/yy";
        String toPattern = "yyyy-MM-dd";
        String dateStr = "12/25/23";
        
        String result = DateUtils.convertDateFormat(fromPattern, toPattern, dateStr);
        
        assertEquals("2023-12-25", result);
    }

    @Test
    public void testConvertDateFormat_DateToString_MillisecondPrecision() {
        // Test with millisecond precision
        Date testDate = new Date(1703505661123L); // Specific timestamp
        String toPattern = "yyyy-MM-dd HH:mm:ss.SSS";
        
        String result = DateUtils.convertDateFormat(toPattern, testDate);
        
        // Check that it contains milliseconds (last 3 digits)
        assertTrue(result.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3}"));
        assertTrue(result.endsWith("123"));
    }

    @Test
    public void testConvertDateFormat_StringToString_InvalidDateValue() {
        // Test with invalid date values - SimpleDateFormat is lenient by default
        String fromPattern = "yyyy-MM-dd";
        String toPattern = "dd/MM/yyyy";
        String dateStr = "2023-02-30"; // Invalid date but SimpleDateFormat adjusts it
        
        String result = DateUtils.convertDateFormat(fromPattern, toPattern, dateStr);
        assertNotNull(result); // SimpleDateFormat adjusts 2023-02-30 to 2023-03-02
    }

    @Test
    public void testConvertDateFormat_StringToString_InvalidTimeValue() {
        // Test with invalid time values - SimpleDateFormat is lenient
        String fromPattern = "yyyy-MM-dd HH:mm:ss";
        String toPattern = "dd/MM/yyyy";
        String dateStr = "2023-12-25 25:61:61"; // Invalid time but SimpleDateFormat adjusts it
        
        String result = DateUtils.convertDateFormat(fromPattern, toPattern, dateStr);
        assertNotNull(result); // SimpleDateFormat adjusts the time
    }
}