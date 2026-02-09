package com.inttra.mercury.booking.bridge.externalwrapper.exception;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.core.exception.SdkClientException;

class NonRecoverableExceptionTest {
    @Test
    void createsExceptionWithMessageAndCause() {
        String message = "AWS error occurred";
        SdkClientException cause = SdkClientException.create("Underlying SDK error");

        UnrecoverableAWSException exception = new UnrecoverableAWSException(message, cause);

        Assertions.assertEquals(message, exception.getMessage());
        Assertions.assertEquals(cause, exception.getCause());
    }
    
    @Test
    void handlesNullMessageAndCause() {
        UnrecoverableAWSException exception = new UnrecoverableAWSException(null, null);

        Assertions.assertNull(exception.getMessage());
        Assertions.assertNull(exception.getCause());
    }
}