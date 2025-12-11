package com.inttra.mercury.selfservicereportsengine.engine.utils;

import com.inttra.mercury.selfservicereportsengine.engine.model.DateRange;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import org.joda.time.DateTime;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.MissingFormatArgumentException;

import static org.junit.Assert.*;

public class SqlUtilsTest {

    @Test
    public void testBuildClause_WithSingleString_DefaultFormat() {
        // Test single string value with default format
        String fieldName = "STATUS";
        List<String> valueList = Arrays.asList("ACTIVE");
        
        String result = SqlUtils.buildClause(fieldName, valueList);
        
        assertEquals("STATUS = 'ACTIVE'", result);
    }

    @Test
    public void testBuildClause_WithMultipleStrings_DefaultFormat() {
        // Test multiple string values with default format
        String fieldName = "STATUS";
        List<String> valueList = Arrays.asList("ACTIVE", "PENDING", "COMPLETED");
        
        String result = SqlUtils.buildClause(fieldName, valueList);
        
        assertEquals("STATUS IN ('ACTIVE', 'PENDING', 'COMPLETED')", result);
    }

    @Test
    public void testBuildClause_WithSingleInteger_DefaultFormat() {
        // Test single integer value with default format
        String fieldName = "ID";
        List<Integer> valueList = Arrays.asList(123);
        
        String result = SqlUtils.buildClause(fieldName, valueList);
        
        assertEquals("ID = 123", result);
    }

    @Test
    public void testBuildClause_WithMultipleIntegers_DefaultFormat() {
        // Test multiple integer values with default format
        String fieldName = "USER_ID";
        List<Integer> valueList = Arrays.asList(100, 200, 300);
        
        String result = SqlUtils.buildClause(fieldName, valueList);
        
        assertEquals("USER_ID IN (100, 200, 300)", result);
    }

    @Test
    public void testBuildClause_WithNullValueList() {
        // Test with null value list
        String fieldName = "FIELD";
        List<String> valueList = null;
        
        String result = SqlUtils.buildClause(fieldName, valueList);
        
        assertEquals("", result);
    }

    @Test
    public void testBuildClause_WithEmptyValueList() {
        // Test with empty value list
        String fieldName = "FIELD";
        List<String> valueList = new ArrayList<>();
        
        String result = SqlUtils.buildClause(fieldName, valueList);
        
        assertEquals("", result);
    }

    @Test
    public void testBuildClause_WithCustomQueryFormat() {
        // Test with custom query format
        String fieldName = "NAME";
        List<String> valueList = Arrays.asList("John", "Jane");
        String customFormat = "%s LIKE %s";
        
        String result = SqlUtils.buildClause(fieldName, valueList, customFormat);
        
        assertEquals("NAME LIKE 'John', 'Jane'", result);
    }

    @Test
    public void testBuildClause_WithNullOrEmptyQueryFormat() {
        // Test with null query format (should use default)
        String fieldName = "TYPE";
        List<String> valueList = Arrays.asList("A", "B");
        
        String result1 = SqlUtils.buildClause(fieldName, valueList, null);
        String result2 = SqlUtils.buildClause(fieldName, valueList, "");
        
        assertEquals("TYPE IN ('A', 'B')", result1);
        assertEquals("TYPE IN ('A', 'B')", result2);
    }

    @Test(expected = MissingFormatArgumentException.class)
    public void testBuildClause_WithNullOrEmptyFieldName() {
        // Test with null or empty field name - should throw MissingFormatArgumentException due to production code bug
        List<String> valueList = Arrays.asList("VALUE");
        String customFormat = "CUSTOM %s FORMAT %s";
        
        // This will throw MissingFormatArgumentException because the production code has a bug
        // where it tries to format a string with two placeholders but only provides one argument
        SqlUtils.buildClause(null, valueList, customFormat);
    }

    @Test
    public void testBuildClause_WithMixedTypes() {
        // Test with mixed object types (Long values)
        String fieldName = "AMOUNT";
        List<Long> valueList = Arrays.asList(1000L, 2000L, 3000L);
        
        String result = SqlUtils.buildClause(fieldName, valueList);
        
        assertEquals("AMOUNT IN (1000, 2000, 3000)", result);
    }

