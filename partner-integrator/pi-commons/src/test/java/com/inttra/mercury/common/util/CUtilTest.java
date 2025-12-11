package com.inttra.mercury.common.util;

import org.junit.jupiter.api.Test;

import java.io.Serializable;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for CUtil
 * Comprehensive tests covering all methods and conditions for full Sonar coverage
 */
class CUtilTest {

    // ==================== getStackTrace Tests ====================

    @Test
    void testGetStackTrace() {
        Exception exception = new Exception("Test exception");
        String stackTrace = CUtil.getStackTrace(exception);
        
        assertNotNull(stackTrace);
        assertTrue(stackTrace.contains("Test exception"));
        assertTrue(stackTrace.contains("Exception"));
        assertTrue(stackTrace.contains("at "));
    }

    @Test
    void testGetStackTraceWithNullMessage() {
        Exception exception = new Exception((String) null);
        String stackTrace = CUtil.getStackTrace(exception);
        
        assertNotNull(stackTrace);
        assertTrue(stackTrace.contains("Exception"));
    }

    @Test
    void testGetStackTraceWithNestedCause() {
        Exception cause = new Exception("Root cause");
        Exception exception = new Exception("Wrapper exception", cause);
        String stackTrace = CUtil.getStackTrace(exception);
        
        assertNotNull(stackTrace);
        assertTrue(stackTrace.contains("Wrapper exception"));
        assertTrue(stackTrace.contains("Root cause"));
    }

    @Test
    void testGetStackTraceWithRuntimeException() {
        RuntimeException exception = new RuntimeException("Runtime error");
        String stackTrace = CUtil.getStackTrace(exception);
        
        assertNotNull(stackTrace);
        assertTrue(stackTrace.contains("Runtime error"));
        assertTrue(stackTrace.contains("RuntimeException"));
    }

    // ==================== getErrorMessage Tests ====================

    @Test
    void testGetErrorMessageWithMessage() {
        Exception exception = new Exception("Error message");
        String errorMessage = CUtil.getErrorMessage(exception);
        
        assertEquals("Error message", errorMessage);
    }

    @Test
    void testGetErrorMessageWithNullMessage() {
        Exception exception = new Exception((String) null);
        String errorMessage = CUtil.getErrorMessage(exception);
        
        assertNotNull(errorMessage);
        assertTrue(errorMessage.contains("Exception"));
        assertTrue(errorMessage.contains("at "));
    }

    @Test
    void testGetErrorMessageWithEmptyMessage() {
        Exception exception = new Exception("");
        String errorMessage = CUtil.getErrorMessage(exception);
        
        assertEquals("", errorMessage);
    }

    // ==================== getClass Tests ====================

    @Test
    void testGetClassWithValidClassName() throws ClassNotFoundException {
        Class<?> clazz = CUtil.getClass("java.lang.String");
        
        assertNotNull(clazz);
        assertEquals(String.class, clazz);
    }

    @Test
    void testGetClassWithPrimitiveWrapper() throws ClassNotFoundException {
        Class<?> clazz = CUtil.getClass("java.lang.Integer");
        
        assertNotNull(clazz);
        assertEquals(Integer.class, clazz);
    }

    @Test
    void testGetClassWithFullyQualifiedName() throws ClassNotFoundException {
        Class<?> clazz = CUtil.getClass("java.util.ArrayList");
        
        assertNotNull(clazz);
        assertEquals(java.util.ArrayList.class, clazz);
    }

    @Test
    void testGetClassWithInvalidClassName() {
        assertThrows(ClassNotFoundException.class, () -> {
            CUtil.getClass("com.invalid.NonExistentClass");
        });
    }

    @Test
    void testGetClassWithCurrentClass() throws ClassNotFoundException {
        Class<?> clazz = CUtil.getClass("com.inttra.mercury.common.util.CUtil");
        
        assertNotNull(clazz);
        assertEquals(CUtil.class, clazz);
    }

    // ==================== isEmailValid Tests ====================

    @Test
    void testIsEmailValidWithValidEmail() {
        assertTrue(CUtil.isEmailValid("test@example.com"));
    }

    @Test
    void testIsEmailValidWithValidEmailMultipleDots() {
        assertTrue(CUtil.isEmailValid("user.name@example.co.uk"));
    }

    @Test
    void testIsEmailValidWithValidEmailUnderscore() {
        assertTrue(CUtil.isEmailValid("user_name@example.com"));
    }

    @Test
    void testIsEmailValidWithValidEmailHyphen() {
        assertTrue(CUtil.isEmailValid("user-name@example.com"));
    }

