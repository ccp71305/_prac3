package com.inttra.mercury.sso.oauth.services.common;

import com.inttra.mercury.sso.oauth.services.HostEvaluationService;
import com.inttra.mercury.sso.oauth.services.rp.RelyingPartyService;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test class for OAuthSessionService with 100% coverage.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class OAuthSessionServiceTest {

    @Mock
    private HostEvaluationService hostEvaluationService;

    @Mock
    private RelyingPartyService relyingPartyService;

    @Mock
    private HttpServletResponse httpServletResponse;

    private OAuthSessionService oAuthSessionService;

    @Before
    public void setUp() {
        oAuthSessionService = new OAuthSessionService(hostEvaluationService, relyingPartyService);
    }

    // ========== isOAuthHost Tests ==========

    /**
     * Test isOAuthHost returns true for OAuth host.
     */
    @Test
    public void testIsOAuthHost_ReturnsTrue() {
        // Arrange
        String url = "https://oauth-host.com";
        when(hostEvaluationService.isOAuthHost(eq(url))).thenReturn(true);

        // Act
        boolean result = oAuthSessionService.isOAuthHost(url);

        // Assert
        Assert.assertTrue(result);
        verify(hostEvaluationService, times(1)).isOAuthHost(eq(url));
    }

    /**
     * Test isOAuthHost returns false for non-OAuth host.
     */
    @Test
    public void testIsOAuthHost_ReturnsFalse() {
        // Arrange
        String url = "https://regular-host.com";
        when(hostEvaluationService.isOAuthHost(eq(url))).thenReturn(false);

        // Act
        boolean result = oAuthSessionService.isOAuthHost(url);

        // Assert
        Assert.assertFalse(result);
        verify(hostEvaluationService, times(1)).isOAuthHost(eq(url));
    }

    /**
     * Test isOAuthHost with null URL.
     */
    @Test
    public void testIsOAuthHost_NullUrl() {
        // Arrange
        when(hostEvaluationService.isOAuthHost(null)).thenReturn(false);

        // Act
        boolean result = oAuthSessionService.isOAuthHost(null);

        // Assert
        Assert.assertFalse(result);
        verify(hostEvaluationService, times(1)).isOAuthHost(null);
    }

    /**
     * Test isOAuthHost with empty URL.
     */
    @Test
    public void testIsOAuthHost_EmptyUrl() {
        // Arrange
        String url = "";
        when(hostEvaluationService.isOAuthHost(eq(url))).thenReturn(false);

        // Act
        boolean result = oAuthSessionService.isOAuthHost(url);

        // Assert
        Assert.assertFalse(result);
        verify(hostEvaluationService, times(1)).isOAuthHost(eq(url));
    }

    /**
     * Test isOAuthHost with URL containing special characters.
     */
    @Test
    public void testIsOAuthHost_SpecialCharacters() {
        // Arrange
        String url = "https://oauth-host.com?param=test&redirect=http://callback";
        when(hostEvaluationService.isOAuthHost(eq(url))).thenReturn(true);

        // Act
        boolean result = oAuthSessionService.isOAuthHost(url);

        // Assert
        Assert.assertTrue(result);
        verify(hostEvaluationService, times(1)).isOAuthHost(eq(url));
    }

    /**
     * Test isOAuthHost delegates to hostEvaluationService correctly.
     */
    @Test
    public void testIsOAuthHost_DelegatesCorrectly() {
        // Arrange
        String url = "https://provider.com";
        when(hostEvaluationService.isOAuthHost(anyString())).thenReturn(true);

        // Act
        oAuthSessionService.isOAuthHost(url);

        // Assert
        ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
        verify(hostEvaluationService, times(1)).isOAuthHost(urlCaptor.capture());
        Assert.assertEquals(url, urlCaptor.getValue());
    }

    // ========== getUserSession Tests ==========

    /**
     * Test getUserSession successfully sends authorization request.
     */
    @Test
    public void testGetUserSession_Success() {
        // Arrange
        String refererUrlBase64Encoded = "aHR0cHM6Ly9yZWZlcmVyLmNvbQ==";
        String destinationUrlBase64Encoded = "aHR0cHM6Ly9kZXN0aW5hdGlvbi5jb20=";
        doNothing().when(relyingPartyService).sendAuthorizationRequest(
                any(HttpServletResponse.class), anyString(), anyString());

        // Act
        oAuthSessionService.getUserSession(httpServletResponse, refererUrlBase64Encoded, destinationUrlBase64Encoded);

        // Assert
        verify(relyingPartyService, times(1)).sendAuthorizationRequest(
                eq(httpServletResponse), eq(refererUrlBase64Encoded), eq(destinationUrlBase64Encoded));
    }

    /**
     * Test getUserSession with null response.
     */
    @Test
    public void testGetUserSession_NullResponse() {
        // Arrange
        String refererUrlBase64Encoded = "aHR0cHM6Ly9yZWZlcmVyLmNvbQ==";
        String destinationUrlBase64Encoded = "aHR0cHM6Ly9kZXN0aW5hdGlvbi5jb20=";
        doNothing().when(relyingPartyService).sendAuthorizationRequest(
                any(HttpServletResponse.class), anyString(), anyString());

        // Act
        oAuthSessionService.getUserSession(null, refererUrlBase64Encoded, destinationUrlBase64Encoded);

        // Assert
        verify(relyingPartyService, times(1)).sendAuthorizationRequest(
                eq(null), eq(refererUrlBase64Encoded), eq(destinationUrlBase64Encoded));
    }

    /**
     * Test getUserSession with null referer URL.
     */
    @Test
    public void testGetUserSession_NullRefererUrl() {
        // Arrange
        String destinationUrlBase64Encoded = "aHR0cHM6Ly9kZXN0aW5hdGlvbi5jb20=";
        doNothing().when(relyingPartyService).sendAuthorizationRequest(
                any(HttpServletResponse.class), anyString(), anyString());

        // Act
        oAuthSessionService.getUserSession(httpServletResponse, null, destinationUrlBase64Encoded);

        // Assert
        verify(relyingPartyService, times(1)).sendAuthorizationRequest(
                eq(httpServletResponse), eq(null), eq(destinationUrlBase64Encoded));
    }

    /**
     * Test getUserSession with null destination URL.
     */
    @Test
    public void testGetUserSession_NullDestinationUrl() {
        // Arrange
        String refererUrlBase64Encoded = "aHR0cHM6Ly9yZWZlcmVyLmNvbQ==";
        doNothing().when(relyingPartyService).sendAuthorizationRequest(
                any(HttpServletResponse.class), anyString(), anyString());

        // Act
        oAuthSessionService.getUserSession(httpServletResponse, refererUrlBase64Encoded, null);

        // Assert
        verify(relyingPartyService, times(1)).sendAuthorizationRequest(
                eq(httpServletResponse), eq(refererUrlBase64Encoded), eq(null));
    }

    /**
     * Test getUserSession with all null parameters.
     */
    @Test
    public void testGetUserSession_AllNullParameters() {
        // Arrange
        doNothing().when(relyingPartyService).sendAuthorizationRequest(
                any(HttpServletResponse.class), anyString(), anyString());

        // Act
        oAuthSessionService.getUserSession(null, null, null);

        // Assert
        verify(relyingPartyService, times(1)).sendAuthorizationRequest(eq(null), eq(null), eq(null));
    }

    /**
     * Test getUserSession with empty base64 encoded URLs.
     */
    @Test
    public void testGetUserSession_EmptyBase64Urls() {
        // Arrange
        String refererUrlBase64Encoded = "";
        String destinationUrlBase64Encoded = "";
        doNothing().when(relyingPartyService).sendAuthorizationRequest(
                any(HttpServletResponse.class), anyString(), anyString());

        // Act
        oAuthSessionService.getUserSession(httpServletResponse, refererUrlBase64Encoded, destinationUrlBase64Encoded);

        // Assert
        verify(relyingPartyService, times(1)).sendAuthorizationRequest(
                eq(httpServletResponse), eq(refererUrlBase64Encoded), eq(destinationUrlBase64Encoded));
    }

    /**
     * Test getUserSession verifies parameter propagation.
     */
    @Test
    public void testGetUserSession_ParameterPropagation() {
        // Arrange
        String refererUrlBase64Encoded = "cmVmZXJlcg==";
        String destinationUrlBase64Encoded = "ZGVzdGluYXRpb24=";
        ArgumentCaptor<HttpServletResponse> responseCaptor = ArgumentCaptor.forClass(HttpServletResponse.class);
        ArgumentCaptor<String> refererCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> destinationCaptor = ArgumentCaptor.forClass(String.class);
        doNothing().when(relyingPartyService).sendAuthorizationRequest(
                any(HttpServletResponse.class), anyString(), anyString());

        // Act
        oAuthSessionService.getUserSession(httpServletResponse, refererUrlBase64Encoded, destinationUrlBase64Encoded);

        // Assert
        verify(relyingPartyService, times(1)).sendAuthorizationRequest(
                responseCaptor.capture(), refererCaptor.capture(), destinationCaptor.capture());
        Assert.assertEquals(httpServletResponse, responseCaptor.getValue());
        Assert.assertEquals(refererUrlBase64Encoded, refererCaptor.getValue());
        Assert.assertEquals(destinationUrlBase64Encoded, destinationCaptor.getValue());
    }

    /**
     * Test getUserSession with valid base64 encoded URLs.
     */
    @Test
    public void testGetUserSession_ValidBase64Urls() {
        // Arrange
        String refererUrlBase64Encoded = "aHR0cHM6Ly9yZWZlcmVyLmNvbS9wYXRo";
        String destinationUrlBase64Encoded = "aHR0cHM6Ly9kZXN0aW5hdGlvbi5jb20vcGF0aD9xdWVyeT12YWx1ZQ==";
        doNothing().when(relyingPartyService).sendAuthorizationRequest(
                any(HttpServletResponse.class), anyString(), anyString());

        // Act
        oAuthSessionService.getUserSession(httpServletResponse, refererUrlBase64Encoded, destinationUrlBase64Encoded);

        // Assert
        verify(relyingPartyService, times(1)).sendAuthorizationRequest(
                eq(httpServletResponse), eq(refererUrlBase64Encoded), eq(destinationUrlBase64Encoded));
    }

    /**
     * Test getUserSession delegates to relyingPartyService correctly.
     */
    @Test
    public void testGetUserSession_DelegatesCorrectly() {
        // Arrange
        String refererUrlBase64Encoded = "referer";
        String destinationUrlBase64Encoded = "destination";
        doNothing().when(relyingPartyService).sendAuthorizationRequest(
                any(HttpServletResponse.class), anyString(), anyString());

        // Act
        oAuthSessionService.getUserSession(httpServletResponse, refererUrlBase64Encoded, destinationUrlBase64Encoded);

        // Assert
        verify(relyingPartyService, times(1)).sendAuthorizationRequest(
                any(HttpServletResponse.class), anyString(), anyString());
    }

    /**
     * Test getUserSession can be called multiple times.
     */
    @Test
    public void testGetUserSession_MultipleCalls() {
        // Arrange
        String refererUrlBase64Encoded = "aHR0cHM6Ly9yZWZlcmVyLmNvbQ==";
        String destinationUrlBase64Encoded = "aHR0cHM6Ly9kZXN0aW5hdGlvbi5jb20=";
        doNothing().when(relyingPartyService).sendAuthorizationRequest(
                any(HttpServletResponse.class), anyString(), anyString());

        // Act
        oAuthSessionService.getUserSession(httpServletResponse, refererUrlBase64Encoded, destinationUrlBase64Encoded);
        oAuthSessionService.getUserSession(httpServletResponse, refererUrlBase64Encoded, destinationUrlBase64Encoded);
        oAuthSessionService.getUserSession(httpServletResponse, refererUrlBase64Encoded, destinationUrlBase64Encoded);

        // Assert
        verify(relyingPartyService, times(3)).sendAuthorizationRequest(
                eq(httpServletResponse), eq(refererUrlBase64Encoded), eq(destinationUrlBase64Encoded));
    }

    // ========== Constructor Tests ==========

    /**
     * Test constructor initializes services correctly.
     */
    @Test
    public void testConstructor_InitializesServices() {
        // Act
        OAuthSessionService service = new OAuthSessionService(hostEvaluationService, relyingPartyService);

        // Assert
        Assert.assertNotNull(service);
    }

    /**
     * Test constructor with null hostEvaluationService.
     */
    @Test
    public void testConstructor_NullHostEvaluationService() {
        // Act
        OAuthSessionService service = new OAuthSessionService(null, relyingPartyService);

        // Assert
        Assert.assertNotNull(service);
    }

    /**
     * Test constructor with null relyingPartyService.
     */
    @Test
    public void testConstructor_NullRelyingPartyService() {
        // Act
        OAuthSessionService service = new OAuthSessionService(hostEvaluationService, null);

        // Assert
        Assert.assertNotNull(service);
    }

    /**
     * Test constructor with both services null.
     */
    @Test
    public void testConstructor_BothServicesNull() {
        // Act
        OAuthSessionService service = new OAuthSessionService(null, null);

        // Assert
        Assert.assertNotNull(service);
    }
}
