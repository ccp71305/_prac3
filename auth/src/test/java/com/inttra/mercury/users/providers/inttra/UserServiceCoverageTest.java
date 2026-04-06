package com.inttra.mercury.users.providers.inttra;

import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.config.MailConfig;
import com.inttra.mercury.config.SecurityResources;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.rps.model.Action;
import com.inttra.mercury.rps.model.BusinessKey;
import com.inttra.mercury.rps.model.IntegrationMessageControl;
import com.inttra.mercury.rps.model.PartnerOut;
import com.inttra.mercury.rps.model.PartnerOutboundResponse;
import com.inttra.mercury.rps.model.RpsStatus;
import com.inttra.mercury.rps.service.RestrictedPartyScreeningService;
import com.inttra.mercury.security.CryptoLib;
import com.inttra.mercury.users.model.ChangePasswordRequest;
import com.inttra.mercury.users.model.GLVParticipantModule;
import com.inttra.mercury.users.model.InttraCurrentUser;
import com.inttra.mercury.users.model.OfacStatusType;
import com.inttra.mercury.users.model.UserCompany;
import com.inttra.mercury.users.model.UserOfacStatus;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.model.UserSearchRequest;
import com.inttra.mercury.users.persistence.InttraUserDao;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserMgmtService;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import com.inttra.mercury.users.service.AccuityValidationService;
import com.inttra.mercury.users.service.PasswordValidationService;
import com.inttra.mercury.utils.email.EmailSender;
import com.inttra.mercury.utils.email.EmailValidator;
import com.inttra.mercury.xlog.service.XlogService;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.apache.ibatis.exceptions.PersistenceException;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class UserServiceCoverageTest {

    private UserService userService;
    private UserDao userDao;
    private InttraUserDao inttraUserDao;
    private EmailValidator emailValidator;
    private PTUIUserService ptuiUserService;
    private PTUIUserMgmtService ptuiUserMgmtService;
    private EntitlementsService entitlementsService;
    private RestrictedPartyScreeningService rpsService;
    private AccuityValidationService accuityValidationService;
    private AuthServiceConfig applicationConfiguration;
    private DomainWhiteListService domainWhiteListService;
    private TokenService tokenService;
    private EmailSender emailSender;
    private PasswordValidationService passwordValidationService;
    private CryptoLib cryptoLib;
    private XlogService xlogService;

    @Before
    public void setUp() throws Exception {
        emailValidator = mock(EmailValidator.class);
        userDao = mock(UserDao.class);
        inttraUserDao = mock(InttraUserDao.class);
        ptuiUserService = mock(PTUIUserService.class);
        ptuiUserMgmtService = mock(PTUIUserMgmtService.class);
        entitlementsService = mock(EntitlementsService.class);
        rpsService = mock(RestrictedPartyScreeningService.class);
        domainWhiteListService = mock(DomainWhiteListService.class);
        accuityValidationService = mock(AccuityValidationService.class);
        tokenService = mock(TokenService.class);
        emailSender = mock(EmailSender.class);
        passwordValidationService = mock(PasswordValidationService.class);
        cryptoLib = mock(CryptoLib.class);
        xlogService = mock(XlogService.class);
        
        applicationConfiguration = mock(AuthServiceConfig.class);
        when(applicationConfiguration.getSecurityResources()).thenReturn(
            new SecurityResources("uri", "uri", "uri", "uri", "7", "uri", "7", "", ""));
        when(applicationConfiguration.getMailConfig()).thenReturn(
            MailConfig.builder().senderEmailAddress("test@inttra.com").build());
        when(applicationConfiguration.getOfacCheckType()).thenReturn("RPS");
        
        when(userDao.getGLVParticipant(anyInt())).thenReturn(GLVParticipantModule.builder().active(true).build());
        when(userDao.getEntityIdForLoginName(anyString())).thenReturn("TEST.IDP.COM");
        when(domainWhiteListService.isWhitelistedDomain(anyString(), anyInt())).thenReturn(true);
        
        userService = new UserService(applicationConfiguration, userDao,
                entitlementsService, ptuiUserService, ptuiUserMgmtService,
                tokenService, accuityValidationService, emailSender,
                emailValidator, passwordValidationService, cryptoLib, xlogService, 
                inttraUserDao, rpsService, domainWhiteListService);
    }

    @Test
    public void testSendMigrationEmail_NewToken() throws Exception {
        User user = User.builder()
                .userId(100)
                .firstName("John")
                .surName("Doe")
                .loginName("john@example.com")
                .emailAddress("john@example.com")
                .preferredLanguage("en")
                .build();
        
        Token token = Token.builder()
                .accessToken("test-token-123")
                .build();
        
        when(tokenService.generateOneTimeToken(eq(user), anyInt())).thenReturn(token);
        
        userService.sendMigrationEmail(user, false);
        
        verify(emailSender).sendUserMigrationEmail(
                eq("John"), eq("Doe"), eq("john@example.com"),
                eq("john@example.com"), anyString(), anyString(), anyString(), eq("en"));
    }

    @Test
    public void testSendMigrationEmail_ResendToken() throws Exception {
        User user = User.builder()
                .userId(100)
                .firstName("Jane")
                .surName("Smith")
                .loginName("jane@example.com")
                .emailAddress("jane@example.com")
                .preferredLanguage("fr")
                .build();
        
        Token existingToken = Token.builder()
                .accessToken("existing-token")
                .build();
        Token newToken = Token.builder()
                .accessToken("new-token")
                .build();
        
        when(tokenService.getActiveOneTimeTokensForUser(100)).thenReturn(Arrays.asList(existingToken));
        when(tokenService.generateOneTimeToken(eq(user), anyInt())).thenReturn(newToken);
        
        userService.sendMigrationEmail(user, true);
        
        verify(emailSender).sendUserMigrationEmail(
                eq("Jane"), eq("Smith"), eq("jane@example.com"),
                eq("jane@example.com"), anyString(), anyString(), anyString(), eq("fr"));
    }

    @Test
    public void testSendMigrationEmail_NoExistingToken() throws Exception {
        User user = User.builder()
                .userId(100)
                .firstName("Bob")
                .surName("Jones")
                .loginName("bob@example.com")
                .emailAddress("bob@example.com")
                .preferredLanguage("es")
                .build();
        
        Token newToken = Token.builder()
                .accessToken("new-token")
                .build();
        
        when(tokenService.getActiveOneTimeTokensForUser(100)).thenReturn(new ArrayList<>());
        when(tokenService.generateOneTimeToken(eq(user), anyInt())).thenReturn(newToken);
        
        userService.sendMigrationEmail(user, true);
        
        verify(emailSender).sendUserMigrationEmail(
                eq("Bob"), eq("Jones"), eq("bob@example.com"),
                eq("bob@example.com"), anyString(), anyString(), anyString(), eq("es"));
        verify(tokenService).generateOneTimeToken(eq(user), anyInt());
    }

    @Test
    public void testSendActivationEmail_InttraUser() throws Exception {
        User user = User.builder()
                .userId(100)
                .firstName("Alice")
                .surName("Brown")
                .loginName("alice@example.com")
                .emailAddress("alice@example.com")
                .preferredLanguage("de")
                .idpProvider("INTTRA")
                .build();
        
        Token token = Token.builder()
                .accessToken("activation-token")
                .build();
        
        when(tokenService.generateOneTimeToken(eq(user), anyInt())).thenReturn(token);
        
        userService.sendActivationEmail(user, false);
        
        verify(emailSender).sendUserActivationEmail(
                eq("Alice"), eq("Brown"), eq("alice@example.com"),
                eq("alice@example.com"), anyString(), anyString(), anyString(), eq("de"));
    }

    @Test
    public void testSendActivationEmail_SSOUser() throws Exception {
        User user = User.builder()
                .userId(100)
                .idpProvider("OKTA")
                .build();
        
        userService.sendActivationEmail(user, false);
        
        verify(emailSender, never()).sendUserActivationEmail(
                anyString(), anyString(), anyString(), anyString(), 
                anyString(), anyString(), anyString(), anyString());
    }

    @Test
    public void testValidateUserLogin_SuccessWithResetFailCounter() throws Exception {
        User user = User.builder()
                .userId(100)
                .loginName("john@example.com")
                .password("hashed-password")
                .userStatus("ACTIVE")
                .loginFailure(3)
                .companyId(200)
                .networkParticipantId(300)
                .build();
        
        when(userDao.getUserForLogin("john@example.com")).thenReturn(user);
        when(cryptoLib.verifyHash("password123", "hashed-password")).thenReturn(true);
        when(userDao.getUserCompanies(100)).thenReturn(Arrays.asList(
                UserCompany.builder().inttraCompanyId(200).networkParticipantId(300).preferred(true).build()));
        
        User result = userService.validateUserLogin("john@example.com", "password123");
        
        Assert.assertNotNull(result);
        verify(userDao).updateLastLoginDate(100);
        verify(userDao).resetLoginFailCounter(100);
    }

    @Test(expected = WebApplicationException.class)
    public void testValidateUserLogin_InvalidPassword() throws Exception {
        User user = User.builder()
                .userId(100)
                .loginName("john@example.com")
                .password("hashed-password")
                .userStatus("ACTIVE")
                .loginFailure(0)
                .build();
        
        when(userDao.getUserForLogin("john@example.com")).thenReturn(user);
        when(cryptoLib.verifyHash("wrong-password", "hashed-password")).thenReturn(false);
        
        userService.validateUserLogin("john@example.com", "wrong-password");
    }

    @Test(expected = WebApplicationException.class)
    public void testValidateUserLogin_InactiveUser() throws Exception {
        User user = User.builder()
                .userId(100)
                .loginName("john@example.com")
                .password("hashed-password")
                .userStatus("SUSPENDED")
                .loginFailure(0)
                .build();
        
        when(userDao.getUserForLogin("john@example.com")).thenReturn(user);
        
        userService.validateUserLogin("john@example.com", "password123");
    }

    @Test(expected = WebApplicationException.class)
    public void testValidateUserLogin_LockedUser() throws Exception {
        User user = User.builder()
                .userId(100)
                .loginName("john@example.com")
                .password("hashed-password")
                .userStatus("ACTIVE")
                .loginFailure(10)
                .build();
        
        when(userDao.getUserForLogin("john@example.com")).thenReturn(user);
        
        userService.validateUserLogin("john@example.com", "password123");
    }

    @Test(expected = WebApplicationException.class)
    public void testValidateUserLogin_NullUser() throws Exception {
        when(userDao.getUserForLogin("notfound@example.com")).thenReturn(null);
        
        userService.validateUserLogin("notfound@example.com", "password123");
    }

    @Test(expected = WebApplicationException.class)
    public void testValidateUserLogin_EmptyPassword() throws Exception {
        User user = User.builder()
                .userId(100)
                .loginName("john@example.com")
                .password("")
                .userStatus("ACTIVE")
                .loginFailure(0)
                .build();
        
        when(userDao.getUserForLogin("john@example.com")).thenReturn(user);
        
        userService.validateUserLogin("john@example.com", "password123");
    }

    @Test(expected = WebApplicationException.class)
    public void testValidateUserLogin_CryptoException() throws Exception {
        User user = User.builder()
                .userId(100)
                .loginName("john@example.com")
                .password("hashed-password")
                .userStatus("ACTIVE")
                .loginFailure(0)
                .build();
        
        when(userDao.getUserForLogin("john@example.com")).thenReturn(user);
        when(cryptoLib.verifyHash("password123", "hashed-password")).thenThrow(new RuntimeException("Crypto error"));
        
        userService.validateUserLogin("john@example.com", "password123");
    }

    @Test
    public void testUndeleteUser_SSOUser() {
        User user = User.builder()
                .userId(100)
                .userStatus("SUSPENDED")
                .idpProvider("OKTA")
                .build();
        
        when(userDao.getUserById(100)).thenReturn(user);
        when(userDao.activateUser(100)).thenReturn(user);
        
        User result = userService.undeleteUser(100);
        
        Assert.assertNotNull(result);
        verify(userDao).activateUser(100);
        verify(userDao, never()).undeleteUser(anyInt());
    }

    @Test
    public void testUndeleteUser_InttraUser() {
        User user = User.builder()
                .userId(100)
                .userStatus("SUSPENDED")
                .idpProvider("INTTRA")
                .build();
        
        when(userDao.getUserById(100)).thenReturn(user);
        when(userDao.undeleteUser(100)).thenReturn(user);
        
        User result = userService.undeleteUser(100);
        
        Assert.assertNotNull(result);
        verify(userDao).undeleteUser(100);
        verify(userDao, never()).activateUser(anyInt());
    }

    @Test(expected = WebApplicationException.class)
    public void testUndeleteUser_AlreadyActive() {
        User user = User.builder()
                .userId(100)
                .userStatus("ACTIVE")
                .build();
        
        when(userDao.getUserById(100)).thenReturn(user);
        
        userService.undeleteUser(100);
    }

    @Test(expected = WebApplicationException.class)
    public void testUndeleteUser_LockedOut() {
        User user = User.builder()
                .userId(100)
                .userStatus("LOCKED_OUT")
                .build();
        
        when(userDao.getUserById(100)).thenReturn(user);
        
        userService.undeleteUser(100);
    }

    @Test
    public void testSetPassword_Success() throws Exception {
        ChangePasswordRequest request = ChangePasswordRequest.builder()
                .newPassword("newPassword123")
                .loginName("test@example.com")
                .build();
        
        when(cryptoLib.hash("newPassword123")).thenReturn("hashed-new-password");
        
        userService.setPassword(request);
        
        verify(userDao).setPassword(request);
    }

    @Test(expected = WebApplicationException.class)
    public void testSetPassword_CryptoException() throws Exception {
        ChangePasswordRequest request = ChangePasswordRequest.builder()
                .newPassword("newPassword123")
                .build();
        
        when(cryptoLib.hash("newPassword123")).thenThrow(new RuntimeException("Crypto error"));
        
        userService.setPassword(request);
    }

    @Test
    public void testActivateUser_Success() throws Exception {
        ChangePasswordRequest request = ChangePasswordRequest.builder()
                .newPassword("newPassword123")
                .loginName("test@example.com")
                .build();
        
        when(cryptoLib.hash("newPassword123")).thenReturn("hashed-new-password");
        
        userService.activateUser(request);
        
        verify(userDao).setPasswordAndActivateUser(request);
    }

    @Test(expected = WebApplicationException.class)
    public void testActivateUser_CryptoException() throws Exception {
        ChangePasswordRequest request = ChangePasswordRequest.builder()
                .newPassword("newPassword123")
                .build();
        
        when(cryptoLib.hash("newPassword123")).thenThrow(new RuntimeException("Crypto error"));
        
        userService.activateUser(request);
    }

    @Test
    public void testSetPreferredLanguage_LegacyUser() {
        User user = User.builder()
                .userId(100)
                .preferredLanguage("fr")
                .legacyUser(true)
                .build();
        
        userService.setPreferredLanguage(user);
        
        // Async operation - just verify no exception thrown
        Assert.assertNotNull(user);
    }

    @Test
    public void testSetPreferredLanguage_NetworkUser() {
        User user = User.builder()
                .userId(100)
                .preferredLanguage("es")
                .legacyUser(false)
                .build();
        
        userService.setPreferredLanguage(user);
        
        // Async operation - just verify no exception thrown
        Assert.assertNotNull(user);
    }

    @Test
    public void testGenerateToken() {
        User user = User.builder()
                .userId(100)
                .loginName("john@example.com")
                .roles(new HashSet<>(Arrays.asList("USER", "ADMIN")))
                .companyId(200)
                .networkParticipantId(300)
                .entitlements(new HashSet<>(Arrays.asList("ENT1", "ENT2")))
                .build();
        
        Token token = Token.builder()
                .accessToken("generated-token")
                .build();
        
        when(userDao.getUserAttribute(anyInt(), anyBoolean(), anyString())).thenReturn(null);
        when(tokenService.generateToken(any(User.class), anyString(), anyString(), anyString())).thenReturn(token);
        
        Token result = userService.generateToken(user, "password");
        
        Assert.assertNotNull(result);
        Assert.assertEquals("generated-token", result.getAccessToken());
        verify(tokenService).generateToken(eq(user), eq("password"), anyString(), anyString());
    }

    @Test
    public void testSearchUser() {
        UserSearchRequest request = new UserSearchRequest();
        request.setLoginName("john");
        
        User user1 = User.builder().userId(100).loginName("john@example.com").build();
        User user2 = User.builder().userId(101).loginName("john.doe@example.com").legacyUserId(500).build();
        
        when(userDao.searchUsers(request)).thenReturn(Arrays.asList(user1, user2));
        when(userDao.getUserRoles(100)).thenReturn(new ArrayList<>());
        when(userDao.getUserRoles(101)).thenReturn(Arrays.asList(UserRole.builder().role("ADMIN").build()));
        when(ptuiUserService.getUserRoles(500)).thenReturn(Arrays.asList(UserRole.builder().role("LEGACY_ROLE").build()));
        
        List<User> result = userService.searchUser(request);
        
        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        verify(userDao).searchUsers(request);
    }

    @Test
    public void testGetAllRelatedINTTRACompanyIds() {
        when(userDao.getAllRelatedINTTRACompanyIds(100)).thenReturn(Arrays.asList(200, 201, 202));
        
        List<Integer> result = userService.getAllRelatedINTTRACompanyIds(100);
        
        Assert.assertNotNull(result);
        Assert.assertEquals(3, result.size());
        Assert.assertTrue(result.contains(200));
        Assert.assertTrue(result.contains(201));
        Assert.assertTrue(result.contains(202));
    }

    @Test
    public void testAddUserCompany() {
        userService.addUserCompany(100, 200);
        
        verify(userDao).addUserCompany(any(UserCompany.class));
    }

    @Test
    public void testGetChildrenInttraCompanyIds() {
        when(userDao.getChildrenInttraCompanyIds(100)).thenReturn(Arrays.asList(101, 102, 103));
        
        List<Integer> result = userService.getChildrenInttraCompanyIds(100);
        
        Assert.assertNotNull(result);
        Assert.assertEquals(3, result.size());
        Assert.assertTrue(result.contains(101));
    }

    @Test
    public void testGetResetTokenTTLSeconds() {
        int ttl = userService.getResetTokenTTLSeconds();
        
        Assert.assertTrue(ttl >= 0);
    }

    @Test
    public void testValidatePassword() {
        User user = User.builder().userId(100).build();
        
        when(passwordValidationService.validatePassword("password123", user)).thenReturn(new ArrayList<>());
        
        userService.validatePassword("password123", user);
        
        verify(passwordValidationService).validatePassword("password123", user);
    }

    @Test
    public void testIsGLVEnabledForCompanyId_True() {
        GLVParticipantModule glvModule = GLVParticipantModule.builder().active(true).build();
        when(userDao.getGLVParticipant(200)).thenReturn(glvModule);
        
        boolean result = userService.isGLVEnabledForCompanyId(200);
        
        Assert.assertTrue(result);
    }

    @Test
    public void testIsGLVEnabledForCompanyId_False() {
        GLVParticipantModule glvModule = GLVParticipantModule.builder().active(false).build();
        when(userDao.getGLVParticipant(200)).thenReturn(glvModule);
        
        boolean result = userService.isGLVEnabledForCompanyId(200);
        
        Assert.assertFalse(result);
    }

    @Test
    public void testIsGLVEnabledForCompanyId_Null() {
        when(userDao.getGLVParticipant(200)).thenReturn(null);
        
        boolean result = userService.isGLVEnabledForCompanyId(200);
        
        Assert.assertFalse(result);
    }

    @Test
    public void testGetChildrenInttraCompanyIdsMethod() {
        when(userDao.getChildrenInttraCompanyIds(500)).thenReturn(Arrays.asList(501, 502, 503));
        
        List<Integer> result = userService.getChildrenInttraCompanyIds(500);
        
        Assert.assertNotNull(result);
        Assert.assertEquals(3, result.size());
        Assert.assertTrue(result.contains(501));
        Assert.assertTrue(result.contains(502));
        Assert.assertTrue(result.contains(503));
        verify(userDao).getChildrenInttraCompanyIds(500);
    }

    @Test
    public void testListUserRolesByCompany_SuperAdmin() {
        InttraPrincipal principal = User.builder()
                .userId(1)
                .companyId(1000)
                .roles(new HashSet<>(Arrays.asList("SUPER_ADMIN")))
                .build();
        
        List<UserRole> allRoles = Arrays.asList(
                UserRole.builder().role("ROLE1").module("Auth").category("CUSTOMER").build(),
                UserRole.builder().role("ROLE2").module("Booking").category("CARRIER").build()
        );
        
        when(userDao.getAllRoles(false)).thenReturn(allRoles);
        when(entitlementsService.getEntitlements(String.valueOf(1000))).thenReturn(Arrays.asList(
                com.inttra.mercury.entitlements.model.Entitlement.builder().module("Auth").build(),
                com.inttra.mercury.entitlements.model.Entitlement.builder().module("Booking").build()
        ));
        when(userDao.getUserCompanyFunctions(1000)).thenReturn(Arrays.asList("Carrier_VO"));
        when(ptuiUserService.getLegacyRoles()).thenReturn(Arrays.asList(
                UserRole.builder().role("LEGACY_ROLE").category("INTTRA").build()
        ));
        when(entitlementsService.isCompanyEBillOfLadingProvider(1000)).thenReturn(true);
        
        List<UserRole> result = userService.listUserRolesByCompany(principal, 1000);
        
        Assert.assertNotNull(result);
        verify(userDao).getAllRoles(false);
    }

    @Test
    public void testListUserRolesByCompany_NonSuperAdmin() {
        InttraPrincipal principal = User.builder()
                .userId(1)
                .companyId(2000)
                .roles(new HashSet<>(Arrays.asList("NETWORK_USER")))
                .build();
        
        List<UserRole> allRoles = Arrays.asList(
                UserRole.builder().role("ROLE1").module("Auth").category("CUSTOMER").build(),
                UserRole.builder().role("ROLE2").module("Booking").category("CARRIER").build()
        );
        
        when(userDao.getAllRoles(true)).thenReturn(allRoles);
        when(entitlementsService.getEntitlements(String.valueOf(2000))).thenReturn(Arrays.asList(
                com.inttra.mercury.entitlements.model.Entitlement.builder().module("Auth").build(),
                com.inttra.mercury.entitlements.model.Entitlement.builder().module("Booking").build()
        ));
        when(userDao.getUserCompanyFunctions(2000)).thenReturn(Arrays.asList("CUSTOMER_FUNCTION"));
        when(ptuiUserService.getLegacyRoles()).thenReturn(Arrays.asList(
                UserRole.builder().role("LEGACY_ROLE").category("CUSTOMER").build()
        ));
        when(entitlementsService.isCompanyEBillOfLadingProvider(2000)).thenReturn(false);
        
        List<UserRole> result = userService.listUserRolesByCompany(principal, 2000);
        
        Assert.assertNotNull(result);
        verify(userDao).getAllRoles(true);
    }

    @Test
    public void testListUserRolesByCompany_InttraCompany() {
        InttraPrincipal principal = User.builder()
                .userId(1)
                .companyId(1000)
                .roles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")))
                .build();
        
        List<UserRole> allRoles = Arrays.asList(
                UserRole.builder().role("COMPANY_USER_ADMIN").module("Auth").category("INTTRA").build(),
                UserRole.builder().role("NETWORK_ADMIN").module("Auth").category("INTTRA").build()
        );
        
        when(userDao.getAllRoles(true)).thenReturn(allRoles);
        when(entitlementsService.getEntitlements(String.valueOf(1000))).thenReturn(Arrays.asList(
                com.inttra.mercury.entitlements.model.Entitlement.builder().module("Auth").build()
        ));
        when(userDao.getUserCompanyFunctions(1000)).thenReturn(new ArrayList<>());
        when(ptuiUserService.getLegacyRoles()).thenReturn(Arrays.asList(
                UserRole.builder().role("LEGACY_INTTRA_ROLE").category("INTTRA").build()
        ));
        when(entitlementsService.isCompanyEBillOfLadingProvider(1000)).thenReturn(false);
        
        List<UserRole> result = userService.listUserRolesByCompany(principal, 1000);
        
        Assert.assertNotNull(result);
        verify(entitlementsService).getEntitlements(String.valueOf(1000));
    }

    @Test
    public void testListUserRolesByCompany_NonInttraCompanyNoCarrier() {
        InttraPrincipal principal = User.builder()
                .userId(1)
                .companyId(2000)
                .roles(new HashSet<>(Arrays.asList("NETWORK_USER")))
                .build();
        
        List<UserRole> allRoles = Arrays.asList(
                UserRole.builder().role("ROLE1").module("Auth").category("CUSTOMER").build(),
                UserRole.builder().role("ROLE2").module("Auth").category("CARRIER").build(),
                UserRole.builder().role("ROLE3").module("Auth").category("INTTRA").build()
        );
        
        when(userDao.getAllRoles(true)).thenReturn(allRoles);
        when(entitlementsService.getEntitlements(String.valueOf(3000))).thenReturn(Arrays.asList(
                com.inttra.mercury.entitlements.model.Entitlement.builder().module("Auth").build()
        ));
        when(userDao.getUserCompanyFunctions(3000)).thenReturn(new ArrayList<>());
        when(ptuiUserService.getLegacyRoles()).thenReturn(Arrays.asList(
                UserRole.builder().role("LEGACY_ROLE").category("CUSTOMER").build()
        ));
        when(entitlementsService.isCompanyEBillOfLadingProvider(3000)).thenReturn(false);
        
        List<UserRole> result = userService.listUserRolesByCompany(principal, 3000);
        
        Assert.assertNotNull(result);
        verify(userDao).getUserCompanyFunctions(3000);
    }

    @Test
    public void testListUserRolesByCompany_WithCarrierFunction() {
        InttraPrincipal principal = User.builder()
                .userId(1)
                .companyId(2000)
                .roles(new HashSet<>(Arrays.asList("NETWORK_USER")))
                .build();
        
        List<UserRole> allRoles = Arrays.asList(
                UserRole.builder().role("ROLE1").module("Auth").category("CUSTOMER").build(),
                UserRole.builder().role("ROLE2").module("Auth").category("CARRIER").build()
        );
        
        when(userDao.getAllRoles(true)).thenReturn(allRoles);
        when(entitlementsService.getEntitlements(String.valueOf(2000))).thenReturn(Arrays.asList(
                com.inttra.mercury.entitlements.model.Entitlement.builder().module("Auth").build()
        ));
        when(userDao.getUserCompanyFunctions(2000)).thenReturn(Arrays.asList("Carrier"));
        when(ptuiUserService.getLegacyRoles()).thenReturn(Arrays.asList(
                UserRole.builder().role("LEGACY_ROLE").category("CUSTOMER").build()
        ));
        when(entitlementsService.isCompanyEBillOfLadingProvider(2000)).thenReturn(false);
        
        List<UserRole> result = userService.listUserRolesByCompany(principal, 2000);
        
        Assert.assertNotNull(result);
    }

    @Test
    public void testListUserRolesByCompany_NullEntitlements() {
        InttraPrincipal principal = User.builder()
                .userId(1)
                .companyId(2000)
                .roles(new HashSet<>(Arrays.asList("NETWORK_USER")))
                .build();
        
        when(userDao.getAllRoles(true)).thenReturn(Arrays.asList(
                UserRole.builder().role("ROLE1").module("Auth").category("CUSTOMER").build()
        ));
        when(entitlementsService.getEntitlements(String.valueOf(2000))).thenReturn(null);
        when(userDao.getUserCompanyFunctions(2000)).thenReturn(new ArrayList<>());
        when(ptuiUserService.getLegacyRoles()).thenReturn(new ArrayList<>());
        when(entitlementsService.isCompanyEBillOfLadingProvider(2000)).thenReturn(false);
        
        List<UserRole> result = userService.listUserRolesByCompany(principal, 2000);
        
        Assert.assertNotNull(result);
    }

    @Test
    public void testIsLoggedInUserSameAsUserToManage_SameUser() {
        User loggedInUser = User.builder()
                .userId(100)
                .loginName("john@example.com")
                .networkParticipantId(200)
                .build();
        
        User userToManage = User.builder()
                .userId(101)
                .loginName("JOHN@example.com")
                .networkParticipantId(200)
                .build();
        
        boolean result = userService.isLoggedInUserSameAsUserToManage(loggedInUser, userToManage);
        
        Assert.assertTrue(result);
    }

    @Test
    public void testIsLoggedInUserSameAsUserToManage_DifferentUser() {
        User loggedInUser = User.builder()
                .userId(100)
                .loginName("john@example.com")
                .networkParticipantId(200)
                .build();
        
        User userToManage = User.builder()
                .userId(101)
                .loginName("jane@example.com")
                .networkParticipantId(200)
                .build();
        
        boolean result = userService.isLoggedInUserSameAsUserToManage(loggedInUser, userToManage);
        
        Assert.assertFalse(result);
    }

    @Test
    public void testIsLoggedInUserSameAsUserToManage_DifferentNetworkParticipant() {
        User loggedInUser = User.builder()
                .userId(100)
                .loginName("john@example.com")
                .networkParticipantId(200)
                .build();
        
        User userToManage = User.builder()
                .userId(101)
                .loginName("john@example.com")
                .networkParticipantId(300)
                .build();
        
        boolean result = userService.isLoggedInUserSameAsUserToManage(loggedInUser, userToManage);
        
        Assert.assertFalse(result);
    }

    @Test
    public void testIsLoggedInUserSameAsUserToManage_NotUserPrincipal() {
        InttraPrincipal principal = mock(InttraPrincipal.class);
        
        User userToManage = User.builder()
                .userId(101)
                .loginName("john@example.com")
                .networkParticipantId(200)
                .build();
        
        boolean result = userService.isLoggedInUserSameAsUserToManage(principal, userToManage);
        
        Assert.assertFalse(result);
    }

    @Test
    public void testValidateRolesBeforeAdding_ValidRoles() {
        User user = User.builder()
                .userId(100)
                .roles(new HashSet<>(Arrays.asList("NETWORK_USER", "NETWORK_ADMIN")))
                .legacyRoles(new HashSet<>(Arrays.asList("LEGACY_ROLE1", "LEGACY_ROLE2")))
                .build();
        
        List<String> allRoles = Arrays.asList("NETWORK_USER", "NETWORK_ADMIN", "OTHER_ROLE");
        List<String> allLegacyRoles = Arrays.asList("LEGACY_ROLE1", "LEGACY_ROLE2", "LEGACY_ROLE3");
        
        when(userDao.getAllRoles()).thenReturn(allRoles);
        when(userDao.getAllLegacyRolesToCheck()).thenReturn(allLegacyRoles);
        
        userService.validateRolesBeforeAdding(user);
        
        verify(userDao, atLeastOnce()).getAllRoles();
        verify(userDao, atLeastOnce()).getAllLegacyRolesToCheck();
    }

    @Test(expected = jakarta.ws.rs.ForbiddenException.class)
    public void testValidateRolesBeforeAdding_InvalidNetworkRole() {
        User user = User.builder()
                .userId(100)
                .roles(new HashSet<>(Arrays.asList("INVALID_ROLE")))
                .legacyRoles(new HashSet<>())
                .build();
        
        List<String> allRoles = Arrays.asList("NETWORK_USER", "NETWORK_ADMIN");
        
        when(userDao.getAllRoles()).thenReturn(allRoles);
        when(userDao.getAllLegacyRolesToCheck()).thenReturn(new ArrayList<>());
        
        userService.validateRolesBeforeAdding(user);
    }

    @Test(expected = jakarta.ws.rs.ForbiddenException.class)
    public void testValidateRolesBeforeAdding_InvalidLegacyRole() {
        User user = User.builder()
                .userId(100)
                .roles(new HashSet<>())
                .legacyRoles(new HashSet<>(Arrays.asList("INVALID_LEGACY_ROLE")))
                .build();
        
        List<String> allLegacyRoles = Arrays.asList("LEGACY_ROLE1", "LEGACY_ROLE2");
        
        when(userDao.getAllRoles()).thenReturn(new ArrayList<>());
        when(userDao.getAllLegacyRolesToCheck()).thenReturn(allLegacyRoles);
        
        userService.validateRolesBeforeAdding(user);
    }

    @Test
    public void testValidateRolesBeforeAdding_EmptyRoles() {
        User user = User.builder()
                .userId(100)
                .roles(new HashSet<>())
                .legacyRoles(new HashSet<>())
                .build();
        
        userService.validateRolesBeforeAdding(user);
        
        // Should not throw exception for empty roles
    }

    @Test
    public void testValidateRolesBeforeAdding_NullRolesCheck() {
        User user = User.builder()
                .userId(100)
                .roles(new HashSet<>(Arrays.asList("NETWORK_USER")))
                .legacyRoles(new HashSet<>())
                .build();
        
        when(userDao.getAllRoles()).thenReturn(new ArrayList<>());
        when(userDao.getAllLegacyRolesToCheck()).thenReturn(new ArrayList<>());
        
        userService.validateRolesBeforeAdding(user);
        
        // Should pass when role lists are empty
    }

    @Test
    public void testUpdateAuditForSuspendOrUnsuspend() {
        User targetUser = User.builder()
                .userId(100)
                .loginName("john@example.com")
                .build();
        
        userService.updateAuditForSuspendOrUnsuspend(targetUser, "admin@example.com");
        
        verify(userDao).auditSuspendOrUnSuspendedUser(100, "admin@example.com");
    }

    @Test
    public void testUpdatedUserWithAdditionalInfo_WithExistingAttributes() {
        User user = User.builder()
                .userId(100)
                .networkParticipantId(200)
                .userAttributes(new ArrayList<>(Arrays.asList(
                        com.inttra.mercury.auth.model.UserAttribute.builder()
                                .attributeTypeCode("EXISTING_ATTR")
                                .value("existing_value")
                                .build()
                )))
                .build();
        
        when(userDao.getNetworkParticipantIdentifier(200, com.inttra.mercury.utils.misc.Constants.WT_ENTERPRISE_CODE_KEY))
                .thenReturn("WT_CODE_123");
        
        userService.updatedUserWithAdditionalInfo(user);
        
        Assert.assertNotNull(user.getUserAttributes());
        Assert.assertEquals(3, user.getUserAttributes().size());
        Assert.assertTrue(user.getUserAttributes().stream()
                .anyMatch(attr -> com.inttra.mercury.utils.misc.Constants.WT_ENTERPRISE_CODE_KEY.equals(attr.getAttributeTypeCode())));
        Assert.assertTrue(user.getUserAttributes().stream()
                .anyMatch(attr -> "WT_CODE_123".equals(attr.getValue())));
        Assert.assertFalse(user.getUserAttributes().stream()
                .anyMatch(attr -> com.inttra.mercury.utils.misc.Constants.SSO_ROLES_KEY.equals(attr.getAttributeTypeCode())));
        verify(userDao).getNetworkParticipantIdentifier(200, com.inttra.mercury.utils.misc.Constants.WT_ENTERPRISE_CODE_KEY);
        verify(userDao, never()).getSubmodulesForNetworkParticipant(anyInt(), anyString());
    }

    @Test
    public void testUpdatedUserWithAdditionalInfo_WithNullAttributes() {
        User user = User.builder()
                .userId(100)
                .networkParticipantId(200)
                .userAttributes(null)
                .build();
        
        when(userDao.getNetworkParticipantIdentifier(200, com.inttra.mercury.utils.misc.Constants.WT_ENTERPRISE_CODE_KEY))
                .thenReturn("WT_CODE_456");
        
        userService.updatedUserWithAdditionalInfo(user);
        
        Assert.assertNotNull(user.getUserAttributes());
        Assert.assertEquals(2, user.getUserAttributes().size());
        Assert.assertEquals(com.inttra.mercury.utils.misc.Constants.WT_ENTERPRISE_CODE_KEY, 
                user.getUserAttributes().get(0).getAttributeTypeCode());
        Assert.assertEquals("WT_CODE_456", user.getUserAttributes().get(0).getValue());
        verify(userDao).getNetworkParticipantIdentifier(200, com.inttra.mercury.utils.misc.Constants.WT_ENTERPRISE_CODE_KEY);
        verify(userDao, never()).getSubmodulesForNetworkParticipant(anyInt(), anyString());
    }

    @Test
    public void testUpdatedUserWithAdditionalInfo_WithEmptyAttributes() {
        User user = User.builder()
                .userId(100)
                .networkParticipantId(300)
                .userAttributes(new ArrayList<>())
                .build();
        
        when(userDao.getNetworkParticipantIdentifier(300, com.inttra.mercury.utils.misc.Constants.WT_ENTERPRISE_CODE_KEY))
                .thenReturn("WT_CODE_789");
        
        userService.updatedUserWithAdditionalInfo(user);
        
        Assert.assertNotNull(user.getUserAttributes());
        Assert.assertEquals(2, user.getUserAttributes().size());
        Assert.assertEquals(com.inttra.mercury.utils.misc.Constants.WT_ENTERPRISE_CODE_KEY, 
                user.getUserAttributes().get(0).getAttributeTypeCode());
        Assert.assertEquals("WT_CODE_789", user.getUserAttributes().get(0).getValue());
        verify(userDao, never()).getSubmodulesForNetworkParticipant(anyInt(), anyString());
    }

    @Test
    public void testUpdatedUserWithAdditionalInfo_WithNullEnterpriseCode() {
        User user = User.builder()
                .userId(100)
                .networkParticipantId(400)
                .userAttributes(null)
                .build();
        
        when(userDao.getNetworkParticipantIdentifier(400, com.inttra.mercury.utils.misc.Constants.WT_ENTERPRISE_CODE_KEY))
                .thenReturn(null);
        
        userService.updatedUserWithAdditionalInfo(user);
        
        Assert.assertNotNull(user.getUserAttributes());
        Assert.assertEquals(2, user.getUserAttributes().size());
        Assert.assertEquals(com.inttra.mercury.utils.misc.Constants.WT_ENTERPRISE_CODE_KEY, 
                user.getUserAttributes().get(0).getAttributeTypeCode());
        Assert.assertNull(user.getUserAttributes().get(0).getValue());
        verify(userDao, never()).getSubmodulesForNetworkParticipant(anyInt(), anyString());
    }

    @Test
    public void testUpdatedUserWithAdditionalInfo_AddsSsoRolesAttribute() {
        User user = User.builder()
                .userId(100)
                .networkParticipantId(500)
                .entitlements(new HashSet<>(Collections.singletonList(com.inttra.mercury.utils.misc.Constants.CONTAINER_EVENT_MODULE)))
                .userAttributes(new ArrayList<>())
                .build();

        when(userDao.getNetworkParticipantIdentifier(500, com.inttra.mercury.utils.misc.Constants.WT_ENTERPRISE_CODE_KEY))
                .thenReturn("WT_CODE_500");
        when(userDao.getSubmodulesForNetworkParticipant(500, com.inttra.mercury.utils.misc.Constants.CONTAINER_EVENT_MODULE))
                .thenReturn(Arrays.asList(
                        com.inttra.mercury.utils.misc.Constants.BLUME_VISIBILITY_DASHBOARD_SUBMODULE,
                        com.inttra.mercury.utils.misc.Constants.BLUME_DND_SUBMODULE,
                        "OtherSubmodule"));
        when(userDao.getGlobalParentInttraCompanyId(500)).thenReturn(1000);

        userService.updatedUserWithAdditionalInfo(user);

        Assert.assertTrue(user.getUserAttributes().stream()
                .anyMatch(attr -> com.inttra.mercury.utils.misc.Constants.SSO_ROLES_KEY.equals(attr.getAttributeTypeCode())));
        Assert.assertTrue(user.getUserAttributes().stream()
                .anyMatch(attr -> (com.inttra.mercury.utils.misc.Constants.BLUME_VISIBILITY_DASHBOARD_SUBMODULE + "," +
                        com.inttra.mercury.utils.misc.Constants.BLUME_DND_SUBMODULE).equals(attr.getValue())));
    }

    @Test
    public void testUpdatedUserWithAdditionalInfo_AddsGlobalParentCompanyIdAttribute() {
        User user = User.builder()
                .userId(100)
                .networkParticipantId(600)
                .userAttributes(null)
                .build();

        when(userDao.getNetworkParticipantIdentifier(600, com.inttra.mercury.utils.misc.Constants.WT_ENTERPRISE_CODE_KEY))
                .thenReturn("WT_CODE_600");
        when(userDao.getGlobalParentInttraCompanyId(600)).thenReturn(1234);

        userService.updatedUserWithAdditionalInfo(user);

        Assert.assertTrue(user.getUserAttributes().stream()
                .anyMatch(attr -> com.inttra.mercury.utils.misc.Constants.GLOBAL_PARENT_COMPANY_ID_KEY.equals(attr.getAttributeTypeCode())
                        && "1234".equals(attr.getValue())));
        Assert.assertFalse(user.getUserAttributes().stream()
                .anyMatch(attr -> com.inttra.mercury.utils.misc.Constants.SSO_ROLES_KEY.equals(attr.getAttributeTypeCode())));
        verify(userDao, never()).getSubmodulesForNetworkParticipant(anyInt(), anyString());
    }

    @Test
    public void testUpdatedUserWithAdditionalInfo_ContainerEventEntitlementWithoutBlumeSubmodules_DoesNotAddSsoRoles() {
        User user = User.builder()
                .userId(100)
                .networkParticipantId(700)
                .entitlements(new HashSet<>(Collections.singletonList(com.inttra.mercury.utils.misc.Constants.CONTAINER_EVENT_MODULE)))
                .userAttributes(new ArrayList<>())
                .build();

        when(userDao.getNetworkParticipantIdentifier(700, com.inttra.mercury.utils.misc.Constants.WT_ENTERPRISE_CODE_KEY))
                .thenReturn("WT_CODE_700");
        when(userDao.getSubmodulesForNetworkParticipant(700, com.inttra.mercury.utils.misc.Constants.CONTAINER_EVENT_MODULE))
                .thenReturn(Arrays.asList("PremiumVisibility", "OtherSubmodule"));
        when(userDao.getGlobalParentInttraCompanyId(700)).thenReturn(4321);

        userService.updatedUserWithAdditionalInfo(user);

        Assert.assertFalse(user.getUserAttributes().stream()
                .anyMatch(attr -> com.inttra.mercury.utils.misc.Constants.SSO_ROLES_KEY.equals(attr.getAttributeTypeCode())));
        verify(userDao).getSubmodulesForNetworkParticipant(700, com.inttra.mercury.utils.misc.Constants.CONTAINER_EVENT_MODULE);
    }

    // ===================== createInttraUser Tests =====================
    
    @Test
    public void testCreateInttraUser_WithPassword_Success() throws Exception {
        User user = User.builder()
                .loginName("john@example.com")
                .password("plainPassword123")
                .firstName("John")
                .surName("Doe")
                .companyId(200)
                .build();
        
        User savedUser = User.builder()
                .userId(100)
                .loginName("john@example.com")
                .firstName("John")
                .surName("Doe")
                .companyId(200)
                .build();
        
        com.inttra.mercury.entitlements.model.Entitlement ent1 = 
                com.inttra.mercury.entitlements.model.Entitlement.builder().module("Booking").build();
        com.inttra.mercury.entitlements.model.Entitlement ent2 = 
                com.inttra.mercury.entitlements.model.Entitlement.builder().module("Tracking").build();
        
        when(cryptoLib.hash("plainPassword123")).thenReturn("hashedPassword");
        when(userDao.addUser(any(User.class))).thenReturn(savedUser);
        when(entitlementsService.getEntitlements("200")).thenReturn(Arrays.asList(ent1, ent2));
        
        User result = userService.createInttraUser(user);
        
        Assert.assertNotNull(result);
        Assert.assertEquals(100, result.getUserId().intValue());
        Assert.assertNotNull(result.getEntitlements());
        Assert.assertEquals(2, result.getEntitlements().size());
        Assert.assertTrue(result.getEntitlements().contains("Booking"));
        Assert.assertTrue(result.getEntitlements().contains("Tracking"));
        verify(cryptoLib).hash("plainPassword123");
        verify(userDao).addUser(any(User.class));
    }
    
    @Test
    public void testCreateInttraUser_WithoutPassword_Success() throws Exception {
        User user = User.builder()
                .loginName("jane@example.com")
                .password(null)
                .firstName("Jane")
                .surName("Smith")
                .companyId(300)
                .build();
        
        User savedUser = User.builder()
                .userId(101)
                .loginName("jane@example.com")
                .firstName("Jane")
                .surName("Smith")
                .companyId(300)
                .build();
        
        com.inttra.mercury.entitlements.model.Entitlement ent1 = 
                com.inttra.mercury.entitlements.model.Entitlement.builder().module("Rates").build();
        
        when(userDao.addUser(any(User.class))).thenReturn(savedUser);
        when(entitlementsService.getEntitlements("300")).thenReturn(Arrays.asList(ent1));
        
        User result = userService.createInttraUser(user);
        
        Assert.assertNotNull(result);
        Assert.assertEquals(101, result.getUserId().intValue());
        Assert.assertEquals(1, result.getEntitlements().size());
        verify(cryptoLib, never()).hash(anyString());
        verify(userDao).addUser(any(User.class));
    }
    
    @Test
    public void testCreateInttraUser_WithEmptyPassword_Success() throws Exception {
        User user = User.builder()
                .loginName("bob@example.com")
                .password("")
                .firstName("Bob")
                .surName("Jones")
                .companyId(400)
                .build();
        
        User savedUser = User.builder()
                .userId(102)
                .loginName("bob@example.com")
                .firstName("Bob")
                .surName("Jones")
                .companyId(400)
                .build();
        
        com.inttra.mercury.entitlements.model.Entitlement ent1 = 
                com.inttra.mercury.entitlements.model.Entitlement.builder().module("Visibility").build();
        
        when(userDao.addUser(any(User.class))).thenReturn(savedUser);
        when(entitlementsService.getEntitlements("400")).thenReturn(Arrays.asList(ent1));
        
        User result = userService.createInttraUser(user);
        
        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.getEntitlements().size());
        verify(cryptoLib, never()).hash(anyString());
    }
    
    @Test(expected = WebApplicationException.class)
    public void testCreateInttraUser_PersistenceException() throws Exception {
        User user = User.builder()
                .loginName("error@example.com")
                .password("password")
                .companyId(500)
                .build();
        
        when(cryptoLib.hash(anyString())).thenReturn("hashed");
        when(userDao.addUser(any(User.class))).thenThrow(new PersistenceException("DB Error"));
        
        userService.createInttraUser(user);
    }

    // ===================== createCurrentUser Tests =====================
    
    @Test
    public void testCreateCurrentUser_WithLoginDate_Success() throws Exception {
        Date loginDate = new Date(System.currentTimeMillis() - 10000);
        InttraCurrentUser user = InttraCurrentUser.builder()
                .sessionKey("session123")
                .loginDate(loginDate)
                .build();
        
        InttraCurrentUser savedUser = InttraCurrentUser.builder()
                .currentUserId(BigDecimal.valueOf(1000))
                .sessionKey("session123")
                .loginDate(loginDate)
                .iwSessionKey("session123")
                .build();
        
        when(inttraUserDao.getCurrentUserSequenceFromDB()).thenReturn(BigDecimal.valueOf(1000));
        when(inttraUserDao.createUser(any(InttraCurrentUser.class))).thenReturn(savedUser);
        
        InttraCurrentUser result = userService.createCurrentUser(user);
        
        Assert.assertNotNull(result);
        Assert.assertEquals(BigDecimal.valueOf(1000), result.getCurrentUserId());
        Assert.assertEquals("session123", result.getIwSessionKey());
        Assert.assertEquals(loginDate, result.getLoginDate());
        verify(inttraUserDao).getCurrentUserSequenceFromDB();
        verify(inttraUserDao).createUser(any(InttraCurrentUser.class));
    }
    
    @Test
    public void testCreateCurrentUser_WithoutLoginDate_Success() throws Exception {
        InttraCurrentUser user = InttraCurrentUser.builder()
                .sessionKey("session456")
                .loginDate(null)
                .build();
        
        InttraCurrentUser savedUser = InttraCurrentUser.builder()
                .currentUserId(BigDecimal.valueOf(1001))
                .sessionKey("session456")
                .iwSessionKey("session456")
                .build();
        
        when(inttraUserDao.getCurrentUserSequenceFromDB()).thenReturn(BigDecimal.valueOf(1001));
        when(inttraUserDao.createUser(any(InttraCurrentUser.class))).thenReturn(savedUser);
        
        InttraCurrentUser result = userService.createCurrentUser(user);
        
        Assert.assertNotNull(result);
        Assert.assertEquals(BigDecimal.valueOf(1001), result.getCurrentUserId());
        Assert.assertNotNull(user.getLoginDate()); // Should be set to new Date()
        Assert.assertNotNull(user.getLastRequestDate()); // Should be set to new Date()
    }
    
    @Test(expected = WebApplicationException.class)
    public void testCreateCurrentUser_PersistenceException() throws Exception {
        InttraCurrentUser user = InttraCurrentUser.builder()
                .sessionKey("session789")
                .build();
        
        when(inttraUserDao.getCurrentUserSequenceFromDB()).thenReturn(BigDecimal.valueOf(1002));
        when(inttraUserDao.createUser(any(InttraCurrentUser.class)))
                .thenThrow(new PersistenceException("DB Error"));
        
        userService.createCurrentUser(user);
    }

    // ===================== getEntitlementModules Tests =====================
    
    @Test
    public void testGetEntitlementModules_Success() throws Exception {
        com.inttra.mercury.entitlements.model.Entitlement ent1 = 
                com.inttra.mercury.entitlements.model.Entitlement.builder().module("Booking").build();
        com.inttra.mercury.entitlements.model.Entitlement ent2 = 
                com.inttra.mercury.entitlements.model.Entitlement.builder().module("Tracking").build();
        com.inttra.mercury.entitlements.model.Entitlement ent3 = 
                com.inttra.mercury.entitlements.model.Entitlement.builder().module("Rates").build();
        
        when(entitlementsService.getEntitlements("200")).thenReturn(Arrays.asList(ent1, ent2, ent3));
        
        // Use reflection to call private method
        java.lang.reflect.Method method = UserService.class.getDeclaredMethod("getEntitlementModules", String.class);
        method.setAccessible(true);
        
        @SuppressWarnings("unchecked")
        Set<String> result = (Set<String>) method.invoke(userService, "200");
        
        Assert.assertNotNull(result);
        Assert.assertEquals(3, result.size());
        Assert.assertTrue(result.contains("Booking"));
        Assert.assertTrue(result.contains("Tracking"));
        Assert.assertTrue(result.contains("Rates"));
    }
    
    @Test
    public void testGetEntitlementModules_EmptyList() throws Exception {
        when(entitlementsService.getEntitlements("300")).thenReturn(new ArrayList<>());
        
        java.lang.reflect.Method method = UserService.class.getDeclaredMethod("getEntitlementModules", String.class);
        method.setAccessible(true);
        
        try {
            method.invoke(userService, "300");
            Assert.fail("Expected WebApplicationException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            Assert.assertTrue(e.getCause() instanceof WebApplicationException);
            WebApplicationException wae = (WebApplicationException) e.getCause();
            Assert.assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), wae.getResponse().getStatus());
        }
    }
    
    @Test
    public void testGetEntitlementModules_NullList() throws Exception {
        when(entitlementsService.getEntitlements("400")).thenReturn(null);
        
        java.lang.reflect.Method method = UserService.class.getDeclaredMethod("getEntitlementModules", String.class);
        method.setAccessible(true);
        
        try {
            method.invoke(userService, "400");
            Assert.fail("Expected WebApplicationException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            Assert.assertTrue(e.getCause() instanceof WebApplicationException);
            WebApplicationException wae = (WebApplicationException) e.getCause();
            Assert.assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), wae.getResponse().getStatus());
        }
    }

    // ===================== validateUserBeforeAdd Tests =====================
    
    @Test
    public void testValidateUserBeforeAdd_ValidUser_Success() throws Exception {
        User user = User.builder()
                .loginName("john@example.com")
                .firstName("John")
                .surName("Doe")
                .companyId(200)
                .emailAddress("john@example.com")
                .secondaryEmailAddress("john.doe@backup.com")
                .build();
        
        when(userDao.validateLoginName("john@example.com")).thenReturn(null);
        when(emailValidator.validate("john@example.com")).thenReturn(true);
        when(emailValidator.validate("john.doe@backup.com")).thenReturn(true);
        when(ptuiUserService.getUserDetailsByLogin("john@example.com")).thenReturn(null);
        when(domainWhiteListService.isWhitelistedDomain("john@example.com", 200)).thenReturn(true);
        
        userService.validateUserBeforeAdd(user);
        
        verify(userDao).validateLoginName("john@example.com");
        verify(emailValidator).validate("john@example.com");
        verify(ptuiUserService).getUserDetailsByLogin("john@example.com");
    }
    
    @Test(expected = WebApplicationException.class)
    public void testValidateUserBeforeAdd_EmptyLoginName() throws Exception {
        User user = User.builder()
                .loginName("")
                .firstName("John")
                .surName("Doe")
                .companyId(200)
                .emailAddress("john@example.com")
                .build();
        
        userService.validateUserBeforeAdd(user);
    }
    
    @Test(expected = WebApplicationException.class)
    public void testValidateUserBeforeAdd_NullLoginName() throws Exception {
        User user = User.builder()
                .loginName(null)
                .firstName("John")
                .surName("Doe")
                .companyId(200)
                .emailAddress("john@example.com")
                .build();
        
        userService.validateUserBeforeAdd(user);
    }
    
    @Test(expected = WebApplicationException.class)
    public void testValidateUserBeforeAdd_WhitespaceLoginName() throws Exception {
        User user = User.builder()
                .loginName("   ")
                .firstName("John")
                .surName("Doe")
                .companyId(200)
                .emailAddress("john@example.com")
                .build();
        
        userService.validateUserBeforeAdd(user);
    }
    
    @Test(expected = WebApplicationException.class)
    public void testValidateUserBeforeAdd_LoginAlreadyExists() throws Exception {
        User user = User.builder()
                .loginName("existing@example.com")
                .firstName("John")
                .surName("Doe")
                .companyId(200)
                .emailAddress("existing@example.com")
                .build();
        
        User existingUser = User.builder().userId(999).build();
        when(userDao.validateLoginName("existing@example.com")).thenReturn(existingUser);
        
        userService.validateUserBeforeAdd(user);
    }
    
    @Test(expected = WebApplicationException.class)
    public void testValidateUserBeforeAdd_MissingFirstName() throws Exception {
        User user = User.builder()
                .loginName("john@example.com")
                .firstName(null)
                .surName("Doe")
                .companyId(200)
                .emailAddress("john@example.com")
                .build();
        
        when(userDao.validateLoginName("john@example.com")).thenReturn(null);
        
        userService.validateUserBeforeAdd(user);
    }
    
    @Test(expected = WebApplicationException.class)
    public void testValidateUserBeforeAdd_EmptyFirstName() throws Exception {
        User user = User.builder()
                .loginName("john@example.com")
                .firstName("")
                .surName("Doe")
                .companyId(200)
                .emailAddress("john@example.com")
                .build();
        
        when(userDao.validateLoginName("john@example.com")).thenReturn(null);
        
        userService.validateUserBeforeAdd(user);
    }
    
    @Test(expected = WebApplicationException.class)
    public void testValidateUserBeforeAdd_MissingSurName() throws Exception {
        User user = User.builder()
                .loginName("john@example.com")
                .firstName("John")
                .surName(null)
                .companyId(200)
                .emailAddress("john@example.com")
                .build();
        
        when(userDao.validateLoginName("john@example.com")).thenReturn(null);
        
        userService.validateUserBeforeAdd(user);
    }
    
    @Test(expected = WebApplicationException.class)
    public void testValidateUserBeforeAdd_MissingCompanyId() throws Exception {
        User user = User.builder()
                .loginName("john@example.com")
                .firstName("John")
                .surName("Doe")
                .companyId(null)
                .emailAddress("john@example.com")
                .build();
        
        when(userDao.validateLoginName("john@example.com")).thenReturn(null);
        
        userService.validateUserBeforeAdd(user);
    }
    
    @Test(expected = WebApplicationException.class)
    public void testValidateUserBeforeAdd_ZeroCompanyId() throws Exception {
        User user = User.builder()
                .loginName("john@example.com")
                .firstName("John")
                .surName("Doe")
                .companyId(0)
                .emailAddress("john@example.com")
                .build();
        
        when(userDao.validateLoginName("john@example.com")).thenReturn(null);
        
        userService.validateUserBeforeAdd(user);
    }
    
    @Test(expected = WebApplicationException.class)
    public void testValidateUserBeforeAdd_MissingEmail() throws Exception {
        User user = User.builder()
                .loginName("john@example.com")
                .firstName("John")
                .surName("Doe")
                .companyId(200)
                .emailAddress(null)
                .build();
        
        when(userDao.validateLoginName("john@example.com")).thenReturn(null);
        
        userService.validateUserBeforeAdd(user);
    }
    
    @Test(expected = WebApplicationException.class)
    public void testValidateUserBeforeAdd_InvalidEmail() throws Exception {
        User user = User.builder()
                .loginName("john@example.com")
                .firstName("John")
                .surName("Doe")
                .companyId(200)
                .emailAddress("invalid-email")
                .build();
        
        when(userDao.validateLoginName("john@example.com")).thenReturn(null);
        when(emailValidator.validate("invalid-email")).thenReturn(false);
        
        userService.validateUserBeforeAdd(user);
    }
    
    @Test(expected = WebApplicationException.class)
    public void testValidateUserBeforeAdd_InvalidSecondaryEmail() throws Exception {
        User user = User.builder()
                .loginName("john@example.com")
                .firstName("John")
                .surName("Doe")
                .companyId(200)
                .emailAddress("john@example.com")
                .secondaryEmailAddress("invalid-secondary")
                .build();
        
        when(userDao.validateLoginName("john@example.com")).thenReturn(null);
        when(emailValidator.validate("john@example.com")).thenReturn(true);
        when(emailValidator.validate("invalid-secondary")).thenReturn(false);
        
        userService.validateUserBeforeAdd(user);
    }
    
    @Test
    public void testValidateUserBeforeAdd_ValidSecondaryEmail_Success() throws Exception {
        User user = User.builder()
                .loginName("john@example.com")
                .firstName("John")
                .surName("Doe")
                .companyId(200)
                .emailAddress("john@example.com")
                .secondaryEmailAddress("john.doe@backup.com")
                .build();
        
        when(userDao.validateLoginName("john@example.com")).thenReturn(null);
        when(emailValidator.validate("john@example.com")).thenReturn(true);
        when(emailValidator.validate("john.doe@backup.com")).thenReturn(true);
        when(ptuiUserService.getUserDetailsByLogin("john@example.com")).thenReturn(null);
        when(domainWhiteListService.isWhitelistedDomain("john@example.com", 200)).thenReturn(true);
        
        userService.validateUserBeforeAdd(user);
        
        verify(emailValidator).validate("john.doe@backup.com");
    }
    
    @Test(expected = WebApplicationException.class)
    public void testValidateUserBeforeAdd_PTUIUserExists() throws Exception {
        User user = User.builder()
                .loginName("john@example.com")
                .firstName("John")
                .surName("Doe")
                .companyId(200)
                .emailAddress("john@example.com")
                .build();
        
        PTUIUserDetails ptuiUser = new PTUIUserDetails();
        when(userDao.validateLoginName("john@example.com")).thenReturn(null);
        when(emailValidator.validate("john@example.com")).thenReturn(true);
        when(ptuiUserService.getUserDetailsByLogin("john@example.com")).thenReturn(ptuiUser);
        
        userService.validateUserBeforeAdd(user);
    }
    
    @Test(expected = WebApplicationException.class)
    public void testValidateUserBeforeAdd_EmailDomainNotWhitelisted() throws Exception {
        User user = User.builder()
                .loginName("john@blacklisted.com")
                .firstName("John")
                .surName("Doe")
                .companyId(200)
                .emailAddress("john@blacklisted.com")
                .build();
        
        when(userDao.validateLoginName("john@blacklisted.com")).thenReturn(null);
        when(emailValidator.validate("john@blacklisted.com")).thenReturn(true);
        when(ptuiUserService.getUserDetailsByLogin("john@blacklisted.com")).thenReturn(null);
        when(domainWhiteListService.isWhitelistedDomain("john@blacklisted.com", 200)).thenReturn(false);
        
        userService.validateUserBeforeAdd(user);
    }
    
    @Test
    public void testValidateUserBeforeAdd_WithLinkedCompanies_Success() throws Exception {
        User user = User.builder()
                .loginName("john@example.com")
                .firstName("John")
                .surName("Doe")
                .companyId(200)
                .emailAddress("john@example.com")
                .linkedCompanies(new HashSet<>(Arrays.asList(300, 400)))
                .build();
        
        when(userDao.validateLoginName("john@example.com")).thenReturn(null);
        when(emailValidator.validate("john@example.com")).thenReturn(true);
        when(ptuiUserService.getUserDetailsByLogin("john@example.com")).thenReturn(null);
        when(domainWhiteListService.isWhitelistedDomain("john@example.com", 200)).thenReturn(true);
        when(userDao.getNetworkParticipantIdForCompany(200)).thenReturn(1000);
        when(userDao.getAllRelatedINTTRACompanyIds(1000)).thenReturn(Arrays.asList(200, 300, 400));
        
        userService.validateUserBeforeAdd(user);
        
        verify(userDao).getNetworkParticipantIdForCompany(200);
        verify(userDao).getAllRelatedINTTRACompanyIds(1000);
    }
    
    @Test(expected = jakarta.ws.rs.ForbiddenException.class)
    public void testValidateUserBeforeAdd_WithInvalidLinkedCompanies() throws Exception {
        User user = User.builder()
                .loginName("john@example.com")
                .firstName("John")
                .surName("Doe")
                .companyId(200)
                .emailAddress("john@example.com")
                .linkedCompanies(new HashSet<>(Arrays.asList(300, 999)))
                .build();
        
        when(userDao.validateLoginName("john@example.com")).thenReturn(null);
        when(emailValidator.validate("john@example.com")).thenReturn(true);
        when(ptuiUserService.getUserDetailsByLogin("john@example.com")).thenReturn(null);
        when(domainWhiteListService.isWhitelistedDomain("john@example.com", 200)).thenReturn(true);
        when(userDao.getNetworkParticipantIdForCompany(200)).thenReturn(1000);
        when(userDao.getAllRelatedINTTRACompanyIds(1000)).thenReturn(Arrays.asList(200, 300, 400));
        
        userService.validateUserBeforeAdd(user);
    }
    
    @Test
    public void testValidateUserBeforeAdd_EmptyLinkedCompanies_Success() throws Exception {
        User user = User.builder()
                .loginName("john@example.com")
                .firstName("John")
                .surName("Doe")
                .companyId(200)
                .emailAddress("john@example.com")
                .linkedCompanies(new HashSet<>())
                .build();
        
        when(userDao.validateLoginName("john@example.com")).thenReturn(null);
        when(emailValidator.validate("john@example.com")).thenReturn(true);
        when(ptuiUserService.getUserDetailsByLogin("john@example.com")).thenReturn(null);
        when(domainWhiteListService.isWhitelistedDomain("john@example.com", 200)).thenReturn(true);
        
        userService.validateUserBeforeAdd(user);
        
        verify(userDao, never()).getNetworkParticipantIdForCompany(anyInt());
    }

    // ===================== createUser Tests =====================
    
    @Test
    public void testCreateUser_Success() throws Exception {
        User user = User.builder()
                .loginName("john@example.com")
                .firstName("John")
                .surName("Doe")
                .companyId(200)
                .password("password123")
                .build();
        
        User createdUser = User.builder()
                .userId(100)
                .loginName("john@example.com")
                .firstName("John")
                .surName("Doe")
                .companyId(200)
                .password("")
                .build();
        
        User legacyUser = User.builder()
                .legacyUserId(5000)
                .build();
        
        PTUIUserDetails legacyUserDetails = PTUIUserDetails.builder().build();
        
        when(cryptoLib.hash("password123")).thenReturn("hashedPassword");
        when(userDao.addUser(any(User.class))).thenReturn(createdUser);
        when(entitlementsService.getEntitlements("200")).thenReturn(Arrays.asList(
                com.inttra.mercury.entitlements.model.Entitlement.builder().module("Booking").build()));
        when(ptuiUserMgmtService.createUser(any(User.class))).thenReturn(legacyUser);
        when(ptuiUserService.createUser(any(User.class))).thenReturn(legacyUserDetails);
        when(ptuiUserService.buildUserFromLegacyUser(any(PTUIUserDetails.class))).thenReturn(legacyUser);
        when(ptuiUserService.getUserDetailsByUserId(100)).thenReturn(null);
        User userWithNetworkParticipantId = User.builder()
                .userId(100)
                .loginName("john@example.com")
                .firstName("John")
                .surName("Doe")
                .companyId(200)
                .password("")
                .networkParticipantId(300)
                .build();
        when(userDao.getUserById(100)).thenReturn(userWithNetworkParticipantId);
        when(userDao.getUserCompanies(100)).thenReturn(Arrays.asList(UserCompany.builder().inttraCompanyId(200).networkParticipantId(300).preferred(true).build()));
        when(entitlementsService.getEntitlements(anyInt())).thenReturn(new ArrayList<>());
        
        User result = userService.createUser(user);
        
        Assert.assertNotNull(result);
        Assert.assertNull(result.getPassword());
        verify(userDao).addUser(any(User.class));
        verify(ptuiUserMgmtService).createUser(any(User.class));
    }
    
    @Test(expected = WebApplicationException.class)
    public void testCreateUser_WebApplicationException_WithNewUser() throws Exception {
        User user = User.builder()
                .loginName("john@example.com")
                .firstName("John")
                .surName("Doe")
                .companyId(200)
                .emailAddress("john@example.com")
                .password("password123")
                .build();
        
        User createdUser = User.builder()
                .userId(100)
                .companyId(200)
                .build();
        
        when(cryptoLib.hash(anyString())).thenReturn("hashed");
        when(userDao.addUser(any(User.class))).thenReturn(createdUser);
        when(entitlementsService.getEntitlements("200")).thenThrow(new WebApplicationException("Error"));
        
        // When getEntitlements throws exception, createInttraUser fails before returning newUser
        // so deleteUser is NOT called (newUser remains null in createUser)
        userService.createUser(user);
    }
    
    @Test(expected = WebApplicationException.class)
    public void testCreateUser_IllegalArgumentException() throws Exception {
        User user = User.builder()
                .loginName("john@example.com")
                .companyId(200)
                .build();
        
        when(userDao.addUser(any(User.class))).thenThrow(new IllegalArgumentException("Invalid data"));
        
        userService.createUser(user);
    }

    // ===================== checkOFACHit Tests =====================
    
    @Test(expected = WebApplicationException.class)
    public void testCheckOFACHit_HitFound_LegacyUser_NullOfacStatus() throws Exception {
        User user = User.builder()
                .userId(100)
                .legacyUserId(5000)
                .firstName("John")
                .surName("Doe")
                .userStatus("ACTIVE")
                .legacyUser(true)
                .build();
        
        // Use reflection to call ofacHitFound and make it return true
        java.lang.reflect.Method ofacHitFoundMethod = UserService.class.getDeclaredMethod("ofacHitFound", User.class);
        ofacHitFoundMethod.setAccessible(true);
        
        when(userDao.getLatestUserOfacStatusForUserId(100)).thenReturn(null);
        when(rpsService.screenParty(any())).thenReturn(
                PartnerOutboundResponse.builder()
                        .integrationMessageControl(IntegrationMessageControl.builder()
                                .action(Action.FULL_UPDATE)
                                .businessKey(BusinessKey.builder().partnerId("TEST").build())
                                .build())
                        .partnerOut(PartnerOut.builder()
                                .status(RpsStatus.HOLD)
                                .build())
                        .build());
        
        try {
            userService.checkOFACHit(user, "admin");
        } catch (WebApplicationException e) {
            Assert.assertEquals("User OFAC Check Failed", e.getMessage());
            Assert.assertEquals(412, e.getResponse().getStatus());
            verify(tokenService).invalidateActiveOTTForUser(100);
            verify(ptuiUserService).suspendUser(5000);
            verify(userDao).addUserOfacStatus(any(UserOfacStatus.class));
            throw e;
        }
    }
    
    @Test(expected = WebApplicationException.class)
    public void testCheckOFACHit_HitFound_NetworkUser_ExistingOfacStatus() throws Exception {
        User user = User.builder()
                .userId(100)
                .firstName("John")
                .surName("Doe")
                .userStatus("ACTIVE")
                .legacyUser(false)
                .build();
        
        UserOfacStatus existingStatus = UserOfacStatus.builder()
                .userId(100)
                .ofacStatus(OfacStatusType.USER_ACTIVATED)
                .build();
        
        when(userDao.getLatestUserOfacStatusForUserId(100)).thenReturn(existingStatus);
        when(rpsService.screenParty(any())).thenReturn(
                PartnerOutboundResponse.builder()
                        .integrationMessageControl(IntegrationMessageControl.builder()
                                .action(Action.PARTIAL_UPDATE)
                                .businessKey(BusinessKey.builder().partnerId("TEST").build())
                                .build())
                        .partnerOut(PartnerOut.builder()
                                .status(RpsStatus.HOLD)
                                .build())
                        .build());
        when(userDao.getUserById(100)).thenReturn(user);
        doNothing().when(userDao).suspendUser(100);
        
        try {
            userService.checkOFACHit(user, "admin");
        } catch (WebApplicationException e) {
            verify(tokenService).invalidateActiveOTTForUser(100);
            verify(userDao).suspendUser(100);
            verify(userDao).updateUserOfacStatus(any(UserOfacStatus.class));
            Assert.assertEquals(OfacStatusType.USER_REJECTED, existingStatus.getOfacStatus());
            throw e;
        }
    }
    
    @Test(expected = WebApplicationException.class)
    public void testCheckOFACHit_HitFound_StagedUser() throws Exception {
        User user = User.builder()
                .userId(100)
                .firstName("John")
                .surName("Doe")
                .userStatus("STAGED")
                .legacyUser(false)
                .build();
        
        when(userDao.getLatestUserOfacStatusForUserId(100)).thenReturn(null);
        when(rpsService.screenParty(any())).thenReturn(
                PartnerOutboundResponse.builder()
                        .integrationMessageControl(IntegrationMessageControl.builder()
                                .action(Action.FULL_UPDATE)
                                .businessKey(BusinessKey.builder().partnerId("TEST").build())
                                .build())
                        .partnerOut(PartnerOut.builder()
                                .status(RpsStatus.HOLD)
                                .build())
                        .build());
        
        try {
            userService.checkOFACHit(user, "admin");
        } catch (WebApplicationException e) {
            verify(tokenService).invalidateActiveOTTForUser(100);
            verify(userDao, never()).suspendUser(anyInt());
            verify(ptuiUserService, never()).suspendUser(anyInt());
            throw e;
        }
    }
    
    @Test(expected = WebApplicationException.class)
    public void testCheckOFACHit_HitFound_SuspendedUser() throws Exception {
        User user = User.builder()
                .userId(100)
                .firstName("John")
                .surName("Doe")
                .userStatus("SUSPENDED")
                .legacyUser(false)
                .build();
        
        when(userDao.getLatestUserOfacStatusForUserId(100)).thenReturn(null);
        when(rpsService.screenParty(any())).thenReturn(
                PartnerOutboundResponse.builder()
                        .integrationMessageControl(IntegrationMessageControl.builder()
                                .action(Action.FULL_UPDATE)
                                .businessKey(BusinessKey.builder().partnerId("TEST").build())
                                .build())
                        .partnerOut(PartnerOut.builder()
                                .status(RpsStatus.HOLD)
                                .build())
                        .build());
        
        try {
            userService.checkOFACHit(user, "admin");
        } catch (WebApplicationException e) {
            verify(userDao, never()).suspendUser(anyInt());
            throw e;
        }
    }
    
    @Test
    public void testCheckOFACHit_NoHit_NullOfacStatus() throws Exception {
        User user = User.builder()
                .userId(100)
                .firstName("John")
                .surName("Doe")
                .userStatus("ACTIVE")
                .build();
        
        when(userDao.getLatestUserOfacStatusForUserId(100)).thenReturn(null);
        when(rpsService.screenParty(any())).thenReturn(
                PartnerOutboundResponse.builder()
                        .integrationMessageControl(IntegrationMessageControl.builder()
                                .action(Action.PARTIAL_UPDATE)
                                .businessKey(BusinessKey.builder().partnerId("TEST").build())
                                .build())
                        .partnerOut(PartnerOut.builder()
                                .status(RpsStatus.PASS)
                                .build())
                        .build());
        
        boolean result = userService.checkOFACHit(user, "admin");
        
        Assert.assertFalse(result);
        verify(userDao, never()).updateUserOfacStatus(any(UserOfacStatus.class));
    }
    
    @Test
    public void testCheckOFACHit_NoHit_SuspendedUser_ExistingStatus() throws Exception {
        User user = User.builder()
                .userId(100)
                .firstName("John")
                .surName("Doe")
                .userStatus("SUSPENDED")
                .build();
        
        UserOfacStatus existingStatus = UserOfacStatus.builder()
                .userId(100)
                .ofacStatus(OfacStatusType.USER_REJECTED)
                .build();
        
        when(userDao.getLatestUserOfacStatusForUserId(100)).thenReturn(existingStatus);
        when(rpsService.screenParty(any())).thenReturn(
                PartnerOutboundResponse.builder()
                        .integrationMessageControl(IntegrationMessageControl.builder()
                                .action(Action.FULL_UPDATE)
                                .businessKey(BusinessKey.builder().partnerId("TEST").build())
                                .build())
                        .partnerOut(PartnerOut.builder()
                                .status(RpsStatus.PASS)
                                .build())
                        .build());
        
        boolean result = userService.checkOFACHit(user, "admin");
        
        Assert.assertFalse(result);
        Assert.assertEquals(OfacStatusType.USER_ACTIVATED, existingStatus.getOfacStatus());
        verify(userDao).updateUserOfacStatus(existingStatus);
    }
    
    @Test
    public void testCheckOFACHit_NoHit_StagedUser_ExistingStatus() throws Exception {
        User user = User.builder()
                .userId(100)
                .firstName("John")
                .surName("Doe")
                .userStatus("STAGED")
                .build();
        
        UserOfacStatus existingStatus = UserOfacStatus.builder()
                .userId(100)
                .ofacStatus(OfacStatusType.USER_REJECTED)
                .build();
        
        when(userDao.getLatestUserOfacStatusForUserId(100)).thenReturn(existingStatus);
        when(rpsService.screenParty(any())).thenReturn(
                PartnerOutboundResponse.builder()
                        .integrationMessageControl(IntegrationMessageControl.builder()
                                .action(Action.FULL_UPDATE)
                                .businessKey(BusinessKey.builder().partnerId("TEST").build())
                                .build())
                        .partnerOut(PartnerOut.builder()
                                .status(RpsStatus.PASS)
                                .build())
                        .build());
        
        boolean result = userService.checkOFACHit(user, "admin");
        
        Assert.assertFalse(result);
        Assert.assertEquals(OfacStatusType.USER_STAGED, existingStatus.getOfacStatus());
        verify(userDao).updateUserOfacStatus(existingStatus);
    }
    
    @Test
    public void testCheckOFACHit_NoHit_ActiveUser_ExistingStatus() throws Exception {
        User user = User.builder()
                .userId(100)
                .firstName("John")
                .surName("Doe")
                .userStatus("ACTIVE")
                .build();
        
        UserOfacStatus existingStatus = UserOfacStatus.builder()
                .userId(100)
                .ofacStatus(OfacStatusType.USER_REJECTED)
                .build();
        
        when(userDao.getLatestUserOfacStatusForUserId(100)).thenReturn(existingStatus);
        when(rpsService.screenParty(any())).thenReturn(
                PartnerOutboundResponse.builder()
                        .integrationMessageControl(IntegrationMessageControl.builder()
                                .action(Action.FULL_UPDATE)
                                .businessKey(BusinessKey.builder().partnerId("TEST").build())
                                .build())
                        .partnerOut(PartnerOut.builder()
                                .status(RpsStatus.PASS)
                                .build())
                        .build());
        
        boolean result = userService.checkOFACHit(user, "admin");
        
        Assert.assertFalse(result);
        // For ACTIVE users with no hit, status should remain unchanged and updateUserOfacStatus is NOT called
        Assert.assertEquals(OfacStatusType.USER_REJECTED, existingStatus.getOfacStatus());
        verify(userDao, never()).updateUserOfacStatus(existingStatus);
    }
    
    @Test(expected = RuntimeException.class)
    public void testCheckOFACHit_MalformedURLException_NullStatus() throws Exception {
        User user = User.builder()
                .userId(100)
                .firstName("John")
                .surName("Doe")
                .build();
        
        when(userDao.getLatestUserOfacStatusForUserId(100)).thenReturn(null);
        // Throw RuntimeException since screenParty can throw runtime exceptions
        doThrow(new RuntimeException("RPS Service Error")).when(rpsService).screenParty(any());
        
        // RuntimeException is not caught by checkOFACHit, it will bubble up
        userService.checkOFACHit(user, "admin");
    }
    
    // ===================== Helper Methods Tests (using reflection) =====================
    
    @Test
    public void testGetLinkedCompaniesListForUser_WithCompanies() throws Exception {
        User user = User.builder()
                .userId(100)
                .build();
        
        List<UserCompany> userCompanies = Arrays.asList(
                UserCompany.builder().inttraCompanyId(200).build(),
                UserCompany.builder().inttraCompanyId(300).build(),
                UserCompany.builder().inttraCompanyId(400).build()
        );
        
        when(userDao.getUserCompanies(100)).thenReturn(userCompanies);
        
        java.lang.reflect.Method method = UserService.class.getDeclaredMethod("getLinkedCompaniesListForUser", User.class);
        method.setAccessible(true);
        
        @SuppressWarnings("unchecked")
        List<Integer> result = (List<Integer>) method.invoke(userService, user);
        
        Assert.assertNotNull(result);
        Assert.assertEquals(3, result.size());
        Assert.assertTrue(result.contains(200));
        Assert.assertTrue(result.contains(300));
        Assert.assertTrue(result.contains(400));
    }
    
    @Test
    public void testGetLinkedCompaniesListForUser_NullCompanies() throws Exception {
        User user = User.builder()
                .userId(100)
                .build();
        
        when(userDao.getUserCompanies(100)).thenReturn(null);
        
        java.lang.reflect.Method method = UserService.class.getDeclaredMethod("getLinkedCompaniesListForUser", User.class);
        method.setAccessible(true);
        
        @SuppressWarnings("unchecked")
        List<Integer> result = (List<Integer>) method.invoke(userService, user);
        
        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.size());
    }
    
    @Test
    public void testGetLinkedCompaniesListForUser_EmptyCompanies() throws Exception {
        User user = User.builder()
                .userId(100)
                .build();
        
        when(userDao.getUserCompanies(100)).thenReturn(new ArrayList<>());
        
        java.lang.reflect.Method method = UserService.class.getDeclaredMethod("getLinkedCompaniesListForUser", User.class);
        method.setAccessible(true);
        
        @SuppressWarnings("unchecked")
        List<Integer> result = (List<Integer>) method.invoke(userService, user);
        
        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.size());
    }
    
    @Test
    public void testGetLegacyUsersForUserMap_WithUsers() throws Exception {
        User user = User.builder()
                .userId(100)
                .build();
        
        List<User> legacyUsers = Arrays.asList(
                User.builder().companyId(200).legacyUserId(5001).build(),
                User.builder().companyId(300).legacyUserId(5002).build()
        );
        
        when(ptuiUserService.getLegacyUsersForNetworkUser(100)).thenReturn(legacyUsers);
        
        java.lang.reflect.Method method = UserService.class.getDeclaredMethod("getLegacyUsersForUserMap", User.class);
        method.setAccessible(true);
        
        @SuppressWarnings("unchecked")
        Map<Integer, Integer> result = (Map<Integer, Integer>) method.invoke(userService, user);
        
        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        Assert.assertEquals(Integer.valueOf(5001), result.get(200));
        Assert.assertEquals(Integer.valueOf(5002), result.get(300));
    }
    
    @Test
    public void testGetLegacyUsersForUserMap_NullUsers() throws Exception {
        User user = User.builder()
                .userId(100)
                .build();
        
        when(ptuiUserService.getLegacyUsersForNetworkUser(100)).thenReturn(null);
        
        java.lang.reflect.Method method = UserService.class.getDeclaredMethod("getLegacyUsersForUserMap", User.class);
        method.setAccessible(true);
        
        @SuppressWarnings("unchecked")
        Map<Integer, Integer> result = (Map<Integer, Integer>) method.invoke(userService, user);
        
        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.size());
    }
    
    @Test
    public void testGetLegacyUsersForUserMap_EmptyUsers() throws Exception {
        User user = User.builder()
                .userId(100)
                .build();
        
        when(ptuiUserService.getLegacyUsersForNetworkUser(100)).thenReturn(new ArrayList<>());
        
        java.lang.reflect.Method method = UserService.class.getDeclaredMethod("getLegacyUsersForUserMap", User.class);
        method.setAccessible(true);
        
        @SuppressWarnings("unchecked")
        Map<Integer, Integer> result = (Map<Integer, Integer>) method.invoke(userService, user);
        
        Assert.assertNotNull(result);
        Assert.assertEquals(0, result.size());
    }
    
    @Test
    public void testDeleteUnmappedCompanies() throws Exception {
        User user = User.builder()
                .userId(100)
                .companyId(200)
                .build();
        
        List<UserCompany> requestedCompanies = Arrays.asList(
                UserCompany.builder().inttraCompanyId(300).build(),
                UserCompany.builder().inttraCompanyId(400).build()
        );
        
        List<Integer> existingCompanies = Arrays.asList(200, 300, 400, 500);
        
        java.lang.reflect.Method method = UserService.class.getDeclaredMethod(
                "deleteUnmappedCompanies", User.class, List.class, List.class);
        method.setAccessible(true);
        
        method.invoke(userService, user, requestedCompanies, existingCompanies);
        
        // Should delete company 500 (not in requested list)
        verify(userDao).deleteUserCompany(100, 500);
        // Should not delete 200, 300, 400
        verify(userDao, never()).deleteUserCompany(100, 200);
        verify(userDao, never()).deleteUserCompany(100, 300);
        verify(userDao, never()).deleteUserCompany(100, 400);
    }
    
    @Test
    public void testCreateLegacyUserForCompany() throws Exception {
        User user = User.builder()
                .userId(100)
                .loginName("john@example.com")
                .companyId(200)
                .build();
        
        UserCompany userCompany = UserCompany.builder()
                .inttraCompanyId(300)
                .build();
        
        User legacyUser = User.builder()
                .legacyUserId(5000)
                .build();
        
        
PTUIUserDetails legacyUserDetails = PTUIUserDetails.builder().build();
when(ptuiUserMgmtService.createUser(any(User.class))).thenReturn(legacyUser);
when(ptuiUserService.createUser(any(User.class))).thenReturn(legacyUserDetails);
when(ptuiUserService.buildUserFromLegacyUser(any(PTUIUserDetails.class))).thenReturn(legacyUser);
        
        java.lang.reflect.Method method = UserService.class.getDeclaredMethod(
                "createLegacyUserForCompany", User.class, UserCompany.class);
        method.setAccessible(true);
        
        method.invoke(userService, user, userCompany);
        
        verify(ptuiUserMgmtService).createUser(any(User.class));
    }
    
    @Test
    public void testAddUserCompanies_LegacyExists_NotLinked() throws Exception {
        User user = User.builder()
                .userId(100)
                .loginName("john@example.com")
                .companyId(200)
                .networkParticipantId(300)
                .build();
        
        List<UserCompany> userCompanies = Arrays.asList(
                UserCompany.builder().inttraCompanyId(300).preferred(false).build()
        );
        
        Set<String> legacyRoles = new HashSet<>(Arrays.asList("ROLE1"));
        
        // Legacy user exists for company 300
        when(ptuiUserService.getLegacyUsersForNetworkUser(100)).thenReturn(Arrays.asList(
                User.builder().companyId(300).legacyUserId(5001).build()
        ));
        
        // Mock getUserCompanies: 1st call=getLinkedCompaniesListForUser, 2nd=getUserById in deleteUnmappedCompanies, 3rd=final return
        when(userDao.getUserCompanies(100)).thenReturn(
                new ArrayList<>(),  // First call: getLinkedCompaniesListForUser
                Arrays.asList(UserCompany.builder().inttraCompanyId(200).networkParticipantId(300).preferred(true).build()),  // Second call: getUserById needs preferred with NP ID
                userCompanies);  // Third call: final return
        
        // After linking, return user with networkParticipantId
        when(ptuiUserService.getUserDetailsByUserId(100)).thenReturn(null);
        User userWithNpId = User.builder()
                .userId(100)
                .loginName("john@example.com")
                .companyId(200)
                .networkParticipantId(300)
                .build();
        when(userDao.getUserById(100)).thenReturn(userWithNpId);
        when(entitlementsService.getEntitlements(anyInt())).thenReturn(new ArrayList<>());
        
        java.lang.reflect.Method method = UserService.class.getDeclaredMethod(
                "addUserCompanies", User.class, List.class, Set.class);
        method.setAccessible(true);
        
        @SuppressWarnings("unchecked")
        List<UserCompany> result = (List<UserCompany>) method.invoke(userService, user, userCompanies, legacyRoles);
        
        Assert.assertNotNull(result);
        verify(userDao).addUserCompany(any(UserCompany.class));
    }
    
    @Test
    public void testAddUserCompanies_LegacyExists_AlreadyLinked() throws Exception {
        User user = User.builder()
                .userId(100)
                .loginName("john@example.com")
                .companyId(200)
                .networkParticipantId(300)
                .build();
        
        List<UserCompany> userCompanies = Arrays.asList(
                UserCompany.builder().inttraCompanyId(300).preferred(false).build()
        );
        
        Set<String> legacyRoles = new HashSet<>();
        
        // Legacy user exists for company 300
        when(ptuiUserService.getLegacyUsersForNetworkUser(100)).thenReturn(Arrays.asList(
                User.builder().companyId(300).legacyUserId(5001).build()
        ));
        
        // Company already linked
        // Mock getUserCompanies: 1st=getLinkedCompaniesListForUser, 2nd=getUserById needs preferred, 3rd=final return
        when(userDao.getUserCompanies(100)).thenReturn(
                Arrays.asList(UserCompany.builder().inttraCompanyId(300).networkParticipantId(400).preferred(false).build()),  // First call
                Arrays.asList(UserCompany.builder().inttraCompanyId(200).networkParticipantId(300).preferred(true).build()),  // Second call: getUserById needs preferred with NP ID
                Arrays.asList(UserCompany.builder().inttraCompanyId(300).networkParticipantId(400).preferred(false).build()));  // Third call
        
        when(ptuiUserService.getUserDetailsByUserId(100)).thenReturn(null);
        User userWithNpId = User.builder()
                .userId(100)
                .loginName("john@example.com")
                .companyId(200)
                .networkParticipantId(300)
                .build();
        when(userDao.getUserById(100)).thenReturn(userWithNpId);
        when(entitlementsService.getEntitlements(anyInt())).thenReturn(new ArrayList<>());
        
        java.lang.reflect.Method method = UserService.class.getDeclaredMethod(
                "addUserCompanies", User.class, List.class, Set.class);
        method.setAccessible(true);
        
        method.invoke(userService, user, userCompanies, legacyRoles);
        
        verify(userDao).updateUserCompany(any(UserCompany.class));
    }
    
    @Test
    public void testAddUserCompanies_NoLegacy_LinkedInNetwork() throws Exception {
        User user = User.builder()
                .userId(100)
                .loginName("john@example.com")
                .companyId(200)
                .networkParticipantId(300)
                .build();
        
        List<UserCompany> userCompanies = Arrays.asList(
                UserCompany.builder().inttraCompanyId(300).preferred(false).build()
        );
        
        Set<String> legacyRoles = new HashSet<>();
        
        // No legacy user for company 300
        when(ptuiUserService.getLegacyUsersForNetworkUser(100)).thenReturn(new ArrayList<>());
        
        // Company linked in network
        // Mock getUserCompanies: 1st=getLinkedCompaniesListForUser, 2nd=getUserById needs preferred, 3rd=final return
        when(userDao.getUserCompanies(100)).thenReturn(
                Arrays.asList(UserCompany.builder().inttraCompanyId(300).networkParticipantId(400).preferred(false).build()),  // First call
                Arrays.asList(UserCompany.builder().inttraCompanyId(200).networkParticipantId(300).preferred(true).build()),  // Second call: getUserById needs preferred with NP ID
                Arrays.asList(UserCompany.builder().inttraCompanyId(300).networkParticipantId(400).preferred(false).build()));  // Third call
        
        User legacyUser = User.builder().legacyUserId(5000).build();
        
        PTUIUserDetails legacyUserDetails = PTUIUserDetails.builder().build();
        when(ptuiUserMgmtService.createUser(any(User.class))).thenReturn(legacyUser);
        when(ptuiUserService.createUser(any(User.class))).thenReturn(legacyUserDetails);
        when(ptuiUserService.buildUserFromLegacyUser(any(PTUIUserDetails.class))).thenReturn(legacyUser);
        
        when(ptuiUserService.getUserDetailsByUserId(100)).thenReturn(null);
        User userWithNpId = User.builder()
                .userId(100)
                .loginName("john@example.com")
                .companyId(200)
                .networkParticipantId(300)
                .build();
        when(userDao.getUserById(100)).thenReturn(userWithNpId);
        when(entitlementsService.getEntitlements(anyInt())).thenReturn(new ArrayList<>());
        
        java.lang.reflect.Method method = UserService.class.getDeclaredMethod(
                "addUserCompanies", User.class, List.class, Set.class);
        method.setAccessible(true);
        
        method.invoke(userService, user, userCompanies, legacyRoles);
        
        verify(userDao).updateUserCompany(any(UserCompany.class));
        verify(ptuiUserMgmtService).createUser(any(User.class));
    }
    
    @Test
    public void testAddUserCompanies_NoLegacy_NotLinked() throws Exception {
        User user = User.builder()
                .userId(100)
                .loginName("john@example.com")
                .companyId(200)
                .networkParticipantId(300)
                .build();
        
        List<UserCompany> userCompanies = Arrays.asList(
                UserCompany.builder().inttraCompanyId(300).preferred(false).build()
        );
        
        Set<String> legacyRoles = new HashSet<>();
        
        // No legacy user
        when(ptuiUserService.getLegacyUsersForNetworkUser(100)).thenReturn(new ArrayList<>());
        
        // Company not linked
        // Mock getUserCompanies: 1st=getLinkedCompaniesListForUser, 2nd=getUserById needs preferred, 3rd=final return
        when(userDao.getUserCompanies(100)).thenReturn(
                new ArrayList<>(),  // First call: getLinkedCompaniesListForUser
                Arrays.asList(UserCompany.builder().inttraCompanyId(200).networkParticipantId(300).preferred(true).build()),  // Second call: getUserById needs preferred with NP ID
                new ArrayList<>());  // Third call: final return
        
        User legacyUser = User.builder().legacyUserId(5000).build();
        
        PTUIUserDetails legacyUserDetails = PTUIUserDetails.builder().build();
        when(ptuiUserMgmtService.createUser(any(User.class))).thenReturn(legacyUser);
        when(ptuiUserService.createUser(any(User.class))).thenReturn(legacyUserDetails);
        when(ptuiUserService.buildUserFromLegacyUser(any(PTUIUserDetails.class))).thenReturn(legacyUser);
        
        when(ptuiUserService.getUserDetailsByUserId(100)).thenReturn(null);
        User userWithNpId = User.builder()
                .userId(100)
                .loginName("john@example.com")
                .companyId(200)
                .networkParticipantId(300)
                .build();
        when(userDao.getUserById(100)).thenReturn(userWithNpId);
        when(entitlementsService.getEntitlements(anyInt())).thenReturn(new ArrayList<>());
        
        java.lang.reflect.Method method = UserService.class.getDeclaredMethod(
                "addUserCompanies", User.class, List.class, Set.class);
        method.setAccessible(true);
        
        method.invoke(userService, user, userCompanies, legacyRoles);
        
        verify(userDao).addUserCompany(any(UserCompany.class));
        verify(ptuiUserMgmtService).createUser(any(User.class));
    }
    
    @Test(expected = java.lang.reflect.InvocationTargetException.class)
    public void testAddUserCompanies_ExceptionHandling() throws Exception {
        User user = User.builder()
                .userId(100)
                .loginName("john@example.com")
                .build();
        
        List<UserCompany> userCompanies = Arrays.asList(
                UserCompany.builder().inttraCompanyId(300).preferred(false).build()
        );
        
        Set<String> legacyRoles = new HashSet<>();
        
        when(ptuiUserService.getLegacyUsersForNetworkUser(100)).thenThrow(new RuntimeException("Database error"));
        
        java.lang.reflect.Method method = UserService.class.getDeclaredMethod(
                "addUserCompanies", User.class, List.class, Set.class);
        method.setAccessible(true);
        
        method.invoke(userService, user, userCompanies, legacyRoles);
    }
}

