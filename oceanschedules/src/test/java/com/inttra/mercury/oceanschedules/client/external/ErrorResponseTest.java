package com.inttra.mercury.oceanschedules.client.external;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class ErrorResponseTest {

    @Test
    public void testErrorResponse_SettersAndGetters() {
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setMessage("Test error message");
        errorResponse.setHttpStatus(500);

        assertEquals("Test error message", errorResponse.getMessage());
        assertEquals(500, errorResponse.getHttpStatus());
    }

    @Test
    public void testErrorResponse_DefaultConstructor() {
        ErrorResponse errorResponse = new ErrorResponse();
        assertNotNull(errorResponse);
    }

    @Test
    public void testErrorResponse_WithNullMessage() {
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setMessage(null);
        errorResponse.setHttpStatus(404);

        assertEquals(null, errorResponse.getMessage());
        assertEquals(404, errorResponse.getHttpStatus());
    }

    @Test
    public void testErrorResponse_WithZeroStatus() {
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setMessage("Success");
        errorResponse.setHttpStatus(0);

        assertEquals("Success", errorResponse.getMessage());
        assertEquals(0, errorResponse.getHttpStatus());
    }

    @Test
    public void testErrorResponse_WithNegativeStatus() {
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setMessage("Invalid status");
        errorResponse.setHttpStatus(-1);

        assertEquals("Invalid status", errorResponse.getMessage());
        assertEquals(-1, errorResponse.getHttpStatus());
    }
}
