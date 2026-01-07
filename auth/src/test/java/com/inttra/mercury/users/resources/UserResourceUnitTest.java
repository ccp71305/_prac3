package com.inttra.mercury.users.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.SecurityResources;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.storedconfiguration.service.UIConfigurationService;
import com.inttra.mercury.users.model.ChangePasswordRequest;
import com.inttra.mercury.users.model.MergeUserRequest;
import com.inttra.mercury.users.model.MigrateUserRequest;
import com.inttra.mercury.users.model.OfacStatusType;
import com.inttra.mercury.users.model.UserCompany;
import com.inttra.mercury.users.model.UserOfacStatus;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.model.ValidateEmailAddressResponse;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import com.inttra.mercury.utils.email.EmailSender;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.Silent.class)
public class UserResourceUnitTest {

    @Mock
    private UserDao persistenceLayer;

    @Mock
    private UserService userService;

    @Mock
    private EntitlementsService entitlementsService;

    @Mock
    private TokenService tokenService;

    @Mock
    private PTUIUserService ptuiUserService;

    @Mock
    private UIConfigurationService uiConfigurationService;

    @Mock
    private ApplicationConfiguration applicationConfiguration;

    @Mock
    private EmailSender emailSender;

    @Mock
    private SecurityResources securityResources;

    @Mock
    private SecurityContext securityContext;

    private UserResource userResource;

    private static final int INTTRA_COMPANY_ID = 1000;
    private static final int NON_INTTRA_COMPANY_ID = 2000;
    private static final int USER_ID = 12345;

    @Before
    public void setUp() {
        when(applicationConfiguration.getSecurityResources()).thenReturn(securityResources);
        when(securityResources.getResetPasswordUri()).thenReturn("http://reset-password");
        when(securityResources.getResetPasswordLinkExpiryDays()).thenReturn("7");
        when(securityResources.getLandingPage()).thenReturn("http://landing");
        when(securityResources.getUserMgmtCommEmailAddress()).thenReturn("admin@test.com");
        
        userResource = new UserResource(persistenceLayer, userService, entitlementsService,
                tokenService, ptuiUserService, uiConfigurationService, applicationConfiguration, emailSender);
    }

    @Test
    public void getUserCompanies_withValidUserId_shouldReturnList() {
        // Given
        List<UserCompany> expectedCompanies = Arrays.asList(
                UserCompany.builder().userId(USER_ID).inttraCompanyId(1000).build(),
                UserCompany.builder().userId(USER_ID).inttraCompanyId(2000).build()
        );
        when(persistenceLayer.getUserCompanies(USER_ID)).thenReturn(expectedCompanies);

        // When
        List<UserCompany> result = userResource.getUserCompanies(USER_ID);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(persistenceLayer, times(1)).getUserCompanies(USER_ID);
    }

    @Test
    public void getUserCompanies_withNoCompanies_shouldReturnEmptyList() {
        // Given
        when(persistenceLayer.getUserCompanies(USER_ID)).thenReturn(Collections.emptyList());

        // When
        List<UserCompany> result = userResource.getUserCompanies(USER_ID);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(persistenceLayer, times(1)).getUserCompanies(USER_ID);
    }

    @Test
    public void linkCompanies_withE2ProxyEnabled_shouldThrowForbiddenException() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        List<UserCompany> userCompanies = Arrays.asList(
                UserCompany.builder().inttraCompanyId(1000).preferred(true).build()
        );
        InttraPrincipal principal = createPrincipal(INTTRA_COMPANY_ID, "12345", "NETWORK_ADMIN");
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        // When/Then
        try {
            userResource.linkCompanies(securityContext, USER_ID, userCompanies);
            fail("Expected ForbiddenException");
        } catch (ForbiddenException e) {
            assertEquals("Access Denied", e.getMessage());
        }
        
