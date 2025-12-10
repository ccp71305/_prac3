package com.inttra.mercury.oceanschedules.controller;

import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import com.inttra.mercury.exception.model.ExceptionResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Response;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UnrecognizedPropertyExceptionMapperTest {

    @Mock
    private HttpServletRequest httpServletRequest;

    @InjectMocks
    private UnrecognizedPropertyExceptionMapper unrecognizedPropertyExceptionMapper;

    private static final String REQUEST_ID = "test-request-id-unrecognized";

    @BeforeEach
    void setUp() {
        when(httpServletRequest.getAttribute("x-request-id")).thenReturn(REQUEST_ID);
    }

    @Test
    void testToResponse_UnrecognizedProperty() {
        // Arrange
        UnrecognizedPropertyException exception = createUnrecognizedPropertyException("unknownField");

        // Act
        Response response = unrecognizedPropertyExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertNotNull(entity);
        assertEquals(REQUEST_ID, entity.getUuid());
        assertEquals(0, entity.getErrorCode());
        assertFalse(entity.getErrorMessages().isEmpty());
        assertTrue(entity.getErrorMessages().contains("UnrecognizedPropertyException"));
    }

    @Test
    void testToResponse_VerifyErrorCode() {
        // Arrange
        UnrecognizedPropertyException exception = createUnrecognizedPropertyException("invalidProperty");

        // Act
        Response response = unrecognizedPropertyExceptionMapper.toResponse(exception);

        // Assert
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertNotNull(entity);
        assertEquals(0, entity.getErrorCode(), "Error code should always be 0 for UnrecognizedPropertyException");
    }

    @Test
    void testToResponse_VerifyResponseStatus() {
        // Arrange
        UnrecognizedPropertyException exception = createUnrecognizedPropertyException("badField");

        // Act
        Response response = unrecognizedPropertyExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(400, response.getStatus());
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
    }

    @Test
    void testToResponse_NoRequestIdHeader() {
        // Arrange
        when(httpServletRequest.getAttribute("x-request-id")).thenReturn(null);
        UnrecognizedPropertyException exception = createUnrecognizedPropertyException("someField");

        // Act
        Response response = unrecognizedPropertyExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertNotNull(entity);
        assertNotNull(entity.getUuid());
    }

    @Test
    void testToResponse_WithEmptyRequestId() {
        // Arrange
        when(httpServletRequest.getAttribute("x-request-id")).thenReturn("");
        UnrecognizedPropertyException exception = createUnrecognizedPropertyException("field");

        // Act
        Response response = unrecognizedPropertyExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertNotNull(entity);
        // Empty string attribute returns empty string (not UUID)
        assertEquals("", entity.getUuid());
    }

    @Test
    void testToResponse_ErrorMessageContainsExceptionType() {
        // Arrange
        UnrecognizedPropertyException exception = createUnrecognizedPropertyException("unknownProperty");

        // Act
        Response response = unrecognizedPropertyExceptionMapper.toResponse(exception);

        // Assert
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertNotNull(entity);
        assertNotNull(entity.getErrorMessages());
        assertEquals(1, entity.getErrorMessages().size());
        
        // The error message should be the simple name of the exception class
        String errorMessage = entity.getErrorMessages().iterator().next();
        assertEquals("UnrecognizedPropertyException", errorMessage);
    }

    @Test
    void testToResponse_MultipleUnrecognizedProperties() {
        // Test that each unrecognized property exception is handled independently
        
        // Arrange
        UnrecognizedPropertyException exception1 = createUnrecognizedPropertyException("field1");
        UnrecognizedPropertyException exception2 = createUnrecognizedPropertyException("field2");

        // Act
        Response response1 = unrecognizedPropertyExceptionMapper.toResponse(exception1);
        Response response2 = unrecognizedPropertyExceptionMapper.toResponse(exception2);

        // Assert
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response1.getStatus());
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response2.getStatus());
        
        ExceptionResponse entity1 = (ExceptionResponse) response1.getEntity();
        ExceptionResponse entity2 = (ExceptionResponse) response2.getEntity();
        
        assertNotNull(entity1);
        assertNotNull(entity2);
        assertEquals(entity1.getErrorMessages(), entity2.getErrorMessages());
    }

    @Test
    void testToResponse_VerifyExceptionResponseStructure() {
        // Arrange
        UnrecognizedPropertyException exception = createUnrecognizedPropertyException("testField");

        // Act
        Response response = unrecognizedPropertyExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertNotNull(response.getEntity());
        assertTrue(response.getEntity() instanceof ExceptionResponse);
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertNotNull(entity.getUuid());
        assertNotNull(entity.getErrorMessages());
        assertTrue(entity.getErrorCode() >= 0);
    }

    // Helper method to create UnrecognizedPropertyException
    private UnrecognizedPropertyException createUnrecognizedPropertyException(String propertyName) {
        try {
            return new UnrecognizedPropertyException(
                    null,
                    "Unrecognized field \"" + propertyName + "\"",
                    null,
                    Object.class,
                    propertyName,
                    null
            );
        } catch (Exception e) {
            // Fallback if constructor fails
            throw new RuntimeException("Could not create exception", e);
        }
    }
}
