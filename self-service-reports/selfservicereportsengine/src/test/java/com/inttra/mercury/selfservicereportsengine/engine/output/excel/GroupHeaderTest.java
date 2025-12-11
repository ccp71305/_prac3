package com.inttra.mercury.selfservicereportsengine.engine.output.excel;

import org.junit.Test;
import static org.junit.Assert.*;

public class GroupHeaderTest {
    
    @Test
    public void testAnnotationPresence() {
        // Test that GroupHeader annotation exists and has correct retention policy
        assertTrue(GroupHeader.class.isAnnotation());
        assertEquals(java.lang.annotation.RetentionPolicy.RUNTIME, 
                     GroupHeader.class.getAnnotation(java.lang.annotation.Retention.class).value());
    }
    
    @Test
    public void testAnnotationRepeatable() {
        // Test that GroupHeader is repeatable
        java.lang.annotation.Repeatable repeatable = GroupHeader.class.getAnnotation(java.lang.annotation.Repeatable.class);
        assertNotNull(repeatable);
        assertEquals(GroupHeaders.class, repeatable.value());
    }
    
    @Test
    public void testDefaultValues() {
        // Test annotation with default values
        TestClassWithDefaults testClass = new TestClassWithDefaults();
        GroupHeader annotation = testClass.getClass().getAnnotation(GroupHeader.class);
        assertNotNull(annotation);
        
        assertEquals(0, annotation.rowIndex());
        assertEquals("", annotation.title());
        assertFalse(annotation.mergeCells());
        assertEquals("A1", annotation.mergeCellsStartAt());
        assertEquals("B1", annotation.mergeCellsEndAt());
    }
    
    @Test
    public void testCustomValues() {
        // Test annotation with custom values
        TestClassWithCustomValues testClass = new TestClassWithCustomValues();
        GroupHeader annotation = testClass.getClass().getAnnotation(GroupHeader.class);
        assertNotNull(annotation);
        
        assertEquals(2, annotation.rowIndex());
        assertEquals("Custom Header", annotation.title());
        assertTrue(annotation.mergeCells());
        assertEquals("C3", annotation.mergeCellsStartAt());
        assertEquals("F3", annotation.mergeCellsEndAt());
    }
    
    @Test
    public void testMultipleAnnotations() {
        // Test class with multiple GroupHeader annotations
        TestClassWithMultipleHeaders testClass = new TestClassWithMultipleHeaders();
        GroupHeaders groupHeaders = testClass.getClass().getAnnotation(GroupHeaders.class);
        assertNotNull(groupHeaders);
        
        GroupHeader[] headers = groupHeaders.value();
        assertEquals(3, headers.length);
        
        // Verify first header
        assertEquals(0, headers[0].rowIndex());
        assertEquals("First Header", headers[0].title());
        
        // Verify second header
        assertEquals(1, headers[1].rowIndex());
        assertEquals("Second Header", headers[1].title());
        assertTrue(headers[1].mergeCells());
        
        // Verify third header
        assertEquals(2, headers[2].rowIndex());
        assertEquals("Third Header", headers[2].title());
        assertEquals("G1", headers[2].mergeCellsStartAt());
        assertEquals("J1", headers[2].mergeCellsEndAt());
    }
    
    @Test
    public void testAnnotationMethods() {
        // Test all annotation methods exist
        java.lang.reflect.Method[] methods = GroupHeader.class.getDeclaredMethods();
        assertEquals(5, methods.length);
        
        boolean hasRowIndex = false, hasTitle = false, hasMergeCells = false;
        boolean hasMergeCellsStartAt = false, hasMergeCellsEndAt = false;
        
        for (java.lang.reflect.Method method : methods) {
            String methodName = method.getName();
            if ("rowIndex".equals(methodName)) hasRowIndex = true;
            else if ("title".equals(methodName)) hasTitle = true;
            else if ("mergeCells".equals(methodName)) hasMergeCells = true;
            else if ("mergeCellsStartAt".equals(methodName)) hasMergeCellsStartAt = true;
            else if ("mergeCellsEndAt".equals(methodName)) hasMergeCellsEndAt = true;
        }
        
        assertTrue(hasRowIndex);
        assertTrue(hasTitle);
        assertTrue(hasMergeCells);
        assertTrue(hasMergeCellsStartAt);
        assertTrue(hasMergeCellsEndAt);
    }
    
    @Test
    public void testNoAnnotation() {
        // Test class without GroupHeader annotation
        TestClassWithoutAnnotation testClass = new TestClassWithoutAnnotation();
        GroupHeader annotation = testClass.getClass().getAnnotation(GroupHeader.class);
        assertNull(annotation);
    }
    
    // Test classes for annotation testing
    @GroupHeader
    private static class TestClassWithDefaults {
    }
    
    @GroupHeader(rowIndex = 2, title = "Custom Header", mergeCells = true, 
                mergeCellsStartAt = "C3", mergeCellsEndAt = "F3")
    private static class TestClassWithCustomValues {
    }
    
    @GroupHeader(rowIndex = 0, title = "First Header")
    @GroupHeader(rowIndex = 1, title = "Second Header", mergeCells = true)
    @GroupHeader(rowIndex = 2, title = "Third Header", mergeCellsStartAt = "G1", mergeCellsEndAt = "J1")
    private static class TestClassWithMultipleHeaders {
    }
    
    private static class TestClassWithoutAnnotation {
    }
}