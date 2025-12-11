package com.inttra.mercury.selfservicereportsengine.engine.output.excel;

import org.junit.Test;
import static org.junit.Assert.*;

public class ColumnTest {
    
    @Test
    public void testAnnotationPresence() {
        // Test that Column annotation exists and has correct retention policy
        assertTrue(Column.class.isAnnotation());
        assertEquals(java.lang.annotation.RetentionPolicy.RUNTIME, 
                     Column.class.getAnnotation(java.lang.annotation.Retention.class).value());
    }
    
    @Test
    public void testDefaultValues() {
        // Test annotation with default values
        TestClassWithDefaults testClass = new TestClassWithDefaults();
        
        try {
            java.lang.reflect.Field field = testClass.getClass().getDeclaredField("testField");
            Column annotation = field.getAnnotation(Column.class);
            assertNotNull(annotation);
            
            assertEquals(0, annotation.index());
            assertEquals("", annotation.header());
            assertEquals(35, annotation.columnWidth());
        } catch (NoSuchFieldException e) {
            fail("Field not found: " + e.getMessage());
        }
    }
    
    @Test
    public void testCustomValues() {
        // Test annotation with custom values
        TestClassWithCustomValues testClass = new TestClassWithCustomValues();
        
        try {
            java.lang.reflect.Field field = testClass.getClass().getDeclaredField("customField");
            Column annotation = field.getAnnotation(Column.class);
            assertNotNull(annotation);
            
            assertEquals(5, annotation.index());
            assertEquals("Custom Header", annotation.header());
            assertEquals(50, annotation.columnWidth());
        } catch (NoSuchFieldException e) {
            fail("Field not found: " + e.getMessage());
        }
    }
    
    @Test
    public void testMultipleFieldsWithDifferentAnnotations() {
        // Test class with multiple fields having different Column annotations
        TestClassWithMultipleFields testClass = new TestClassWithMultipleFields();
        
        try {
            // Test first field
            java.lang.reflect.Field field1 = testClass.getClass().getDeclaredField("field1");
            Column annotation1 = field1.getAnnotation(Column.class);
            assertNotNull(annotation1);
            assertEquals(0, annotation1.index());
            assertEquals("Field 1", annotation1.header());
            assertEquals(25, annotation1.columnWidth());
            
            // Test second field
            java.lang.reflect.Field field2 = testClass.getClass().getDeclaredField("field2");
            Column annotation2 = field2.getAnnotation(Column.class);
            assertNotNull(annotation2);
            assertEquals(1, annotation2.index());
            assertEquals("Field 2", annotation2.header());
            assertEquals(40, annotation2.columnWidth());
            
            // Test third field
            java.lang.reflect.Field field3 = testClass.getClass().getDeclaredField("field3");
            Column annotation3 = field3.getAnnotation(Column.class);
            assertNotNull(annotation3);
            assertEquals(2, annotation3.index());
            assertEquals("Field 3", annotation3.header());
            assertEquals(60, annotation3.columnWidth());
            
        } catch (NoSuchFieldException e) {
            fail("Field not found: " + e.getMessage());
        }
    }
    
    @Test
    public void testAnnotationMethods() {
        // Test all annotation methods exist
        java.lang.reflect.Method[] methods = Column.class.getDeclaredMethods();
        assertEquals(3, methods.length);
        
        boolean hasIndex = false, hasHeader = false, hasColumnWidth = false;
        
        for (java.lang.reflect.Method method : methods) {
            String methodName = method.getName();
            if ("index".equals(methodName)) hasIndex = true;
            else if ("header".equals(methodName)) hasHeader = true;
            else if ("columnWidth".equals(methodName)) hasColumnWidth = true;
        }
        
        assertTrue(hasIndex);
        assertTrue(hasHeader);
        assertTrue(hasColumnWidth);
    }
    
    @Test
    public void testNoAnnotation() {
        // Test field without Column annotation
        TestClassWithoutAnnotation testClass = new TestClassWithoutAnnotation();
        
        try {
            java.lang.reflect.Field field = testClass.getClass().getDeclaredField("fieldWithoutAnnotation");
            Column annotation = field.getAnnotation(Column.class);
            assertNull(annotation);
        } catch (NoSuchFieldException e) {
            fail("Field not found: " + e.getMessage());
        }
    }
    
    @Test
    public void testExtremeValues() {
        // Test annotation with extreme values
        TestClassWithExtremeValues testClass = new TestClassWithExtremeValues();
        
        try {
            // Test field with maximum values
            java.lang.reflect.Field maxField = testClass.getClass().getDeclaredField("maxValueField");
            Column maxAnnotation = maxField.getAnnotation(Column.class);
            assertNotNull(maxAnnotation);
            assertEquals(Integer.MAX_VALUE, maxAnnotation.index());
            assertEquals("Max Value Header", maxAnnotation.header());
            assertEquals(Integer.MAX_VALUE, maxAnnotation.columnWidth());
            
            // Test field with minimum values
            java.lang.reflect.Field minField = testClass.getClass().getDeclaredField("minValueField");
            Column minAnnotation = minField.getAnnotation(Column.class);
            assertNotNull(minAnnotation);
            assertEquals(Integer.MIN_VALUE, minAnnotation.index());
            assertEquals("Min Value Header", minAnnotation.header());
            assertEquals(Integer.MIN_VALUE, minAnnotation.columnWidth());
            
        } catch (NoSuchFieldException e) {
            fail("Field not found: " + e.getMessage());
        }
    }
    
    @Test
    public void testEmptyStringHeader() {
        // Test annotation with empty string header (which is default)
        TestClassWithEmptyHeader testClass = new TestClassWithEmptyHeader();
        
        try {
            java.lang.reflect.Field field = testClass.getClass().getDeclaredField("emptyHeaderField");
            Column annotation = field.getAnnotation(Column.class);
            assertNotNull(annotation);
            assertEquals("", annotation.header());
        } catch (NoSuchFieldException e) {
            fail("Field not found: " + e.getMessage());
        }
    }
    
    // Test classes for annotation testing
    private static class TestClassWithDefaults {
        @Column
        private String testField;
    }
    
    private static class TestClassWithCustomValues {
        @Column(index = 5, header = "Custom Header", columnWidth = 50)
        private String customField;
    }
    
    private static class TestClassWithMultipleFields {
        @Column(index = 0, header = "Field 1", columnWidth = 25)
        private String field1;
        
        @Column(index = 1, header = "Field 2", columnWidth = 40)
        private int field2;
        
        @Column(index = 2, header = "Field 3", columnWidth = 60)
        private double field3;
    }
    
    private static class TestClassWithoutAnnotation {
        private String fieldWithoutAnnotation;
    }
    
    private static class TestClassWithExtremeValues {
        @Column(index = Integer.MAX_VALUE, header = "Max Value Header", columnWidth = Integer.MAX_VALUE)
        private String maxValueField;
        
        @Column(index = Integer.MIN_VALUE, header = "Min Value Header", columnWidth = Integer.MIN_VALUE)
        private String minValueField;
    }
    
    private static class TestClassWithEmptyHeader {
        @Column(index = 1, header = "", columnWidth = 30)
        private String emptyHeaderField;
    }
}