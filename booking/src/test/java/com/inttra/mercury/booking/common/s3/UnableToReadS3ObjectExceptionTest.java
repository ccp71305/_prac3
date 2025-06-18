package com.inttra.mercury.booking.common.s3;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class UnableToReadS3ObjectExceptionTest {
    @Test
    public void constructorSetsMessageAndCauseCorrectly() {
        String message = "Unable to read S3 object";
        Throwable cause = new RuntimeException("Root cause");
        UnableToReadS3Object exception = new UnableToReadS3Object(message, cause);

        Assertions.assertEquals(message, exception.getMessage());
        Assertions.assertEquals(cause, exception.getCause());
    }

    @Test
    public void constructorHandlesNullMessageAndCause() {
        UnableToReadS3Object exception = new UnableToReadS3Object(null, null);

        Assertions.assertNull(exception.getMessage());
        Assertions.assertNull(exception.getCause());
    }
}