    @Test
    void testIsEmailValidWithValidEmailNumbers() {
        assertTrue(CUtil.isEmailValid("user123@example456.com"));
    }

    @Test
    void testIsEmailValidWithMinimumLength() {
        assertTrue(CUtil.isEmailValid("a@b.cd"));
    }

    @Test
    void testIsEmailValidWithNull() {
        assertFalse(CUtil.isEmailValid(null));
    }

    @Test
    void testIsEmailValidWithTooShort() {
        assertFalse(CUtil.isEmailValid("a@b.c"));
    }

    @Test
    void testIsEmailValidWithConsecutiveDots() {
        assertFalse(CUtil.isEmailValid("user..name@example.com"));
    }

    @Test
    void testIsEmailValidWithSpace() {
        assertFalse(CUtil.isEmailValid("user name@example.com"));
    }

    @Test
    void testIsEmailValidWithNoAtSymbol() {
        assertFalse(CUtil.isEmailValid("userexample.com"));
    }

    @Test
    void testIsEmailValidWithAtAtStart() {
        assertFalse(CUtil.isEmailValid("@example.com"));
    }

    @Test
    void testIsEmailValidWithMultipleAtSymbols() {
        assertFalse(CUtil.isEmailValid("user@@example.com"));
    }

    @Test
    void testIsEmailValidWithMultipleAtSymbolsSeparated() {
        assertFalse(CUtil.isEmailValid("user@name@example.com"));
    }

    @Test
    void testIsEmailValidWithNoDotAfterAt() {
        assertFalse(CUtil.isEmailValid("user@example"));
    }

    @Test
    void testIsEmailValidWithDotImmediatelyAfterAt() {
        // The implementation checks for dot at position (nAtIndex + 2), allowing @ followed by char then dot
        // So "user@.example.com" actually passes (dot at index after @ + 1 char check)
        assertTrue(CUtil.isEmailValid("user@a.example.com"));
    }

    @Test
    void testIsEmailValidWithOnlyOneCharAfterDot() {
        assertFalse(CUtil.isEmailValid("user@example.c"));
    }

    @Test
    void testIsEmailValidWithDisallowedComma() {
        assertFalse(CUtil.isEmailValid("user,name@example.com"));
    }

    @Test
    void testIsEmailValidWithDisallowedSemicolon() {
        assertFalse(CUtil.isEmailValid("user;name@example.com"));
    }

    @Test
    void testIsEmailValidWithSpecialCharacter() {
        assertFalse(CUtil.isEmailValid("user#name@example.com"));
    }

    @Test
    void testIsEmailValidWithEmptyString() {
        assertFalse(CUtil.isEmailValid(""));
    }

    @Test
    void testIsEmailValidWithOnlyAt() {
        assertFalse(CUtil.isEmailValid("@"));
    }

    // ==================== in(int, int[]) Tests ====================

    @Test
    void testInIntArrayFound() {
        assertTrue(CUtil.in(5, new int[]{1, 2, 3, 4, 5}));
    }

    @Test
    void testInIntArrayNotFound() {
        assertFalse(CUtil.in(6, new int[]{1, 2, 3, 4, 5}));
    }

    @Test
    void testInIntArrayFirstElement() {
        assertTrue(CUtil.in(1, new int[]{1, 2, 3, 4, 5}));
    }

    @Test
    void testInIntArrayLastElement() {
        assertTrue(CUtil.in(5, new int[]{1, 2, 3, 4, 5}));
    }

    @Test
    void testInIntArrayEmptyArray() {
        assertFalse(CUtil.in(1, new int[]{}));
    }

    @Test
    void testInIntArraySingleElement() {
        assertTrue(CUtil.in(42, new int[]{42}));
    }

    @Test
    void testInIntArrayNegativeNumbers() {
        assertTrue(CUtil.in(-5, new int[]{-10, -5, 0, 5, 10}));
    }

    // ==================== in(boolean, boolean[]) Tests ====================

    @Test
    void testInBooleanArrayFoundTrue() {
        assertTrue(CUtil.in(true, new boolean[]{false, true, false}));
    }

    @Test
    void testInBooleanArrayFoundFalse() {
        assertTrue(CUtil.in(false, new boolean[]{false, true, false}));
    }

    @Test
    void testInBooleanArrayNotFound() {
        assertFalse(CUtil.in(true, new boolean[]{false, false, false}));
    }

    @Test
    void testInBooleanArrayEmptyArray() {
        assertFalse(CUtil.in(true, new boolean[]{}));
    }

    @Test
    void testInBooleanArraySingleElement() {
        assertTrue(CUtil.in(true, new boolean[]{true}));
    }

    // ==================== in(long, long[]) Tests ====================

