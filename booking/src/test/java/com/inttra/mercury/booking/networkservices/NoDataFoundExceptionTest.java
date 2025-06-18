package com.inttra.mercury.booking.networkservices;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class NoDataFoundExceptionTest {

    @Test
    public void testConstructorWithMessage() {
        String message = "No data found";
        NoDataFoundException exception = new NoDataFoundException(message);

        assertNotNull(exception);
        assertEquals(message, exception.getMessage());
    }

    @Test
    public void testConstructorWithNullMessage() {
        NoDataFoundException exception = new NoDataFoundException(null);

        assertNotNull(exception);
        assertNull(exception.getMessage());
    }
}