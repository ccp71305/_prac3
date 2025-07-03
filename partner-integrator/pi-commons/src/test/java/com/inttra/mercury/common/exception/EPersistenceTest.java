package com.inttra.mercury.common.exception;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EPersistenceTest {

    @Test
    void testDefaultConstructor() {
        EPersistence exception = new EPersistence();
        assertEquals("Persistence Exception", exception.getMessage());
    }

    @Test
    void testConstructorWithSQLException() {
        SQLException sqlException = new SQLException("SQL error", "state", 17006);
        EPersistence exception = new EPersistence(sqlException);
        assertEquals("SQL error", exception.getMessage());
        assertEquals(17006, exception.getErrorCode());
    }

    @Test
    void testConstructorWithMessage() {
        EPersistence exception = new EPersistence("Custom error message");
        assertEquals("Custom error message", exception.getMessage());
    }

    @Test
    void testConstructorWithMessageAndCode() {
        EPersistence exception = new EPersistence("Custom error message", 1013);
        assertEquals("Custom error message", exception.getMessage());
        assertEquals(1013, exception.getErrorCode());
    }

    @Test
    void testConstructorWithMessageAndThrowable() {
        Throwable cause = new RuntimeException("Cause of the error");
        EPersistence exception = new EPersistence("Custom error message", cause);
        assertEquals("Custom error message", exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    @Test
    void testToStringWithErrorCode() {
        EPersistence exception = new EPersistence("Custom error message", 17006);
        String expected = "Custom error message";
        assertEquals(expected, exception.getMessage());
        assertEquals(17006, exception.getErrorCode());
    }

    @Test
    void testToStringWithoutErrorCode() {
        EPersistence exception = new EPersistence("Custom error message",123);
        assertEquals("SQL Exception Code : " + 123 + "  Message : com.inttra.mercury.common.exception.EPersistence: "+exception.getMessage(), exception.toString());
        exception = new EPersistence("Custom error message",0);
        assertEquals("com.inttra.mercury.common.exception.EPersistence: "+exception.getMessage(), exception.toString());

    }
}