package com.inttra.mercury.booking.common;

import com.inttra.mercury.booking.common.messaging.MessagingException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class MessagingExceptionTest {

    @Test
    public void messagingException_returnsMessageWhenMessageIsProvided() {
        MessagingException exception = new MessagingException("Error occurred");
        Assertions.assertEquals("Error occurred", exception.getMessage());
    }

    @Test
    public void messagingException_returnsCauseWhenCauseIsProvided() {
        Throwable cause = new Throwable("Root cause");
        MessagingException exception = new MessagingException(cause);
        Assertions.assertEquals(cause, exception.getCause());
    }

    @Test
    public void messagingException_returnsMessageAndCauseWhenBothAreProvided() {
        Throwable cause = new Throwable("Root cause");
        MessagingException exception = new MessagingException("Error occurred", cause);
        Assertions.assertEquals("Error occurred", exception.getMessage());
        Assertions.assertEquals(cause, exception.getCause());
    }

    @Test
    public void messagingException_supportsSuppressionAndWritableStackTrace() {
        Throwable cause = new Throwable("Root cause");
        MessagingException exception = new MessagingException("Error occurred", cause, true, false);
        Assertions.assertEquals("Error occurred", exception.getMessage());
        Assertions.assertEquals(cause, exception.getCause());
        Assertions.assertFalse(exception.getStackTrace().length > 0);
    }
}
