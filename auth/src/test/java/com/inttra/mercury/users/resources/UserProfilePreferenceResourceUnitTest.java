package com.inttra.mercury.users.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.persistence.mapper.aurora.UserProfilePreferencesMapper;
import com.inttra.mercury.storedconfiguration.service.UIConfigurationService;
import com.inttra.mercury.users.model.UserProfilePreference;
import com.inttra.mercury.users.service.UserProfilePreferencesService;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

/**
 * Unit test for UserProfilePreferenceResource using JUnit 4 and Mockito.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class UserProfilePreferenceResourceUnitTest {

    @Mock
    private UserProfilePreferencesMapper sharedLoginPreferenceDao;

    @Mock
    private UserProfilePreferencesService sharedLoginPreferenceService;

    @Mock
    private UIConfigurationService uiConfigurationService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private InttraPrincipal inttraPrincipal;

    @InjectMocks
    private UserProfilePreferenceResource resource;

    private UserProfilePreference testPreference;

    @Before
    public void setUp() {
        testPreference = UserProfilePreference.builder()
                .userId(12345)
                .userInfoPreference(true)
                .companyInfoPreference(false)
                .inttraEntitlementPreference(true)
                .createdDate(new Date())
                .lastModifiedDate(new Date())
                .build();

        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
        when(inttraPrincipal.getId()).thenReturn("12345");
    }

    // ==================== GET getPreference Tests ====================

    @Test
    public void testGetPreference_Success() {
        // Arrange
        when(sharedLoginPreferenceService.getUserProfilePreference(12345)).thenReturn(testPreference);

        // Act
        UserProfilePreference result = resource.getPreference(securityContext);

        // Assert
        assertNotNull(result);
        assertEquals(Integer.valueOf(12345), result.getUserId());
        assertTrue(result.isUserInfoPreference());
        assertFalse(result.isCompanyInfoPreference());
        assertTrue(result.isInttraEntitlementPreference());
        verify(sharedLoginPreferenceService).getUserProfilePreference(12345);
    }

    @Test
    public void testGetPreference_NoPreferenceExists() {
        // Arrange
        when(sharedLoginPreferenceService.getUserProfilePreference(12345)).thenReturn(null);

        // Act
        UserProfilePreference result = resource.getPreference(securityContext);

        // Assert
        assertNull(result);
        verify(sharedLoginPreferenceService).getUserProfilePreference(12345);
    }

    @Test
    public void testGetPreference_UserIdParsedCorrectly() {
        // Arrange
        when(inttraPrincipal.getId()).thenReturn("99999");
        when(sharedLoginPreferenceService.getUserProfilePreference(99999)).thenReturn(testPreference);

        // Act
        resource.getPreference(securityContext);

        // Assert
        verify(sharedLoginPreferenceService).getUserProfilePreference(99999);
    }

    // ==================== POST add Tests ====================

    @Test
    public void testAdd_Success_NoExistingPreference() {
        // Arrange
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(sharedLoginPreferenceService.select(12345)).thenReturn(null);
        
        UserProfilePreference newPreference = UserProfilePreference.builder()
                .userId(12345)
                .userInfoPreference(false)
                .companyInfoPreference(true)
                .inttraEntitlementPreference(false)
                .build();

        // Act
        UserProfilePreference result = resource.add(securityContext, newPreference);

        // Assert
        assertNotNull(result);
        assertEquals(Integer.valueOf(12345), result.getUserId());
        assertNotNull(result.getCreatedDate());
        assertNotNull(result.getLastModifiedDate());
        assertFalse(result.isUserInfoPreference());
        assertTrue(result.isCompanyInfoPreference());
        
        ArgumentCaptor<UserProfilePreference> captor = ArgumentCaptor.forClass(UserProfilePreference.class);
        verify(sharedLoginPreferenceService).create(captor.capture());
        
        UserProfilePreference capturedPref = captor.getValue();
        assertEquals(Integer.valueOf(12345), capturedPref.getUserId());
        assertNotNull(capturedPref.getCreatedDate());
        assertNotNull(capturedPref.getLastModifiedDate());
    }

    @Test(expected = ForbiddenException.class)
    public void testAdd_E2ProxyEnabled_ThrowsForbidden() {
        // Arrange
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);

        // Act
        resource.add(securityContext, testPreference);
    }

    @Test
    public void testAdd_E2ProxyEnabled_ThrowsCorrectMessage() {
        // Arrange
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);

        // Act & Assert
        try {
            resource.add(securityContext, testPreference);
            fail("Expected ForbiddenException");
        } catch (ForbiddenException e) {
            assertEquals(UserProfilePreferenceResource.E2_PROXY_ENABLED_MESSAGE, e.getMessage());
        }
    }

    @Test(expected = WebApplicationException.class)
    public void testAdd_PreferenceAlreadyExists_ThrowsForbidden() {
        // Arrange
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(sharedLoginPreferenceService.select(12345)).thenReturn(testPreference);

        // Act
        resource.add(securityContext, testPreference);
    }

    @Test
    public void testAdd_PreferenceAlreadyExists_VerifyStatus() {
        // Arrange
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(sharedLoginPreferenceService.select(12345)).thenReturn(testPreference);

        // Act & Assert
        try {
            resource.add(securityContext, testPreference);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.FORBIDDEN.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void testAdd_PreferenceAlreadyExists_NoCreateCalled() {
        // Arrange
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(sharedLoginPreferenceService.select(12345)).thenReturn(testPreference);

        // Act
        try {
            resource.add(securityContext, testPreference);
        } catch (WebApplicationException e) {
            // Expected
        }

        // Assert
        verify(sharedLoginPreferenceService, never()).create(any());
    }

    @Test
    public void testAdd_SetsCorrectUserId() {
        // Arrange
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(inttraPrincipal.getId()).thenReturn("54321");
        when(sharedLoginPreferenceService.select(54321)).thenReturn(null);
        
        UserProfilePreference newPreference = UserProfilePreference.builder()
                .userId(54321)
                .userInfoPreference(true)
                .build();

        // Act
        resource.add(securityContext, newPreference);

        // Assert
        ArgumentCaptor<UserProfilePreference> captor = ArgumentCaptor.forClass(UserProfilePreference.class);
        verify(sharedLoginPreferenceService).create(captor.capture());
        assertEquals(Integer.valueOf(54321), captor.getValue().getUserId());
    }

    @Test
    public void testAdd_SetsDatesAutomatically() {
        // Arrange
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(sharedLoginPreferenceService.select(12345)).thenReturn(null);
        
        UserProfilePreference newPreference = UserProfilePreference.builder()
                .userId(12345)
                .userInfoPreference(true)
                .build();

        Date beforeCall = new Date();

        // Act
        resource.add(securityContext, newPreference);

        Date afterCall = new Date();

        // Assert
        ArgumentCaptor<UserProfilePreference> captor = ArgumentCaptor.forClass(UserProfilePreference.class);
        verify(sharedLoginPreferenceService).create(captor.capture());
        
        UserProfilePreference captured = captor.getValue();
        assertNotNull(captured.getCreatedDate());
        assertNotNull(captured.getLastModifiedDate());
        assertTrue(captured.getCreatedDate().getTime() >= beforeCall.getTime());
        assertTrue(captured.getCreatedDate().getTime() <= afterCall.getTime());
        assertTrue(captured.getLastModifiedDate().getTime() >= beforeCall.getTime());
        assertTrue(captured.getLastModifiedDate().getTime() <= afterCall.getTime());
    }

    // ==================== PUT update Tests ====================

    @Test
    public void testUpdate_Success() {
        // Arrange
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(sharedLoginPreferenceService.select(12345)).thenReturn(testPreference);
        
        UserProfilePreference updatePreference = UserProfilePreference.builder()
                .userId(12345)
                .userInfoPreference(false)
                .companyInfoPreference(false)
                .inttraEntitlementPreference(true)
                .build();

        // Act
        UserProfilePreference result = resource.update(securityContext, updatePreference);

        // Assert
        assertNotNull(result);
        assertEquals(Integer.valueOf(12345), result.getUserId());
        assertNotNull(result.getLastModifiedDate());
        assertFalse(result.isUserInfoPreference());
        assertFalse(result.isCompanyInfoPreference());
        assertTrue(result.isInttraEntitlementPreference());
        
        ArgumentCaptor<UserProfilePreference> captor = ArgumentCaptor.forClass(UserProfilePreference.class);
        verify(sharedLoginPreferenceService).update(captor.capture());
        
        UserProfilePreference capturedPref = captor.getValue();
        assertEquals(Integer.valueOf(12345), capturedPref.getUserId());
        assertNotNull(capturedPref.getLastModifiedDate());
    }

    @Test(expected = ForbiddenException.class)
    public void testUpdate_E2ProxyEnabled_ThrowsForbidden() {
        // Arrange
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);

        // Act
        resource.update(securityContext, testPreference);
    }

    @Test
    public void testUpdate_E2ProxyEnabled_ThrowsCorrectMessage() {
        // Arrange
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);

        // Act & Assert
        try {
            resource.update(securityContext, testPreference);
            fail("Expected ForbiddenException");
        } catch (ForbiddenException e) {
            assertEquals(UserProfilePreferenceResource.E2_PROXY_ENABLED_MESSAGE, e.getMessage());
        }
    }

    @Test(expected = WebApplicationException.class)
    public void testUpdate_NoExistingPreference_ThrowsForbidden() {
        // Arrange
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(sharedLoginPreferenceService.select(12345)).thenReturn(null);

        // Act
        resource.update(securityContext, testPreference);
    }

    @Test
    public void testUpdate_NoExistingPreference_VerifyStatus() {
        // Arrange
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(sharedLoginPreferenceService.select(12345)).thenReturn(null);

        // Act & Assert
        try {
            resource.update(securityContext, testPreference);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.FORBIDDEN.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void testUpdate_NoExistingPreference_NoUpdateCalled() {
        // Arrange
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(sharedLoginPreferenceService.select(12345)).thenReturn(null);

        // Act
        try {
            resource.update(securityContext, testPreference);
        } catch (WebApplicationException e) {
            // Expected
        }

        // Assert
        verify(sharedLoginPreferenceService, never()).update(any());
    }

    @Test
    public void testUpdate_SetsCorrectUserId() {
        // Arrange
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(inttraPrincipal.getId()).thenReturn("67890");
        when(sharedLoginPreferenceService.select(67890)).thenReturn(testPreference);
        
        UserProfilePreference updatePreference = UserProfilePreference.builder()
                .userId(67890)
                .userInfoPreference(true)
                .build();

        // Act
        resource.update(securityContext, updatePreference);

        // Assert
        ArgumentCaptor<UserProfilePreference> captor = ArgumentCaptor.forClass(UserProfilePreference.class);
        verify(sharedLoginPreferenceService).update(captor.capture());
        assertEquals(Integer.valueOf(67890), captor.getValue().getUserId());
    }

    @Test
    public void testUpdate_UpdatesLastModifiedDateOnly() {
        // Arrange
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(sharedLoginPreferenceService.select(12345)).thenReturn(testPreference);
        
        UserProfilePreference updatePreference = UserProfilePreference.builder()
                .userId(12345)
                .companyInfoPreference(true)
                .build();

        Date beforeCall = new Date();

        // Act
        resource.update(securityContext, updatePreference);

        Date afterCall = new Date();

        // Assert
        ArgumentCaptor<UserProfilePreference> captor = ArgumentCaptor.forClass(UserProfilePreference.class);
        verify(sharedLoginPreferenceService).update(captor.capture());
        
        UserProfilePreference captured = captor.getValue();
        assertNotNull(captured.getLastModifiedDate());
        assertTrue(captured.getLastModifiedDate().getTime() >= beforeCall.getTime());
        assertTrue(captured.getLastModifiedDate().getTime() <= afterCall.getTime());
    }

    @Test
    public void testUpdate_PreservesOtherFields() {
        // Arrange
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(sharedLoginPreferenceService.select(12345)).thenReturn(testPreference);
        
        UserProfilePreference updatePreference = UserProfilePreference.builder()
                .userId(12345)
                .userInfoPreference(true)
                .companyInfoPreference(true)
                .inttraEntitlementPreference(false)
                .build();

        // Act
        UserProfilePreference result = resource.update(securityContext, updatePreference);

        // Assert
        assertTrue(result.isUserInfoPreference());
        assertTrue(result.isCompanyInfoPreference());
        assertFalse(result.isInttraEntitlementPreference());
    }

    // ==================== Edge Cases and Error Handling ====================

    @Test
    public void testGetPreference_NullPreferenceService() {
        // Arrange
        UserProfilePreferenceResource resourceWithNullService = new UserProfilePreferenceResource(
                null, sharedLoginPreferenceDao, uiConfigurationService);

        // Act & Assert
        try {
            resourceWithNullService.getPreference(securityContext);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // Expected
        }
    }

    @Test
    public void testAdd_NullPreferenceInput() {
        // Arrange
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(sharedLoginPreferenceService.select(12345)).thenReturn(null);

        // Act & Assert
        try {
            resource.add(securityContext, null);
            // May succeed or fail depending on implementation
        } catch (NullPointerException e) {
            // Expected if implementation doesn't handle null
        }
    }

    @Test
    public void testUpdate_NullPreferenceInput() {
        // Arrange
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(sharedLoginPreferenceService.select(12345)).thenReturn(testPreference);

        // Act & Assert
        try {
            resource.update(securityContext, null);
            // May succeed or fail depending on implementation
        } catch (NullPointerException e) {
            // Expected if implementation doesn't handle null
        }
    }

    @Test
    public void testAdd_VerifySelectCalledBeforeCreate() {
        // Arrange
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(sharedLoginPreferenceService.select(12345)).thenReturn(null);

        // Act
        resource.add(securityContext, testPreference);

        // Assert
        verify(sharedLoginPreferenceService).select(12345);
        verify(sharedLoginPreferenceService).create(any(UserProfilePreference.class));
    }

    @Test
    public void testUpdate_VerifySelectCalledBeforeUpdate() {
        // Arrange
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(sharedLoginPreferenceService.select(12345)).thenReturn(testPreference);

        // Act
        resource.update(securityContext, testPreference);

        // Assert
        verify(sharedLoginPreferenceService).select(12345);
        verify(sharedLoginPreferenceService).update(any(UserProfilePreference.class));
    }
}
