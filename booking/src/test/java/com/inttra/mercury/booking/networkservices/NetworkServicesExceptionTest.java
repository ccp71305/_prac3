package com.inttra.mercury.booking.networkservices;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class NetworkServicesExceptionTest {
    @Test
    public void networkServicesException_returnsMessageWhenMessageIsProvided() {
        NetworkServicesException exception = new NetworkServicesException("Error occurred");
        Assertions.assertEquals("Error occurred", exception.getMessage());
    }

    @Test
    public void networkServicesException_returnsCauseWhenCauseIsProvided() {
        Throwable cause = new Throwable("Root cause");
        NetworkServicesException exception = new NetworkServicesException(cause);
        Assertions.assertEquals(cause, exception.getCause());
    }

    @Test
    public void networkServicesException_returnsMessageAndCauseWhenBothAreProvided() {
        Throwable cause = new Throwable("Root cause");
        NetworkServicesException exception = new NetworkServicesException("Error occurred", cause);
        Assertions.assertEquals("Error occurred", exception.getMessage());
        Assertions.assertEquals(cause, exception.getCause());
    }

    @Test
    public void networkServicesException_supportsSuppressionAndWritableStackTrace() {
        Throwable cause = new Throwable("Root cause");
        NetworkServicesException exception = new NetworkServicesException("Error occurred", cause, true, false);
        Assertions.assertEquals("Error occurred", exception.getMessage());
        Assertions.assertEquals(cause, exception.getCause());
        Assertions.assertFalse(exception.getStackTrace().length > 0);
    }
}
