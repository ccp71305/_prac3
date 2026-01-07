package com.inttra.mercury.sso.saml.services.common;

import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.opensaml.xml.security.credential.Credential;

import java.io.IOException;
import java.io.InputStream;
import java.security.cert.X509Certificate;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Test class for CustomHttpServletRequestAdapter with 100% coverage.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class CustomHttpServletRequestAdapterTest {

    @Mock
    private HttpServletRequest httpServletRequest;

    @Mock
    private ServletInputStream servletInputStream;

    @Mock
    private X509Certificate certificate;

    private CustomHttpServletRequestAdapter adapter;

    @Before
    public void setUp() {
        adapter = new CustomHttpServletRequestAdapter(httpServletRequest);
    }

    // ========== Constructor Tests ==========

    @Test
    public void testConstructor_Success() {
        // Act
        CustomHttpServletRequestAdapter testAdapter = new CustomHttpServletRequestAdapter(httpServletRequest);

        // Assert
        assertNotNull(testAdapter);
    }

    // ========== getAttribute Tests ==========

    @Test
    public void testGetAttribute_ReturnsValue() {
        // Arrange
        String attributeName = "test-attribute";
        String attributeValue = "test-value";
        when(httpServletRequest.getAttribute(attributeName)).thenReturn(attributeValue);

        // Act
        Object result = adapter.getAttribute(attributeName);

        // Assert
        assertEquals(attributeValue, result);
        verify(httpServletRequest).getAttribute(attributeName);
    }

    @Test
    public void testGetAttribute_ReturnsNull() {
        // Arrange
        when(httpServletRequest.getAttribute("nonexistent")).thenReturn(null);

        // Act
        Object result = adapter.getAttribute("nonexistent");

        // Assert
        assertNull(result);
    }

    // ========== getCharacterEncoding Tests ==========

    @Test
    public void testGetCharacterEncoding_ReturnsEncoding() {
        // Arrange
        String encoding = "UTF-8";
        when(httpServletRequest.getCharacterEncoding()).thenReturn(encoding);

        // Act
        String result = adapter.getCharacterEncoding();

        // Assert
        assertEquals(encoding, result);
        verify(httpServletRequest).getCharacterEncoding();
    }

    @Test
    public void testGetCharacterEncoding_ReturnsNull() {
        // Arrange
        when(httpServletRequest.getCharacterEncoding()).thenReturn(null);

        // Act
        String result = adapter.getCharacterEncoding();

        // Assert
        assertNull(result);
    }

    // ========== getHeaderValue Tests - Content-Type ==========

    @Test
    public void testGetHeaderValue_ContentType_ReturnsContentType() {
        // Arrange
        String contentType = "application/json";
        when(httpServletRequest.getContentType()).thenReturn(contentType);

        // Act
        String result = adapter.getHeaderValue("Content-Type");

        // Assert
        assertEquals(contentType, result);
        verify(httpServletRequest).getContentType();
    }

    @Test
    public void testGetHeaderValue_ContentTypeCaseInsensitive_ReturnsContentType() {
        // Arrange
        String contentType = "text/html";
        when(httpServletRequest.getContentType()).thenReturn(contentType);

        // Act
        String result = adapter.getHeaderValue("content-type");

        // Assert
        assertEquals(contentType, result);
    }

    // ========== getHeaderValue Tests - Content-Length ==========

    @Test
    public void testGetHeaderValue_ContentLength_ReturnsContentLength() {
        // Arrange
        int contentLength = 1024;
        when(httpServletRequest.getContentLength()).thenReturn(contentLength);

        // Act
        String result = adapter.getHeaderValue("Content-Length");

        // Assert
        assertEquals("1024", result);
        verify(httpServletRequest).getContentLength();
    }

    @Test
    public void testGetHeaderValue_ContentLengthCaseInsensitive_ReturnsContentLength() {
        // Arrange
        int contentLength = 2048;
        when(httpServletRequest.getContentLength()).thenReturn(contentLength);

        // Act
        String result = adapter.getHeaderValue("content-length");

        // Assert
        assertEquals("2048", result);
    }

    @Test
    public void testGetHeaderValue_ContentLengthZero_ReturnsZero() {
        // Arrange
        when(httpServletRequest.getContentLength()).thenReturn(0);

        // Act
        String result = adapter.getHeaderValue("Content-Length");

        // Assert
        assertEquals("0", result);
    }

    // ========== getHeaderValue Tests - Other Headers ==========

    @Test
    public void testGetHeaderValue_OtherHeader_ReturnsHeader() {
        // Arrange
        String headerName = "X-Custom-Header";
        String headerValue = "custom-value";
        when(httpServletRequest.getHeader(headerName)).thenReturn(headerValue);

        // Act
        String result = adapter.getHeaderValue(headerName);

        // Assert
        assertEquals(headerValue, result);
        verify(httpServletRequest).getHeader(headerName);
    }

    @Test
    public void testGetHeaderValue_OtherHeader_ReturnsNull() {
        // Arrange
        when(httpServletRequest.getHeader("nonexistent")).thenReturn(null);

        // Act
        String result = adapter.getHeaderValue("nonexistent");

        // Assert
        assertNull(result);
    }

    // ========== getHTTPMethod Tests ==========

    @Test
    public void testGetHTTPMethod_GET() {
        // Arrange
        when(httpServletRequest.getMethod()).thenReturn("GET");

        // Act
        String result = adapter.getHTTPMethod();

        // Assert
        assertEquals("GET", result);
        verify(httpServletRequest).getMethod();
    }

    @Test
    public void testGetHTTPMethod_POST() {
        // Arrange
        when(httpServletRequest.getMethod()).thenReturn("POST");

        // Act
        String result = adapter.getHTTPMethod();

        // Assert
        assertEquals("POST", result);
    }

    // ========== getIncomingStream Tests ==========

    @Test
    public void testGetIncomingStream_Success() throws IOException {
        // Arrange
        when(httpServletRequest.getInputStream()).thenReturn(servletInputStream);

        // Act
        InputStream result = adapter.getIncomingStream();

        // Assert
        assertNotNull(result);
        assertEquals(servletInputStream, result);
        verify(httpServletRequest).getInputStream();
    }

    @Test
    public void testGetIncomingStream_IOException_ReturnsNull() throws IOException {
        // Arrange
        when(httpServletRequest.getInputStream()).thenThrow(new IOException("Test exception"));

        // Act
        InputStream result = adapter.getIncomingStream();

        // Assert
        assertNull(result);
    }

    // ========== getLocalCredential Tests ==========

    @Test
    public void testGetLocalCredential_ReturnsNull() {
        // Act
        Credential result = adapter.getLocalCredential();

        // Assert
        assertNull(result);
    }

    // ========== getParameterValue Tests ==========

    @Test
    public void testGetParameterValue_ReturnsValue() {
        // Arrange
        String paramName = "param1";
        String paramValue = "value1";
        when(httpServletRequest.getParameter(paramName)).thenReturn(paramValue);

        // Act
        String result = adapter.getParameterValue(paramName);

        // Assert
        assertEquals(paramValue, result);
        verify(httpServletRequest).getParameter(paramName);
    }

    @Test
    public void testGetParameterValue_ReturnsNull() {
        // Arrange
        when(httpServletRequest.getParameter("nonexistent")).thenReturn(null);

        // Act
        String result = adapter.getParameterValue("nonexistent");

        // Assert
        assertNull(result);
    }

    // ========== getParameterValues Tests ==========

    @Test
    public void testGetParameterValues_WithValues_ReturnsList() {
        // Arrange
        String paramName = "param1";
        String[] paramValues = {"value1", "value2", "value3"};
        when(httpServletRequest.getParameterValues(paramName)).thenReturn(paramValues);

        // Act
        List<String> result = adapter.getParameterValues(paramName);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("value1", result.get(0));
        assertEquals("value2", result.get(1));
        assertEquals("value3", result.get(2));
        verify(httpServletRequest).getParameterValues(paramName);
    }

    @Test
    public void testGetParameterValues_WithNullValues_ReturnsEmptyList() {
        // Arrange
        String paramName = "param1";
        when(httpServletRequest.getParameterValues(paramName)).thenReturn(null);

        // Act
        List<String> result = adapter.getParameterValues(paramName);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetParameterValues_WithEmptyArray_ReturnsEmptyList() {
        // Arrange
        String paramName = "param1";
        when(httpServletRequest.getParameterValues(paramName)).thenReturn(new String[]{});

        // Act
        List<String> result = adapter.getParameterValues(paramName);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetParameterValues_SingleValue_ReturnsList() {
        // Arrange
        String paramName = "param1";
        String[] paramValues = {"value1"};
        when(httpServletRequest.getParameterValues(paramName)).thenReturn(paramValues);

        // Act
        List<String> result = adapter.getParameterValues(paramName);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("value1", result.get(0));
    }

    // ========== getPeerAddress Tests ==========

    @Test
    public void testGetPeerAddress_ReturnsAddress() {
        // Arrange
        String remoteAddr = "192.168.1.100";
        when(httpServletRequest.getRemoteAddr()).thenReturn(remoteAddr);

        // Act
        String result = adapter.getPeerAddress();

        // Assert
        assertEquals(remoteAddr, result);
        verify(httpServletRequest).getRemoteAddr();
    }

    @Test
    public void testGetPeerAddress_ReturnsNull() {
        // Arrange
        when(httpServletRequest.getRemoteAddr()).thenReturn(null);

        // Act
        String result = adapter.getPeerAddress();

        // Assert
        assertNull(result);
    }

    // ========== getPeerCredential Tests ==========


    @Test
    public void testGetPeerCredential_WithoutCertificate_ReturnsNull() {
        // Arrange
        when(httpServletRequest.getAttribute("jakarta.servlet.request.X509Certificate")).thenReturn(null);

        // Act
        Credential result = adapter.getPeerCredential();

        // Assert
        assertNull(result);
    }


    @Test
    public void testGetPeerCredential_WithEmptyCertArray_ReturnsNull() {
        // Arrange
        X509Certificate[] certs = {};
        when(httpServletRequest.getAttribute("jakarta.servlet.request.X509Certificate")).thenReturn(certs);

        // Act
        Credential result = adapter.getPeerCredential();

        // Assert
        assertNull(result);
    }

    // ========== getPeerDomainName Tests ==========

    @Test
    public void testGetPeerDomainName_ReturnsHostName() {
        // Arrange
        String remoteHost = "example.com";
        when(httpServletRequest.getRemoteHost()).thenReturn(remoteHost);

        // Act
        String result = adapter.getPeerDomainName();

        // Assert
        assertEquals(remoteHost, result);
        verify(httpServletRequest).getRemoteHost();
    }

    @Test
    public void testGetPeerDomainName_ReturnsNull() {
        // Arrange
        when(httpServletRequest.getRemoteHost()).thenReturn(null);

        // Act
        String result = adapter.getPeerDomainName();

        // Assert
        assertNull(result);
    }

    // ========== getStatusCode Tests ==========

    @Test
    public void testGetStatusCode_ReturnsNegativeOne() {
        // Act
        int result = adapter.getStatusCode();

        // Assert
        assertEquals(-1, result);
    }

    // ========== getVersion Tests ==========

    @Test
    public void testGetVersion_ReturnsNull() {
        // Act
        assertNull(adapter.getVersion());
    }

    // ========== getWrappedRequest Tests ==========

    @Test
    public void testGetWrappedRequest_ReturnsHttpServletRequest() {
        // Act
        HttpServletRequest result = adapter.getWrappedRequest();

        // Assert
        assertEquals(httpServletRequest, result);
    }

    // ========== isAuthenticated Tests ==========

    @Test
    public void testIsAuthenticated_DefaultIsFalse() {
        // Act
        boolean result = adapter.isAuthenticated();

        // Assert
        assertFalse(result);
    }

    @Test
    public void testIsAuthenticated_AfterSetAuthenticated() {
        // Arrange
        adapter.setAuthenticated(true);

        // Act
        boolean result = adapter.isAuthenticated();

        // Assert
        assertTrue(result);
    }

    // ========== isConfidential Tests ==========

    @Test
    public void testIsConfidential_NotSecure_ReturnsFalse() {
        // Arrange
        when(httpServletRequest.isSecure()).thenReturn(false);

        // Act
        boolean result = adapter.isConfidential();

        // Assert
        assertFalse(result);
        verify(httpServletRequest).isSecure();
    }

    @Test
    public void testIsConfidential_Secure_ReturnsTrue() {
        // Arrange
        when(httpServletRequest.isSecure()).thenReturn(true);

        // Act
        boolean result = adapter.isConfidential();

        // Assert
        assertTrue(result);
    }

    // ========== setAuthenticated Tests ==========

    @Test
    public void testSetAuthenticated_SetsValue() {
        // Act
        adapter.setAuthenticated(true);

        // Assert
        assertTrue(adapter.isAuthenticated());
    }

    @Test
    public void testSetAuthenticated_False() {
        // Arrange
        adapter.setAuthenticated(true);

        // Act
        adapter.setAuthenticated(false);

        // Assert
        assertFalse(adapter.isAuthenticated());
    }

    // ========== setConfidential Tests ==========

    @Test
    public void testSetConfidential_DoesNothing() {
        // Act - should not throw exception
        adapter.setConfidential(true);
        adapter.setConfidential(false);

        // Assert - no exception thrown
    }

    // ========== isIntegrityProtected Tests ==========

    @Test
    public void testIsIntegrityProtected_NotSecure_ReturnsFalse() {
        // Arrange
        when(httpServletRequest.isSecure()).thenReturn(false);

        // Act
        boolean result = adapter.isIntegrityProtected();

        // Assert
        assertFalse(result);
    }

    @Test
    public void testIsIntegrityProtected_Secure_ReturnsTrue() {
        // Arrange
        when(httpServletRequest.isSecure()).thenReturn(true);

        // Act
        boolean result = adapter.isIntegrityProtected();

        // Assert
        assertTrue(result);
    }

    // ========== setIntegrityProtected Tests ==========

    @Test
    public void testSetIntegrityProtected_DoesNothing() {
        // Act - should not throw exception
        adapter.setIntegrityProtected(true);
        adapter.setIntegrityProtected(false);

        // Assert - no exception thrown
    }

    // ========== Integration Tests ==========

    @Test
    public void testMultipleOperations_Success() throws IOException {
        // Arrange
        when(httpServletRequest.getInputStream()).thenReturn(servletInputStream);
        when(httpServletRequest.getCharacterEncoding()).thenReturn("UTF-8");
        when(httpServletRequest.getMethod()).thenReturn("POST");
        when(httpServletRequest.getRemoteAddr()).thenReturn("192.168.1.1");
        when(httpServletRequest.isSecure()).thenReturn(true);

        // Act
        adapter.setAuthenticated(true);
        InputStream is = adapter.getIncomingStream();
        String encoding = adapter.getCharacterEncoding();
        String method = adapter.getHTTPMethod();
        String address = adapter.getPeerAddress();
        boolean isSecure = adapter.isConfidential();

        // Assert
        assertTrue(adapter.isAuthenticated());
        assertEquals("UTF-8", encoding);
        assertEquals("POST", method);
        assertEquals("192.168.1.1", address);
        assertTrue(isSecure);
        assertNotNull(is);
    }

    @Test
    public void testSecureRequest_AllSecurityFlags() {
        // Arrange
        when(httpServletRequest.isSecure()).thenReturn(true);

        // Act & Assert
        assertTrue(adapter.isConfidential());
        assertTrue(adapter.isIntegrityProtected());
        assertFalse(adapter.isAuthenticated());
    }

    @Test
    public void testNonSecureRequest_AllSecurityFlags() {
        // Arrange
        when(httpServletRequest.isSecure()).thenReturn(false);

        // Act & Assert
        assertFalse(adapter.isConfidential());
        assertFalse(adapter.isIntegrityProtected());
        assertFalse(adapter.isAuthenticated());
    }

    @Test
    public void testGetParameterValues_WithMixedTypes() {
        // Arrange
        String[] paramValues = {"value1", "", "value3"};
        when(httpServletRequest.getParameterValues("param")).thenReturn(paramValues);

        // Act
        List<String> result = adapter.getParameterValues("param");

        // Assert
        assertEquals(3, result.size());
        assertEquals("value1", result.get(0));
        assertEquals("", result.get(1));
        assertEquals("value3", result.get(2));
    }
}
