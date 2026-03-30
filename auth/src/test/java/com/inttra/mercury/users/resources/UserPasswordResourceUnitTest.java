package com.inttra.mercury.users.resources;

import com.inttra.mercury.auth.model.AuthRequest;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.PasswordValidation;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.SecurityResources;
import com.inttra.mercury.storedconfiguration.service.UIConfigurationService;
import com.inttra.mercury.users.model.ChangePasswordRequest;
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

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.Silent.class)
public class UserPasswordResourceUnitTest {

    @Mock
    private UserService userService;

    @Mock
    private TokenService tokenService;

    @Mock
    private EmailSender emailSender;

    @Mock
    private PTUIUserService ptuiUserService;

    @Mock
    private UIConfigurationService uiConfigurationService;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private ApplicationConfiguration applicationConfiguration;

    @Mock
    private SecurityResources securityResources;

    private UserPasswordResource resource;

    private User testUser;
    private InttraPrincipal inttraPrincipal;
    private Token testToken;

    @Before
    public void setUp() {
        // Mock ApplicationConfiguration and its nested objects
        when(applicationConfiguration.getSecurityResources()).thenReturn(securityResources);
        when(securityResources.getResetPasswordUri()).thenReturn("http://test.com/reset");
        when(securityResources.getResetPasswordLinkExpiryDays()).thenReturn("7");
        when(securityResources.getUserMgmtCommEmailAddress()).thenReturn("admin@test.com");
        when(securityResources.getLandingPage()).thenReturn("http://test.com/landing");

        // Initialize resource with mocked dependencies
        resource = new UserPasswordResource(
                applicationConfiguration,
                userService,
                tokenService,
                emailSender,
                ptuiUserService,
                uiConfigurationService
        );

        testUser = new User();
        testUser.setUserId(12345);
        testUser.setLoginName("testuser");
        testUser.setFirstName("Test");
        testUser.setSurName("User");
        testUser.setEmailAddress("test@example.com");
        testUser.setUserStatus("ACTIVE");
        testUser.setLegacyUser(false);
        testUser.setPreferredLanguage("en");

        inttraPrincipal = new InttraPrincipal();
        inttraPrincipal.setId("999");
        inttraPrincipal.setCompanyId(1000);

        testToken = Token.builder()
                .accessToken("test-token")
                .userId(12345)
                .tokenExpiryType("OneTimeUse")
                .build();

        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(securityContext.getUserPrincipal()).thenReturn(inttraPrincipal);
    }

    // ==================== POST /reset Tests ====================

    @Test(expected = ForbiddenException.class)
    public void testResetPassword_E2ProxyEnabled_ThrowsForbidden() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        User userReq = new User();
        userReq.setLoginName("testuser");