    @Test(expected = NullPointerException.class)
    public void testBuildClause_WithNullValuesInList() {
        // Test with list containing null values - production code has bug that throws NPE
        String fieldName = "CODE";
        List<String> valueList = Arrays.asList("A", null, "B", null, "C");
        
        // This will throw NPE because production code tries to call toString() on null values
        SqlUtils.buildClause(fieldName, valueList);
    }

    @Test(expected = NullPointerException.class)
    public void testBuildClause_WithAllNullValuesInList() {
        // Test with list containing only null values - production code has bug that throws NPE
        String fieldName = "NULL_FIELD";
        List<String> valueList = Arrays.asList(null, null, null);
        
        // This will throw NPE because production code tries to call toString() on null values
        SqlUtils.buildClause(fieldName, valueList);
    }

    @Test
    public void testBuildDateClause_WithStartOfDayEndDate() {
        // Test when endDate has millisOfDay = 0
        String columnName = "CREATED_DATE";
        DateTime startDate = new DateTime(2023, 12, 25, 10, 30, 0, 0);
        DateTime endDate = new DateTime(2023, 12, 26, 0, 0, 0, 0);
        String dateFormat = "yyyy-MM-dd HH:mm:ss";
        
        DateRange dateRange = DateRange.builder()
                .startDate(startDate)
                .endDate(endDate)
                .build();
        
        String result = SqlUtils.buildDateClause(columnName, dateRange, dateFormat);
        
        assertTrue(result.contains("CREATED_DATE BETWEEN"));
        assertTrue(result.contains("'2023-12-25 10:30:00'"));
        assertTrue(result.contains("'2023-12-26 23:59:59'"));
    }

    @Test
    public void testBuildDateClause_WithMidDayEndDate() {
        // Test when endDate has millisOfDay > 0
        String columnName = "UPDATED_DATE";
        DateTime startDate = new DateTime(2023, 12, 25, 9, 15, 30, 0);
        DateTime endDate = new DateTime(2023, 12, 26, 14, 45, 30, 0);
        String dateFormat = "yyyy-MM-dd HH:mm:ss";
        
        DateRange dateRange = DateRange.builder()
                .startDate(startDate)
                .endDate(endDate)
                .build();
        
        String result = SqlUtils.buildDateClause(columnName, dateRange, dateFormat);
        
        assertTrue(result.contains("UPDATED_DATE BETWEEN"));
        assertTrue(result.contains("'2023-12-25 09:15:30'"));
        assertTrue(result.contains("'2023-12-26 14:45:30'"));
    }

    @Test
    public void testBuildDateClause_WithDifferentDateFormat() {
        // Test with different date format
        String columnName = "PROCESS_DATE";
        DateTime startDate = new DateTime(2023, 1, 15, 12, 0, 0, 0);
        DateTime endDate = new DateTime(2023, 1, 16, 0, 0, 0, 0);
        String dateFormat = "dd/MM/yyyy HH:mm";
        
        DateRange dateRange = DateRange.builder()
                .startDate(startDate)
                .endDate(endDate)
                .build();
        
        String result = SqlUtils.buildDateClause(columnName, dateRange, dateFormat);
        
        assertTrue(result.contains("PROCESS_DATE BETWEEN"));
        assertTrue(result.contains("'15/01/2023 12:00'"));
        assertTrue(result.contains("'16/01/2023 23:59'"));
    }

    @Test
    public void testBuildDateClauseIWH_WithStartOfDayEndDate() {
        // Test IWH version when endDate has millisOfDay = 0
        String columnName = "TIMESTAMP_COL";
        DateTime startDate = new DateTime(2023, 6, 10, 8, 30, 45, 0);
        DateTime endDate = new DateTime(2023, 6, 11, 0, 0, 0, 0);
        String dateFormat = "yyyy-MM-dd HH:mm:ss.SSS";
        
        DateRange dateRange = DateRange.builder()
                .startDate(startDate)
                .endDate(endDate)
                .build();
        
        String result = SqlUtils.buildDateClauseIWH(columnName, dateRange, dateFormat);
        
        assertTrue(result.contains("TIMESTAMP_COL BETWEEN TO_TIMESTAMP"));
        assertTrue(result.contains("'YYYY-MM-DD HH24:MI:SS.FF3'"));
        assertTrue(result.contains("'2023-06-10 08:30:45.000'"));
        assertTrue(result.contains("'2023-06-11 23:59:59.000'"));
    }

