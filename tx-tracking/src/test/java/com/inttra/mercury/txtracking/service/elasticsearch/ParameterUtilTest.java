package com.inttra.mercury.txtracking.service.elasticsearch;

import org.junit.Assert;
import org.junit.Test;

import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ParameterUtilTest {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final LocalDateTime DEFAULT_DATE_TIME = LocalDateTime.of(2020, 2, 1, 0, 0, 0, 0);
    private static final String DEFAULT_DATE_TIME_STR = "2020-02-01 00:00:00";
    private static final int DEFAULT_INT = 0;

    @Test
    public void getFirstNonBlankValueNullList() {
        String key = "key";
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.put(key, null);
        Assert.assertNull(ParameterUtil.getFirstNonBlankValueFromQueryParameters(queryParams, key));
    }

    @Test
    public void getFirstNonBlankValueEmptyList() {
        String key = "key";
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.put(key, new ArrayList<>());
        Assert.assertNull(ParameterUtil.getFirstNonBlankValueFromQueryParameters(queryParams, key));
    }

    @Test
    public void getFirstNonBlankValueAllNullValues() {
        String key = "key";
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        List<String> values = new ArrayList<>();
        values.add(null);
        values.add(null);
        values.add(null);
        queryParams.put(key, values);
        Assert.assertNull(ParameterUtil.getFirstNonBlankValueFromQueryParameters(queryParams, key));
    }

    @Test
    public void getFirstNonBlankValueAllBlanks() {
        String key = "key";
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.put(key, List.of("", " ", "   "));
        Assert.assertNull(ParameterUtil.getFirstNonBlankValueFromQueryParameters(queryParams, key));
    }

    @Test
    public void getFirstNonBlankValueOneValidValue() {
        String key = "key";
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.put(key, List.of("", " ", " 1 "));
        String actualResult = ParameterUtil.getFirstNonBlankValueFromQueryParameters(queryParams, key);
        Assert.assertEquals("1", actualResult);
    }

    @Test
    public void getFirstNonBlankValueMiddleValue() {
        String key = "key";
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.put(key, List.of("", "0", " 1 "));
        String actualResult = ParameterUtil.getFirstNonBlankValueFromQueryParameters(queryParams, key);
        Assert.assertEquals("0", actualResult);
    }

    @Test
    public void getFirstNonBlankValueNullKey() {
        String key = null;
        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.put("input", List.of("", "0", " 1 "));
        Assert.assertNull(ParameterUtil.getFirstNonBlankValueFromQueryParameters(queryParams, key));
    }

    @Test
    public void getFirstNonBlankValueNullMap() {
        String key = "1";
        MultivaluedMap<String, String> queryParams = null;
        Assert.assertNull(ParameterUtil.getFirstNonBlankValueFromQueryParameters(queryParams, key));
    }

    @Test
    public void splitValuesNullList() {
        String separator = ".";
        List<String> querySearchValues = null;
        Assert.assertTrue(ParameterUtil.splitValues(querySearchValues, separator).isEmpty());
    }

    @Test
    public void splitValuesEmptyList() {
        String separator = ".";
        List<String> querySearchValues = new ArrayList<>();
        Assert.assertTrue(ParameterUtil.splitValues(querySearchValues, separator).isEmpty());
    }

    @Test
    public void splitValuesNullValuesInList() {
        String separator = ".";
        List<String> querySearchValues = new ArrayList<>();
        querySearchValues.add(null);
        Assert.assertTrue(ParameterUtil.splitValues(querySearchValues, separator).isEmpty());
    }

    @Test
    public void splitValuesEmptyValuesInList() {
        String separator = ".";
        List<String> querySearchValues = new ArrayList<>();
        querySearchValues.add("");
        querySearchValues.add(" ");
        Assert.assertTrue(ParameterUtil.splitValues(querySearchValues, separator).isEmpty());
    }

    @Test
    public void splitValuesNullSeparator() {
        String separator = null;
        List<String> querySearchValues = new ArrayList<>();
        querySearchValues.add("1");
        querySearchValues.add("2");
        Assert.assertTrue(ParameterUtil.splitValues(querySearchValues, separator).isEmpty());
    }

    @Test
    public void splitValuesEmptySeparator() {
        String separator = "";
        List<String> querySearchValues = new ArrayList<>();
        querySearchValues.add("");
        querySearchValues.add(" ");
        Assert.assertTrue(ParameterUtil.splitValues(querySearchValues, separator).isEmpty());
    }

    @Test
    public void splitValuesNoValuesWithoutSeparator() {
        String separator = ";";
        List<String> querySearchValues = new ArrayList<>();
        querySearchValues.add("abc");
        querySearchValues.add("123");
        Assert.assertEquals(2, ParameterUtil.splitValues(querySearchValues, separator).size());
    }

    @Test
    public void splitValuesNoValuesWithSeparator() {
        String separator = ";";
        List<String> querySearchValues = new ArrayList<>();
        querySearchValues.add("abc;123");
        querySearchValues.add("xyz;456");
        Assert.assertEquals(4, ParameterUtil.splitValues(querySearchValues, separator).size());
    }

    @Test
    public void splitValuesNoValuesWithSeparatorReducedSet() {
        String separator = ";";
        List<String> querySearchValues = new ArrayList<>();
        querySearchValues.add("abc;123");
        querySearchValues.add("xyz;123");
        Assert.assertEquals(3, ParameterUtil.splitValues(querySearchValues, separator).size());
    }

    @Test
    public void splitValuesNoValuesWithSeparatorNullValues() {
        String separator = ";";
        List<String> querySearchValues = new ArrayList<>();
        querySearchValues.add("abc;;;");
        querySearchValues.add("xyz;123");
        Assert.assertEquals(3, ParameterUtil.splitValues(querySearchValues, separator).size());
    }

    @Test
    public void splitValuesNoValuesWithSeparatorEmptyValues() {
        String separator = ";";
        List<String> querySearchValues = new ArrayList<>();
        querySearchValues.add("abc; ;  ;   ");
        querySearchValues.add("xyz;123");
        Assert.assertEquals(3, ParameterUtil.splitValues(querySearchValues, separator).size());
    }

    @Test
    public void getTimestampFromQueryParameters() {
        String key = "key";
        String date = "2020-01-01 00:00:00";

        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.put(key, List.of(date));
        String actualResult = ParameterUtil.getTimestampFromQueryParameters(queryParams, key, DATE_TIME_FORMATTER, DEFAULT_DATE_TIME);
        Assert.assertEquals(date, actualResult);
    }

    @Test
    public void getTimestampFromQueryParametersInvalidValueForFormat() {
        String key = "key";
        String date = "2020-01-01";

        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.put(key, List.of(date));
        String actualResult = ParameterUtil.getTimestampFromQueryParameters(queryParams, key, DATE_TIME_FORMATTER, DEFAULT_DATE_TIME);
        Assert.assertEquals(DEFAULT_DATE_TIME_STR, actualResult);
    }

    @Test
    public void getTimestampFromQueryParametersInvalidValue() {
        String key = "key";
        String date = "2020-01-45 OO:OO:OO";

        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.put(key, List.of(date));
        String actualResult = ParameterUtil.getTimestampFromQueryParameters(queryParams, key, DATE_TIME_FORMATTER, DEFAULT_DATE_TIME);
        Assert.assertEquals(DEFAULT_DATE_TIME_STR, actualResult);
    }

    @Test
    public void getIntegerFromQueryParameters() {
        String key = "key";
        String value = "1";

        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.put(key, List.of(value));
        int actualResult = ParameterUtil.getIntegerFromQueryParameters(queryParams, key, DEFAULT_INT);
        Assert.assertEquals(Integer.parseInt(value), actualResult);
    }

    @Test
    public void getIntegerFromQueryParametersInvalidInteger() {
        String key = "key";
        String value = "1.9";

        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.put(key, List.of(value));
        int actualResult = ParameterUtil.getIntegerFromQueryParameters(queryParams, key, DEFAULT_INT);
        Assert.assertEquals(DEFAULT_INT, actualResult);
    }

    @Test
    public void getIntegerFromQueryParametersEmptyInteger() {
        String key = "key";
        String value = " ";

        MultivaluedMap<String, String> queryParams = new MultivaluedHashMap<>();
        queryParams.put(key, List.of(value));
        int actualResult = ParameterUtil.getIntegerFromQueryParameters(queryParams, key, DEFAULT_INT);
        Assert.assertEquals(DEFAULT_INT, actualResult);
    }
}
