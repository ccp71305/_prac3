package com.inttra.mercury.sso.saml.resources;

import com.inttra.mercury.sso.saml.services.sp.SpService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class SpServiceResourceUnitTest {

    @Mock
    private SpService spService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @InjectMocks
    private SpServiceResource spServiceResource;

    @Before
    public void setUp() {
        // Setup can be extended if needed
    }

    // ==================== getSpMetadata Tests ====================

    @Test
    public void getSpMetadata_withoutEntityId_shouldReturnMetadata() throws Exception {
        // Arrange
        String expectedMetadata = "<EntityDescriptor>SP metadata</EntityDescriptor>";
        when(spService.getMetaData()).thenReturn(expectedMetadata);

        // Act
        String result = spServiceResource.getSpMetadata(null);

        // Assert
        assertNotNull(result);
        assertEquals(expectedMetadata, result);
        verify(spService, times(1)).getMetaData();
        verify(spService, never()).getMetadataForEntityIdAsString(anyString());
    }

    @Test
    public void getSpMetadata_withEmptyEntityId_shouldReturnMetadata() throws Exception {
        // Arrange
        String expectedMetadata = "<EntityDescriptor>SP metadata</EntityDescriptor>";
        when(spService.getMetaData()).thenReturn(expectedMetadata);

        // Act
        String result = spServiceResource.getSpMetadata("");

        // Assert
        assertNotNull(result);
        assertEquals(expectedMetadata, result);
        verify(spService, times(1)).getMetaData();
        verify(spService, never()).getMetadataForEntityIdAsString(anyString());
    }

    @Test
    public void getSpMetadata_withEntityId_shouldReturnMetadataForEntityId() throws Exception {
        // Arrange
        String entityIdBase64 = "dGVzdEVudGl0eUlk";
        String expectedMetadata = "<EntityDescriptor entityID='testEntityId'>SP metadata</EntityDescriptor>";
        when(spService.getMetadataForEntityIdAsString(entityIdBase64)).thenReturn(expectedMetadata);

        // Act
        String result = spServiceResource.getSpMetadata(entityIdBase64);

        // Assert
        assertNotNull(result);
        assertEquals(expectedMetadata, result);
        verify(spService, times(1)).getMetadataForEntityIdAsString(entityIdBase64);
        verify(spService, never()).getMetaData();
    }

    @Test(expected = RuntimeException.class)
    public void getSpMetadata_withException_shouldThrowRuntimeException() throws Exception {
        // Arrange
        when(spService.getMetaData()).thenThrow(new RuntimeException("Metadata generation failed"));

        // Act
        spServiceResource.getSpMetadata(null);
    }

    @Test
    public void getSpMetadata_withExceptionFromEntityId_shouldThrowRuntimeException() throws Exception {
        // Arrange
        String entityIdBase64 = "dGVzdEVudGl0eUlk";
        when(spService.getMetadataForEntityIdAsString(entityIdBase64))
                .thenThrow(new RuntimeException("Metadata generation failed"));

        // Act
        try {
            spServiceResource.getSpMetadata(entityIdBase64);
            fail("Should have thrown RuntimeException");
        } catch (RuntimeException e) {
            // Assert - the exception is wrapped, so check the cause
            assertNotNull(e.getCause());
            assertEquals("Metadata generation failed", e.getCause().getMessage());
            verify(spService, times(1)).getMetadataForEntityIdAsString(entityIdBase64);
        }
    }

    @Test
    public void getSpMetadata_withWhitespaceEntityId_shouldCallEntityIdMethod() throws Exception {
        // Arrange
        String whitespaceEntityId = "   ";
        String expectedMetadata = "<EntityDescriptor>metadata for whitespace</EntityDescriptor>";
        // Guava's Strings.isNullOrEmpty checks for null or length == 0, not whitespace
        when(spService.getMetadataForEntityIdAsString(whitespaceEntityId)).thenReturn(expectedMetadata);

        // Act
        String result = spServiceResource.getSpMetadata(whitespaceEntityId);

        // Assert
        assertNotNull(result);
        assertEquals(expectedMetadata, result);
        verify(spService, times(1)).getMetadataForEntityIdAsString(whitespaceEntityId);
        verify(spService, never()).getMetaData();
    }

    // ==================== sendAuthNRequest Tests ====================

    @Test
    public void sendAuthNRequest_withValidParameters_shouldCallService() throws Exception {
        // Arrange
        String referrerUrlBase64 = "aHR0cDovL3JlZmVycmVy";
        String destinationUrlBase64 = "aHR0cDovL2Rlc3RpbmF0aW9u";
        doNothing().when(spService).sendAuthNRequest(response, referrerUrlBase64, destinationUrlBase64);

        // Act
        spServiceResource.sendAuthNRequest(request, response, referrerUrlBase64, destinationUrlBase64);

        // Assert
        verify(spService, times(1)).sendAuthNRequest(response, referrerUrlBase64, destinationUrlBase64);
    }

    @Test
    public void sendAuthNRequest_withNullReferrer_shouldCallService() throws Exception {
        // Arrange
        String destinationUrlBase64 = "aHR0cDovL2Rlc3RpbmF0aW9u";
        doNothing().when(spService).sendAuthNRequest(response, null, destinationUrlBase64);

        // Act
        spServiceResource.sendAuthNRequest(request, response, null, destinationUrlBase64);

        // Assert
        verify(spService, times(1)).sendAuthNRequest(response, null, destinationUrlBase64);
    }

    @Test
    public void sendAuthNRequest_withNullDestination_shouldCallService() throws Exception {
        // Arrange
        String referrerUrlBase64 = "aHR0cDovL3JlZmVycmVy";
        doNothing().when(spService).sendAuthNRequest(response, referrerUrlBase64, null);

        // Act
        spServiceResource.sendAuthNRequest(request, response, referrerUrlBase64, null);

        // Assert
        verify(spService, times(1)).sendAuthNRequest(response, referrerUrlBase64, null);
    }

    @Test
    public void sendAuthNRequest_withBothNull_shouldCallService() throws Exception {
        // Arrange
        doNothing().when(spService).sendAuthNRequest(response, null, null);

        // Act
        spServiceResource.sendAuthNRequest(request, response, null, null);

        // Assert
        verify(spService, times(1)).sendAuthNRequest(response, null, null);
    }

    @Test(expected = RuntimeException.class)
    public void sendAuthNRequest_withException_shouldThrowRuntimeException() throws Exception {
        // Arrange
        String referrerUrlBase64 = "aHR0cDovL3JlZmVycmVy";
        String destinationUrlBase64 = "aHR0cDovL2Rlc3RpbmF0aW9u";
        doThrow(new RuntimeException("AuthN request failed"))
                .when(spService).sendAuthNRequest(response, referrerUrlBase64, destinationUrlBase64);

        // Act
        spServiceResource.sendAuthNRequest(request, response, referrerUrlBase64, destinationUrlBase64);
    }

    @Test
    public void sendAuthNRequest_withServiceException_shouldWrapInRuntimeException() throws Exception {
        // Arrange
        String referrerUrlBase64 = "aHR0cDovL3JlZmVycmVy";
        String destinationUrlBase64 = "aHR0cDovL2Rlc3RpbmF0aW9u";
        doThrow(new RuntimeException("Service error"))
                .when(spService).sendAuthNRequest(response, referrerUrlBase64, destinationUrlBase64);

        // Act
        try {
            spServiceResource.sendAuthNRequest(request, response, referrerUrlBase64, destinationUrlBase64);
            fail("Should have thrown RuntimeException");
        } catch (RuntimeException e) {
            // Assert
            assertNotNull(e.getCause());
            assertEquals("Service error", e.getCause().getMessage());
            verify(spService, times(1)).sendAuthNRequest(response, referrerUrlBase64, destinationUrlBase64);
        }
    }

    // ==================== processResponsePost Tests ====================

    @Test
    public void processResponsePost_withValidRequest_shouldCallService() throws Exception {
        // Arrange
        doNothing().when(spService).processResponseMessage(request, response);

        // Act
        spServiceResource.processResponsePost(request, response);

        // Assert
        verify(spService, times(1)).processResponseMessage(request, response);
    }

    @Test(expected = RuntimeException.class)
    public void processResponsePost_withException_shouldThrowRuntimeException() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Response processing failed"))
                .when(spService).processResponseMessage(request, response);

        // Act
        spServiceResource.processResponsePost(request, response);
    }

    @Test
    public void processResponsePost_withServiceException_shouldWrapInRuntimeException() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Processing error"))
                .when(spService).processResponseMessage(request, response);

        // Act
        try {
            spServiceResource.processResponsePost(request, response);
            fail("Should have thrown RuntimeException");
        } catch (RuntimeException e) {
            // Assert
            assertNotNull(e.getCause());
            assertEquals("Processing error", e.getCause().getMessage());
            verify(spService, times(1)).processResponseMessage(request, response);
        }
    }

    // ==================== singleLogoutPost Tests ====================

    @Test
    public void singleLogoutPost_withValidRequest_shouldCallService() throws Exception {
        // Arrange
        doNothing().when(spService).doSingleLogout(request, response);

        // Act
        spServiceResource.singleLogoutPost(request, response);

        // Assert
        verify(spService, times(1)).doSingleLogout(request, response);
    }

    @Test(expected = RuntimeException.class)
    public void singleLogoutPost_withException_shouldThrowRuntimeException() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Logout failed"))
                .when(spService).doSingleLogout(request, response);

        // Act
        spServiceResource.singleLogoutPost(request, response);
    }

    @Test
    public void singleLogoutPost_withServiceException_shouldWrapInRuntimeException() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Logout error"))
                .when(spService).doSingleLogout(request, response);

        // Act
        try {
            spServiceResource.singleLogoutPost(request, response);
            fail("Should have thrown RuntimeException");
        } catch (RuntimeException e) {
            // Assert
            assertNotNull(e.getCause());
            assertEquals("Logout error", e.getCause().getMessage());
            verify(spService, times(1)).doSingleLogout(request, response);
        }
    }

    // ==================== singleLogoutRedirect Tests ====================

    @Test
    public void singleLogoutRedirect_withValidRequest_shouldCallService() throws Exception {
        // Arrange
        doNothing().when(spService).doSingleLogout(request, response);

        // Act
        spServiceResource.singleLogoutRedirect(request, response);

        // Assert
        verify(spService, times(1)).doSingleLogout(request, response);
    }

    @Test(expected = RuntimeException.class)
    public void singleLogoutRedirect_withException_shouldThrowRuntimeException() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Logout failed"))
                .when(spService).doSingleLogout(request, response);

        // Act
        spServiceResource.singleLogoutRedirect(request, response);
    }

    @Test
    public void singleLogoutRedirect_withServiceException_shouldWrapInRuntimeException() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Logout error"))
                .when(spService).doSingleLogout(request, response);

        // Act
        try {
            spServiceResource.singleLogoutRedirect(request, response);
            fail("Should have thrown RuntimeException");
        } catch (RuntimeException e) {
            // Assert
            assertNotNull(e.getCause());
            assertEquals("Logout error", e.getCause().getMessage());
            verify(spService, times(1)).doSingleLogout(request, response);
        }
    }

    // ==================== Constants Tests ====================

    @Test
    public void constantValues_shouldBeCorrect() {
        // Assert
        assertEquals("/post/assertionconsumerservice", SpServiceResource.ASSERTION_CONSUMER_SERVICE_POST_PATH);
        assertEquals("/redirect/singlelogout", SpServiceResource.SINGLE_LOGOUT_REDIRECT_PATH);
        assertEquals("/post/singlelogout", SpServiceResource.SINGLE_LOGOUT_POST_PATH);
    }

    // ==================== Additional Edge Cases ====================

    @Test
    public void sendAuthNRequest_withEmptyStrings_shouldCallService() throws Exception {
        // Arrange
        doNothing().when(spService).sendAuthNRequest(response, "", "");

        // Act
        spServiceResource.sendAuthNRequest(request, response, "", "");

        // Assert
        verify(spService, times(1)).sendAuthNRequest(eq(response), eq(""), eq(""));
    }

    @Test
    public void processResponsePost_multipleCalls_shouldProcessEachTime() throws Exception {
        // Arrange
        doNothing().when(spService).processResponseMessage(request, response);

        // Act
        spServiceResource.processResponsePost(request, response);
        spServiceResource.processResponsePost(request, response);

        // Assert
        verify(spService, times(2)).processResponseMessage(request, response);
    }

    @Test
    public void singleLogoutPost_multipleCalls_shouldLogoutEachTime() throws Exception {
        // Arrange
        doNothing().when(spService).doSingleLogout(request, response);

        // Act
        spServiceResource.singleLogoutPost(request, response);
        spServiceResource.singleLogoutPost(request, response);

        // Assert
        verify(spService, times(2)).doSingleLogout(request, response);
    }

    @Test
    public void singleLogoutRedirect_multipleCalls_shouldLogoutEachTime() throws Exception {
        // Arrange
        doNothing().when(spService).doSingleLogout(request, response);

        // Act
        spServiceResource.singleLogoutRedirect(request, response);
        spServiceResource.singleLogoutRedirect(request, response);

        // Assert
        verify(spService, times(2)).doSingleLogout(request, response);
    }
}