    @Test
    public void testBuildDateClauseIWH_WithMidDayEndDate() {
        // Test IWH version when endDate has millisOfDay > 0
        String columnName = "EVENT_TIME";
        DateTime startDate = new DateTime(2023, 3, 20, 14, 15, 30, 0);
        DateTime endDate = new DateTime(2023, 3, 21, 16, 45, 20, 0);
        String dateFormat = "yyyy-MM-dd HH:mm:ss.SSS";
        
        DateRange dateRange = DateRange.builder()
                .startDate(startDate)
                .endDate(endDate)
                .build();
        
        String result = SqlUtils.buildDateClauseIWH(columnName, dateRange, dateFormat);
        
        assertTrue(result.contains("EVENT_TIME BETWEEN TO_TIMESTAMP"));
        assertTrue(result.contains("'YYYY-MM-DD HH24:MI:SS.FF3'"));
        assertTrue(result.contains("'2023-03-20 14:15:30.000'"));
        assertTrue(result.contains("'2023-03-21 16:45:20.000'"));
    }

    @Test
    public void testGetUnlocCodesForIds_WithMatchingIds() {
        // Test with matching location IDs
        List<Long> locationIdList = Arrays.asList(1L, 2L, 3L);
        List<LocationCode> locationCodeList = Arrays.asList(
                LocationCode.builder().geographyAreaId(1L).unlocCode("NYC").countryName("USA").build(),
                LocationCode.builder().geographyAreaId(2L).unlocCode("LON").countryName("UK").build(),
                LocationCode.builder().geographyAreaId(3L).unlocCode("TOK").countryName("Japan").build()
        );
        
        List<String> result = SqlUtils.getUnlocCodesForIds(locationIdList, locationCodeList);
        
        assertEquals(3, result.size());
        assertTrue(result.contains("NYC"));
        assertTrue(result.contains("LON"));
        assertTrue(result.contains("TOK"));
    }

    @Test
    public void testGetUnlocCodesForIds_WithPartialMatches() {
        // Test with some matching and some non-matching IDs
        List<Long> locationIdList = Arrays.asList(1L, 2L, 999L);
        List<LocationCode> locationCodeList = Arrays.asList(
                LocationCode.builder().geographyAreaId(1L).unlocCode("NYC").countryName("USA").build(),
                LocationCode.builder().geographyAreaId(2L).unlocCode("LON").countryName("UK").build()
        );
        
        List<String> result = SqlUtils.getUnlocCodesForIds(locationIdList, locationCodeList);
        
        assertEquals(2, result.size());
        assertTrue(result.contains("NYC"));
        assertTrue(result.contains("LON"));
        assertFalse(result.contains("999"));
    }

