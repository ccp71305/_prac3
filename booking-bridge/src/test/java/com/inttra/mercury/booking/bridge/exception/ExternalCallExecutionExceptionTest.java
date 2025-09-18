package com.inttra.mercury.booking.bridge.exception;


import com.inttra.mercury.booking.bridge.externalwrapper.exception.ExternalCallExecutionException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExternalCallExecutionExceptionTest {

    @Test
    void testConstructorWithMessageAndCause() {
        String message = "External call failed";
        Throwable cause = new RuntimeException("Root cause");
        ExternalCallExecutionException exception =
                new ExternalCallExecutionException(message, cause);

        assertEquals(message, exception.getMessage());
        assertEquals(cause, exception.getCause());
    }
}