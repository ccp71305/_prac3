package com.inttra.mercury.oceanschedules.controller;

import com.inttra.mercury.exception.MercurySecurityException;
import com.inttra.mercury.exception.model.ExceptionResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.core.Response;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SecurityExceptionMapperTest {

    @Mock
    private HttpServletRequest httpServletRequest;

    @InjectMocks
    private SecurityExceptionMapper securityExceptionMapper;

    private static final String REQUEST_ID = "test-request-id-456";

    @BeforeEach
    void setUp() {
        when(httpServletRequest.getAttribute("x-request-id")).thenReturn(REQUEST_ID);
        when(httpServletRequest.getHeader("Accept-Language")).thenReturn(null);
    }

    @Test
    void testToResponse_Unauthorized() {
        // Arrange
        MercurySecurityException exception = new MercurySecurityException(
                MercurySecurityException.MER_SEC_EX.MERCURY_RESOURCE_UNAUTHORIZED);

        // Act
        Response response = securityExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertNotNull(entity);
        assertEquals(REQUEST_ID, entity.getUuid());
        assertEquals(MercurySecurityException.MER_SEC_EX.MERCURY_RESOURCE_UNAUTHORIZED.getErrorCode(), 
                     entity.getErrorCode());
        assertFalse(entity.getErrorMessages().isEmpty());
    }

    @Test
    void testToResponse_Forbidden() {
        // Arrange
        MercurySecurityException exception = new MercurySecurityException(
                MercurySecurityException.MER_SEC_EX.MERCURY_RESOURCE_FORBIDDEN);

        // Act
        Response response = securityExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.FORBIDDEN.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertNotNull(entity);
        assertEquals(REQUEST_ID, entity.getUuid());
        assertEquals(MercurySecurityException.MER_SEC_EX.MERCURY_RESOURCE_FORBIDDEN.getErrorCode(), 
                     entity.getErrorCode());
        assertFalse(entity.getErrorMessages().isEmpty());
    }

    @Test
    void testToResponse_WithUUID_Unauthorized() {
        // Arrange
        UUID uuid = UUID.randomUUID();
        MercurySecurityException exception = new MercurySecurityException(
                uuid, MercurySecurityException.MER_SEC_EX.MERCURY_RESOURCE_UNAUTHORIZED);

        // Act
        Response response = securityExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertNotNull(entity);
        assertEquals(REQUEST_ID, entity.getUuid());
    }

    @Test
    void testToResponse_WithUUID_Forbidden() {
        // Arrange
        UUID uuid = UUID.randomUUID();
        MercurySecurityException exception = new MercurySecurityException(
                uuid, MercurySecurityException.MER_SEC_EX.MERCURY_RESOURCE_FORBIDDEN);

        // Act
        Response response = securityExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.FORBIDDEN.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertNotNull(entity);
        assertEquals(REQUEST_ID, entity.getUuid());
    }

    @Test
    void testToResponse_WithDifferentLocale() {
        // Arrange
        when(httpServletRequest.getHeader("Accept-Language")).thenReturn("de-DE");
        MercurySecurityException exception = new MercurySecurityException(
                MercurySecurityException.MER_SEC_EX.MERCURY_RESOURCE_UNAUTHORIZED);

        // Act
        Response response = securityExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertNotNull(entity);
        assertFalse(entity.getErrorMessages().isEmpty());
    }

    @Test
    void testToResponse_NoRequestIdHeader() {
        // Arrange
        when(httpServletRequest.getAttribute("x-request-id")).thenReturn(null);
        MercurySecurityException exception = new MercurySecurityException(
                MercurySecurityException.MER_SEC_EX.MERCURY_RESOURCE_FORBIDDEN);

        // Act
        Response response = securityExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.FORBIDDEN.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertNotNull(entity);
        assertNotNull(entity.getUuid());
    }

    @Test
    void testToResponse_VerifyErrorCodeDeterminesStatus() {
        // Test that the error code specifically determines UNAUTHORIZED vs FORBIDDEN
        
        // Arrange - UNAUTHORIZED case
        MercurySecurityException unauthorizedException = new MercurySecurityException(
                MercurySecurityException.MER_SEC_EX.MERCURY_RESOURCE_UNAUTHORIZED);

        // Act
        Response unauthorizedResponse = securityExceptionMapper.toResponse(unauthorizedException);

        // Assert
        assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), unauthorizedResponse.getStatus());
        
        // Arrange - FORBIDDEN case (any other security exception)
        MercurySecurityException forbiddenException = new MercurySecurityException(
                MercurySecurityException.MER_SEC_EX.MERCURY_RESOURCE_FORBIDDEN);

        // Act
        Response forbiddenResponse = securityExceptionMapper.toResponse(forbiddenException);

        // Assert
        assertEquals(Response.Status.FORBIDDEN.getStatusCode(), forbiddenResponse.getStatus());
    }
}
