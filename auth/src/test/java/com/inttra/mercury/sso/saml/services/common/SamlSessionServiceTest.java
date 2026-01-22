package com.inttra.mercury.sso.saml.services.common;

import com.inttra.mercury.sso.saml.services.metadata.HostEvaluationService;
import com.inttra.mercury.sso.saml.services.sp.SpService;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test class for SamlSessionService with 100% coverage.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class SamlSessionServiceTest {

    @Mock
    private HostEvaluationService hostEvaluationService;

    @Mock
    private SpService spService;

    @Mock
    private HttpServletResponse response;

    private SamlSessionService samlSessionService;

    @Before
    public void setUp() {
        samlSessionService = new SamlSessionService(hostEvaluationService, spService);
    }

    // ========== isSamlHost Tests ==========

    /**
     * Test isSamlHost returns true when host is SAML host.
     */
    @Test
    public void testIsSamlHost_ReturnsTrue() {
        // Arrange
        String host = "saml-host.com";
        when(hostEvaluationService.isSAMLHost(eq(host))).thenReturn(true);

        // Act
        boolean result = samlSessionService.isSamlHost(host);

        // Assert
        Assert.assertTrue(result);
        verify(hostEvaluationService, times(1)).isSAMLHost(eq(host));
    }

    /**
     * Test isSamlHost returns false when host is not SAML host.
     */
    @Test
    public void testIsSamlHost_ReturnsFalse() {
        // Arrange
        String host = "non-saml-host.com";
        when(hostEvaluationService.isSAMLHost(eq(host))).thenReturn(false);

        // Act
        boolean result = samlSessionService.isSamlHost(host);

        // Assert
        Assert.assertFalse(result);
        verify(hostEvaluationService, times(1)).isSAMLHost(eq(host));
    }

    /**
     * Test isSamlHost with null host.
     */
    @Test
    public void testIsSamlHost_NullHost() {
        // Arrange
        when(hostEvaluationService.isSAMLHost(null)).thenReturn(false);

        // Act
        boolean result = samlSessionService.isSamlHost(null);

        // Assert
        Assert.assertFalse(result);
        verify(hostEvaluationService, times(1)).isSAMLHost(null);
    }

    /**
     * Test isSamlHost with empty host.
     */
    @Test
    public void testIsSamlHost_EmptyHost() {
        // Arrange
        String host = "";
        when(hostEvaluationService.isSAMLHost(eq(host))).thenReturn(false);

        // Act
        boolean result = samlSessionService.isSamlHost(host);

        // Assert
        Assert.assertFalse(result);
        verify(hostEvaluationService, times(1)).isSAMLHost(eq(host));
    }

    /**
     * Test isSamlHost delegates correctly.
     */
    @Test
    public void testIsSamlHost_DelegatesCorrectly() {
        // Arrange
        String host = "delegation-test.com";
        when(hostEvaluationService.isSAMLHost(eq(host))).thenReturn(true);

        // Act
        samlSessionService.isSamlHost(host);

        // Assert
        verify(hostEvaluationService, times(1)).isSAMLHost(eq(host));
    }

    /**
     * Test isSamlHost with special characters.
     */
    @Test
    public void testIsSamlHost_SpecialCharacters() {
        // Arrange
        String host = "saml-host.com?param=value&test=true";
        when(hostEvaluationService.isSAMLHost(eq(host))).thenReturn(true);

        // Act
        boolean result = samlSessionService.isSamlHost(host);

        // Assert
        Assert.assertTrue(result);
        verify(hostEvaluationService, times(1)).isSAMLHost(eq(host));
    }

    // ========== getUserSession Tests ==========

    /**
     * Test getUserSession success.
     */
    @Test
    public void testGetUserSession_Success() throws Exception {
        // Arrange
        String refererBase64 = "cmVmZXJlci11cmw=";
        String destinationBase64 = "ZGVzdGluYXRpb24tdXJs";
        doNothing().when(spService).sendAuthNRequest(response, refererBase64, destinationBase64);

        // Act
        samlSessionService.getUserSession(response, refererBase64, destinationBase64);

        // Assert
        verify(spService, times(1)).sendAuthNRequest(response, refererBase64, destinationBase64);
    }

    /**
     * Test getUserSession with null response.
     */
    @Test
    public void testGetUserSession_NullResponse() throws Exception {
        // Arrange
        String refererBase64 = "cmVmZXJlci11cmw=";
        String destinationBase64 = "ZGVzdGluYXRpb24tdXJs";
        doNothing().when(spService).sendAuthNRequest(null, refererBase64, destinationBase64);

        // Act
        samlSessionService.getUserSession(null, refererBase64, destinationBase64);

        // Assert
        verify(spService, times(1)).sendAuthNRequest(null, refererBase64, destinationBase64);
    }

    /**
     * Test getUserSession with null referer URL.
     */
    @Test
    public void testGetUserSession_NullRefererUrl() throws Exception {
        // Arrange
        String destinationBase64 = "ZGVzdGluYXRpb24tdXJs";
        doNothing().when(spService).sendAuthNRequest(response, null, destinationBase64);

        // Act
        samlSessionService.getUserSession(response, null, destinationBase64);

        // Assert
        verify(spService, times(1)).sendAuthNRequest(response, null, destinationBase64);
    }

    /**
     * Test getUserSession with null destination URL.
     */
    @Test
    public void testGetUserSession_NullDestinationUrl() throws Exception {
        // Arrange
        String refererBase64 = "cmVmZXJlci11cmw=";
        doNothing().when(spService).sendAuthNRequest(response, refererBase64, null);

        // Act
        samlSessionService.getUserSession(response, refererBase64, null);

        // Assert
        verify(spService, times(1)).sendAuthNRequest(response, refererBase64, null);
    }

    /**
     * Test getUserSession with all null parameters.
     */
    @Test
    public void testGetUserSession_AllNullParameters() throws Exception {
        // Arrange
        doNothing().when(spService).sendAuthNRequest(null, null, null);

        // Act
        samlSessionService.getUserSession(null, null, null);

        // Assert
        verify(spService, times(1)).sendAuthNRequest(null, null, null);
    }

    /**
     * Test getUserSession with empty base64 URLs.
     */
    @Test
    public void testGetUserSession_EmptyBase64Urls() throws Exception {
        // Arrange
        String refererBase64 = "";
        String destinationBase64 = "";
        doNothing().when(spService).sendAuthNRequest(response, refererBase64, destinationBase64);

        // Act
        samlSessionService.getUserSession(response, refererBase64, destinationBase64);

        // Assert
        verify(spService, times(1)).sendAuthNRequest(response, refererBase64, destinationBase64);
    }

    /**
     * Test getUserSession throws exception.
     */
    @Test(expected = Exception.class)
    public void testGetUserSession_ThrowsException() throws Exception {
        // Arrange
        String refererBase64 = "cmVmZXJlci11cmw=";
        String destinationBase64 = "ZGVzdGluYXRpb24tdXJs";
        doThrow(new Exception("Test exception")).when(spService).sendAuthNRequest(response, refererBase64, destinationBase64);

        // Act
        samlSessionService.getUserSession(response, refererBase64, destinationBase64);

        // Assert - exception should be thrown
    }

    /**
     * Test getUserSession propagates parameters correctly.
     */
    @Test
    public void testGetUserSession_ParameterPropagation() throws Exception {
        // Arrange
        String refererBase64 = "test-referer-123";
        String destinationBase64 = "test-destination-456";
        doNothing().when(spService).sendAuthNRequest(response, refererBase64, destinationBase64);

        // Act
        samlSessionService.getUserSession(response, refererBase64, destinationBase64);

        // Assert
        verify(spService, times(1)).sendAuthNRequest(response, refererBase64, destinationBase64);
    }

    /**
     * Test getUserSession with valid base64 encoded URLs.
     */
    @Test
    public void testGetUserSession_ValidBase64Urls() throws Exception {
        // Arrange
        String refererBase64 = "aHR0cDovL3JlZmVyZXIuY29t";
        String destinationBase64 = "aHR0cDovL2Rlc3RpbmF0aW9uLmNvbQ==";
        doNothing().when(spService).sendAuthNRequest(response, refererBase64, destinationBase64);

        // Act
        samlSessionService.getUserSession(response, refererBase64, destinationBase64);

        // Assert
        verify(spService, times(1)).sendAuthNRequest(response, refererBase64, destinationBase64);
    }

    /**
     * Test getUserSession delegates correctly.
     */
    @Test
    public void testGetUserSession_DelegatesCorrectly() throws Exception {
        // Arrange
        String refererBase64 = "cmVmZXJlcg==";
        String destinationBase64 = "ZGVzdGluYXRpb24=";
        doNothing().when(spService).sendAuthNRequest(response, refererBase64, destinationBase64);

        // Act
        samlSessionService.getUserSession(response, refererBase64, destinationBase64);

        // Assert
        verify(spService, times(1)).sendAuthNRequest(response, refererBase64, destinationBase64);
    }

    /**
     * Test getUserSession called multiple times.
     */
    @Test
    public void testGetUserSession_MultipleCalls() throws Exception {
        // Arrange
        String refererBase64 = "cmVmZXJlcg==";
        String destinationBase64 = "ZGVzdGluYXRpb24=";
        doNothing().when(spService).sendAuthNRequest(response, refererBase64, destinationBase64);

        // Act
        samlSessionService.getUserSession(response, refererBase64, destinationBase64);
        samlSessionService.getUserSession(response, refererBase64, destinationBase64);

        // Assert
        verify(spService, times(2)).sendAuthNRequest(response, refererBase64, destinationBase64);
    }

    // ========== Constructor Tests ==========

    /**
     * Test constructor initializes services.
     */
    @Test
    public void testConstructor_InitializesServices() {
        // Act
        SamlSessionService service = new SamlSessionService(hostEvaluationService, spService);

        // Assert
        Assert.assertNotNull(service);
    }

    /**
     * Test constructor with null hostEvaluationService.
     */
    @Test
    public void testConstructor_NullHostEvaluationService() {
        // Act
        SamlSessionService service = new SamlSessionService(null, spService);

        // Assert
        Assert.assertNotNull(service);
    }

    /**
     * Test constructor with null spService.
     */
    @Test
    public void testConstructor_NullSpService() {
        // Act
        SamlSessionService service = new SamlSessionService(hostEvaluationService, null);

        // Assert
        Assert.assertNotNull(service);
    }

    /**
     * Test constructor with both services null.
     */
    @Test
    public void testConstructor_BothServicesNull() {
        // Act
        SamlSessionService service = new SamlSessionService(null, null);

        // Assert
        Assert.assertNotNull(service);
    }
}
