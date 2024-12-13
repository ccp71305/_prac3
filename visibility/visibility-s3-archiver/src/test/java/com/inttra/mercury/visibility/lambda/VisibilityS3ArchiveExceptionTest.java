package com.inttra.mercury.visibility.lambda;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class VisibilityS3ArchiveExceptionTest {

    @Test
    public void testConstructor() {
        VisibilityS3ArchiveException exception = new VisibilityS3ArchiveException();
        assertNotNull(exception);
        exception = new VisibilityS3ArchiveException("testMessage");
        assertEquals(exception.getMessage(), "testMessage");
        exception = new VisibilityS3ArchiveException("testMessage1", new RuntimeException());
        assertEquals(exception.getMessage(), "testMessage1");
    }
}