        verify(userService, never()).addUserCompanies(any(), anyInt(), any());
    }

    @Test
    public void linkCompanies_withNullUserCompanies_shouldThrowBadRequest() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        InttraPrincipal principal = createPrincipal(INTTRA_COMPANY_ID, "12345", "NETWORK_ADMIN");
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        // When/Then
        try {
            userResource.linkCompanies(securityContext, USER_ID, null);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void linkCompanies_withEmptyUserCompanies_shouldThrowBadRequest() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        InttraPrincipal principal = createPrincipal(INTTRA_COMPANY_ID, "12345", "NETWORK_ADMIN");
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        // When/Then
        try {
            userResource.linkCompanies(securityContext, USER_ID, Collections.emptyList());
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void linkCompanies_withNoPreferredCompany_shouldThrowBadRequest() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        List<UserCompany> userCompanies = Arrays.asList(
                UserCompany.builder().inttraCompanyId(1000).preferred(false).build(),
                UserCompany.builder().inttraCompanyId(2000).preferred(false).build()
        );
        InttraPrincipal principal = createPrincipal(INTTRA_COMPANY_ID, "12345", "NETWORK_ADMIN");
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        // When/Then
        try {
            userResource.linkCompanies(securityContext, USER_ID, userCompanies);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void linkCompanies_withMultiplePreferredCompanies_shouldThrowBadRequest() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        List<UserCompany> userCompanies = Arrays.asList(
                UserCompany.builder().inttraCompanyId(1000).preferred(true).build(),
                UserCompany.builder().inttraCompanyId(2000).preferred(true).build()
        );
        InttraPrincipal principal = createPrincipal(INTTRA_COMPANY_ID, "12345", "NETWORK_ADMIN");
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        // When/Then
        try {
            userResource.linkCompanies(securityContext, USER_ID, userCompanies);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void linkCompanies_withValidInput_shouldSucceed() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        List<UserCompany> userCompanies = new ArrayList<>(Arrays.asList(
                UserCompany.builder().inttraCompanyId(1000).preferred(true).build(),
                UserCompany.builder().inttraCompanyId(2000).preferred(false).build()
        ));
        InttraPrincipal principal = createPrincipal(INTTRA_COMPANY_ID, "12345", "NETWORK_ADMIN");
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(userService.addUserCompanies(any(), anyInt(), any())).thenReturn(userCompanies);

        // When
        List<UserCompany> result = userResource.linkCompanies(securityContext, USER_ID, userCompanies);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(userService, times(1)).addUserCompanies(any(), eq(USER_ID), any());
    }

    @Test
    public void getUserOfacStatus_withInttraUser_shouldReturnList() {
        // Given
        InttraPrincipal principal = createPrincipal(INTTRA_COMPANY_ID, "12345", "NETWORK_ADMIN");
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        List<UserOfacStatus> expectedList = Arrays.asList(
                UserOfacStatus.builder().userId(1).ofacStatus(OfacStatusType.USER_APPROVED).build(),
                UserOfacStatus.builder().userId(2).ofacStatus(OfacStatusType.USER_DENIED).build()
        );
        when(persistenceLayer.getUserOfacStatus()).thenReturn(expectedList);

        // When
        List<UserOfacStatus> result = userResource.getUserOfacStatus(securityContext);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(persistenceLayer, times(1)).getUserOfacStatus();
    }

    @Test
    public void getUserOfacStatus_withNonInttraUser_shouldThrowForbidden() {
        // Given
        InttraPrincipal principal = createPrincipal(NON_INTTRA_COMPANY_ID, "12345", "COMPANY_USER_ADMIN");
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        // When/Then
        try {
            userResource.getUserOfacStatus(securityContext);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.FORBIDDEN.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void listUserRoles_withValidCompanyId_shouldReturnRoles() {
        // Given
        int companyId = 1000;
        InttraPrincipal principal = createPrincipal(INTTRA_COMPANY_ID, "12345", "NETWORK_ADMIN");
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        List<UserRole> expectedRoles = Arrays.asList(
                UserRole.builder().role("ADMIN").build(),
                UserRole.builder().role("USER").build()
        );
        when(userService.listUserRolesByCompany(any(), eq(companyId))).thenReturn(expectedRoles);

        // When
        List<UserRole> result = userResource.listUserRoles(securityContext, companyId);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(userService, times(1)).listUserRolesByCompany(any(), eq(companyId));
    }

    @Test
    public void listUserRoles_withNullCompanyId_shouldThrowBadRequest() {
        // Given
        InttraPrincipal principal = createPrincipal(INTTRA_COMPANY_ID, "12345", "NETWORK_ADMIN");
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        // When/Then
        try {
            userResource.listUserRoles(securityContext, null);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void listUserRoles_withZeroCompanyId_shouldThrowBadRequest() {
        // Given
        InttraPrincipal principal = createPrincipal(INTTRA_COMPANY_ID, "12345", "NETWORK_ADMIN");
        when(securityContext.getUserPrincipal()).thenReturn(principal);

        // When/Then
        try {
            userResource.listUserRoles(securityContext, 0);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void validateLogin_withValidLogin_shouldNotThrow() {
        // Given
        String loginName = "newuser@example.com";
        when(userService.validateEmailAddress(loginName)).thenReturn(true);
        when(userService.checkLoginExists(loginName)).thenReturn(false);

        // When
        userResource.validateLogin(loginName);
        
        // Then
        verify(userService).validateEmailAddress(loginName);
        verify(userService).checkLoginExists(loginName);
    }

    @Test
    public void validateEmailForRegistration_withValidEmail_shouldReturnResponse() {
        // Given
        String emailAddress = "test@example.com";
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        ValidateEmailAddressResponse expectedResponse = ValidateEmailAddressResponse.builder()
                .isValid(true)
                .build();
        when(userService.validateEmailAddressForRegistration(emailAddress)).thenReturn(expectedResponse);

        // When
        ValidateEmailAddressResponse result = userResource.validateEmailForRegistration(emailAddress);

        // Then
        assertNotNull(result);
        assertTrue(result.isValid());
        verify(userService, times(1)).validateEmailAddressForRegistration(emailAddress);
    }

    @Test
    public void validateEmailForRegistration_withInvalidEmail_shouldReturnInvalidResponse() {
        // Given
        String emailAddress = "invalid-email";
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        ValidateEmailAddressResponse expectedResponse = ValidateEmailAddressResponse.builder()
                .isValid(false)
                .errorText("Invalid email format")
                .build();
        when(userService.validateEmailAddressForRegistration(emailAddress)).thenReturn(expectedResponse);

        // When
        ValidateEmailAddressResponse result = userResource.validateEmailForRegistration(emailAddress);

        // Then
        assertNotNull(result);
        assertTrue(!result.isValid());
        verify(userService, times(1)).validateEmailAddressForRegistration(emailAddress);
    }

    @Test
    public void deleteUser_withValidInttraAdmin_shouldSucceed() {
        // Given
        InttraPrincipal principal = createPrincipal(INTTRA_COMPANY_ID, "12345", "USER_MGMT_ADMIN");
        User targetUser = User.builder().userId(USER_ID).companyId(INTTRA_COMPANY_ID).legacyUser(false).build();
        
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(userService.getUserById(USER_ID)).thenReturn(targetUser);

        // When
        userResource.deleteUser(securityContext, USER_ID);

        // Then
        verify(userService).softDeleteUser(eq(USER_ID), eq("12345"));
    }

    @Test
    public void deleteUser_withE2ProxyEnabled_shouldThrowForbidden() {
        // Given
        InttraPrincipal principal = createPrincipal(INTTRA_COMPANY_ID, "12345", "USER_MGMT_ADMIN");
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);

        // When/Then
        try {
            userResource.deleteUser(securityContext, USER_ID);
            fail("Expected ForbiddenException");
        } catch (ForbiddenException e) {
            assertEquals("Access Denied", e.getMessage());
        }
        
        verify(userService, never()).softDeleteUser(anyInt(), anyString());
    }

    @Test
    public void removeUser_withValidInttraAdmin_shouldSucceed() {
        // Given
        InttraPrincipal principal = createPrincipal(INTTRA_COMPANY_ID, "12345", "USER_MGMT_ADMIN");
        User targetUser = User.builder().userId(USER_ID).companyId(NON_INTTRA_COMPANY_ID).legacyUser(false).build();
        
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(userService.getUserById(USER_ID)).thenReturn(targetUser);

        // When
        userResource.removeUser(securityContext, USER_ID);

        // Then
        verify(userService).deleteUser(USER_ID);
    }

    @Test
    public void removeUser_withE2ProxyEnabled_shouldThrowForbidden() {
        // Given
        InttraPrincipal principal = createPrincipal(INTTRA_COMPANY_ID, "12345", "USER_MGMT_ADMIN");
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);

        // When/Then
        try {
            userResource.removeUser(securityContext, USER_ID);
            fail("Expected ForbiddenException");
        } catch (ForbiddenException e) {
            assertEquals("Access Denied", e.getMessage());
        }
        
        verify(userService, never()).deleteUser(anyInt());
    }

    @Test
    public void unlockUser_withValidUser_shouldSucceed() {
        // Given
        InttraPrincipal principal = createPrincipal(INTTRA_COMPANY_ID, "12345", "NETWORK_ADMIN");
        User requestUser = User.builder().userId(USER_ID).loginName("locked@example.com").build();
        User targetUser = User.builder().userId(USER_ID).loginName("locked@example.com").companyId(INTTRA_COMPANY_ID).legacyUser(false).build();
        
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(userService.getUserByLogin("locked@example.com")).thenReturn(targetUser);

        // When
        userResource.unlockUser(securityContext, requestUser);

        // Then
        verify(userService).unlockUser("locked@example.com");
    }

    @Test
    public void unlockUser_withE2ProxyEnabled_shouldThrowForbidden() {
        // Given
        InttraPrincipal principal = createPrincipal(INTTRA_COMPANY_ID, "12345", "NETWORK_ADMIN");
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        User user = User.builder().userId(USER_ID).companyId(1000).build();

        // When/Then
        try {
            userResource.unlockUser(securityContext, user);
            fail("Expected ForbiddenException");
        } catch (ForbiddenException e) {
            assertEquals("Access Denied", e.getMessage());
        }
    }

    @Test
    public void suspendUser_withValidUser_shouldSucceed() {
        // Given
        InttraPrincipal principal = createPrincipal(INTTRA_COMPANY_ID, "12345", "NETWORK_ADMIN");
        User requestUser = User.builder().userId(USER_ID).build();
        User targetUser = User.builder().userId(USER_ID).companyId(INTTRA_COMPANY_ID).legacyUser(false).build();
        
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(userService.getUserById(USER_ID)).thenReturn(targetUser);

        // When
        userResource.suspendUser(securityContext, requestUser);

        // Then
        verify(userService).suspendUser(USER_ID);
        verify(userService).updateAuditForSuspendOrUnsuspend(targetUser, "12345");
    }

    @Test
    public void suspendUser_withE2ProxyEnabled_shouldThrowForbidden() {
        // Given
        InttraPrincipal principal = createPrincipal(INTTRA_COMPANY_ID, "12345", "NETWORK_ADMIN");
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        User user = User.builder().userId(USER_ID).companyId(1000).build();

        // When/Then
        try {
            userResource.suspendUser(securityContext, user);
            fail("Expected ForbiddenException");
        } catch (ForbiddenException e) {
            assertEquals("Access Denied", e.getMessage());
        }
    }

    @Test
    public void unsuspendUser_withValidUser_shouldSucceed() {
        // Given
        InttraPrincipal principal = createPrincipal(INTTRA_COMPANY_ID, "12345", "NETWORK_ADMIN");
        User requestUser = User.builder().userId(USER_ID).build();
        User targetUser = User.builder().userId(USER_ID).companyId(INTTRA_COMPANY_ID).legacyUser(false).userStatus("SUSPENDED").build();
        
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(userService.getUserById(USER_ID)).thenReturn(targetUser);

        // When
        userResource.unsuspendUser(securityContext, requestUser);

        // Then
        verify(userService).unsuspendUser(USER_ID);
        verify(userService).updateAuditForSuspendOrUnsuspend(targetUser, "12345");
    }

    @Test
    public void undeleteUser_withValidUser_shouldSucceed() {
        // Given
        InttraPrincipal principal = createPrincipal(INTTRA_COMPANY_ID, "12345", "NETWORK_ADMIN");
        User requestUser = User.builder().userId(USER_ID).build();
        User targetUser = User.builder().userId(USER_ID).companyId(INTTRA_COMPANY_ID).legacyUser(false).userStatus("DELETED").build();
        User undeletedUser = User.builder().userId(USER_ID).legacyUser(false).idpProvider("INTTRA").build();
        
        when(securityContext.getUserPrincipal()).thenReturn(principal);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(userService.getUserById(USER_ID)).thenReturn(targetUser);
        when(userService.undeleteUser(USER_ID)).thenReturn(undeletedUser);

        // When
        userResource.undeleteUser(securityContext, requestUser);

        // Then
        verify(userService).undeleteUser(USER_ID);
        verify(userService).checkOFACHit(undeletedUser, "12345");
        verify(userService).sendActivationEmail(undeletedUser, false);
    }

    @Test
    public void mergeUser_withE2ProxyEnabled_shouldThrowForbidden() {
        // Given
        User loggedInUser = User.builder().userId(USER_ID).legacyUser(false).build();
        MergeUserRequest request = MergeUserRequest.builder()
                .legacyLoginName("legacy@example.com")
                .legacyPassword("password123")
                .build();
        
        when(securityContext.getUserPrincipal()).thenReturn(loggedInUser);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);

        // When/Then
        try {
            userResource.mergeUser(securityContext, request);
            fail("Expected ForbiddenException");
        } catch (ForbiddenException e) {
            assertEquals("Access Denied", e.getMessage());
        }
        
        verify(ptuiUserService, never()).mergeUser(any(), anyInt());
    }

    @Test
    public void mergeUser_withNullRequest_shouldThrowBadRequest() {
        // Given
        User loggedInUser = User.builder().userId(USER_ID).legacyUser(false).build();
        
        when(securityContext.getUserPrincipal()).thenReturn(loggedInUser);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);

        // When/Then
        try {
            userResource.mergeUser(securityContext, null);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void mergeUser_withEmptyLegacyLoginName_shouldThrowBadRequest() {
        // Given
        User loggedInUser = User.builder().userId(USER_ID).legacyUser(false).build();
        MergeUserRequest request = MergeUserRequest.builder()
                .legacyLoginName("")
                .legacyPassword("password123")
                .build();
        
        when(securityContext.getUserPrincipal()).thenReturn(loggedInUser);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);

        // When/Then
        try {
            userResource.mergeUser(securityContext, request);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void mergeUser_withEmptyLegacyPassword_shouldThrowBadRequest() {
        // Given
        User loggedInUser = User.builder().userId(USER_ID).legacyUser(false).build();
        MergeUserRequest request = MergeUserRequest.builder()
                .legacyLoginName("legacy@example.com")
                .legacyPassword("")
                .build();
        
        when(securityContext.getUserPrincipal()).thenReturn(loggedInUser);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);

        // When/Then
        try {
            userResource.mergeUser(securityContext, request);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void mergeUser_withLegacyLoggedInUser_shouldThrowBadRequest() {
        // Given
        User loggedInUser = User.builder().userId(USER_ID).legacyUser(true).build();
        MergeUserRequest request = MergeUserRequest.builder()
                .legacyLoginName("legacy@example.com")
                .legacyPassword("password123")
                .build();
        
        when(securityContext.getUserPrincipal()).thenReturn(loggedInUser);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);

        // When/Then
        try {
            userResource.mergeUser(securityContext, request);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void mergeUser_withInvalidLoginCredentials_shouldThrowBadRequest() {
        // Given
        User loggedInUser = User.builder().userId(USER_ID).legacyUser(false).build();
        MergeUserRequest request = MergeUserRequest.builder()
                .legacyLoginName("legacy@example.com")
                .legacyPassword("wrongpassword")
                .build();
        
        when(securityContext.getUserPrincipal()).thenReturn(loggedInUser);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(ptuiUserService.validateLogin("legacy@example.com", "wrongpassword"))
                .thenThrow(new WebApplicationException(Response.Status.UNAUTHORIZED));

        // When/Then
        try {
            userResource.mergeUser(securityContext, request);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
            assertEquals("Invalid Login Credentials", e.getMessage());
        }
    }

    @Test
    public void mergeUser_withOtherValidationException_shouldRethrow() {
        // Given
        User loggedInUser = User.builder().userId(USER_ID).legacyUser(false).build();
        MergeUserRequest request = MergeUserRequest.builder()
                .legacyLoginName("legacy@example.com")
                .legacyPassword("password123")
                .build();
        
        when(securityContext.getUserPrincipal()).thenReturn(loggedInUser);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(ptuiUserService.validateLogin("legacy@example.com", "password123"))
                .thenThrow(new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR));

        // When/Then
        try {
            userResource.mergeUser(securityContext, request);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void mergeUser_withNonLegacyUserToMerge_shouldThrowBadRequest() {
        // Given
        User loggedInUser = User.builder().userId(USER_ID).legacyUser(false).build();
        User legacyUser = User.builder().userId(200).legacyUser(false).build();
        MergeUserRequest request = MergeUserRequest.builder()
                .legacyLoginName("legacy@example.com")
                .legacyPassword("password123")
                .build();
        
        when(securityContext.getUserPrincipal()).thenReturn(loggedInUser);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(ptuiUserService.validateLogin("legacy@example.com", "password123")).thenReturn(legacyUser);

        // When/Then
        try {
            userResource.mergeUser(securityContext, request);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void mergeUser_withAlreadyMigratedUser_shouldThrowBadRequest() {
        // Given
        User loggedInUser = User.builder().userId(USER_ID).legacyUser(false).build();
        User legacyUser = User.builder().userId(200).legacyUser(true).migrated(true).build();
        MergeUserRequest request = MergeUserRequest.builder()
                .legacyLoginName("legacy@example.com")
                .legacyPassword("password123")
                .build();
        
        when(securityContext.getUserPrincipal()).thenReturn(loggedInUser);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(ptuiUserService.validateLogin("legacy@example.com", "password123")).thenReturn(legacyUser);

        // When/Then
        try {
            userResource.mergeUser(securityContext, request);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void mergeUser_withUnrelatedCompany_shouldThrowBadRequest() {
        // Given
        User loggedInUser = User.builder()
                .userId(USER_ID)
                .legacyUser(false)
                .networkParticipantId(100)
                .build();
        User legacyUser = User.builder()
                .userId(200)
                .legacyUser(true)
                .migrated(false)
                .networkParticipantId(200)
                .build();
        MergeUserRequest request = MergeUserRequest.builder()
                .legacyLoginName("legacy@example.com")
                .legacyPassword("password123")
                .skipValidation(false)
                .build();
        
        when(securityContext.getUserPrincipal()).thenReturn(loggedInUser);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(ptuiUserService.validateLogin("legacy@example.com", "password123")).thenReturn(legacyUser);
        when(persistenceLayer.validateRelatedCompany(100, 200)).thenReturn(false);

        // When/Then
        try {
            userResource.mergeUser(securityContext, request);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void mergeUser_withSkipValidation_shouldNotValidateCompany() {
        // Given
        User loggedInUser = User.builder()
                .userId(USER_ID)
                .legacyUser(false)
                .networkParticipantId(100)
                .build();
        User legacyUser = User.builder()
                .userId(200)
                .legacyUser(true)
                .migrated(false)
                .networkParticipantId(200)
                .companyId(2000)
                .build();
        User mergedUser = User.builder()
                .userId(USER_ID)
                .migrated(true)
                .build();
        MergeUserRequest request = MergeUserRequest.builder()
                .legacyLoginName("legacy@example.com")
                .legacyPassword("password123")
                .skipValidation(true)
                .build();
        
        when(securityContext.getUserPrincipal()).thenReturn(loggedInUser);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(ptuiUserService.validateLogin("legacy@example.com", "password123")).thenReturn(legacyUser);
        when(userService.getUserCompanies(USER_ID)).thenReturn(Collections.emptyList());
        when(ptuiUserService.mergeUser(loggedInUser, 200)).thenReturn(mergedUser);

        // When
        userResource.mergeUser(securityContext, request);

        // Then
        verify(persistenceLayer, never()).validateRelatedCompany(anyInt(), anyInt());
        verify(ptuiUserService).mergeUser(loggedInUser, 200);
        verify(userService).addUserCompany(USER_ID, 2000);
    }

    @Test
    public void mergeUser_withExistingUserCompanyAndExistingLegacyUser_shouldUnlinkAndMerge() {
        // Given
        User loggedInUser = User.builder()
                .userId(USER_ID)
                .legacyUser(false)
                .networkParticipantId(100)
                .build();
        User legacyUser = User.builder()
                .userId(200)
                .legacyUser(true)
                .migrated(false)
                .networkParticipantId(100)
                .companyId(2000)
                .build();
        User mergedUser = User.builder()
                .userId(USER_ID)
                .migrated(true)
                .build();
        UserCompany existingUserCompany = UserCompany.builder()
                .inttraCompanyId(2000)
                .legacyUserId(999)
                .build();
        MergeUserRequest request = MergeUserRequest.builder()
                .legacyLoginName("legacy@example.com")
                .legacyPassword("password123")
                .skipValidation(false)
                .build();
        
        when(securityContext.getUserPrincipal()).thenReturn(loggedInUser);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(ptuiUserService.validateLogin("legacy@example.com", "password123")).thenReturn(legacyUser);
        when(persistenceLayer.validateRelatedCompany(100, 100)).thenReturn(true);
        when(userService.getUserCompanies(USER_ID)).thenReturn(Arrays.asList(existingUserCompany));
        when(ptuiUserService.mergeUser(loggedInUser, 200)).thenReturn(mergedUser);

        // When
        userResource.mergeUser(securityContext, request);

        // Then
        verify(ptuiUserService).unlinkUser(999);
        verify(ptuiUserService).mergeUser(loggedInUser, 200);
        verify(userService, never()).addUserCompany(anyInt(), anyInt());
    }

    @Test
    public void mergeUser_withExistingUserCompanyButNoLegacyUser_shouldJustMerge() {
        // Given
        User loggedInUser = User.builder()
                .userId(USER_ID)
                .legacyUser(false)
                .networkParticipantId(100)
                .build();
        User legacyUser = User.builder()
                .userId(200)
                .legacyUser(true)
                .migrated(false)
                .networkParticipantId(100)
                .companyId(2000)
                .build();
        User mergedUser = User.builder()
                .userId(USER_ID)
                .migrated(true)
                .build();
        UserCompany existingUserCompany = UserCompany.builder()
                .inttraCompanyId(2000)
                .legacyUserId(0)
                .build();
        MergeUserRequest request = MergeUserRequest.builder()
                .legacyLoginName("legacy@example.com")
                .legacyPassword("password123")
                .skipValidation(false)
                .build();
        
        when(securityContext.getUserPrincipal()).thenReturn(loggedInUser);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(ptuiUserService.validateLogin("legacy@example.com", "password123")).thenReturn(legacyUser);
        when(persistenceLayer.validateRelatedCompany(100, 100)).thenReturn(true);
        when(userService.getUserCompanies(USER_ID)).thenReturn(Arrays.asList(existingUserCompany));
        when(ptuiUserService.mergeUser(loggedInUser, 200)).thenReturn(mergedUser);

        // When
        userResource.mergeUser(securityContext, request);

        // Then
        verify(ptuiUserService, never()).unlinkUser(anyInt());
        verify(ptuiUserService).mergeUser(loggedInUser, 200);
        verify(userService, never()).addUserCompany(anyInt(), anyInt());
    }

    @Test
    public void mergeUser_withoutExistingUserCompany_shouldMergeAndAddCompany() {
        // Given
        User loggedInUser = User.builder()
                .userId(USER_ID)
                .legacyUser(false)
                .networkParticipantId(100)
                .build();
        User legacyUser = User.builder()
                .userId(200)
                .legacyUser(true)
                .migrated(false)
                .networkParticipantId(100)
                .companyId(2000)
                .build();
        User mergedUser = User.builder()
                .userId(USER_ID)
                .migrated(true)
                .build();
        UserCompany differentCompany = UserCompany.builder()
                .inttraCompanyId(3000)
                .build();
        MergeUserRequest request = MergeUserRequest.builder()
                .legacyLoginName("legacy@example.com")
                .legacyPassword("password123")
                .skipValidation(false)
                .build();
        
        when(securityContext.getUserPrincipal()).thenReturn(loggedInUser);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(ptuiUserService.validateLogin("legacy@example.com", "password123")).thenReturn(legacyUser);
        when(persistenceLayer.validateRelatedCompany(100, 100)).thenReturn(true);
        when(userService.getUserCompanies(USER_ID)).thenReturn(Arrays.asList(differentCompany));
        when(ptuiUserService.mergeUser(loggedInUser, 200)).thenReturn(mergedUser);

        // When
        userResource.mergeUser(securityContext, request);

        // Then
        verify(ptuiUserService).mergeUser(loggedInUser, 200);
        verify(userService).addUserCompany(USER_ID, 2000);
    }

    @Test
    public void mergeUser_withNullMergedUser_shouldThrowExpectationFailed() {
        // Given
        User loggedInUser = User.builder()
                .userId(USER_ID)
                .legacyUser(false)
                .networkParticipantId(100)
                .build();
        User legacyUser = User.builder()
                .userId(200)
                .legacyUser(true)
                .migrated(false)
                .networkParticipantId(100)
                .companyId(2000)
                .build();
        MergeUserRequest request = MergeUserRequest.builder()
                .legacyLoginName("legacy@example.com")
                .legacyPassword("password123")
                .skipValidation(false)
                .build();
        
        when(securityContext.getUserPrincipal()).thenReturn(loggedInUser);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(ptuiUserService.validateLogin("legacy@example.com", "password123")).thenReturn(legacyUser);
        when(persistenceLayer.validateRelatedCompany(100, 100)).thenReturn(true);
        when(userService.getUserCompanies(USER_ID)).thenReturn(Collections.emptyList());
        when(ptuiUserService.mergeUser(loggedInUser, 200)).thenReturn(null);

        // When/Then
        try {
            userResource.mergeUser(securityContext, request);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.EXPECTATION_FAILED.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void mergeUser_withNotMigratedUser_shouldThrowExpectationFailed() {
        // Given
        User loggedInUser = User.builder()
                .userId(USER_ID)
                .legacyUser(false)
                .networkParticipantId(100)
                .build();
        User legacyUser = User.builder()
                .userId(200)
                .legacyUser(true)
                .migrated(false)
                .networkParticipantId(100)
                .companyId(2000)
                .build();
        User mergedUser = User.builder()
                .userId(USER_ID)
                .migrated(false)
                .build();
        MergeUserRequest request = MergeUserRequest.builder()
                .legacyLoginName("legacy@example.com")
                .legacyPassword("password123")
                .skipValidation(false)
                .build();
        
        when(securityContext.getUserPrincipal()).thenReturn(loggedInUser);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(ptuiUserService.validateLogin("legacy@example.com", "password123")).thenReturn(legacyUser);
        when(persistenceLayer.validateRelatedCompany(100, 100)).thenReturn(true);
        when(userService.getUserCompanies(USER_ID)).thenReturn(Collections.emptyList());
        when(ptuiUserService.mergeUser(loggedInUser, 200)).thenReturn(mergedUser);

        // When/Then
        try {
            userResource.mergeUser(securityContext, request);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.EXPECTATION_FAILED.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void mergeUser_successfulMerge_shouldLogInfo() {
        // Given
        User loggedInUser = User.builder()
                .userId(USER_ID)
                .legacyUser(false)
                .networkParticipantId(100)
                .build();
        User legacyUser = User.builder()
                .userId(200)
                .legacyUser(true)
                .migrated(false)
                .networkParticipantId(100)
                .companyId(2000)
                .build();
        User mergedUser = User.builder()
                .userId(USER_ID)
                .migrated(true)
                .build();
        MergeUserRequest request = MergeUserRequest.builder()
                .legacyLoginName("legacy@example.com")
                .legacyPassword("password123")
                .skipValidation(false)
                .build();
        
        when(securityContext.getUserPrincipal()).thenReturn(loggedInUser);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(ptuiUserService.validateLogin("legacy@example.com", "password123")).thenReturn(legacyUser);
        when(persistenceLayer.validateRelatedCompany(100, 100)).thenReturn(true);
        when(userService.getUserCompanies(USER_ID)).thenReturn(Collections.emptyList());
        when(ptuiUserService.mergeUser(loggedInUser, 200)).thenReturn(mergedUser);

        // When
        userResource.mergeUser(securityContext, request);

        // Then
        verify(ptuiUserService).mergeUser(loggedInUser, 200);
        verify(userService).addUserCompany(USER_ID, 2000);
    }

    // Test cases for activateUser method
    @Test(expected = ForbiddenException.class)
    public void testActivateUser_E2ProxyEnabled_ThrowsForbiddenException() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setToken("test-token");

        // When
        userResource.activateUser(request);

        // Then - ForbiddenException is thrown
    }

    @Test
    public void testActivateUser_NullToken_ReturnsBadRequest() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setToken(null);

        // When
        try {
            userResource.activateUser(request);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            // Then
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void testActivateUser_EmptyToken_ReturnsBadRequest() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setToken("");

        // When
        try {
            userResource.activateUser(request);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            // Then
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void testActivateUser_NonOneTimeUseToken_ReturnsUnauthorized() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        Token token = Token.builder()
                .userId(USER_ID)
                .tokenExpiryType(Token.FIXED_TIMEOUT)
                .accessToken("test-token")
                .build();
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setToken("test-token");
        
        when(tokenService.validateToken("test-token")).thenReturn(token);

        // When
        try {
            userResource.activateUser(request);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            // Then
            assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void testActivateUser_LegacyUserWithEmptyPassword_ReturnsBadRequest() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        Token token = Token.builder()
                .userId(USER_ID)
                .tokenExpiryType(Token.ONE_TIME_USE)
                .accessToken("test-token")
                .build();
        User legacyUser = User.builder()
                .userId(USER_ID)
                .legacyUser(true)
                .loginName("test@example.com")
                .build();
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setToken("test-token");
        request.setNewPassword("");
        
        when(tokenService.validateToken("test-token")).thenReturn(token);
        when(persistenceLayer.getUserById(USER_ID)).thenReturn(legacyUser);

        // When
        try {
            userResource.activateUser(request);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            // Then
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void testActivateUser_NonLegacyUserWithEmptyPassword_UnlocksUserAndSendsMigrationEmail() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        Token token = Token.builder()
                .userId(USER_ID)
                .tokenExpiryType(Token.ONE_TIME_USE)
                .accessToken("test-token")
                .build();
        User nonLegacyUser = User.builder()
                .userId(USER_ID)
                .legacyUser(false)
                .loginName("test@example.com")
                .build();
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setToken("test-token");
        request.setNewPassword("");
        
        when(tokenService.validateToken("test-token")).thenReturn(token);
        when(persistenceLayer.getUserById(USER_ID)).thenReturn(nonLegacyUser);

        // When
        userResource.activateUser(request);

        // Then
        verify(userService).unlockUser("test@example.com");
        verify(userService).sendMigrationConfirmationEmail(nonLegacyUser);
        verify(tokenService).invalidateToken("test-token");
    }

    @Test
    public void testActivateUser_LegacyUserWithPassword_SetsPasswordAndSendsEmail() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        Token token = Token.builder()
                .userId(USER_ID)
                .tokenExpiryType(Token.ONE_TIME_USE)
                .accessToken("test-token")
                .build();
        User legacyUser = User.builder()
                .userId(USER_ID)
                .legacyUser(true)
                .loginName("test@example.com")
                .build();
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setToken("test-token");
        request.setNewPassword("NewPassword123!");
        request.setLoginName("test@example.com");
        
        when(tokenService.validateToken("test-token")).thenReturn(token);
        when(persistenceLayer.getUserById(USER_ID)).thenReturn(legacyUser);

        // When
        userResource.activateUser(request);

        // Then
        verify(ptuiUserService).setPassword(request);
        verify(ptuiUserService).unlockUser("test@example.com");
        verify(userService).sendChangePwdConfEmail(legacyUser);
        verify(tokenService).invalidateToken("test-token");
    }

    @Test
    public void testActivateUser_NonLegacyUserWithPassword_ActivatesUserAndSendsEmail() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        Token token = Token.builder()
                .userId(USER_ID)
                .tokenExpiryType(Token.ONE_TIME_USE)
                .accessToken("test-token")
                .build();
        User nonLegacyUser = User.builder()
                .userId(USER_ID)
                .legacyUser(false)
                .loginName("test@example.com")
                .build();
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setToken("test-token");
        request.setNewPassword("NewPassword123!");
        request.setLoginName("test@example.com");
        
        when(tokenService.validateToken("test-token")).thenReturn(token);
        when(persistenceLayer.getUserById(USER_ID)).thenReturn(nonLegacyUser);

        // When
        userResource.activateUser(request);

        // Then
        verify(userService).activateUser(request);
        verify(userService).sendChangePwdConfEmail(nonLegacyUser);
        verify(tokenService).invalidateToken("test-token");
    }

    // Test cases for resendActivationEmail method
    @Test(expected = ForbiddenException.class)
    public void testResendActivationEmail_E2ProxyEnabled_ThrowsForbiddenException() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setLoginName("test@example.com");

        // When
        userResource.resendActivationEmail(request);

        // Then - ForbiddenException is thrown
    }

    @Test
    public void testResendActivationEmail_NullRequest_ReturnsBadRequest() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);

        // When
        try {
            userResource.resendActivationEmail(null);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            // Then
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void testResendActivationEmail_EmptyLoginName_ReturnsBadRequest() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setLoginName("");

        // When
        try {
            userResource.resendActivationEmail(request);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            // Then
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void testResendActivationEmail_NullLoginName_ReturnsBadRequest() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setLoginName(null);

        // When
        try {
            userResource.resendActivationEmail(request);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            // Then
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void testResendActivationEmail_UserNotStaged_ReturnsBadRequest() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        User activeUser = User.builder()
                .userId(USER_ID)
                .loginName("test@example.com")
                .userStatus("ACTIVE")
                .build();
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setLoginName("test@example.com");
        
        when(userService.getUserByLogin("test@example.com")).thenReturn(activeUser);

        // When
        try {
            userResource.resendActivationEmail(request);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            // Then
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void testResendActivationEmail_UserStatusNull_ReturnsBadRequest() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        User user = User.builder()
                .userId(USER_ID)
                .loginName("test@example.com")
                .userStatus(null)
                .build();
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setLoginName("test@example.com");
        
        when(userService.getUserByLogin("test@example.com")).thenReturn(user);

        // When
        try {
            userResource.resendActivationEmail(request);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            // Then
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }


    @Test
    public void testResendActivationEmail_NonMigratedUserStaged_SendsActivationEmail() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        User newUser = User.builder()
                .userId(USER_ID)
                .loginName("test@example.com")
                .userStatus("STAGED")
                .userType("NEW_USER")
                .build();
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setLoginName("test@example.com");
        
        when(userService.getUserByLogin("test@example.com")).thenReturn(newUser);

        // When
        userResource.resendActivationEmail(request);

        // Then
        verify(userService).sendActivationEmail(newUser, true);
        verify(userService, never()).sendMigrationEmail(any(User.class), eq(true));
    }

    @Test
    public void testResendActivationEmail_StagedUserNullType_SendsActivationEmail() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        User stagedUser = User.builder()
                .userId(USER_ID)
                .loginName("test@example.com")
                .userStatus("STAGED")
                .userType(null)
                .build();
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setLoginName("test@example.com");
        
        when(userService.getUserByLogin("test@example.com")).thenReturn(stagedUser);

        // When
        userResource.resendActivationEmail(request);

        // Then
        verify(userService).sendActivationEmail(stagedUser, true);
        verify(userService, never()).sendMigrationEmail(any(User.class), eq(true));
    }

    // Test cases for resendMigrationEmail method
    @Test(expected = ForbiddenException.class)
    public void testResendMigrationEmail_E2ProxyEnabled_ThrowsForbiddenException() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        MigrateUserRequest request = new MigrateUserRequest();
        request.setLoginName("test@example.com");

        // When
        userResource.resendMigrationEmail(request);

        // Then - ForbiddenException is thrown
    }

    @Test
    public void testResendMigrationEmail_NullRequest_ReturnsBadRequest() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);

        // When
        try {
            userResource.resendMigrationEmail(null);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            // Then
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void testResendMigrationEmail_EmptyLoginName_ReturnsBadRequest() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        MigrateUserRequest request = new MigrateUserRequest();
        request.setLoginName("");

        // When
        try {
            userResource.resendMigrationEmail(request);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            // Then
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void testResendMigrationEmail_NullLoginName_ReturnsBadRequest() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        MigrateUserRequest request = new MigrateUserRequest();
        request.setLoginName(null);

        // When
        try {
            userResource.resendMigrationEmail(request);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            // Then
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void testResendMigrationEmail_UserNotStaged_ReturnsBadRequest() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        User activeUser = User.builder()
                .userId(USER_ID)
                .loginName("test@example.com")
                .userStatus("ACTIVE")
                .build();
        MigrateUserRequest request = new MigrateUserRequest();
        request.setLoginName("test@example.com");
        
        when(userService.getUserByLogin("test@example.com")).thenReturn(activeUser);

        // When
        try {
            userResource.resendMigrationEmail(request);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            // Then
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void testResendMigrationEmail_UserStatusNull_ReturnsBadRequest() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        User user = User.builder()
                .userId(USER_ID)
                .loginName("test@example.com")
                .userStatus(null)
                .build();
        MigrateUserRequest request = new MigrateUserRequest();
        request.setLoginName("test@example.com");
        
        when(userService.getUserByLogin("test@example.com")).thenReturn(user);

        // When
        try {
            userResource.resendMigrationEmail(request);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            // Then
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void testResendMigrationEmail_StagedUser_SendsMigrationEmail() {
        // Given
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        User stagedUser = User.builder()
                .userId(USER_ID)
                .loginName("test@example.com")
                .userStatus("STAGED")
                .build();
        MigrateUserRequest request = new MigrateUserRequest();
        request.setLoginName("test@example.com");
        
        when(userService.getUserByLogin("test@example.com")).thenReturn(stagedUser);

        // When
        userResource.resendMigrationEmail(request);

        // Then
        verify(userService).sendMigrationEmail(stagedUser, true);
    }

    // Helper methods
    private InttraPrincipal createPrincipal(int companyId, String userId, String... roles) {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setCompanyId(companyId);
        principal.setId(userId);
        Set<String> roleSet = new HashSet<>(Arrays.asList(roles));
        principal.setRoles(roleSet);
        return principal;
    }
}
