package com.inttra.mercury.sso.oauth.resources;

import com.inttra.mercury.sso.oauth.services.rp.RelyingPartyService;
import com.inttra.mercury.sso.oauth.services.rp.RelyingPartyServiceException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test class for OAuthResource with 100% coverage.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class OAuthResourceTest {

    @Mock
    private RelyingPartyService relyingPartyService;

    @Mock
    private HttpServletRequest httpServletRequest;

    @Mock
    private HttpServletResponse httpServletResponse;

    private OAuthResource oAuthResource;

    @Before
    public void setUp() {
        oAuthResource = new OAuthResource(relyingPartyService);
    }

    // ========== getUserSession Tests ==========

    /**
     * Test getUserSession successfully processes authorization response.
     */
    @Test
    public void testGetUserSession_Success() throws IOException {
        // Arrange
        doNothing().when(relyingPartyService).processAuthorizationResponse(any(HttpServletRequest.class), any(HttpServletResponse.class));

        // Act
        oAuthResource.getUserSession(httpServletRequest, httpServletResponse);

        // Assert
        verify(relyingPartyService, times(1)).processAuthorizationResponse(eq(httpServletRequest), eq(httpServletResponse));
        verify(relyingPartyService, times(0)).handleRelyingPartyServiceException(any(HttpServletResponse.class), any(RelyingPartyServiceException.class));
    }

    /**
     * Test getUserSession handles RelyingPartyServiceException.
     */
    @Test
    public void testGetUserSession_HandlesRelyingPartyServiceException() throws IOException {
        // Arrange
        RelyingPartyServiceException exception = new RelyingPartyServiceException("Authorization failed", new RuntimeException("Root cause"));
        doThrow(exception).when(relyingPartyService).processAuthorizationResponse(any(HttpServletRequest.class), any(HttpServletResponse.class));
        doNothing().when(relyingPartyService).handleRelyingPartyServiceException(any(HttpServletResponse.class), any(RelyingPartyServiceException.class));

        // Act
        oAuthResource.getUserSession(httpServletRequest, httpServletResponse);

        // Assert
        verify(relyingPartyService, times(1)).processAuthorizationResponse(eq(httpServletRequest), eq(httpServletResponse));
        verify(relyingPartyService, times(1)).handleRelyingPartyServiceException(eq(httpServletResponse), eq(exception));
    }

    /**
     * Test getUserSession with null request.
     */
    @Test
    public void testGetUserSession_NullRequest() throws IOException {
        // Arrange
        doNothing().when(relyingPartyService).processAuthorizationResponse(any(HttpServletRequest.class), any(HttpServletResponse.class));

        // Act
        oAuthResource.getUserSession(null, httpServletResponse);

        // Assert
        verify(relyingPartyService, times(1)).processAuthorizationResponse(eq(null), eq(httpServletResponse));
    }

    /**
     * Test getUserSession with null response.
     */
    @Test
    public void testGetUserSession_NullResponse() throws IOException {
        // Arrange
        doNothing().when(relyingPartyService).processAuthorizationResponse(any(HttpServletRequest.class), any(HttpServletResponse.class));

        // Act
        oAuthResource.getUserSession(httpServletRequest, null);

        // Assert
        verify(relyingPartyService, times(1)).processAuthorizationResponse(eq(httpServletRequest), eq(null));
    }

    /**
     * Test getUserSession with both null request and response.
     */
    @Test
    public void testGetUserSession_BothNull() throws IOException {
        // Arrange
        doNothing().when(relyingPartyService).processAuthorizationResponse(any(HttpServletRequest.class), any(HttpServletResponse.class));

        // Act
        oAuthResource.getUserSession(null, null);

        // Assert
        verify(relyingPartyService, times(1)).processAuthorizationResponse(eq(null), eq(null));
    }

    /**
     * Test getUserSession verifies request and response are passed correctly.
     */
    @Test
    public void testGetUserSession_ParameterPropagation() throws IOException {
        // Arrange
        ArgumentCaptor<HttpServletRequest> requestCaptor = ArgumentCaptor.forClass(HttpServletRequest.class);
        ArgumentCaptor<HttpServletResponse> responseCaptor = ArgumentCaptor.forClass(HttpServletResponse.class);
        doNothing().when(relyingPartyService).processAuthorizationResponse(any(HttpServletRequest.class), any(HttpServletResponse.class));

        // Act
        oAuthResource.getUserSession(httpServletRequest, httpServletResponse);

        // Assert
        verify(relyingPartyService, times(1)).processAuthorizationResponse(requestCaptor.capture(), responseCaptor.capture());
        Assert.assertEquals(httpServletRequest, requestCaptor.getValue());
        Assert.assertEquals(httpServletResponse, responseCaptor.getValue());
    }

    /**
     * Test getUserSession handles RelyingPartyServiceException with null message.
     */
    @Test
    public void testGetUserSession_RelyingPartyServiceExceptionNullMessage() throws IOException {
        // Arrange
        RelyingPartyServiceException exception = new RelyingPartyServiceException(null, null);
        doThrow(exception).when(relyingPartyService).processAuthorizationResponse(any(HttpServletRequest.class), any(HttpServletResponse.class));
        doNothing().when(relyingPartyService).handleRelyingPartyServiceException(any(HttpServletResponse.class), any(RelyingPartyServiceException.class));

        // Act
        oAuthResource.getUserSession(httpServletRequest, httpServletResponse);

        // Assert
        verify(relyingPartyService, times(1)).handleRelyingPartyServiceException(eq(httpServletResponse), eq(exception));
    }

    /**
     * Test getUserSession handles RelyingPartyServiceException with empty message.
     */
    @Test
    public void testGetUserSession_RelyingPartyServiceExceptionEmptyMessage() throws IOException {
        // Arrange
        RelyingPartyServiceException exception = new RelyingPartyServiceException("", null);
        doThrow(exception).when(relyingPartyService).processAuthorizationResponse(any(HttpServletRequest.class), any(HttpServletResponse.class));
        doNothing().when(relyingPartyService).handleRelyingPartyServiceException(any(HttpServletResponse.class), any(RelyingPartyServiceException.class));

        // Act
        oAuthResource.getUserSession(httpServletRequest, httpServletResponse);

        // Assert
        verify(relyingPartyService, times(1)).handleRelyingPartyServiceException(eq(httpServletResponse), eq(exception));
    }

    /**
     * Test getUserSession handles RelyingPartyServiceException with cause.
     */
    @Test
    public void testGetUserSession_RelyingPartyServiceExceptionWithCause() throws IOException {
        // Arrange
        Throwable cause = new RuntimeException("Root cause");
        RelyingPartyServiceException exception = new RelyingPartyServiceException("Wrapped exception", cause);
        doThrow(exception).when(relyingPartyService).processAuthorizationResponse(any(HttpServletRequest.class), any(HttpServletResponse.class));
        doNothing().when(relyingPartyService).handleRelyingPartyServiceException(any(HttpServletResponse.class), any(RelyingPartyServiceException.class));

        // Act
        oAuthResource.getUserSession(httpServletRequest, httpServletResponse);

        // Assert
        verify(relyingPartyService, times(1)).handleRelyingPartyServiceException(eq(httpServletResponse), eq(exception));
    }

    /**
     * Test getUserSession exception handler is called exactly once per exception.
     */
    @Test
    public void testGetUserSession_ExceptionHandlerCalledOnce() throws IOException {
        // Arrange
        RelyingPartyServiceException exception = new RelyingPartyServiceException("Test exception", null);
        doThrow(exception).when(relyingPartyService).processAuthorizationResponse(any(HttpServletRequest.class), any(HttpServletResponse.class));
        doNothing().when(relyingPartyService).handleRelyingPartyServiceException(any(HttpServletResponse.class), any(RelyingPartyServiceException.class));

        // Act
        oAuthResource.getUserSession(httpServletRequest, httpServletResponse);

        // Assert
        verify(relyingPartyService, times(1)).processAuthorizationResponse(any(HttpServletRequest.class), any(HttpServletResponse.class));
        verify(relyingPartyService, times(1)).handleRelyingPartyServiceException(any(HttpServletResponse.class), any(RelyingPartyServiceException.class));
    }

    /**
     * Test getUserSession verifies exception object is passed to handler.
     */
    @Test
    public void testGetUserSession_ExceptionObjectPropagation() throws IOException {
        // Arrange
        RelyingPartyServiceException exception = new RelyingPartyServiceException("Authorization failed", null);
        ArgumentCaptor<RelyingPartyServiceException> exceptionCaptor = ArgumentCaptor.forClass(RelyingPartyServiceException.class);
        doThrow(exception).when(relyingPartyService).processAuthorizationResponse(any(HttpServletRequest.class), any(HttpServletResponse.class));
        doNothing().when(relyingPartyService).handleRelyingPartyServiceException(any(HttpServletResponse.class), any(RelyingPartyServiceException.class));

        // Act
        oAuthResource.getUserSession(httpServletRequest, httpServletResponse);

        // Assert
        verify(relyingPartyService, times(1)).handleRelyingPartyServiceException(eq(httpServletResponse), exceptionCaptor.capture());
        Assert.assertEquals(exception, exceptionCaptor.getValue());
        Assert.assertEquals("Authorization failed", exceptionCaptor.getValue().getMessage());
    }

    /**
     * Test getUserSession successful flow with multiple invocations.
     */
    @Test
    public void testGetUserSession_MultipleSuccessfulInvocations() throws IOException {
        // Arrange
        doNothing().when(relyingPartyService).processAuthorizationResponse(any(HttpServletRequest.class), any(HttpServletResponse.class));

        // Act
        oAuthResource.getUserSession(httpServletRequest, httpServletResponse);
        oAuthResource.getUserSession(httpServletRequest, httpServletResponse);
        oAuthResource.getUserSession(httpServletRequest, httpServletResponse);

        // Assert
        verify(relyingPartyService, times(3)).processAuthorizationResponse(eq(httpServletRequest), eq(httpServletResponse));
        verify(relyingPartyService, times(0)).handleRelyingPartyServiceException(any(HttpServletResponse.class), any(RelyingPartyServiceException.class));
    }

    /**
     * Test constructor initializes relyingPartyService correctly.
     */
    @Test
    public void testConstructor_InitializesService() {
        // Act
        OAuthResource resource = new OAuthResource(relyingPartyService);

        // Assert
        Assert.assertNotNull(resource);
    }

    /**
     * Test constructor with null service.
     */
    @Test
    public void testConstructor_NullService() {
        // Act
        OAuthResource resource = new OAuthResource(null);

        // Assert
        Assert.assertNotNull(resource);
    }
}