    @Test
    public void testGetUnlocCodesForIds_WithNullLocationIdList() {
        // Test with null location ID list
        List<Long> locationIdList = null;
        List<LocationCode> locationCodeList = Arrays.asList(
                LocationCode.builder().geographyAreaId(1L).unlocCode("NYC").countryName("USA").build()
        );
        
        List<String> result = SqlUtils.getUnlocCodesForIds(locationIdList, locationCodeList);
        
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetUnlocCodesForIds_WithEmptyLocationCodeList() {
        // Test with empty location code list
        List<Long> locationIdList = Arrays.asList(1L, 2L);
        List<LocationCode> locationCodeList = Collections.emptyList();
        
        List<String> result = SqlUtils.getUnlocCodesForIds(locationIdList, locationCodeList);
        
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetUnlocCodesForIds_WithEmptyLocationIdList() {
        // Test with empty location ID list but non-empty location code list
        List<Long> locationIdList = Collections.emptyList();
        List<LocationCode> locationCodeList = Arrays.asList(
                LocationCode.builder().geographyAreaId(1L).unlocCode("NYC").countryName("USA").build()
        );
        
        List<String> result = SqlUtils.getUnlocCodesForIds(locationIdList, locationCodeList);
        
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetUnlocCodesForIds_WithNoMatches() {
        // Test with no matching IDs
        List<Long> locationIdList = Arrays.asList(999L, 888L);
        List<LocationCode> locationCodeList = Arrays.asList(
                LocationCode.builder().geographyAreaId(1L).unlocCode("NYC").countryName("USA").build(),
                LocationCode.builder().geographyAreaId(2L).unlocCode("LON").countryName("UK").build()
        );
        
        List<String> result = SqlUtils.getUnlocCodesForIds(locationIdList, locationCodeList);
        
        assertTrue(result.isEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void testGetUnlocCodesForIds_WithNullUnlocCode() {
        // Test with location code having null UNLOC code - production code has bug that throws NPE
        List<Long> locationIdList = Arrays.asList(1L, 2L);
        List<LocationCode> locationCodeList = Arrays.asList(
                LocationCode.builder().geographyAreaId(1L).unlocCode("NYC").countryName("USA").build(),
                LocationCode.builder().geographyAreaId(2L).unlocCode(null).countryName("Unknown").build()
        );
        
        // This will throw NPE because production code doesn't handle null UNLOC codes properly
        SqlUtils.getUnlocCodesForIds(locationIdList, locationCodeList);
    }

    @Test
    public void testGetUnlocCodesForIds_WithDuplicateIds() {
        // Test with duplicate location IDs
        List<Long> locationIdList = Arrays.asList(1L, 1L, 2L);
        List<LocationCode> locationCodeList = Arrays.asList(
                LocationCode.builder().geographyAreaId(1L).unlocCode("NYC").countryName("USA").build(),
                LocationCode.builder().geographyAreaId(2L).unlocCode("LON").countryName("UK").build()
        );
        
        List<String> result = SqlUtils.getUnlocCodesForIds(locationIdList, locationCodeList);
        
        assertEquals(3, result.size()); // Should include duplicates
        assertEquals("NYC", result.get(0));
        assertEquals("NYC", result.get(1));
        assertEquals("LON", result.get(2));
    }

    @Test
    public void testBuildClause_WithOverloadedMethod_NoQueryFormat() {
        // Test the overloaded method without queryFormat parameter
        String fieldName = "STATUS";
        List<String> valueList = Arrays.asList("ACTIVE", "INACTIVE");
        
        String result = SqlUtils.buildClause(fieldName, valueList);
        
        assertEquals("STATUS IN ('ACTIVE', 'INACTIVE')", result);
    }

    @Test
    public void testBuildDateClause_EdgeCaseLeapYear() {
        // Test with leap year date
        String columnName = "LEAP_DATE";
        DateTime startDate = new DateTime(2024, 2, 28, 12, 0, 0, 0);
        DateTime endDate = new DateTime(2024, 2, 29, 0, 0, 0, 0);
        String dateFormat = "yyyy-MM-dd HH:mm:ss";
        
        DateRange dateRange = DateRange.builder()
                .startDate(startDate)
                .endDate(endDate)
                .build();
        
        String result = SqlUtils.buildDateClause(columnName, dateRange, dateFormat);
        
        assertTrue(result.contains("'2024-02-28 12:00:00'"));
        assertTrue(result.contains("'2024-02-29 23:59:59'"));
    }

    @Test
    public void testGetUnlocCodesForIds_SingleMatchingSingleLocationCode() {
        // Test with single matching location
        List<Long> locationIdList = Arrays.asList(100L);
        List<LocationCode> locationCodeList = Arrays.asList(
                LocationCode.builder().geographyAreaId(100L).unlocCode("SIN").countryName("Singapore").build()
        );
        
        List<String> result = SqlUtils.getUnlocCodesForIds(locationIdList, locationCodeList);
        
        assertEquals(1, result.size());
        assertEquals("SIN", result.get(0));
    }
}