package com.inttra.mercury.user.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.client.AuthClient;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.SecurityResources;
import com.inttra.mercury.configurationservice.service.ConfigurationReadOnlyService;
import com.inttra.mercury.user.model.CookieConsentAttributeType;
import com.inttra.mercury.user.persistence.inttra.model.ESUserContact;
import com.inttra.mercury.user.persistence.mercury.UserDao;
import com.inttra.mercury.user.persistence.mercury.model.LegacyUserDetails;
import com.inttra.mercury.user.persistence.mercury.model.LinkedUser;
import com.inttra.mercury.user.persistence.mercury.model.UserCompany;
import com.inttra.mercury.user.persistence.mercury.model.UserOfacStatus;
import com.inttra.mercury.user.persistence.mercury.model.OfacStatusType;
import com.inttra.mercury.user.service.email.EmailSender;
import com.inttra.mercury.user.service.rps.UserComplianceService;
import com.inttra.mercury.user.utils.EmailValidator;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("UserService Comprehensive Unit Tests")
class UserServiceUnitTest {

    @Mock
    private MercuryUserService mercuryUserService;

    @Mock
    private InttraUserService inttraUserService;

    @Mock
    private EmailValidator emailValidator;

    @Mock
    private EmailSender emailSender;

    @Mock
    private AuthClient authClient;

    @Mock
    private UserDao userDao;

    @Mock
    private ApplicationConfiguration applicationConfiguration;

    @Mock
    private SecurityResources securityResources;

    @Mock
    private UserComplianceService userComplianceService;

    @Mock
    private ConfigurationReadOnlyService configurationReadOnlyService;

    private UserService userService;

    private InttraPrincipal loggedInUser;
    private User testUser;

    @BeforeEach
    void setUp() {
        loggedInUser = new InttraPrincipal();
        loggedInUser.setId("12345");
        loggedInUser.setCompanyId(2000);
        loggedInUser.setNetworkParticipantId(2000);
        loggedInUser.setRoles(new HashSet<>(Arrays.asList("COMPANY_USER_ADMIN")));
        loggedInUser.setPrincipalType("USER");

        testUser = new User();
        testUser.setUserId(12345);
        testUser.setLoginName("test@example.com");
        testUser.setFirstName("Test");
        testUser.setSurName("User");
        testUser.setCompanyId(2000);
        testUser.setEmailAddress("test@example.com");
        testUser.setLegacyUser(false);
        testUser.setIdpProvider("INTTRA");
        testUser.setRoles(new HashSet<>(Arrays.asList("USER_ROLE")));
        testUser.setLegacyRoles(new HashSet<>(Arrays.asList("1001", "1002")));
        testUser.setPreferredLanguage("en");

        // Configure securityResources mock
        when(securityResources.getResetPasswordUri()).thenReturn("http://example.com/reset");
        when(securityResources.getLandingPage()).thenReturn("http://example.com/landing");
        when(securityResources.getResetPasswordLinkExpiryDays()).thenReturn("10");
        when(securityResources.getUserMgmtCommEmailAddress()).thenReturn("noreply@example.com");
        
        // Configure applicationConfiguration to return securityResources
        when(applicationConfiguration.getSecurityResources()).thenReturn(securityResources);
        
        // Manually instantiate UserService to ensure mocks are configured before constructor runs
        userService = new UserService(
            mercuryUserService,
            inttraUserService,
            emailValidator,
            emailSender,
            authClient,
            userDao,
            applicationConfiguration,
            userComplianceService,
            configurationReadOnlyService
        );

        // Default mock behavior for e2ProxyEnabled
        Map<String, String> e2ProxyConfig = new HashMap<>();
        e2ProxyConfig.put("e2ProxyEnabled", "false");
        when(configurationReadOnlyService.getNamedConfiguration("e2ProxyEnabled")).thenReturn(e2ProxyConfig);
    }

    // ==================== createUser Tests ====================

