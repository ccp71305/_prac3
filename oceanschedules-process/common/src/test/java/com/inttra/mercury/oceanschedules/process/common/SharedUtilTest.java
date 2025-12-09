package com.inttra.mercury.oceanschedules.process.common;

import org.junit.Test;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SharedUtilTest {

    @Test
    public void testJoinWithSlash_WhenSourceEndsWithSlash() {
        String source = "path/to/";
        String appendedValue = "resource";
        
        String result = SharedUtil.joinWithSlash(source, appendedValue);
        
        assertEquals("path/to/resource", result);
    }

    @Test
    public void testJoinWithSlash_WhenSourceDoesNotEndWithSlash() {
        String source = "path/to";
        String appendedValue = "resource";
        
        String result = SharedUtil.joinWithSlash(source, appendedValue);
        
        assertEquals("path/to/resource", result);
    }

    @Test
    public void testJoinWithSlash_WithEmptyAppendedValue() {
        String source = "path/to";
        String appendedValue = "";
        
        String result = SharedUtil.joinWithSlash(source, appendedValue);
        
        assertEquals("path/to/", result);
    }

    @Test
    public void testGetValueFromMap_WhenKeyExists() {
        Map<String, Object> map = new HashMap<>();
        map.put("testKey", "testValue");
        
        String result = SharedUtil.getValueFromMap("testKey", map);
        
        assertEquals("testValue", result);
    }

    @Test
    public void testGetValueFromMap_WhenKeyDoesNotExist() {
        Map<String, Object> map = new HashMap<>();
        map.put("testKey", "testValue");
        
        String result = SharedUtil.getValueFromMap("nonExistentKey", map);
        
        assertNull(result);
    }

    @Test
    public void testGetValueFromMap_WithIntegerValue() {
        Map<String, Object> map = new HashMap<>();
        map.put("count", 42);
        
        Integer result = SharedUtil.getValueFromMap("count", map);
        
        assertEquals(Integer.valueOf(42), result);
    }

    @Test
    public void testParseDate_WithValidDate() {
        String dateType = "createdDate";
        String dateValue = "2024-01-15 10:30:45";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(SharedUtil.OS_PRO_CREATED_DATE_FORMAT);
        
        LocalDateTime result = SharedUtil.parseDate(dateType, dateValue, formatter);
        
        assertNotNull(result);
        assertEquals(2024, result.getYear());
        assertEquals(1, result.getMonthValue());
        assertEquals(15, result.getDayOfMonth());
        assertEquals(10, result.getHour());
        assertEquals(30, result.getMinute());
        assertEquals(45, result.getSecond());
    }

    @Test
    public void testParseDate_WithNullDateValue() {
        String dateType = "createdDate";
        String dateValue = null;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(SharedUtil.OS_PRO_CREATED_DATE_FORMAT);
        
        LocalDateTime result = SharedUtil.parseDate(dateType, dateValue, formatter);
        
        assertNull(result);
    }

    @Test
    public void testParseDate_WithEmptyDateValue() {
        String dateType = "createdDate";
        String dateValue = "";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(SharedUtil.OS_PRO_CREATED_DATE_FORMAT);
        
        LocalDateTime result = SharedUtil.parseDate(dateType, dateValue, formatter);
        
        assertNull(result);
    }

    @Test
    public void testParseDate_WithInvalidDateFormat() {
        String dateType = "createdDate";
        String dateValue = "invalid-date";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(SharedUtil.OS_PRO_CREATED_DATE_FORMAT);
        
        LocalDateTime result = SharedUtil.parseDate(dateType, dateValue, formatter);
        
        assertNull(result);
    }

    @Test
    public void testDurationInDays_WithValidDates() {
        LocalDateTime startDate = LocalDateTime.of(2024, 1, 10, 10, 0);
        LocalDateTime endDate = LocalDateTime.of(2024, 1, 15, 14, 30);
        
        int result = SharedUtil.durationInDays(startDate, endDate);
        
        assertEquals(6, result); // 15 - 10 + 1 = 6 days
    }

    @Test
    public void testDurationInDays_WithSameDate() {
        LocalDateTime startDate = LocalDateTime.of(2024, 1, 10, 10, 0);
        LocalDateTime endDate = LocalDateTime.of(2024, 1, 10, 14, 30);
        
        int result = SharedUtil.durationInDays(startDate, endDate);
        
        assertEquals(1, result); // Same day = 1 day
    }

    @Test
    public void testDurationInDays_WithNullStartDate() {
        LocalDateTime startDate = null;
        LocalDateTime endDate = LocalDateTime.of(2024, 1, 15, 14, 30);
        
        int result = SharedUtil.durationInDays(startDate, endDate);
        
        assertEquals(0, result);
    }

    @Test
    public void testDurationInDays_WithNullEndDate() {
        LocalDateTime startDate = LocalDateTime.of(2024, 1, 10, 10, 0);
        LocalDateTime endDate = null;
        
        int result = SharedUtil.durationInDays(startDate, endDate);
        
        assertEquals(0, result);
    }

    @Test
    public void testDurationInDays_WithBothDatesNull() {
        LocalDateTime startDate = null;
        LocalDateTime endDate = null;
        
        int result = SharedUtil.durationInDays(startDate, endDate);
        
        assertEquals(0, result);
    }

    @Test
    public void testDurationInDays_WithDifferentTimes() {
        LocalDateTime startDate = LocalDateTime.of(2024, 1, 10, 23, 59);
        LocalDateTime endDate = LocalDateTime.of(2024, 1, 11, 0, 1);
        
        int result = SharedUtil.durationInDays(startDate, endDate);
        
        assertEquals(2, result); // Time doesn't matter, only date
    }

    @Test
    public void testStringToInteger_WithValidInteger() {
        String intValue = "42";
        
        Integer result = SharedUtil.stringToInteger(intValue);
        
        assertEquals(Integer.valueOf(42), result);
    }

    @Test
    public void testStringToInteger_WithNegativeInteger() {
        String intValue = "-100";
        
        Integer result = SharedUtil.stringToInteger(intValue);
        
        assertEquals(Integer.valueOf(-100), result);
    }

    @Test
    public void testStringToInteger_WithZero() {
        String intValue = "0";
        
        Integer result = SharedUtil.stringToInteger(intValue);
        
        assertEquals(Integer.valueOf(0), result);
    }

    @Test
    public void testStringToInteger_WithNullValue() {
        String intValue = null;
        
        Integer result = SharedUtil.stringToInteger(intValue);
        
        assertNull(result);
    }

    @Test
    public void testStringToInteger_WithEmptyString() {
        String intValue = "";
        
        Integer result = SharedUtil.stringToInteger(intValue);
        
        assertNull(result);
    }

    @Test
    public void testStringToInteger_WithInvalidString() {
        String intValue = "not-a-number";
        
        Integer result = SharedUtil.stringToInteger(intValue);
        
        assertNull(result);
    }

    @Test
    public void testStringToInteger_WithDecimalNumber() {
        String intValue = "42.5";
        
        Integer result = SharedUtil.stringToInteger(intValue);
        
        assertNull(result);
    }

    @Test
    public void testIsLloydsCodeValid_WithValidCode() {
        // Valid Lloyd's code: sum of (digit * position) mod 10 = check digit
        // Example: 1234560 where checksum = (1*7 + 2*6 + 3*5 + 4*4 + 5*3 + 6*2) % 10 = 0
        // Calculation: 7 + 12 + 15 + 16 + 15 + 12 = 77 % 10 = 7, so last digit should be 7
        String lloydsCode = "1234567";
        
        Boolean result = SharedUtil.isLloydsCodeValid(lloydsCode);
        
        assertTrue(result);
    }

    @Test
    public void testIsLloydsCodeValid_WithAnotherValidCode() {
        // Valid Lloyd's code: 9074729
        // Check: (9*7 + 0*6 + 7*5 + 4*4 + 7*3 + 2*2) % 10 = (63 + 0 + 35 + 16 + 21 + 4) % 10 = 139 % 10 = 9
        String lloydsCode = "9074729";
        
        Boolean result = SharedUtil.isLloydsCodeValid(lloydsCode);
        
        assertTrue(result);
    }

    @Test
    public void testIsLloydsCodeValid_WithInvalidChecksum() {
        // 1234560 has invalid checksum (should be 7, not 0)
        String lloydsCode = "1234560";
        
        Boolean result = SharedUtil.isLloydsCodeValid(lloydsCode);
        
        assertFalse(result);
    }

    @Test
    public void testIsLloydsCodeValid_WithDefaultLloydsNumber() {
        String lloydsCode = SharedUtil.DEFAULT_LLOYDS_NUMBER;
        
        Boolean result = SharedUtil.isLloydsCodeValid(lloydsCode);
        
        assertFalse(result);
    }

    @Test
    public void testIsLloydsCodeValid_WithNullCode() {
        String lloydsCode = null;
        
        Boolean result = SharedUtil.isLloydsCodeValid(lloydsCode);
        
        assertFalse(result);
    }

    @Test
    public void testIsLloydsCodeValid_WithShortCode() {
        String lloydsCode = "123456"; // Too short
        
        Boolean result = SharedUtil.isLloydsCodeValid(lloydsCode);
        
        assertFalse(result);
    }

    @Test
    public void testIsLloydsCodeValid_WithLongCode() {
        String lloydsCode = "12345678"; // Too long
        
        Boolean result = SharedUtil.isLloydsCodeValid(lloydsCode);
        
        assertFalse(result);
    }

    @Test
    public void testIsLloydsCodeValid_WithNonNumericCharacters() {
        String lloydsCode = "123A567";
        
        Boolean result = SharedUtil.isLloydsCodeValid(lloydsCode);
        
        assertFalse(result);
    }

    @Test
    public void testIsLloydsCodeValid_WithAllZeros() {
        String lloydsCode = "0000000";
        
        Boolean result = SharedUtil.isLloydsCodeValid(lloydsCode);
        
        assertFalse(result); // Sum would be 0, which fails validation
    }

    @Test
    public void testIsLloydsCodeValid_WithSpaces() {
        String lloydsCode = "123 456";
        
        Boolean result = SharedUtil.isLloydsCodeValid(lloydsCode);
        
        assertFalse(result);
    }

    @Test
    public void testConstants() {
        // Test that constants are properly defined
        assertEquals("pre-fetch", SharedUtil.PRE_FETCH_INDEX_PREFIX);
        assertEquals(7, SharedUtil.LLOYDS_CHARACTER_LIMIT);
        assertEquals(6, SharedUtil.LLOYDS_CHARACTER_LIMIT_INDEX);
        assertEquals("9999999", SharedUtil.DEFAULT_LLOYDS_NUMBER);
        assertEquals("yyyy-MM-dd HH:mm:ss", SharedUtil.OS_PRO_CREATED_DATE_FORMAT);
        assertEquals("EDI", SharedUtil.EDI);
        assertEquals("API", SharedUtil.API);
        assertEquals("Liner", SharedUtil.LINER);
        assertEquals("Barge", SharedUtil.BARGE);
        assertEquals("Railroad", SharedUtil.RAILROAD);
        assertEquals("Feeder", SharedUtil.FEEDER);
        assertEquals("Truck", SharedUtil.TRUCK);
        assertEquals("TERMINAL", SharedUtil.TERMINAL);
        assertEquals("unspecified", SharedUtil.UNSPECIFIED);
        assertEquals("direct", SharedUtil.DIRECT);
        assertEquals("transshipment", SharedUtil.TRANSSHIPMENT);
        assertEquals("yyyy-MM-dd", SharedUtil.SCHEDULE_REQUEST_DATE_PATTERN);
        assertNotNull(SharedUtil.SCHEDULE_REQUEST_DATE_FORMATTER);
        assertEquals("/", SharedUtil.SLASH);
        assertEquals("pastRange", SharedUtil.PAST_RANGE);
        assertEquals("futureRange", SharedUtil.FUTURE_RANGE);
        assertEquals("Mainline", SharedUtil.MAINLINE);
    }
}
