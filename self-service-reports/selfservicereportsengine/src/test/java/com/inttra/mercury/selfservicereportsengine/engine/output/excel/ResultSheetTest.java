package com.inttra.mercury.selfservicereportsengine.engine.output.excel;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

public class ResultSheetTest {
    
    private ResultSheet resultSheet;
    
    @Before
    public void setUp() {
        resultSheet = new ResultSheet();
    }
    
    @Test
    public void testDefaultConstructor() {
        ResultSheet sheet = new ResultSheet();
        assertNotNull(sheet);
        assertNull(sheet.getName());
        assertEquals(0, sheet.getRowsOffSet());
        assertNull(sheet.getResults());
        assertNull(sheet.getHeaderClass());
    }
    
    @Test
    public void testAllArgsConstructor() {
        List<Object> results = Arrays.asList("test1", "test2");
        Class<?> headerClass = String.class;
        
        ResultSheet sheet = new ResultSheet("TestSheet", 5, results, headerClass);
        
        assertEquals("TestSheet", sheet.getName());
        assertEquals(5, sheet.getRowsOffSet());
        assertEquals(results, sheet.getResults());
        assertEquals(headerClass, sheet.getHeaderClass());
    }
    
    @Test
    public void testBuilder() {
        List<Object> results = Arrays.asList("test1", "test2");
        Class<?> headerClass = String.class;
        
        ResultSheet sheet = ResultSheet.builder()
                .name("TestSheet")
                .rowsOffSet(10)
                .results(results)
                .headerClass(headerClass)
                .build();
        
        assertEquals("TestSheet", sheet.getName());
        assertEquals(10, sheet.getRowsOffSet());
        assertEquals(results, sheet.getResults());
        assertEquals(headerClass, sheet.getHeaderClass());
    }
    
    @Test
    public void testSettersAndGetters() {
        List<Object> results = Arrays.asList("test1", "test2");
        Class<?> headerClass = String.class;
        
        resultSheet.setName("TestSheet");
        resultSheet.setRowsOffSet(15);
        resultSheet.setResults(results);
        resultSheet.setHeaderClass(headerClass);
        
        assertEquals("TestSheet", resultSheet.getName());
        assertEquals(15, resultSheet.getRowsOffSet());
        assertEquals(results, resultSheet.getResults());
        assertEquals(headerClass, resultSheet.getHeaderClass());
    }
    
    @Test
    public void testEqualsAndHashCode() {
        List<Object> results = Arrays.asList("test1", "test2");
        Class<?> headerClass = String.class;
        
        ResultSheet sheet1 = new ResultSheet("TestSheet", 5, results, headerClass);
        ResultSheet sheet2 = new ResultSheet("TestSheet", 5, results, headerClass);
        ResultSheet sheet3 = new ResultSheet("DifferentSheet", 5, results, headerClass);
        
        assertEquals(sheet1, sheet2);
        assertEquals(sheet1.hashCode(), sheet2.hashCode());
        assertNotEquals(sheet1, sheet3);
        assertNotEquals(sheet1.hashCode(), sheet3.hashCode());
    }
    
    @Test
    public void testToString() {
        List<Object> results = Arrays.asList("test1", "test2");
        Class<?> headerClass = String.class;
        
        ResultSheet sheet = new ResultSheet("TestSheet", 5, results, headerClass);
        String toString = sheet.toString();
        
        assertNotNull(toString);
        assertTrue(toString.contains("TestSheet"));
        assertTrue(toString.contains("5"));
    }
    
    @Test
    public void testBuilderWithNullValues() {
        ResultSheet sheet = ResultSheet.builder()
                .name(null)
                .rowsOffSet(0)
                .results(null)
                .headerClass(null)
                .build();
        
        assertNull(sheet.getName());
        assertEquals(0, sheet.getRowsOffSet());
        assertNull(sheet.getResults());
        assertNull(sheet.getHeaderClass());
    }
    
    @Test
    public void testBuilderChaining() {
        ResultSheet sheet = ResultSheet.builder()
                .name("Sheet1")
                .name("Sheet2")  // Override previous value
                .rowsOffSet(10)
                .build();
        
        assertEquals("Sheet2", sheet.getName());
        assertEquals(10, sheet.getRowsOffSet());
    }
}