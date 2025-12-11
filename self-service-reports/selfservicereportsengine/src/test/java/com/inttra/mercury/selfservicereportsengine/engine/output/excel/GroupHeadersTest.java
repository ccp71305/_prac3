package com.inttra.mercury.selfservicereportsengine.engine.output.excel;

import org.junit.Test;
import static org.junit.Assert.*;

public class GroupHeadersTest {
    
    @Test
    public void testAnnotationPresence() {
        // Test that GroupHeaders annotation exists and has correct retention policy
        assertTrue(GroupHeaders.class.isAnnotation());
        assertEquals(java.lang.annotation.RetentionPolicy.RUNTIME, 
                     GroupHeaders.class.getAnnotation(java.lang.annotation.Retention.class).value());
    }
    
    @Test
    public void testAnnotationMethods() {
        // Test that GroupHeaders has the expected method
        java.lang.reflect.Method[] methods = GroupHeaders.class.getDeclaredMethods();
        assertEquals(1, methods.length);
        assertEquals("value", methods[0].getName());
        assertEquals(GroupHeader[].class, methods[0].getReturnType());
    }
    
    @Test
    public void testAnnotationOnClass() {
        // Test annotation usage on a test class
        TestClassWithGroupHeaders testClass = new TestClassWithGroupHeaders();
        
        GroupHeaders annotation = testClass.getClass().getAnnotation(GroupHeaders.class);
        assertNotNull(annotation);
        
        GroupHeader[] headers = annotation.value();
        assertNotNull(headers);
        assertEquals(2, headers.length);
        
        assertEquals(0, headers[0].rowIndex());
        assertEquals("Header 1", headers[0].title());
        assertTrue(headers[0].mergeCells());
        assertEquals("A1", headers[0].mergeCellsStartAt());
        assertEquals("B1", headers[0].mergeCellsEndAt());
        
        assertEquals(1, headers[1].rowIndex());
        assertEquals("Header 2", headers[1].title());
        assertFalse(headers[1].mergeCells());
        assertEquals("C1", headers[1].mergeCellsStartAt());
        assertEquals("D1", headers[1].mergeCellsEndAt());
    }
    
    @Test
    public void testEmptyAnnotation() {
        // Test class without GroupHeaders annotation
        TestClassWithoutAnnotation testClass = new TestClassWithoutAnnotation();
        GroupHeaders annotation = testClass.getClass().getAnnotation(GroupHeaders.class);
        assertNull(annotation);
    }
    
    @Test
    public void testSingleGroupHeader() {
        // Test class with single GroupHeader
        TestClassWithSingleHeader testClass = new TestClassWithSingleHeader();
        GroupHeaders annotation = testClass.getClass().getAnnotation(GroupHeaders.class);
        assertNotNull(annotation);
        
        GroupHeader[] headers = annotation.value();
        assertEquals(1, headers.length);
        assertEquals("Single Header", headers[0].title());
    }
    
    // Test classes for annotation testing
    @GroupHeaders({
        @GroupHeader(rowIndex = 0, title = "Header 1", mergeCells = true, mergeCellsStartAt = "A1", mergeCellsEndAt = "B1"),
        @GroupHeader(rowIndex = 1, title = "Header 2", mergeCells = false, mergeCellsStartAt = "C1", mergeCellsEndAt = "D1")
    })
    private static class TestClassWithGroupHeaders {
    }
    
    private static class TestClassWithoutAnnotation {
    }
    
    @GroupHeaders({
        @GroupHeader(title = "Single Header")
    })
    private static class TestClassWithSingleHeader {
    }
}