        resource.resetPassword(null, userReq);
    }

    @Test(expected = WebApplicationException.class)
    public void testResetPassword_NullLoginName_ThrowsBadRequest() {
        User userReq = new User();
        userReq.setLoginName(null);

        resource.resetPassword(null, userReq);
    }

    @Test
    public void testResetPassword_ActiveUser_Success() {
        User userReq = new User();
        userReq.setLoginName("testuser");

        when(userService.getUserByLogin("testuser")).thenReturn(testUser);
        when(tokenService.generateOneTimeToken(eq(testUser), anyInt())).thenReturn(testToken);

        resource.resetPassword(null, userReq);

        verify(tokenService).invalidateActiveOTTForUser(12345);
        verify(tokenService).generateOneTimeToken(eq(testUser), anyInt());
        verify(emailSender).sendResetPwdEmail(anyString(), anyString(), anyString(), 
                anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    public void testResetPassword_LockedOutUser_Success() {
        testUser.setUserStatus("LOCKED_OUT");
        User userReq = new User();
        userReq.setLoginName("testuser");

        when(userService.getUserByLogin("testuser")).thenReturn(testUser);
        when(tokenService.generateOneTimeToken(eq(testUser), anyInt())).thenReturn(testToken);

        resource.resetPassword(null, userReq);

        verify(tokenService).generateOneTimeToken(eq(testUser), anyInt());
        verify(emailSender).sendResetPwdEmail(anyString(), anyString(), anyString(), 
                anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    public void testResetPassword_InactiveUser_NoOpSuccess() {
        testUser.setUserStatus("SUSPENDED");
        User userReq = new User();
        userReq.setLoginName("testuser");

        when(userService.getUserByLogin("testuser")).thenReturn(testUser);

        resource.resetPassword(null, userReq);

        verify(tokenService, never()).invalidateActiveOTTForUser(anyInt());
        verify(tokenService, never()).generateOneTimeToken(any(User.class), anyInt());
        verify(emailSender, never()).sendResetPwdEmail(anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    public void testResetPassword_UnknownUser_NoOpSuccess() {
        User userReq = new User();
        userReq.setLoginName("unknown-user");

        when(userService.getUserByLogin("unknown-user"))
                .thenThrow(new WebApplicationException(Response.Status.NOT_FOUND));

        resource.resetPassword(null, userReq);

        verify(tokenService, never()).invalidateActiveOTTForUser(anyInt());
        verify(tokenService, never()).generateOneTimeToken(any(User.class), anyInt());
        verify(emailSender, never()).sendResetPwdEmail(anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    public void testResetPassword_UserLookupWebAppExceptionNoFoundStatus_NoOpSuccess() {
        User userReq = new User();
        userReq.setLoginName("testuser");

        when(userService.getUserByLogin("testuser"))
                .thenThrow(new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR));

        resource.resetPassword(null, userReq);

        verify(tokenService, never()).invalidateActiveOTTForUser(anyInt());
        verify(tokenService, never()).generateOneTimeToken(any(User.class), anyInt());
        verify(emailSender, never()).sendResetPwdEmail(anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    public void testResetPassword_UserLookupWebAppExceptionNullResponse_NoOpSuccess() {
        User userReq = new User();
        userReq.setLoginName("testuser");

        WebApplicationException wae = mock(WebApplicationException.class);
        when(wae.getResponse()).thenReturn(null);
        when(userService.getUserByLogin("testuser")).thenThrow(wae);

        resource.resetPassword(null, userReq);

        verify(tokenService, never()).invalidateActiveOTTForUser(anyInt());
        verify(tokenService, never()).generateOneTimeToken(any(User.class), anyInt());
        verify(emailSender, never()).sendResetPwdEmail(anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    public void testResetPassword_UserLookupRuntimeException_NoOpSuccess() {
        User userReq = new User();
        userReq.setLoginName("testuser");

        when(userService.getUserByLogin("testuser"))
                .thenThrow(new RuntimeException("lookup failure"));

        resource.resetPassword(null, userReq);

        verify(tokenService, never()).invalidateActiveOTTForUser(anyInt());
        verify(tokenService, never()).generateOneTimeToken(any(User.class), anyInt());
        verify(emailSender, never()).sendResetPwdEmail(anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    public void testResetPassword_TokenFlowException_NoOpSuccess() {
        User userReq = new User();
        userReq.setLoginName("testuser");

        when(userService.getUserByLogin("testuser")).thenReturn(testUser);
        doThrow(new RuntimeException("token failure"))
                .when(tokenService).invalidateActiveOTTForUser(12345);

        resource.resetPassword(null, userReq);

        verify(tokenService).invalidateActiveOTTForUser(12345);
        verify(tokenService, never()).generateOneTimeToken(any(User.class), anyInt());
        verify(emailSender, never()).sendResetPwdEmail(anyString(), anyString(), anyString(),
                anyString(), anyString(), anyString(), anyString(), anyString());
    }

    // ==================== POST /change Tests ====================

    @Test(expected = ForbiddenException.class)
    public void testChangePassword_E2ProxyEnabled_ThrowsForbidden() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        ChangePasswordRequest request = new ChangePasswordRequest();

        resource.changePassword(request);
    }

    @Test(expected = WebApplicationException.class)
    public void testChangePassword_NoTokenOrOldPassword_ThrowsBadRequest() {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setOldPassword(null);
        request.setToken(null);
        request.setNewPassword("NewPass123!");

        resource.changePassword(request);
    }

    @Test
    public void testChangePassword_WithToken_CloudUser_Success() {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setToken("test-token");
        request.setNewPassword("NewPass123!");

        when(tokenService.validateToken("test-token")).thenReturn(testToken);
        when(userService.getUserById(12345)).thenReturn(testUser);
        when(userService.validatePassword(anyString(), any(User.class)))
                .thenReturn(Arrays.asList(PasswordValidation.builder().validationStatus(true).build()));

        resource.changePassword(request);

        verify(userService).setPassword(request);
        verify(tokenService).invalidateToken("test-token");
        verify(emailSender).sendChangePwdConfirmationEmail(anyString(), anyString(), 
                anyString(), anyString(), anyString(), anyString());
    }

    @Test
    public void testChangePassword_WithToken_LegacyUser_Success() {
        testUser.setLegacyUser(true);
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setToken("test-token");
        request.setNewPassword("NewPass123!");

        when(tokenService.validateToken("test-token")).thenReturn(testToken);
        when(userService.getUserById(12345)).thenReturn(testUser);
        when(userService.validatePassword(anyString(), any(User.class)))
                .thenReturn(Arrays.asList(PasswordValidation.builder().validationStatus(true).build()));

        resource.changePassword(request);

        verify(ptuiUserService).setPassword(request);
        verify(tokenService).invalidateToken("test-token");
    }

    @Test(expected = WebApplicationException.class)
    public void testChangePassword_InvalidTokenType_ThrowsUnauthorized() {
        testToken.setTokenExpiryType("Regular");
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setToken("test-token");
        request.setNewPassword("NewPass123!");

        when(tokenService.validateToken("test-token")).thenReturn(testToken);

        resource.changePassword(request);
    }

    @Test
    public void testChangePassword_WithOldPassword_CloudUser_Success() {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setLoginName("testuser");
        request.setOldPassword("OldPass123!");
        request.setNewPassword("NewPass123!");

        when(userService.getUserByLogin("testuser")).thenReturn(testUser);
        when(userService.validatePassword(anyString(), any(User.class)))
                .thenReturn(Arrays.asList(PasswordValidation.builder().validationStatus(true).build()));

        resource.changePassword(request);

        verify(userService).validateUserLogin("testuser", "OldPass123!");
        verify(userService).setPassword(request);
        verify(emailSender).sendChangePwdConfirmationEmail(anyString(), anyString(), 
                anyString(), anyString(), anyString(), anyString());
    }

    @Test
    public void testChangePassword_WithOldPassword_LegacyUser_Success() {
        testUser.setLegacyUser(true);
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setLoginName("testuser");
        request.setOldPassword("OldPass123!");
        request.setNewPassword("NewPass123!");

        when(userService.getUserByLogin("testuser")).thenReturn(testUser);
        when(userService.validatePassword(anyString(), any(User.class)))
                .thenReturn(Arrays.asList(PasswordValidation.builder().validationStatus(true).build()));

        resource.changePassword(request);

        verify(ptuiUserService).validateLogin("testuser", "OldPass123!");
        verify(ptuiUserService).setPassword(request);
    }

    // ==================== POST /set Tests ====================

    @Test(expected = ForbiddenException.class)
    public void testSetPassword_E2ProxyEnabled_ThrowsForbidden() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        ChangePasswordRequest request = new ChangePasswordRequest();

        resource.setPassword(securityContext, request);
    }

    @Test(expected = WebApplicationException.class)
    public void testSetPassword_NullLoginName_ThrowsBadRequest() {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setLoginName(null);
        request.setNewPassword("NewPass123!");

        resource.setPassword(securityContext, request);
    }

    @Test
    public void testSetPassword_LegacyUser_Success() {
        testUser.setLegacyUser(true);
        testUser.setCompanyId(1000);
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setLoginName("testuser");
        request.setNewPassword("NewPass123!");

        when(userService.getUserByLogin("testuser")).thenReturn(testUser);
        when(userService.validatePassword(anyString(), any(User.class)))
                .thenReturn(Arrays.asList(PasswordValidation.builder().validationStatus(true).build()));

        resource.setPassword(securityContext, request);

        verify(ptuiUserService).setPassword(request);
        verify(ptuiUserService).unlockUser("testuser");
    }

    @Test(expected = WebApplicationException.class)
    public void testSetPassword_CloudUser_ThrowsBadRequest() {
        testUser.setLegacyUser(false);
        testUser.setCompanyId(1000);
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setLoginName("testuser");
        request.setNewPassword("NewPass123!");

        when(userService.getUserByLogin("testuser")).thenReturn(testUser);
        when(userService.validatePassword(anyString(), any(User.class)))
                .thenReturn(Arrays.asList(PasswordValidation.builder().validationStatus(true).build()));

        resource.setPassword(securityContext, request);
    }

    @Test(expected = WebApplicationException.class)
    public void testSetPassword_DifferentCompany_ThrowsForbidden() {
        testUser.setLegacyUser(true);
        testUser.setCompanyId(2000);
        inttraPrincipal.setCompanyId(3000);
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setLoginName("testuser");
        request.setNewPassword("NewPass123!");

        when(userService.getUserByLogin("testuser")).thenReturn(testUser);
        when(userService.validatePassword(anyString(), any(User.class)))
                .thenReturn(Arrays.asList(PasswordValidation.builder().validationStatus(true).build()));

        resource.setPassword(securityContext, request);
    }

    // ==================== POST /validate Tests ====================

    @Test(expected = ForbiddenException.class)
    public void testValidatePassword_E2ProxyEnabled_ThrowsForbidden() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        AuthRequest request = new AuthRequest();

        resource.validatePassword(request);
    }

    @Test(expected = WebApplicationException.class)
    public void testValidatePassword_NullRequest_ThrowsBadRequest() {
        resource.validatePassword(null);
    }

    @Test
    public void testValidatePassword_Success() {
        AuthRequest request = new AuthRequest();
        request.setPassword("TestPass123!");

        List<PasswordValidation> validations = Arrays.asList(
                PasswordValidation.builder().validationStatus(true).build()
        );
        when(userService.validatePassword("TestPass123!", null)).thenReturn(validations);

        List<PasswordValidation> result = resource.validatePassword(request);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(userService).validatePassword("TestPass123!", null);
    }

    // ==================== POST /validate-reset Tests ====================

    @Test(expected = ForbiddenException.class)
    public void testValidatePasswordReset_E2ProxyEnabled_ThrowsForbidden() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        AuthRequest request = new AuthRequest();

        resource.validatePasswordReset(securityContext, request);
    }

    @Test(expected = WebApplicationException.class)
    public void testValidatePasswordReset_NullRequest_ThrowsBadRequest() {
        resource.validatePasswordReset(securityContext, null);
    }

    @Test
    public void testValidatePasswordReset_Success() {
        testUser.setId("12345");
        when(securityContext.getUserPrincipal()).thenReturn(testUser);

        AuthRequest request = new AuthRequest();
        request.setUsername("testuser");
        request.setPassword("TestPass123!");

        List<PasswordValidation> validations = Arrays.asList(
                PasswordValidation.builder().validationStatus(true).build()
        );
        when(userService.getUserByLogin("testuser")).thenReturn(testUser);
        when(userService.isLoggedInUserSameAsUserToManage(testUser, testUser)).thenReturn(true);
        when(userService.validatePassword("TestPass123!", testUser)).thenReturn(validations);

        List<PasswordValidation> result = resource.validatePasswordReset(securityContext, request);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test(expected = ForbiddenException.class)
    public void testValidatePasswordReset_DifferentUser_ThrowsForbidden() {
        testUser.setId("12345");
        User differentUser = new User();
        differentUser.setUserId(99999);
        when(securityContext.getUserPrincipal()).thenReturn(testUser);

        AuthRequest request = new AuthRequest();
        request.setUsername("differentuser");
        request.setPassword("TestPass123!");

        when(userService.getUserByLogin("differentuser")).thenReturn(differentUser);
        when(userService.isLoggedInUserSameAsUserToManage(testUser, differentUser)).thenReturn(false);

        resource.validatePasswordReset(securityContext, request);
    }

    // ==================== Validation Tests ====================

    @Test
    public void testConstants() {
        assertEquals("ACTIVE", UserPasswordResource.USER_STATUS_ACTIVE);
        assertEquals("OneTimeUse", UserPasswordResource.ONE_TIME_USE);
        assertEquals("ContainerAllocationManagement", UserPasswordResource.CFAST_ENTITLEMENT);
        assertEquals(1000, UserPasswordResource.INTTRA_COMPANY_ID);
        assertEquals("Access Denied", UserPasswordResource.E2_PROXY_ENABLED_MESSAGE);
    }
}
