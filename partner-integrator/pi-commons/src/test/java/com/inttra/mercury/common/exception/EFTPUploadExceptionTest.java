package com.inttra.mercury.common.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EFTPUploadExceptionTest {

    @Test
    void testDefaultConstructor() {
        EFTPUploadException exception = new EFTPUploadException();
        assertEquals("The message upload to partner FTP failed", exception.getMessage());
    }

    @Test
    void testConstructorWithMessage() {
        EFTPUploadException exception = new EFTPUploadException("Custom error message");
        assertEquals("Custom error message", exception.getMessage());
    }

    @Test
    void testSetMessage() {
        EFTPUploadException exception = new EFTPUploadException();
        exception.setMessage("Updated message");
        assertEquals("Updated message", exception.getMessage());
    }
}