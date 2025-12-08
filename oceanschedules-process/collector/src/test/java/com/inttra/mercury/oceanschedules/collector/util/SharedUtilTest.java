package com.inttra.mercury.oceanschedules.collector.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SharedUtilTest {

    @Test
    void testJoinWithSlash_WhenSourceEndsWithSlash() {
        String source = "https://example.com/";
        String appendedValue = "api";
        
        String result = SharedUtil.joinWithSlash(source, appendedValue);
        
        assertEquals("https://example.com/api", result);
    }

    @Test
    void testJoinWithSlash_WhenSourceDoesNotEndWithSlash() {
        String source = "https://example.com";
        String appendedValue = "api";
        
        String result = SharedUtil.joinWithSlash(source, appendedValue);
        
        assertEquals("https://example.com/api", result);
    }

    @Test
    void testJoinWithSlash_WithEmptyAppendedValue() {
        String source = "https://example.com";
        String appendedValue = "";
        
        String result = SharedUtil.joinWithSlash(source, appendedValue);
        
        assertEquals("https://example.com/", result);
    }

    @Test
    void testGetValueFromMap_WhenKeyExists() {
        Map<String, Object> map = new HashMap<>();
        map.put("key1", "value1");
        map.put("key2", 123);
        
        String stringValue = SharedUtil.getValueFromMap("key1", map);
        Integer intValue = SharedUtil.getValueFromMap("key2", map);
        
        assertEquals("value1", stringValue);
        assertEquals(123, intValue);
    }

    @Test
    void testGetValueFromMap_WhenKeyDoesNotExist() {
        Map<String, Object> map = new HashMap<>();
        map.put("key1", "value1");
        
        String result = SharedUtil.getValueFromMap("nonexistent", map);
        
        assertNull(result);
    }

    @Test
    void testParseDate_WithValidDate() {
        String dateType = "test date";
        String dateValue = "2023-12-08T10:30:00";
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        
        LocalDateTime result = SharedUtil.parseDate(dateType, dateValue, formatter);
        
        assertNotNull(result);
        assertEquals(2023, result.getYear());
        assertEquals(12, result.getMonthValue());
        assertEquals(8, result.getDayOfMonth());
        assertEquals(10, result.getHour());
        assertEquals(30, result.getMinute());
    }

    @Test
    void testParseDate_WithNullDateValue() {
        String dateType = "test date";
        String dateValue = null;
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        
        LocalDateTime result = SharedUtil.parseDate(dateType, dateValue, formatter);
        
        assertNull(result);
    }

    @Test
    void testParseDate_WithEmptyDateValue() {
        String dateType = "test date";
        String dateValue = "";
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        
        LocalDateTime result = SharedUtil.parseDate(dateType, dateValue, formatter);
        
        assertNull(result);
    }

    @Test
    void testParseDate_WithInvalidDateFormat() {
        String dateType = "test date";
        String dateValue = "invalid-date-format";
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        
        LocalDateTime result = SharedUtil.parseDate(dateType, dateValue, formatter);
        
        assertNull(result);
    }

    @Test
    void testParseDate_WithCustomFormatter() {
        String dateType = "schedule date";
        String dateValue = "2023-12-08T00:00:00";
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        
        LocalDateTime result = SharedUtil.parseDate(dateType, dateValue, formatter);
        
        assertNotNull(result);
        assertEquals(2023, result.getYear());
        assertEquals(12, result.getMonthValue());
        assertEquals(8, result.getDayOfMonth());
    }

    @Test
    void testDurationInDays_WithValidDates() {
        LocalDateTime startDate = LocalDateTime.of(2023, 12, 1, 10, 0);
        LocalDateTime endDate = LocalDateTime.of(2023, 12, 5, 15, 30);
        
        int result = SharedUtil.durationInDays(startDate, endDate);
        
        assertEquals(5, result);
    }

    @Test
    void testDurationInDays_WithSameDate() {
        LocalDateTime startDate = LocalDateTime.of(2023, 12, 1, 10, 0);
        LocalDateTime endDate = LocalDateTime.of(2023, 12, 1, 15, 30);
        
        int result = SharedUtil.durationInDays(startDate, endDate);
        
        assertEquals(1, result);
    }

    @Test
    void testDurationInDays_WithNullStartDate() {
        LocalDateTime startDate = null;
        LocalDateTime endDate = LocalDateTime.of(2023, 12, 5, 15, 30);
        
        int result = SharedUtil.durationInDays(startDate, endDate);
        
        assertEquals(0, result);
    }

    @Test
    void testDurationInDays_WithNullEndDate() {
        LocalDateTime startDate = LocalDateTime.of(2023, 12, 1, 10, 0);
        LocalDateTime endDate = null;
        
        int result = SharedUtil.durationInDays(startDate, endDate);
        
        assertEquals(0, result);
    }

    @Test
    void testDurationInDays_WithBothDatesNull() {
        LocalDateTime startDate = null;
        LocalDateTime endDate = null;
        
        int result = SharedUtil.durationInDays(startDate, endDate);
        
        assertEquals(0, result);
    }

    @Test
    void testDurationInDays_WithDateRangeAcrossMonths() {
        LocalDateTime startDate = LocalDateTime.of(2023, 11, 28, 0, 0);
        LocalDateTime endDate = LocalDateTime.of(2023, 12, 3, 0, 0);
        
        int result = SharedUtil.durationInDays(startDate, endDate);
        
        assertEquals(6, result);
    }

    @Test
    void testStringToInteger_WithValidInteger() {
        String intValue = "123";
        
        Integer result = SharedUtil.stringToInteger(intValue);
        
        assertNotNull(result);
        assertEquals(123, result);
    }

    @Test
    void testStringToInteger_WithNegativeInteger() {
        String intValue = "-456";
        
        Integer result = SharedUtil.stringToInteger(intValue);
        
        assertNotNull(result);
        assertEquals(-456, result);
    }

    @Test
    void testStringToInteger_WithZero() {
        String intValue = "0";
        
        Integer result = SharedUtil.stringToInteger(intValue);
        
        assertNotNull(result);
        assertEquals(0, result);
    }

    @Test
    void testStringToInteger_WithNullValue() {
        String intValue = null;
        
        Integer result = SharedUtil.stringToInteger(intValue);
        
        assertNull(result);
    }

    @Test
    void testStringToInteger_WithEmptyString() {
        String intValue = "";
        
        Integer result = SharedUtil.stringToInteger(intValue);
        
        assertNull(result);
    }

    @Test
    void testStringToInteger_WithInvalidFormat() {
        String intValue = "not-a-number";
        
        Integer result = SharedUtil.stringToInteger(intValue);
        
        assertNull(result);
    }

    @Test
    void testStringToInteger_WithDecimalValue() {
        String intValue = "123.45";
        
        Integer result = SharedUtil.stringToInteger(intValue);
        
        assertNull(result);
    }

    @Test
    void testConstants() {
        assertEquals("EDI", SharedUtil.EDI);
        assertEquals("API", SharedUtil.API);
        assertEquals("Liner", SharedUtil.LINER);
        assertEquals("Barge", SharedUtil.BARGE);
        assertEquals("Railroad", SharedUtil.RAILROAD);
        assertEquals("Feeder", SharedUtil.FEEDER);
        assertEquals("Truck", SharedUtil.TRUCK);
        assertEquals("TERMINAL", SharedUtil.TERMINAL);
        assertEquals("yyyy-MM-dd", SharedUtil.SCHEDULE_REQUEST_DATE_PATTERN);
        assertEquals("/", SharedUtil.SLASH);
        assertNotNull(SharedUtil.SCHEDULE_REQUEST_DATE_FORMATTER);
    }
}
