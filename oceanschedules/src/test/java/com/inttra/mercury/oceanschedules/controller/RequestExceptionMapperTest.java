package com.inttra.mercury.oceanschedules.controller;

import com.inttra.mercury.exception.model.ExceptionResponse;
import com.inttra.mercury.oceanschedules.exception.MercuryOSRequestException;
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
class RequestExceptionMapperTest {

    @Mock
    private HttpServletRequest httpServletRequest;

    @InjectMocks
    private RequestExceptionMapper requestExceptionMapper;

    private static final String REQUEST_ID = "test-request-id-123";

    @BeforeEach
    void setUp() {
        when(httpServletRequest.getAttribute("x-request-id")).thenReturn(REQUEST_ID);
        when(httpServletRequest.getHeader("Accept-Language")).thenReturn(null);
    }

    @Test
    void testToResponse_GenericBadRequest() {
        // Arrange
        MercuryOSRequestException exception = new MercuryOSRequestException(
                MercuryOSRequestException.MER_OSREQ_EX.GENERIC_BAD_REQUEST);

        // Act
        Response response = requestExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertNotNull(entity);
        assertEquals(REQUEST_ID, entity.getUuid());
        assertEquals(4000, entity.getErrorCode());
        assertFalse(entity.getErrorMessages().isEmpty());
        assertTrue(entity.getErrorMessages().contains("Bad request."));
    }

    @Test
    void testToResponse_InvalidRequestPayload() {
        // Arrange
        MercuryOSRequestException exception = new MercuryOSRequestException(
                MercuryOSRequestException.MER_OSREQ_EX.INVALID_REQUEST_PAYLOAD);

        // Act
        Response response = requestExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertEquals(4100, entity.getErrorCode());
        assertTrue(entity.getErrorMessages().contains("Invalid request payload."));
    }

    @Test
    void testToResponse_MissingRequiredQueryParam() {
        // Arrange
        MercuryOSRequestException exception = new MercuryOSRequestException(
                MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM);

        // Act
        Response response = requestExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertEquals(4400, entity.getErrorCode());
        assertTrue(entity.getErrorMessages().contains("Missing required query param."));
    }

    @Test
    void testToResponse_InvalidSearchDateFormat() {
        // Arrange
        MercuryOSRequestException exception = new MercuryOSRequestException(
                MercuryOSRequestException.MER_OSREQ_EX.INVALID_SEARCH_DATE_FORMAT);

        // Act
        Response response = requestExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertEquals(4410, entity.getErrorCode());
        assertTrue(entity.getErrorMessages().contains("Invalid search date format."));
    }

    @Test
    void testToResponse_InvalidOrigin() {
        // Arrange
        MercuryOSRequestException exception = new MercuryOSRequestException(
                MercuryOSRequestException.MER_OSREQ_EX.INVALID_ORIGIN);

        // Act
        Response response = requestExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertEquals(4415, entity.getErrorCode());
        assertTrue(entity.getErrorMessages().contains("Invalid origin UN location code."));
    }

    @Test
    void testToResponse_InvalidDestination() {
        // Arrange
        MercuryOSRequestException exception = new MercuryOSRequestException(
                MercuryOSRequestException.MER_OSREQ_EX.INVALID_DESTINATION);

        // Act
        Response response = requestExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertEquals(4420, entity.getErrorCode());
        assertTrue(entity.getErrorMessages().contains("Invalid destination UN location code."));
    }

    @Test
    void testToResponse_InvalidWeeksOut() {
        // Arrange
        MercuryOSRequestException exception = new MercuryOSRequestException(
                MercuryOSRequestException.MER_OSREQ_EX.INVALID_WEEKS_OUT);

        // Act
        Response response = requestExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertEquals(4425, entity.getErrorCode());
        assertTrue(entity.getErrorMessages().contains("Weeks out must be a whole number between 1 to 6"));
    }

    @Test
    void testToResponse_WithUUID() {
        // Arrange
        UUID uuid = UUID.randomUUID();
        MercuryOSRequestException exception = new MercuryOSRequestException(
                uuid, MercuryOSRequestException.MER_OSREQ_EX.GENERIC_BAD_REQUEST);

        // Act
        Response response = requestExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertNotNull(entity);
        assertEquals(REQUEST_ID, entity.getUuid());
    }

    @Test
    void testToResponse_WithDifferentLocale() {
        // Arrange
        when(httpServletRequest.getHeader("Accept-Language")).thenReturn("fr-FR");
        MercuryOSRequestException exception = new MercuryOSRequestException(
                MercuryOSRequestException.MER_OSREQ_EX.GENERIC_BAD_REQUEST);

        // Act
        Response response = requestExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertNotNull(entity);
        assertFalse(entity.getErrorMessages().isEmpty());
    }

    @Test
    void testToResponse_NoRequestIdHeader() {
        // Arrange
        when(httpServletRequest.getAttribute("x-request-id")).thenReturn(null);
        MercuryOSRequestException exception = new MercuryOSRequestException(
                MercuryOSRequestException.MER_OSREQ_EX.GENERIC_BAD_REQUEST);

        // Act
        Response response = requestExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertNotNull(entity);
        // Request ID will be generated if attribute is not present
        assertNotNull(entity.getUuid());
    }
}
