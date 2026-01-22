package com.inttra.mercury.sso.saml.services.common;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.opensaml.ws.transport.http.HTTPTransport;

import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Test class for CustomHttpServletResponseAdapter with 100% coverage.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class CustomHttpServletResponseAdapterTest {

    @Mock
    private HttpServletResponse httpServletResponse;

    @Mock
    private ServletOutputStream servletOutputStream;

    private CustomHttpServletResponseAdapter adapter;
    private CustomHttpServletResponseAdapter secureAdapter;

    @Before
    public void setUp() {
        adapter = new CustomHttpServletResponseAdapter(httpServletResponse, false);
        secureAdapter = new CustomHttpServletResponseAdapter(httpServletResponse, true);
    }

    // ========== Constructor Tests ==========

    @Test
    public void testConstructor_WithSecureFalse() {
        // Act
        CustomHttpServletResponseAdapter testAdapter = new CustomHttpServletResponseAdapter(httpServletResponse, false);

        // Assert
        assertNotNull(testAdapter);
        assertFalse(testAdapter.isConfidential());
        assertFalse(testAdapter.isIntegrityProtected());
    }

    @Test
    public void testConstructor_WithSecureTrue() {
        // Act
        CustomHttpServletResponseAdapter testAdapter = new CustomHttpServletResponseAdapter(httpServletResponse, true);

        // Assert
        assertNotNull(testAdapter);
        assertTrue(testAdapter.isConfidential());
        assertTrue(testAdapter.isIntegrityProtected());
    }

    // ========== getAttribute Tests ==========

    @Test
    public void testGetAttribute_ReturnsNull() {
        // Act
        Object result = adapter.getAttribute("any-attribute");

        // Assert
        assertNull(result);
    }

    // ========== getCharacterEncoding Tests ==========

    @Test
    public void testGetCharacterEncoding_ReturnsEncoding() {
        // Arrange
        String encoding = "UTF-8";
        when(httpServletResponse.getCharacterEncoding()).thenReturn(encoding);

        // Act
        String result = adapter.getCharacterEncoding();

        // Assert
        assertEquals(encoding, result);
        verify(httpServletResponse).getCharacterEncoding();
    }

    @Test
    public void testGetCharacterEncoding_ReturnsNull() {
        // Arrange
        when(httpServletResponse.getCharacterEncoding()).thenReturn(null);

        // Act
        String result = adapter.getCharacterEncoding();

        // Assert
        assertNull(result);
    }

    // ========== getHeaderValue Tests ==========

    @Test
    public void testGetHeaderValue_ReturnsNull() {
        // Act
        String result = adapter.getHeaderValue("Content-Type");

        // Assert
        assertNull(result);
    }

    // ========== getHTTPMethod Tests ==========

    @Test
    public void testGetHTTPMethod_ReturnsNull() {
        // Act
        String result = adapter.getHTTPMethod();

        // Assert
        assertNull(result);
    }

    // ========== getLocalCredential Tests ==========

    @Test
    public void testGetLocalCredential_ReturnsNull() {
        // Act
        assertNull(adapter.getLocalCredential());
    }

    // ========== getOutgoingStream Tests ==========

    @Test
    public void testGetOutgoingStream_Success() throws IOException {
        // Arrange
        when(httpServletResponse.getOutputStream()).thenReturn(servletOutputStream);

        // Act
        OutputStream result = adapter.getOutgoingStream();

        // Assert
        assertNotNull(result);
        assertEquals(servletOutputStream, result);
        verify(httpServletResponse).getOutputStream();
    }

    @Test
    public void testGetOutgoingStream_IOException_ReturnsNull() throws IOException {
        // Arrange
        when(httpServletResponse.getOutputStream()).thenThrow(new IOException("Test exception"));

        // Act
        OutputStream result = adapter.getOutgoingStream();

        // Assert
        assertNull(result);
    }

    // ========== getParameterValue Tests ==========

    @Test
    public void testGetParameterValue_ReturnsNull() {
        // Act
        String result = adapter.getParameterValue("param");

        // Assert
        assertNull(result);
    }

    // ========== getParameterValues Tests ==========

    @Test
    public void testGetParameterValues_ReturnsNull() {
        // Act
        assertNull(adapter.getParameterValues("param"));
    }

    // ========== getPeerCredential Tests ==========

    @Test
    public void testGetPeerCredential_ReturnsNull() {
        // Act
        assertNull(adapter.getPeerCredential());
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

    // ========== getWrappedResponse Tests ==========

    @Test
    public void testGetWrappedResponse_ReturnsHttpServletResponse() {
        // Act
        HttpServletResponse result = adapter.getWrappedResponse();

        // Assert
        assertEquals(httpServletResponse, result);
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
        // Act
        boolean result = adapter.isConfidential();

        // Assert
        assertFalse(result);
    }

    @Test
    public void testIsConfidential_Secure_ReturnsTrue() {
        // Act
        boolean result = secureAdapter.isConfidential();

        // Assert
        assertTrue(result);
    }

    // ========== sendRedirect Tests ==========

    @Test
    public void testSendRedirect_Success() throws IOException {
        // Arrange
        String location = "https://example.com/redirect";
        doNothing().when(httpServletResponse).sendRedirect(location);

        // Act
        adapter.sendRedirect(location);

        // Assert
        verify(httpServletResponse).sendRedirect(location);
    }

    @Test
    public void testSendRedirect_IOException_HandlesGracefully() throws IOException {
        // Arrange
        String location = "https://example.com/redirect";
        doThrow(new IOException("Test exception")).when(httpServletResponse).sendRedirect(location);

        // Act - should not throw exception
        adapter.sendRedirect(location);

        // Assert
        verify(httpServletResponse).sendRedirect(location);
    }

    // ========== setAttribute Tests ==========

    @Test
    public void testSetAttribute_DoesNothing() {
        // Act - should not throw exception
        adapter.setAttribute("name", "value");

        // Assert - no exception thrown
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

    // ========== setCharacterEncoding Tests ==========

    @Test
    public void testSetCharacterEncoding_Success() {
        // Arrange
        String encoding = "UTF-8";
        doNothing().when(httpServletResponse).setCharacterEncoding(encoding);

        // Act
        adapter.setCharacterEncoding(encoding);

        // Assert
        verify(httpServletResponse).setCharacterEncoding(encoding);
    }

    @Test
    public void testSetCharacterEncoding_NullEncoding() {
        // Act
        adapter.setCharacterEncoding(null);

        // Assert
        verify(httpServletResponse).setCharacterEncoding(null);
    }

    // ========== setConfidential Tests ==========

    @Test
    public void testSetConfidential_DoesNothing() {
        // Act - should not throw exception
        adapter.setConfidential(true);
        adapter.setConfidential(false);

        // Assert - no exception thrown
    }

    // ========== setHeader Tests ==========

    @Test
    public void testSetHeader_ContentType_Success() {
        // Arrange
        String value = "application/json";
        doNothing().when(httpServletResponse).setContentType(value);
        doNothing().when(httpServletResponse).setHeader("Content-Type", value);

        // Act
        adapter.setHeader("Content-Type", value);

        // Assert
        verify(httpServletResponse).setContentType(value);
        verify(httpServletResponse).setHeader("Content-Type", value);
    }

    @Test
    public void testSetHeader_ContentTypeCaseInsensitive_Success() {
        // Arrange
        String value = "text/html";
        doNothing().when(httpServletResponse).setContentType(value);
        doNothing().when(httpServletResponse).setHeader("content-type", value);

        // Act
        adapter.setHeader("content-type", value);

        // Assert
        verify(httpServletResponse).setContentType(value);
        verify(httpServletResponse).setHeader("content-type", value);
    }

    @Test
    public void testSetHeader_ContentLength_Success() {
        // Arrange
        String value = "1024";
        doNothing().when(httpServletResponse).setContentLength(1024);
        doNothing().when(httpServletResponse).setHeader("Content-Length", value);

        // Act
        adapter.setHeader("Content-Length", value);

        // Assert
        verify(httpServletResponse).setContentLength(1024);
        verify(httpServletResponse).setHeader("Content-Length", value);
    }

    @Test
    public void testSetHeader_ContentLengthCaseInsensitive_Success() {
        // Arrange
        String value = "2048";
        doNothing().when(httpServletResponse).setContentLength(2048);
        doNothing().when(httpServletResponse).setHeader("content-length", value);

        // Act
        adapter.setHeader("content-length", value);

        // Assert
        verify(httpServletResponse).setContentLength(2048);
        verify(httpServletResponse).setHeader("content-length", value);
    }

    @Test
    public void testSetHeader_OtherHeader_Success() {
        // Arrange
        String name = "X-Custom-Header";
        String value = "custom-value";
        doNothing().when(httpServletResponse).setHeader(name, value);

        // Act
        adapter.setHeader(name, value);

        // Assert
        verify(httpServletResponse).setHeader(name, value);
        verify(httpServletResponse, never()).setContentType(anyString());
        verify(httpServletResponse, never()).setContentLength(anyInt());
    }

    @Test
    public void testSetHeader_NullName_DoesNothing() {
        // Act
        adapter.setHeader(null, "value");

        // Assert
        verify(httpServletResponse, never()).setHeader(anyString(), anyString());
    }

    // ========== addParameter Tests ==========

    @Test
    public void testAddParameter_DoesNothing() {
        // Act - should not throw exception
        adapter.addParameter("param", "value");

        // Assert - no exception thrown
    }

    // ========== setStatusCode Tests ==========

    @Test
    public void testSetStatusCode_Success() {
        // Arrange
        int statusCode = 200;
        doNothing().when(httpServletResponse).setStatus(statusCode);

        // Act
        adapter.setStatusCode(statusCode);

        // Assert
        verify(httpServletResponse).setStatus(statusCode);
    }

    @Test
    public void testSetStatusCode_ErrorCode() {
        // Arrange
        int statusCode = 500;
        doNothing().when(httpServletResponse).setStatus(statusCode);

        // Act
        adapter.setStatusCode(statusCode);

        // Assert
        verify(httpServletResponse).setStatus(statusCode);
    }

    // ========== setVersion Tests ==========

    @Test
    public void testSetVersion_DoesNothing() {
        // Act - should not throw exception
        adapter.setVersion(HTTPTransport.HTTP_VERSION.HTTP1_1);
        adapter.setVersion(null);

        // Assert - no exception thrown
    }

    // ========== isIntegrityProtected Tests ==========

    @Test
    public void testIsIntegrityProtected_NotSecure_ReturnsFalse() {
        // Act
        boolean result = adapter.isIntegrityProtected();

        // Assert
        assertFalse(result);
    }

    @Test
    public void testIsIntegrityProtected_Secure_ReturnsTrue() {
        // Act
        boolean result = secureAdapter.isIntegrityProtected();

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
        when(httpServletResponse.getOutputStream()).thenReturn(servletOutputStream);
        when(httpServletResponse.getCharacterEncoding()).thenReturn("UTF-8");

        // Act
        adapter.setAuthenticated(true);
        adapter.setCharacterEncoding("UTF-8");
        adapter.setStatusCode(200);
        adapter.setHeader("Content-Type", "application/xml");
        OutputStream os = adapter.getOutgoingStream();
        String encoding = adapter.getCharacterEncoding();

        // Assert
        assertTrue(adapter.isAuthenticated());
        assertEquals("UTF-8", encoding);
        assertNotNull(os);
        verify(httpServletResponse).setStatus(200);
        verify(httpServletResponse).setContentType("application/xml");
    }

    @Test
    public void testSecureAdapter_AllSecurityFlags() {
        // Act & Assert
        assertTrue(secureAdapter.isConfidential());
        assertTrue(secureAdapter.isIntegrityProtected());
        assertFalse(secureAdapter.isAuthenticated());
    }

    @Test
    public void testNonSecureAdapter_AllSecurityFlags() {
        // Act & Assert
        assertFalse(adapter.isConfidential());
        assertFalse(adapter.isIntegrityProtected());
        assertFalse(adapter.isAuthenticated());
    }
}