    @Test
    @DisplayName("createUser - Success with e2ProxyEnabled false")
    void testCreateUser_Success() {
        // Arrange
        String token = "test-token";
        when(mercuryUserService.checkLoginExists(anyString(), anyString())).thenReturn(false);
        when(emailValidator.validate(anyString())).thenReturn(true);
        when(userDao.getAllRoles()).thenReturn(Arrays.asList("USER_ROLE"));
        when(userDao.getAllLegacyRoles()).thenReturn(Arrays.asList("1001", "1002"));
        when(mercuryUserService.isWhitelistedDomain(anyString(), anyInt())).thenReturn(true);
        
        User createdUser = new User();
        createdUser.setUserId(12345);
        createdUser.setLoginName("test@example.com");
        createdUser.setPreferredLanguage("en");
        when(inttraUserService.createUser(any(User.class))).thenReturn(createdUser);
        when(mercuryUserService.createUser(any(InttraPrincipal.class), any(User.class))).thenReturn(createdUser);
        
        when(userComplianceService.doCompliance(any(User.class))).thenReturn(true);
        when(mercuryUserService.getLatestUserOfacStatusForUserId(anyInt())).thenReturn(null);
        
        Token oneTimeToken = new Token();
        oneTimeToken.setAccessToken("access123");
        when(authClient.getOneTimeToken(anyString(), anyString())).thenReturn(oneTimeToken);
        
        // Act
        User result = userService.createUser(loggedInUser, testUser, token);

        // Assert
        assertThat(result).isNotNull();
        verify(mercuryUserService).checkLoginExists(testUser.getLoginName(), "INTTRA");
        verify(inttraUserService).createUser(any(User.class));
        verify(mercuryUserService).createUser(any(InttraPrincipal.class), any(User.class));
        verify(userComplianceService).doCompliance(any(User.class));
        verify(emailSender).sendUserActivationEmail(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("createUser - Throws ForbiddenException when e2ProxyEnabled is true")
    void testCreateUser_E2ProxyEnabled() {
        // Arrange
        Map<String, String> e2ProxyConfig = new HashMap<>();
        e2ProxyConfig.put("e2ProxyEnabled", "true");
        when(configurationReadOnlyService.getNamedConfiguration("e2ProxyEnabled")).thenReturn(e2ProxyConfig);

        // Act & Assert
        assertThatThrownBy(() -> userService.createUser(loggedInUser, testUser, "token"))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("E2Proxy");
    }

    @Test
    @DisplayName("createUser - Throws exception when user already exists")
    void testCreateUser_UserAlreadyExists() {
        // Arrange
        when(mercuryUserService.checkLoginExists(anyString(), anyString())).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> userService.createUser(loggedInUser, testUser, "token"))
                .isInstanceOf(WebApplicationException.class)
                .hasMessageContaining("Already Exists");
    }

    @Test
    @DisplayName("createUser - Throws exception when roles are invalid")
    void testCreateUser_InvalidRoles() {
        // Arrange
        when(mercuryUserService.checkLoginExists(anyString(), anyString())).thenReturn(false);
        when(userDao.getAllRoles()).thenReturn(Arrays.asList("VALID_ROLE"));
        when(userDao.getAllLegacyRoles()).thenReturn(Arrays.asList("1001"));

        // Act & Assert
        assertThatThrownBy(() -> userService.createUser(loggedInUser, testUser, "token"))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("Invalid roles");
    }

    @Test
    @DisplayName("createUser - Compliance check fails")
    void testCreateUser_ComplianceCheckFailed() {
        // Arrange
        String token = "test-token";
        when(mercuryUserService.checkLoginExists(anyString(), anyString())).thenReturn(false);
        when(emailValidator.validate(anyString())).thenReturn(true);
        when(userDao.getAllRoles()).thenReturn(Arrays.asList("USER_ROLE"));
        when(userDao.getAllLegacyRoles()).thenReturn(Arrays.asList("1001", "1002"));
        when(mercuryUserService.isWhitelistedDomain(anyString(), anyInt())).thenReturn(true);
        
        User createdUser = new User();
        createdUser.setUserId(12345);
        when(inttraUserService.createUser(any(User.class))).thenReturn(createdUser);
        when(mercuryUserService.createUser(any(InttraPrincipal.class), any(User.class))).thenReturn(createdUser);
        
        when(userComplianceService.doCompliance(any(User.class))).thenReturn(false);
        when(mercuryUserService.getLatestUserOfacStatusForUserId(anyInt())).thenReturn(null);

        // Act
        User result = userService.createUser(loggedInUser, testUser, token);

        // Assert
        assertThat(result).isNotNull();
        verify(mercuryUserService).addUserOfacStatus(any(UserOfacStatus.class));
        verify(emailSender, never()).sendUserActivationEmail(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString());
    }

    // ==================== createSSOUser Tests ====================

    @Test
    @DisplayName("createSSOUser - Success")
    void testCreateSSOUser_Success() {
        // Arrange
        testUser.setIdpProvider("OKTA");
        String token = "test-token";
        when(mercuryUserService.checkLoginExists(anyString(), anyString())).thenReturn(false);
        when(emailValidator.validate(anyString())).thenReturn(true);
        when(mercuryUserService.isWhitelistedDomain(anyString(), anyInt())).thenReturn(true);
        when(authClient.getAuthProviderNames(anyString())).thenReturn(Arrays.asList("OKTA", "INTTRA"));
        
        User createdUser = new User();
        createdUser.setUserId(12345);
        when(inttraUserService.createUser(any(User.class))).thenReturn(createdUser);
        when(mercuryUserService.createUser(any(InttraPrincipal.class), any(User.class))).thenReturn(createdUser);
        when(mercuryUserService.getUserById(anyInt(), anyBoolean())).thenReturn(createdUser);
        
        when(userComplianceService.doCompliance(any(User.class))).thenReturn(true);
        when(mercuryUserService.getLatestUserOfacStatusForUserId(anyInt())).thenReturn(null);

        // Act
        User result = userService.createSSOUser(loggedInUser, testUser, token);

        // Assert
        assertThat(result).isNotNull();
        verify(authClient).getAuthProviderNames(token);
        verify(mercuryUserService).activateUser(any(User.class));
    }

    @Test
    @DisplayName("createSSOUser - Throws exception for invalid auth provider")
    void testCreateSSOUser_InvalidAuthProvider() {
        // Arrange
        testUser.setIdpProvider("INVALID_PROVIDER");
        when(mercuryUserService.checkLoginExists(anyString(), anyString())).thenReturn(false);
        when(authClient.getAuthProviderNames(anyString())).thenReturn(Arrays.asList("OKTA", "INTTRA"));

        // Act & Assert
        assertThatThrownBy(() -> userService.createSSOUser(loggedInUser, testUser, "token"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid Auth Provider");
    }

    // ==================== updateUser Tests ====================

    @Test
    @DisplayName("updateUser - Update legacy user")
    void testUpdateUser_LegacyUser() {
        // Arrange
        testUser.setLegacyUser(true);
        testUser.setLegacyUserId(999);
        
        User updatedUser = new User();
        updatedUser.setUserId(12345);
        when(mercuryUserService.getUserById(anyInt(), anyBoolean())).thenReturn(updatedUser);

        // Act
        User result = userService.updateUser(loggedInUser, 12345, testUser);

        // Assert
        assertThat(result).isNotNull();
        verify(inttraUserService).updateUser(eq(999), anyString(), any(ESUserContact.class), anyList());
        verify(mercuryUserService).updateLegacyUser(any(InttraPrincipal.class), any(User.class));
    }

    @Test
    @DisplayName("updateUser - Update cloud user")
    void testUpdateUser_CloudUser() {
        // Arrange
        testUser.setLegacyUser(false);
        testUser.setLegacyUserId(null);
        
        User updatedUser = new User();
        updatedUser.setUserId(12345);
        when(mercuryUserService.getUserById(anyInt(), anyBoolean())).thenReturn(updatedUser);
        when(mercuryUserService.getUserDetailsByMercuryUserId(anyInt())).thenReturn(new ArrayList<>());

        // Act
        User result = userService.updateUser(loggedInUser, 12345, testUser);

        // Assert
        assertThat(result).isNotNull();
        verify(mercuryUserService).updateMecuryUser(any(InttraPrincipal.class), any(User.class));
        verify(mercuryUserService).updateLegacyUser(any(InttraPrincipal.class), any(User.class));
    }

    // ==================== getUser Tests ====================

    @Test
    @DisplayName("getUser - User gets their own profile")
    void testGetUser_OwnProfile() {
        // Arrange
        loggedInUser.setId("12345");
        when(mercuryUserService.getUserById(12345)).thenReturn(testUser);

        // Act
        User result = userService.getUser(loggedInUser, 12345);

        // Assert
        assertThat(result).isNotNull();
        verify(mercuryUserService).getUserById(12345);
    }

    @Test
    @DisplayName("getUser - INTTRA admin with NETWORK_ADMIN_ROLE")
    void testGetUser_InttraNetworkAdmin() {
        // Arrange
        loggedInUser.setId("99999");
        loggedInUser.setCompanyId(1000);
        loggedInUser.setRoles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")));
        when(mercuryUserService.getUserById(12345)).thenReturn(testUser);

        // Act
        User result = userService.getUser(loggedInUser, 12345);

        // Assert
        assertThat(result).isNotNull();
        verify(mercuryUserService).getUserById(12345);
    }

    @Test
    @DisplayName("getUser - Throws ForbiddenException for unauthorized access")
    void testGetUser_UnauthorizedAccess() {
        // Arrange
        loggedInUser.setId("99999");
        loggedInUser.setCompanyId(2000);
        loggedInUser.setRoles(new HashSet<>(Arrays.asList("USER_ROLE")));

        // Act & Assert
        assertThatThrownBy(() -> userService.getUser(loggedInUser, 12345))
                .isInstanceOf(WebApplicationException.class);
    }

    // ==================== getCompanyAdmins Tests ====================

    @Test
    @DisplayName("getCompanyAdmins - INTTRA admin success")
    void testGetCompanyAdmins_InttraAdmin() {
        // Arrange
        loggedInUser.setCompanyId(1000);
        loggedInUser.setRoles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")));
        List<User> admins = Arrays.asList(testUser);
        when(mercuryUserService.getCompanyAdmins(2000)).thenReturn(admins);

        // Act
        List<User> result = userService.getCompanyAdmins(loggedInUser, 2000);

        // Assert
        assertThat(result).hasSize(1);
        verify(mercuryUserService).getCompanyAdmins(2000);
    }

    @Test
    @DisplayName("getCompanyAdmins - Throws ForbiddenException for unauthorized user")
    void testGetCompanyAdmins_Unauthorized() {
        // Arrange
        loggedInUser.setCompanyId(2000);
        loggedInUser.setNetworkParticipantId(2000);
        loggedInUser.setRoles(new HashSet<>(Arrays.asList("USER_ROLE")));

        // Act & Assert
        assertThatThrownBy(() -> userService.getCompanyAdmins(loggedInUser, 3000))
                .isInstanceOf(WebApplicationException.class);
    }

    // ==================== LinkedUser Tests ====================

    @Test
    @DisplayName("addLinkedUser - Success when e2ProxyEnabled is false")
    void testAddLinkedUser_Success() {
        // Arrange
        LinkedUser linkedUser = new LinkedUser();
        linkedUser.setId(1);
        when(mercuryUserService.addLinkedUser(any(InttraPrincipal.class), anyInt(), anyInt())).thenReturn(linkedUser);

        // Act
        LinkedUser result = userService.addLinkedUser(loggedInUser, 12345, 67890);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1);
        verify(mercuryUserService).addLinkedUser(loggedInUser, 12345, 67890);
    }

    @Test
    @DisplayName("addLinkedUser - Throws ForbiddenException when e2ProxyEnabled is true")
    void testAddLinkedUser_E2ProxyEnabled() {
        // Arrange
        Map<String, String> e2ProxyConfig = new HashMap<>();
        e2ProxyConfig.put("e2ProxyEnabled", "true");
        when(configurationReadOnlyService.getNamedConfiguration("e2ProxyEnabled")).thenReturn(e2ProxyConfig);

        // Act & Assert
        assertThatThrownBy(() -> userService.addLinkedUser(loggedInUser, 12345, 67890))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("E2Proxy");
    }

    @Test
    @DisplayName("updateLinkedUser - Success when e2ProxyEnabled is false")
    void testUpdateLinkedUser_Success() {
        // Arrange
        LinkedUser linkedUser = new LinkedUser();
        linkedUser.setId(1);
        when(mercuryUserService.updateLinkedUser(any(InttraPrincipal.class), any(LinkedUser.class))).thenReturn(linkedUser);

        // Act
        LinkedUser result = userService.updateLinkedUser(loggedInUser, linkedUser);

        // Assert
        assertThat(result).isNotNull();
        verify(mercuryUserService).updateLinkedUser(loggedInUser, linkedUser);
    }

    @Test
    @DisplayName("deleteLinkedUser - Success when e2ProxyEnabled is false")
    void testDeleteLinkedUser_Success() {
        // Arrange
        doNothing().when(mercuryUserService).deleteLinkedUser(anyInt());

        // Act
        userService.deleteLinkedUser(123);

        // Assert
        verify(mercuryUserService).deleteLinkedUser(123);
    }

    @Test
    @DisplayName("getLinkedUserById - Success")
    void testGetLinkedUserById() {
        // Arrange
        LinkedUser linkedUser = new LinkedUser();
        linkedUser.setId(123);
        when(mercuryUserService.getLinkedUserById(123)).thenReturn(linkedUser);

        // Act
        LinkedUser result = userService.getLinkedUserById(123);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(123);
    }

    // ==================== Cookie Consent Tests ====================

    @Test
    @DisplayName("upsertCookieConsentAttributes - Success")
    void testUpsertCookieConsentAttributes_Success() {
        // Arrange
        loggedInUser.setId("12345");
        Map<CookieConsentAttributeType, Object> attributes = new HashMap<>();
        attributes.put(CookieConsentAttributeType.Functional_Cookie_Consent, true);
        attributes.put(CookieConsentAttributeType.Performance_Cookie_Consent, true);

        // Act
        userService.upsertCookieConsentAttributes(loggedInUser, 12345, attributes);

        // Assert
        verify(mercuryUserService).upsertCookieConsentAttributes(12345, attributes);
    }

    @Test
    @DisplayName("upsertCookieConsentAttributes - Throws ForbiddenException for different user")
    void testUpsertCookieConsentAttributes_Forbidden() {
        // Arrange
        loggedInUser.setId("99999");
        Map<CookieConsentAttributeType, Object> attributes = new HashMap<>();
        attributes.put(CookieConsentAttributeType.Functional_Cookie_Consent, true);

        // Act & Assert
        assertThatThrownBy(() -> userService.upsertCookieConsentAttributes(loggedInUser, 12345, attributes))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("Only user can consent for the cookies");
    }

    @Test
    @DisplayName("upsertCookieConsentAttributes - Throws exception when Performance Cookie is true but Functional is false")
    void testUpsertCookieConsentAttributes_InvalidCombination() {
        // Arrange
        loggedInUser.setId("12345");
        Map<CookieConsentAttributeType, Object> attributes = new HashMap<>();
        attributes.put(CookieConsentAttributeType.Functional_Cookie_Consent, false);
        attributes.put(CookieConsentAttributeType.Performance_Cookie_Consent, true);

        // Act & Assert
        assertThatThrownBy(() -> userService.upsertCookieConsentAttributes(loggedInUser, 12345, attributes))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Performance Cookie cannot be set to 'true'");
    }

    @Test
    @DisplayName("getCookieConsentAttributes - Success")
    void testGetCookieConsentAttributes() {
        // Arrange
        loggedInUser.setId("12345");
        when(mercuryUserService.getUserById(12345)).thenReturn(testUser);
        Map<CookieConsentAttributeType, Object> attributes = new HashMap<>();
        attributes.put(CookieConsentAttributeType.Functional_Cookie_Consent, true);
        when(mercuryUserService.getCookieConsentAttributes(any(User.class))).thenReturn(attributes);

        // Act
        Map<CookieConsentAttributeType, Object> result = userService.getCookieConsentAttributes(loggedInUser, 12345);

        // Assert
        assertThat(result).isNotEmpty();
        assertThat(result).containsKey(CookieConsentAttributeType.Functional_Cookie_Consent);
    }

    // ==================== Email and Validation Tests ====================

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - Delegates to MercuryUserService")
    void testGetInttraCompanyIdForUserLogin() {
        // Arrange
        when(mercuryUserService.getInttraCompanyIdForUserLogin("test@example.com")).thenReturn("2000");

        // Act
        String result = userService.getInttraCompanyIdForUserLogin("test@example.com");

        // Assert
        assertThat(result).isEqualTo("2000");
        verify(mercuryUserService).getInttraCompanyIdForUserLogin("test@example.com");
    }

    @Test
    @DisplayName("validateUserEmailAddress - Valid email")
    void testValidateUserEmailAddress_Valid() {
        // Arrange
        when(emailValidator.validate("test@example.com")).thenReturn(true);

        // Act
        boolean result = userService.validateUserEmailAddress("test@example.com");

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("emailAddressExists - Email exists")
    void testEmailAddressExists_True() {
        // Arrange
        when(mercuryUserService.emailAddressExists("test@example.com")).thenReturn(true);

        // Act
        boolean result = userService.emailAddressExists("test@example.com");

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("validateEmailAddress - Valid email")
    void testValidateEmailAddress_Valid() {
        // Arrange
        when(emailValidator.validate("test@example.com")).thenReturn(true);

        // Act
        boolean result = userService.validateEmailAddress("test@example.com");

        // Assert
        assertThat(result).isTrue();
    }

    // ==================== User Company Tests ====================

    @Test
    @DisplayName("upsertUserCompanies - Success with linked companies")
    void testUpsertUserCompanies_Success() {
        // Arrange
        testUser.setLinkedCompanies(new HashSet<>(Arrays.asList(3000, 4000)));
        testUser.setUserId(12345);
        
        when(mercuryUserService.getCompaniesFromLegacyUser(12345)).thenReturn(new HashSet<>());
        when(mercuryUserService.getUserLinkedCompanies(12345)).thenReturn(new HashSet<>());
        
        User createdUser = new User();
        createdUser.setLegacyUserId(999);
        when(inttraUserService.createUser(any(User.class))).thenReturn(createdUser);

        // Act
        userService.upsertUserCompanies(loggedInUser, testUser);

        // Assert
        verify(mercuryUserService, times(2)).addUserCompany(any(UserCompany.class), eq(12345));
        verify(inttraUserService, times(2)).createUser(any(User.class));
        verify(mercuryUserService, times(2)).createLegacyUser(any(User.class));
    }

    @Test
    @DisplayName("getUserCompanies - Returns list of companies")
    void testGetUserCompanies() {
        // Arrange
        List<UserCompany> companies = Arrays.asList(
                UserCompany.builder().inttraCompanyId(2000).build(),
                UserCompany.builder().inttraCompanyId(3000).build()
        );
        when(mercuryUserService.getUserCompanies(12345)).thenReturn(companies);

        // Act
        List<UserCompany> result = userService.getUserCompanies(12345);

        // Assert
        assertThat(result).hasSize(2);
        verify(mercuryUserService).getUserCompanies(12345);
    }

    // ==================== Other Methods Tests ====================

    @Test
    @DisplayName("updatePayCargoLegal - Success")
    void testUpdatePayCargoLegal() {
        // Arrange
        when(mercuryUserService.updatePayCargoLegal(any(User.class), eq(true))).thenReturn(true);

        // Act
        boolean result = userService.updatePayCargoLegal(testUser, true);

        // Assert
        assertThat(result).isTrue();
        verify(mercuryUserService).updatePayCargoLegal(testUser, true);
    }

    @Test
    @DisplayName("removeUser - Success")
    void testRemoveUser() {
        // Arrange
        doNothing().when(mercuryUserService).removeUser(12345);

        // Act
        userService.removeUser(12345);

        // Assert
        verify(mercuryUserService).removeUser(12345);
    }

    @Test
    @DisplayName("getUserInternal - Returns user")
    void testGetUserInternal() {
        // Arrange
        when(mercuryUserService.getUserById(12345)).thenReturn(testUser);

        // Act
        User result = userService.getUserInternal(12345);

        // Assert
        assertThat(result).isNotNull();
        verify(mercuryUserService).getUserById(12345);
    }

    @Test
    @DisplayName("getUserByLoginName - Returns user")
    void testGetUserByLoginName() {
        // Arrange
        when(mercuryUserService.getUserByLoginName("test@example.com")).thenReturn(testUser);

        // Act
        User result = userService.getUserByLoginName("test@example.com");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getLoginName()).isEqualTo("test@example.com");
    }

    @Test
    @DisplayName("getE2ProxyEnabledStatus - Returns true when enabled")
    void testGetE2ProxyEnabledStatus_True() {
        // Arrange
        Map<String, String> config = new HashMap<>();
        config.put("e2ProxyEnabled", "true");
        when(configurationReadOnlyService.getNamedConfiguration("e2ProxyEnabled")).thenReturn(config);

        // Act
        boolean result = userService.getE2ProxyEnabledStatus();

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("getE2ProxyEnabledStatus - Returns false when disabled")
    void testGetE2ProxyEnabledStatus_False() {
        // Arrange
        Map<String, String> config = new HashMap<>();
        config.put("e2ProxyEnabled", "false");
        when(configurationReadOnlyService.getNamedConfiguration("e2ProxyEnabled")).thenReturn(config);

        // Act
        boolean result = userService.getE2ProxyEnabledStatus();

        // Assert
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("getLinkedUsersForInttraCompanyId - Returns list")
    void testGetLinkedUsersForInttraCompanyId() {
        // Arrange
        List<UserCompany> userCompanies = Arrays.asList(
                UserCompany.builder().inttraCompanyId(2000).build()
        );
        when(userDao.getUserListBasedOnInttraCompanyIdPreferredZero(2000)).thenReturn(userCompanies);

        // Act
        List<UserCompany> result = userService.getLinkedUsersForInttraCompanyId(2000);

        // Assert
        assertThat(result).hasSize(1);
        verify(userDao).getUserListBasedOnInttraCompanyIdPreferredZero(2000);
    }

    @Test
    @DisplayName("getPreferredOneUserDetails - Returns company ID")
    void testGetPreferredOneUserDetails() {
        // Arrange
        when(userDao.getInttracompanyIdForUserWithPreferredCompany(12345)).thenReturn(2000);

        // Act
        int result = userService.getPreferredOneUserDetails(12345);

        // Assert
        assertThat(result).isEqualTo(2000);
        verify(userDao).getInttracompanyIdForUserWithPreferredCompany(12345);
    }

    @Test
    @DisplayName("deleteUserCompanyById - Success")
    void testDeleteUserCompanyById() {
        // Arrange
        doNothing().when(userDao).deleteUserCompanyById(123);

        // Act
        userService.deleteUserCompanyById(123);

        // Assert
        verify(userDao).deleteUserCompanyById(123);
    }

    // ==================== validateUserBeforeAdd Tests ====================

    @Test
    @DisplayName("validateUserBeforeAdd - Success with all valid data")
    void testValidateUserBeforeAdd_Success() {
        // Arrange
        when(mercuryUserService.checkLoginExists(anyString(), anyString())).thenReturn(false);
        when(emailValidator.validate(anyString())).thenReturn(true);
        when(mercuryUserService.isWhitelistedDomain(anyString(), anyInt())).thenReturn(true);

        // Act & Assert - should not throw exception
        userService.validateUserBeforeAdd(testUser);
        
        verify(mercuryUserService).checkLoginExists("test@example.com", "INTTRA");
        verify(emailValidator).validate("test@example.com");
        verify(mercuryUserService).isWhitelistedDomain("test@example.com", 2000);
    }

    @Test
    @DisplayName("validateUserBeforeAdd - Throws exception for existing login name")
    void testValidateUserBeforeAdd_LoginNameExists() {
        // Arrange
        when(mercuryUserService.checkLoginExists(anyString(), anyString())).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> userService.validateUserBeforeAdd(testUser))
                .isInstanceOf(WebApplicationException.class)
                .hasMessageContaining("Already Exists");
    }

    @Test
    @DisplayName("validateUserBeforeAdd - Throws exception for null company ID")
    void testValidateUserBeforeAdd_NullCompanyId() {
        // Arrange
        testUser.setCompanyId(null);
        when(mercuryUserService.checkLoginExists(anyString(), anyString())).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> userService.validateUserBeforeAdd(testUser))
                .isInstanceOf(WebApplicationException.class)
                .hasMessageContaining("Missing Company Id");
    }

    @Test
    @DisplayName("validateUserBeforeAdd - Throws exception for invalid email")
    void testValidateUserBeforeAdd_InvalidEmail() {
        // Arrange
        when(mercuryUserService.checkLoginExists(anyString(), anyString())).thenReturn(false);
        when(emailValidator.validate(anyString())).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> userService.validateUserBeforeAdd(testUser))
                .isInstanceOf(WebApplicationException.class)
                .hasMessageContaining("should be valid");
    }

    @Test
    @DisplayName("validateUserBeforeAdd - Throws exception for domain whitelist violation")
    void testValidateUserBeforeAdd_DomainWhitelistViolation() {
        // Arrange
        when(mercuryUserService.checkLoginExists(anyString(), anyString())).thenReturn(false);
        when(emailValidator.validate(anyString())).thenReturn(true);
        when(mercuryUserService.isWhitelistedDomain(anyString(), anyInt())).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> userService.validateUserBeforeAdd(testUser))
                .isInstanceOf(WebApplicationException.class)
                .hasMessageContaining("not whitelisted");
    }
}