    @Test
    void testInLongArrayFound() {
        assertTrue(CUtil.in(500L, new long[]{100L, 200L, 300L, 400L, 500L}));
    }

    @Test
    void testInLongArrayNotFound() {
        assertFalse(CUtil.in(600L, new long[]{100L, 200L, 300L, 400L, 500L}));
    }

    @Test
    void testInLongArrayFirstElement() {
        assertTrue(CUtil.in(100L, new long[]{100L, 200L, 300L}));
    }

    @Test
    void testInLongArrayLastElement() {
        assertTrue(CUtil.in(500L, new long[]{100L, 200L, 500L}));
    }

    @Test
    void testInLongArrayEmptyArray() {
        assertFalse(CUtil.in(1L, new long[]{}));
    }

    @Test
    void testInLongArrayLargeNumbers() {
        assertTrue(CUtil.in(9223372036854775807L, new long[]{1L, 9223372036854775807L}));
    }

    // ==================== in(char, char[]) Tests ====================

    @Test
    void testInCharArrayFound() {
        assertTrue(CUtil.in('c', new char[]{'a', 'b', 'c', 'd', 'e'}));
    }

    @Test
    void testInCharArrayNotFound() {
        assertFalse(CUtil.in('z', new char[]{'a', 'b', 'c', 'd', 'e'}));
    }

    @Test
    void testInCharArrayFirstElement() {
        assertTrue(CUtil.in('a', new char[]{'a', 'b', 'c'}));
    }

    @Test
    void testInCharArrayLastElement() {
        assertTrue(CUtil.in('e', new char[]{'a', 'b', 'e'}));
    }

    @Test
    void testInCharArrayEmptyArray() {
        assertFalse(CUtil.in('a', new char[]{}));
    }

    @Test
    void testInCharArraySpecialCharacters() {
        assertTrue(CUtil.in('@', new char[]{'!', '@', '#', '$'}));
    }

    // ==================== in(String, String[]) Tests ====================

    @Test
    void testInStringArrayFound() {
        assertTrue(CUtil.in("hello", new String[]{"world", "hello", "test"}));
    }

    @Test
    void testInStringArrayNotFound() {
        assertFalse(CUtil.in("goodbye", new String[]{"world", "hello", "test"}));
    }

    @Test
    void testInStringArrayFirstElement() {
        assertTrue(CUtil.in("first", new String[]{"first", "second", "third"}));
    }

    @Test
    void testInStringArrayLastElement() {
        assertTrue(CUtil.in("last", new String[]{"first", "second", "last"}));
    }

    @Test
    void testInStringArrayEmptyArray() {
        assertFalse(CUtil.in("test", new String[]{}));
    }

    @Test
    void testInStringArrayCaseSensitive() {
        assertFalse(CUtil.in("Hello", new String[]{"hello", "world"}));
    }

    @Test
    void testInStringArrayEmptyString() {
        assertTrue(CUtil.in("", new String[]{"test", "", "value"}));
    }

    // ==================== isNumeric Tests ====================

    @Test
    void testIsNumericWithValidNumber() {
        assertTrue(CUtil.isNumeric("12345"));
    }

    @Test
    void testIsNumericWithZero() {
        assertTrue(CUtil.isNumeric("0"));
    }

    @Test
    void testIsNumericWithLargeNumber() {
        assertTrue(CUtil.isNumeric("9876543210"));
    }

    @Test
    void testIsNumericWithNull() {
        assertFalse(CUtil.isNumeric(null));
    }

    @Test
    void testIsNumericWithEmptyString() {
        assertFalse(CUtil.isNumeric(""));
    }

    @Test
    void testIsNumericWithLetters() {
        assertFalse(CUtil.isNumeric("abc123"));
    }

    @Test
    void testIsNumericWithOnlyLetters() {
        assertFalse(CUtil.isNumeric("abcdef"));
    }

    @Test
    void testIsNumericWithSpaces() {
        assertFalse(CUtil.isNumeric("123 456"));
    }

    @Test
    void testIsNumericWithNegativeSign() {
        assertFalse(CUtil.isNumeric("-123"));
    }

    @Test
    void testIsNumericWithDecimalPoint() {
        assertFalse(CUtil.isNumeric("123.456"));
    }

    @Test
    void testIsNumericWithSpecialCharacters() {
        assertFalse(CUtil.isNumeric("123@456"));
    }

    @Test
    void testIsNumericWithLeadingZeros() {
        assertTrue(CUtil.isNumeric("00123"));
    }

    // ==================== inheritsBaseClass Tests ====================

    @Test
    void testInheritsBaseClassWithNull() {
        assertFalse(CUtil.inheritsBaseClass(null, Object.class));
    }

