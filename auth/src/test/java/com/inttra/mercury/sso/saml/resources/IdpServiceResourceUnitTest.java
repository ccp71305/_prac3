package com.inttra.mercury.sso.saml.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.sso.saml.services.idp.IdpService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class IdpServiceResourceUnitTest {

    @Mock
    private IdpService idpService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @InjectMocks
    private IdpServiceResource idpServiceResource;

    private InttraPrincipal principal;

    @Before
    public void setUp() {
        principal = new InttraPrincipal();
        principal.setId("testUser");
        principal.setCompanyId(123);
    }

    // ==================== getIdpMetadata Tests ====================

    @Test
    public void getIdpMetadata_withoutEntityId_shouldReturnMetadata() throws Exception {
        // Arrange
        String expectedMetadata = "<EntityDescriptor>test metadata</EntityDescriptor>";
        when(idpService.getMetaData()).thenReturn(expectedMetadata);

        // Act
        String result = idpServiceResource.getIdpMetadata(null);

        // Assert
        assertNotNull(result);
        assertEquals(expectedMetadata, result);
        verify(idpService, times(1)).getMetaData();
        verify(idpService, never()).getMetadataForEntityIdAsString(anyString());
    }

    @Test
    public void getIdpMetadata_withEmptyEntityId_shouldReturnMetadata() throws Exception {
        // Arrange
        String expectedMetadata = "<EntityDescriptor>test metadata</EntityDescriptor>";
        when(idpService.getMetaData()).thenReturn(expectedMetadata);

        // Act
        String result = idpServiceResource.getIdpMetadata("");

        // Assert
        assertNotNull(result);
        assertEquals(expectedMetadata, result);
        verify(idpService, times(1)).getMetaData();
        verify(idpService, never()).getMetadataForEntityIdAsString(anyString());
    }

    @Test
    public void getIdpMetadata_withEntityId_shouldReturnMetadataForEntityId() throws Exception {
        // Arrange
        String entityIdBase64 = "dGVzdEVudGl0eUlk"; // base64 encoded
        String expectedMetadata = "<EntityDescriptor entityID='testEntityId'>metadata</EntityDescriptor>";
        when(idpService.getMetadataForEntityIdAsString(entityIdBase64)).thenReturn(expectedMetadata);

        // Act
        String result = idpServiceResource.getIdpMetadata(entityIdBase64);

        // Assert
        assertNotNull(result);
        assertEquals(expectedMetadata, result);
        verify(idpService, times(1)).getMetadataForEntityIdAsString(entityIdBase64);
        verify(idpService, never()).getMetaData();
    }

    @Test(expected = RuntimeException.class)
    public void getIdpMetadata_withException_shouldThrowRuntimeException() throws Exception {
        // Arrange
        when(idpService.getMetaData()).thenThrow(new RuntimeException("Metadata generation failed"));

        // Act
        idpServiceResource.getIdpMetadata(null);
    }

    @Test
    public void getIdpMetadata_withExceptionFromEntityId_shouldThrowRuntimeException() throws Exception {
        // Arrange
        String entityIdBase64 = "dGVzdEVudGl0eUlk";
        when(idpService.getMetadataForEntityIdAsString(entityIdBase64))
                .thenThrow(new RuntimeException("Metadata generation failed"));

        // Act
        try {
            idpServiceResource.getIdpMetadata(entityIdBase64);
            fail("Should have thrown RuntimeException");
        } catch (RuntimeException e) {
            // Assert - the exception is wrapped, so check the cause
            assertNotNull(e.getCause());
            assertEquals("Metadata generation failed", e.getCause().getMessage());
            verify(idpService, times(1)).getMetadataForEntityIdAsString(entityIdBase64);
        }
    }

    // ==================== singleSingleOnService Tests ====================

    @Test
    public void singleSingleOnService_withValidContext_shouldCallService() throws Exception {
        // Arrange
        String serviceName = "testService";
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        doNothing().when(idpService).validateSecurityContext(securityContext, request, response);
        doNothing().when(idpService).doSSOWithServiceName(request, response, principal, serviceName);

        // Act
        idpServiceResource.singleSingleOnService(securityContext, request, response, serviceName);

        // Assert
        verify(idpService, times(1)).validateSecurityContext(securityContext, request, response);
        verify(idpService, times(1)).doSSOWithServiceName(request, response, principal, serviceName);
    }

    @Test
    public void singleSingleOnService_withNullServiceName_shouldCallService() throws Exception {
        // Arrange
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        doNothing().when(idpService).validateSecurityContext(securityContext, request, response);
        doNothing().when(idpService).doSSOWithServiceName(request, response, principal, null);

        // Act
        idpServiceResource.singleSingleOnService(securityContext, request, response, null);

        // Assert
        verify(idpService, times(1)).validateSecurityContext(securityContext, request, response);
        verify(idpService, times(1)).doSSOWithServiceName(request, response, principal, null);
    }

    @Test(expected = RuntimeException.class)
    public void singleSingleOnService_withValidationException_shouldThrowRuntimeException() throws Exception {
        // Arrange
        String serviceName = "testService";
        doThrow(new RuntimeException("Validation failed"))
                .when(idpService).validateSecurityContext(securityContext, request, response);

        // Act
        idpServiceResource.singleSingleOnService(securityContext, request, response, serviceName);
    }

    @Test(expected = RuntimeException.class)
    public void singleSingleOnService_withSSOException_shouldThrowRuntimeException() throws Exception {
        // Arrange
        String serviceName = "testService";
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        doNothing().when(idpService).validateSecurityContext(securityContext, request, response);
        doThrow(new RuntimeException("SSO failed"))
                .when(idpService).doSSOWithServiceName(request, response, principal, serviceName);

        // Act
        idpServiceResource.singleSingleOnService(securityContext, request, response, serviceName);
    }

    // ==================== singleSignOnServiceRedirect Tests ====================

    @Test
    public void singleSignOnServiceRedirect_withValidContext_shouldCallService() throws Exception {
        // Arrange
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        doNothing().when(idpService).validateSecurityContext(securityContext, request, response);
        doNothing().when(idpService).doSSOWithAuthnRequest(request, response, principal);

        // Act
        idpServiceResource.singleSignOnServiceRedirect(securityContext, request, response);

        // Assert
        verify(idpService, times(1)).validateSecurityContext(securityContext, request, response);
        verify(idpService, times(1)).doSSOWithAuthnRequest(request, response, principal);
    }

    @Test(expected = RuntimeException.class)
    public void singleSignOnServiceRedirect_withValidationException_shouldThrowRuntimeException() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Validation failed"))
                .when(idpService).validateSecurityContext(securityContext, request, response);

        // Act
        idpServiceResource.singleSignOnServiceRedirect(securityContext, request, response);
    }

    @Test(expected = RuntimeException.class)
    public void singleSignOnServiceRedirect_withAuthnRequestException_shouldThrowRuntimeException() throws Exception {
        // Arrange
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        doNothing().when(idpService).validateSecurityContext(securityContext, request, response);
        doThrow(new RuntimeException("AuthnRequest processing failed"))
                .when(idpService).doSSOWithAuthnRequest(request, response, principal);

        // Act
        idpServiceResource.singleSignOnServiceRedirect(securityContext, request, response);
    }

    // ==================== singleSignOnServicePost Tests ====================

    @Test
    public void singleSignOnServicePost_withValidContext_shouldCallService() throws Exception {
        // Arrange
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        doNothing().when(idpService).validateSecurityContext(securityContext, request, response);
        doNothing().when(idpService).doSSOWithAuthnRequest(request, response, principal);

        // Act
        idpServiceResource.singleSignOnServicePost(securityContext, request, response);

        // Assert
        verify(idpService, times(1)).validateSecurityContext(securityContext, request, response);
        verify(idpService, times(1)).doSSOWithAuthnRequest(request, response, principal);
    }

    @Test(expected = RuntimeException.class)
    public void singleSignOnServicePost_withValidationException_shouldThrowRuntimeException() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Validation failed"))
                .when(idpService).validateSecurityContext(securityContext, request, response);

        // Act
        idpServiceResource.singleSignOnServicePost(securityContext, request, response);
    }

    @Test(expected = RuntimeException.class)
    public void singleSignOnServicePost_withAuthnRequestException_shouldThrowRuntimeException() throws Exception {
        // Arrange
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        doNothing().when(idpService).validateSecurityContext(securityContext, request, response);
        doThrow(new RuntimeException("AuthnRequest processing failed"))
                .when(idpService).doSSOWithAuthnRequest(request, response, principal);

        // Act
        idpServiceResource.singleSignOnServicePost(securityContext, request, response);
    }

    @Test
    public void singleSignOnServicePost_withValidPrincipal_shouldLogAndProcess() throws Exception {
        // Arrange
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        doNothing().when(idpService).validateSecurityContext(securityContext, request, response);
        doNothing().when(idpService).doSSOWithAuthnRequest(request, response, principal);

        // Act
        idpServiceResource.singleSignOnServicePost(securityContext, request, response);

        // Assert
        verify(securityContext, times(1)).getUserPrincipal();
        verify(idpService, times(1)).doSSOWithAuthnRequest(request, response, principal);
    }

    // ==================== singleLogoutPost Tests ====================

    @Test
    public void singleLogoutPost_withValidRequest_shouldCallService() throws Exception {
        // Arrange
        doNothing().when(idpService).doSingleLogout(request, response);

        // Act
        idpServiceResource.singleLogoutPost(request, response);

        // Assert
        verify(idpService, times(1)).doSingleLogout(request, response);
    }

    @Test(expected = RuntimeException.class)
    public void singleLogoutPost_withException_shouldThrowRuntimeException() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Logout failed"))
                .when(idpService).doSingleLogout(request, response);

        // Act
        idpServiceResource.singleLogoutPost(request, response);
    }

    @Test
    public void singleLogoutPost_withIOException_shouldWrapInRuntimeException() throws Exception {
        // Arrange
        doThrow(new RuntimeException("IO Error during logout"))
                .when(idpService).doSingleLogout(request, response);

        // Act
        try {
            idpServiceResource.singleLogoutPost(request, response);
            fail("Should have thrown RuntimeException");
        } catch (RuntimeException e) {
            // Assert - the exception is wrapped, so check the cause
            assertNotNull(e.getCause());
            assertEquals("IO Error during logout", e.getCause().getMessage());
            verify(idpService, times(1)).doSingleLogout(request, response);
        }
    }

    // ==================== singleLogoutRedirect Tests ====================

    @Test
    public void singleLogoutRedirect_withValidRequest_shouldCallService() throws Exception {
        // Arrange
        doNothing().when(idpService).doSingleLogout(request, response);

        // Act
        idpServiceResource.singleLogoutRedirect(request, response);

        // Assert
        verify(idpService, times(1)).doSingleLogout(request, response);
    }

    @Test(expected = RuntimeException.class)
    public void singleLogoutRedirect_withException_shouldThrowRuntimeException() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Logout failed"))
                .when(idpService).doSingleLogout(request, response);

        // Act
        idpServiceResource.singleLogoutRedirect(request, response);
    }

    @Test
    public void singleLogoutRedirect_withMetadataException_shouldWrapInRuntimeException() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Metadata error during logout"))
                .when(idpService).doSingleLogout(request, response);

        // Act
        try {
            idpServiceResource.singleLogoutRedirect(request, response);
            fail("Should have thrown RuntimeException");
        } catch (RuntimeException e) {
            // Assert - the exception is wrapped, so check the cause
            assertNotNull(e.getCause());
            assertEquals("Metadata error during logout", e.getCause().getMessage());
            verify(idpService, times(1)).doSingleLogout(request, response);
        }
    }

    // ==================== Constants Tests ====================

    @Test
    public void constantValues_shouldBeCorrect() {
        // Assert
        assertEquals("redirect/singlesignonservice", IdpServiceResource.SINGLE_SIGN_ON_REDIRECT_PATH);
        assertEquals("post/singlesignonservice", IdpServiceResource.SINGLE_SIGN_ON_POST_PATH);
        assertEquals("redirect/singlelogout", IdpServiceResource.SINGLE_LOGOUT_REDIRECT_PATH);
        assertEquals("post/singlelogout", IdpServiceResource.SINGLE_LOGOUT_POST_PATH);
    }

    // ==================== Additional Edge Cases ====================

    @Test
    public void singleSingleOnService_withEmptyServiceName_shouldCallService() throws Exception {
        // Arrange
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        doNothing().when(idpService).validateSecurityContext(securityContext, request, response);
        doNothing().when(idpService).doSSOWithServiceName(request, response, principal, "");

        // Act
        idpServiceResource.singleSingleOnService(securityContext, request, response, "");

        // Assert
        verify(idpService, times(1)).doSSOWithServiceName(eq(request), eq(response), eq(principal), eq(""));
    }

    @Test
    public void getIdpMetadata_withWhitespaceEntityId_shouldCallEntityIdMethod() throws Exception {
        // Arrange
        String whitespaceEntityId = "   ";
        String expectedMetadata = "<EntityDescriptor>metadata for whitespace</EntityDescriptor>";
        // Guava's Strings.isNullOrEmpty checks for null or length == 0, not whitespace
        // So "   " has length > 0 and will call getMetadataForEntityIdAsString
        when(idpService.getMetadataForEntityIdAsString(whitespaceEntityId)).thenReturn(expectedMetadata);

        // Act
        String result = idpServiceResource.getIdpMetadata(whitespaceEntityId);

        // Assert
        assertNotNull(result);
        assertEquals(expectedMetadata, result);
        verify(idpService, times(1)).getMetadataForEntityIdAsString(whitespaceEntityId);
        verify(idpService, never()).getMetaData();
    }

    @Test(expected = RuntimeException.class)
    public void singleSignOnServicePost_withNullPrincipal_shouldThrowException() throws Exception {
        // Arrange
        when(securityContext.getUserPrincipal()).thenReturn(null);
        doNothing().when(idpService).validateSecurityContext(securityContext, request, response);

        // Act - will fail when trying to cast null to InttraPrincipal
        idpServiceResource.singleSignOnServicePost(securityContext, request, response);
    }
}
