package com.inttra.mercury.oceanschedules.controller;

import com.inttra.mercury.exception.model.ExceptionResponse;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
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
class ServiceExceptionMapperTest {

    @Mock
    private HttpServletRequest httpServletRequest;

    @InjectMocks
    private ServiceExceptionMapper serviceExceptionMapper;

    private static final String REQUEST_ID = "test-request-id-789";

    @BeforeEach
    void setUp() {
        when(httpServletRequest.getAttribute("x-request-id")).thenReturn(REQUEST_ID);
        when(httpServletRequest.getHeader("Accept-Language")).thenReturn(null);
    }

    @Test
    void testToResponse_GenericServiceException() {
        // Arrange
        MercuryOSServiceException exception = new MercuryOSServiceException(
                MercuryOSServiceException.MER_OSSVC_EX.GENERIC_SERVICE_EXCEPTION);

        // Act
        Response response = serviceExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertNotNull(entity);
        assertEquals(REQUEST_ID, entity.getUuid());
        assertEquals(3100, entity.getErrorCode());
        assertFalse(entity.getErrorMessages().isEmpty());
        assertTrue(entity.getErrorMessages().contains("An error occurred"));
    }

    @Test
    void testToResponse_ResourceFetchException() {
        // Arrange
        MercuryOSServiceException exception = new MercuryOSServiceException(
                MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);

        // Act
        Response response = serviceExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertEquals(3101, entity.getErrorCode());
        assertTrue(entity.getErrorMessages().contains("Resource fetch exception."));
    }

    @Test
    void testToResponse_ResourceCreateException() {
        // Arrange
        MercuryOSServiceException exception = new MercuryOSServiceException(
                MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_CREATE_EXCEPTION);

        // Act
        Response response = serviceExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertEquals(3102, entity.getErrorCode());
        assertTrue(entity.getErrorMessages().contains("Resource create exception."));
    }

    @Test
    void testToResponse_ResourceUpdateException() {
        // Arrange
        MercuryOSServiceException exception = new MercuryOSServiceException(
                MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_UPDATE_EXCEPTION);

        // Act
        Response response = serviceExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertEquals(3103, entity.getErrorCode());
        assertTrue(entity.getErrorMessages().contains("Resource update exception."));
    }

    @Test
    void testToResponse_ResourceDeleteException() {
        // Arrange
        MercuryOSServiceException exception = new MercuryOSServiceException(
                MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_DELETE_EXCEPTION);

        // Act
        Response response = serviceExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertEquals(3105, entity.getErrorCode());
        assertTrue(entity.getErrorMessages().contains("Resource delete exception."));
    }

    @Test
    void testToResponse_RestClientUnknownMethodRequest() {
        // Arrange
        MercuryOSServiceException exception = new MercuryOSServiceException(
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_UNKNOWN_METHOD_REQUEST);

        // Act
        Response response = serviceExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertEquals(3300, entity.getErrorCode());
        assertTrue(entity.getErrorMessages().contains("Unknown rest client method request"));
    }

    @Test
    void testToResponse_RestClientRequestFailure() {
        // Arrange
        MercuryOSServiceException exception = new MercuryOSServiceException(
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE);

        // Act
        Response response = serviceExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertEquals(3301, entity.getErrorCode());
        assertTrue(entity.getErrorMessages().contains("Rest client request failed."));
    }

    @Test
    void testToResponse_RestClientGetFailure() {
        // Arrange
        MercuryOSServiceException exception = new MercuryOSServiceException(
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_GET_FAILURE);

        // Act
        Response response = serviceExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertEquals(3305, entity.getErrorCode());
    }

    @Test
    void testToResponse_RestClientResourceNotFound() {
        // Arrange
        MercuryOSServiceException exception = new MercuryOSServiceException(
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_NOT_FOUND);

        // Act
        Response response = serviceExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertEquals(3404, entity.getErrorCode());
        assertTrue(entity.getErrorMessages().contains("Rest client resource not found."));
    }

    @Test
    void testToResponse_RestClientResourceISE() {
        // Arrange
        MercuryOSServiceException exception = new MercuryOSServiceException(
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_ISE);

        // Act
        Response response = serviceExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertEquals(3500, entity.getErrorCode());
        assertTrue(entity.getErrorMessages().contains("Rest client resource internal server error."));
    }

    @Test
    void testToResponse_WithUUID() {
        // Arrange
        UUID uuid = UUID.randomUUID();
        MercuryOSServiceException exception = new MercuryOSServiceException(
                uuid, MercuryOSServiceException.MER_OSSVC_EX.GENERIC_SERVICE_EXCEPTION);

        // Act
        Response response = serviceExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertNotNull(entity);
        assertEquals(REQUEST_ID, entity.getUuid());
    }

    @Test
    void testToResponse_WithDifferentLocale() {
        // Arrange
        when(httpServletRequest.getHeader("Accept-Language")).thenReturn("ja-JP");
        MercuryOSServiceException exception = new MercuryOSServiceException(
                MercuryOSServiceException.MER_OSSVC_EX.GENERIC_SERVICE_EXCEPTION);

        // Act
        Response response = serviceExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertNotNull(entity);
        assertFalse(entity.getErrorMessages().isEmpty());
    }

    @Test
    void testToResponse_NoRequestIdHeader() {
        // Arrange
        when(httpServletRequest.getAttribute("x-request-id")).thenReturn(null);
        MercuryOSServiceException exception = new MercuryOSServiceException(
                MercuryOSServiceException.MER_OSSVC_EX.GENERIC_SERVICE_EXCEPTION);

        // Act
        Response response = serviceExceptionMapper.toResponse(exception);

        // Assert
        assertNotNull(response);
        assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
        
        ExceptionResponse entity = (ExceptionResponse) response.getEntity();
        assertNotNull(entity);
        assertNotNull(entity.getUuid());
    }

    @Test
    void testToResponse_AllExceptionsReturnInternalServerError() {
        // Test that all service exceptions map to 500 status code
        
        MercuryOSServiceException.MER_OSSVC_EX[] allExceptions = {
            MercuryOSServiceException.MER_OSSVC_EX.GENERIC_SERVICE_EXCEPTION,
            MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION,
            MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE,
            MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_NOT_FOUND
        };

        for (MercuryOSServiceException.MER_OSSVC_EX exceptionType : allExceptions) {
            // Arrange
            MercuryOSServiceException exception = new MercuryOSServiceException(exceptionType);

            // Act
            Response response = serviceExceptionMapper.toResponse(exception);

            // Assert
            assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus(),
                    "Exception type " + exceptionType + " should return 500");
        }
    }
}