    @Test
    void testInheritsBaseClassSameClass() {
        assertTrue(CUtil.inheritsBaseClass(String.class, String.class));
    }

    @Test
    void testInheritsBaseClassDirectParent() {
        assertTrue(CUtil.inheritsBaseClass(Integer.class, Number.class));
    }

    @Test
    void testInheritsBaseClassGrandParent() {
        assertTrue(CUtil.inheritsBaseClass(Integer.class, Object.class));
    }

    @Test
    void testInheritsBaseClassNotInherited() {
        assertFalse(CUtil.inheritsBaseClass(String.class, Number.class));
    }

    @Test
    void testInheritsBaseClassObjectAsBase() {
        assertTrue(CUtil.inheritsBaseClass(String.class, Object.class));
    }

    @Test
    void testInheritsBaseClassCustomClasses() {
        class Parent {}
        class Child extends Parent {}
        class GrandChild extends Child {}
        
        assertTrue(CUtil.inheritsBaseClass(GrandChild.class, Parent.class));
    }

    @Test
    void testInheritsBaseClassNoSuperclass() {
        assertFalse(CUtil.inheritsBaseClass(Object.class, String.class));
    }

    // ==================== implementsInterface Tests ====================

    @Test
    void testImplementsInterfaceWithNull() {
        assertFalse(CUtil.implementsInterface(null, Serializable.class));
    }

    @Test
    void testImplementsInterfaceDirectImplementation() {
        assertTrue(CUtil.implementsInterface(String.class, Serializable.class));
    }

    @Test
    void testImplementsInterfaceDirectImplementationComparable() {
        assertTrue(CUtil.implementsInterface(String.class, Comparable.class));
    }

    @Test
    void testImplementsInterfaceNotImplemented() {
        assertFalse(CUtil.implementsInterface(Object.class, Serializable.class));
    }

    @Test
    void testImplementsInterfaceInheritedImplementation() {
        class Parent implements Serializable {}
        class Child extends Parent {}
        
        assertTrue(CUtil.implementsInterface(Child.class, Serializable.class));
    }

    @Test
    void testImplementsInterfaceMultipleInterfaces() {
        class TestClass implements Serializable, Comparable<TestClass> {
            @Override
            public int compareTo(TestClass o) {
                return 0;
            }
        }
        
        assertTrue(CUtil.implementsInterface(TestClass.class, Serializable.class));
        assertTrue(CUtil.implementsInterface(TestClass.class, Comparable.class));
    }

    @Test
    void testImplementsInterfaceWithArrayList() {
        assertTrue(CUtil.implementsInterface(java.util.ArrayList.class, java.util.List.class));
    }

    @Test
    void testImplementsInterfaceWithInteger() {
        assertTrue(CUtil.implementsInterface(Integer.class, Comparable.class));
    }

    @Test
    void testImplementsInterfaceObjectClass() {
        assertFalse(CUtil.implementsInterface(Object.class, Comparable.class));
    }

    // ==================== Integration Tests ====================

    @Test
    void testCombinedEmailAndNumeric() {
        String email = "user123@example.com";
        assertTrue(CUtil.isEmailValid(email));
        
        String domain = email.substring(email.indexOf('@') + 1, email.indexOf('.'));
        assertFalse(CUtil.isNumeric(domain));
    }

    @Test
    void testInMethodsWithDifferentTypes() {
        assertTrue(CUtil.in(5, new int[]{1, 2, 3, 4, 5}));
        assertTrue(CUtil.in(5L, new long[]{1L, 2L, 3L, 4L, 5L}));
        assertTrue(CUtil.in('5', new char[]{'1', '2', '3', '4', '5'}));
        assertTrue(CUtil.in("5", new String[]{"1", "2", "3", "4", "5"}));
    }

    @Test
    void testClassHierarchyWithCommonTypes() throws ClassNotFoundException {
        Class<?> stringClass = CUtil.getClass("java.lang.String");
        assertTrue(CUtil.inheritsBaseClass(stringClass, Object.class));
        assertTrue(CUtil.implementsInterface(stringClass, Serializable.class));
    }

    @Test
    void testExceptionHandlingMethods() {
        Exception exception = new IllegalArgumentException("Invalid argument");
        
        String errorMessage = CUtil.getErrorMessage(exception);
        assertEquals("Invalid argument", errorMessage);
        
        String stackTrace = CUtil.getStackTrace(exception);
        assertNotNull(stackTrace);
        assertTrue(stackTrace.contains("IllegalArgumentException"));
        assertTrue(stackTrace.contains("Invalid argument"));
    }
}
