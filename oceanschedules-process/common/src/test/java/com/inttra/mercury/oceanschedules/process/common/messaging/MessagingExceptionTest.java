package com.inttra.mercury.oceanschedules.process.common.messaging;

import org.junit.Test;

import static org.junit.Assert.*;

public class MessagingExceptionTest {

    @Test
    public void testDefaultConstructor() {
        MessagingException exception = new MessagingException();
        
        assertNotNull(exception);
        assertNull(exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    public void testConstructorWithMessage() {
        String expectedMessage = "Test error message";
        MessagingException exception = new MessagingException(expectedMessage);
        
        assertNotNull(exception);
        assertEquals(expectedMessage, exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    public void testConstructorWithMessageAndCause() {
        String expectedMessage = "Test error message";
        Throwable expectedCause = new IllegalArgumentException("Root cause");
        MessagingException exception = new MessagingException(expectedMessage, expectedCause);
        
        assertNotNull(exception);
        assertEquals(expectedMessage, exception.getMessage());
        assertEquals(expectedCause, exception.getCause());
    }

    @Test
    public void testConstructorWithCause() {
        Throwable expectedCause = new NullPointerException("Null pointer error");
        MessagingException exception = new MessagingException(expectedCause);
        
        assertNotNull(exception);
        assertEquals(expectedCause, exception.getCause());
        assertTrue(exception.getMessage().contains("NullPointerException"));
    }

    @Test
    public void testConstructorWithAllParameters() {
        String expectedMessage = "Test error message";
        Throwable expectedCause = new RuntimeException("Root cause");
        boolean enableSuppression = true;
        boolean writableStackTrace = true;
        
        MessagingException exception = new MessagingException(
            expectedMessage, 
            expectedCause, 
            enableSuppression, 
            writableStackTrace
        );
        
        assertNotNull(exception);
        assertEquals(expectedMessage, exception.getMessage());
        assertEquals(expectedCause, exception.getCause());
        assertNotNull(exception.getStackTrace());
    }

    @Test
    public void testConstructorWithAllParametersDisablingSuppression() {
        String expectedMessage = "Test error message";
        Throwable expectedCause = new RuntimeException("Root cause");
        boolean enableSuppression = false;
        boolean writableStackTrace = true;
        
        MessagingException exception = new MessagingException(
            expectedMessage, 
            expectedCause, 
            enableSuppression, 
            writableStackTrace
        );
        
        assertNotNull(exception);
        assertEquals(expectedMessage, exception.getMessage());
        assertEquals(expectedCause, exception.getCause());
        
        // Add a suppressed exception - it should not be added if enableSuppression is false
        RuntimeException suppressed = new RuntimeException("Suppressed");
        exception.addSuppressed(suppressed);
        
        assertEquals(0, exception.getSuppressed().length);
    }

    @Test
    public void testConstructorWithAllParametersDisablingStackTrace() {
        String expectedMessage = "Test error message";
        Throwable expectedCause = new RuntimeException("Root cause");
        boolean enableSuppression = true;
        boolean writableStackTrace = false;
        
        MessagingException exception = new MessagingException(
            expectedMessage, 
            expectedCause, 
            enableSuppression, 
            writableStackTrace
        );
        
        assertNotNull(exception);
        assertEquals(expectedMessage, exception.getMessage());
        assertEquals(expectedCause, exception.getCause());
        assertEquals(0, exception.getStackTrace().length);
    }

    @Test
    public void testExceptionIsRuntimeException() {
        MessagingException exception = new MessagingException("Test");
        
        assertTrue(exception instanceof RuntimeException);
    }

    @Test(expected = MessagingException.class)
    public void testExceptionCanBeThrown() {
        throw new MessagingException("Test exception");
    }

    @Test
    public void testExceptionWithNullMessage() {
        MessagingException exception = new MessagingException((String) null);
        
        assertNotNull(exception);
        assertNull(exception.getMessage());
    }

    @Test
    public void testExceptionWithNullCause() {
        MessagingException exception = new MessagingException((Throwable) null);
        
        assertNotNull(exception);
        assertNull(exception.getCause());
    }

    @Test
    public void testExceptionChaining() {
        Throwable rootCause = new IllegalStateException("Root cause");
        Throwable intermediateCause = new MessagingException("Intermediate", rootCause);
        MessagingException topException = new MessagingException("Top level", intermediateCause);
        
        assertEquals("Top level", topException.getMessage());
        assertEquals(intermediateCause, topException.getCause());
        assertEquals(rootCause, topException.getCause().getCause());
    }
}
