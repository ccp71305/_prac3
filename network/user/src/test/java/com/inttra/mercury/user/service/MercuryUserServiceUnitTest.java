package com.inttra.mercury.user.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.model.UserAttribute;
import com.inttra.mercury.security.CryptoLib;
import com.inttra.mercury.user.model.CompanyDomainWhitelist;
import com.inttra.mercury.user.model.AccountUser;
import com.inttra.mercury.user.model.CookieConsentAttributeType;
import com.inttra.mercury.user.persistence.mercury.LegacyUserDao;
import com.inttra.mercury.user.persistence.mercury.UserDao;
import com.inttra.mercury.user.persistence.mercury.model.Entitlement;
import com.inttra.mercury.user.persistence.mercury.model.LegacyUserDetails;
import com.inttra.mercury.user.persistence.mercury.model.LinkedUser;
import com.inttra.mercury.user.persistence.mercury.model.UserCompany;
import com.inttra.mercury.user.persistence.mercury.model.UserOfacStatus;
import com.inttra.mercury.user.persistence.mercury.model.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("MercuryUserService - Unit Tests")
class MercuryUserServiceUnitTest {

    @Mock
    private UserDao userDao;

    @Mock
    private LegacyUserDao legacyUserDao;

    @Mock
    private CryptoLib cryptoLib;

    @InjectMocks
    private MercuryUserService service;

    private InttraPrincipal principal;
    private User testUser;

    @BeforeEach
    void setUp() {
        principal = new InttraPrincipal();
        principal.setId("123");
        principal.setCompanyId(1000);

        testUser = User.builder()
                .userId(100)
                .loginName("testuser")
                .emailAddress("test@example.com")
                .firstName("Test")
                .surName("User")
                .companyId(1000)
                .networkParticipantId(500)
                .password("testPassword")
                .userStatus("ACTIVE")
                .roles(new HashSet<>(Arrays.asList("NETWORK_USER")))
                .legacyRoles(new HashSet<>(Arrays.asList("LEGACY_ROLE")))
                .linkedCompanies(new HashSet<>(Arrays.asList(1001, 1002)))
                .build();
    }

    // ==================== createUser Tests ====================

    @Test
    @DisplayName("createUser - with valid user - should create mercury and legacy user")
    void createUser_withValidUser_shouldCreateBothUsers() {
        User newUser = User.builder()
                .loginName("newuser")
                .password("password")
                .companyId(1000)
                .userId(100)
                .build();

        when(cryptoLib.hash(anyString())).thenReturn("hashedPassword");
        when(userDao.addUser(any(InttraPrincipal.class), any(User.class))).thenReturn(newUser);
        when(userDao.prepUserForUpsert(any(User.class))).thenReturn(newUser);

        User result = service.createUser(principal, newUser);

        assertNotNull(result);
        verify(cryptoLib).hash("password");
        verify(userDao).addUser(any(InttraPrincipal.class), any(User.class));
        verify(legacyUserDao).createLegacyUser(any(User.class));
        verify(userDao).prepUserForUpsert(any(User.class));
    }

    @Test
    @DisplayName("createUser - with null password - should not hash password")
    void createUser_withNullPassword_shouldNotHashPassword() {
        User newUser = User.builder()
                .loginName("newuser")
                .companyId(1000)
                .userId(100)
                .build();

        when(userDao.addUser(any(InttraPrincipal.class), any(User.class))).thenReturn(newUser);
        when(userDao.prepUserForUpsert(any(User.class))).thenReturn(newUser);

        User result = service.createUser(principal, newUser);

        assertNotNull(result);
        verify(cryptoLib, never()).hash(anyString());
    }

    @Test
    @DisplayName("createUser - with empty password - should not hash password")
    void createUser_withEmptyPassword_shouldNotHashPassword() {
        User newUser = User.builder()
                .loginName("newuser")
                .password("")
                .companyId(1000)
                .userId(100)
                .build();

        when(userDao.addUser(any(InttraPrincipal.class), any(User.class))).thenReturn(newUser);
        when(userDao.prepUserForUpsert(any(User.class))).thenReturn(newUser);

        User result = service.createUser(principal, newUser);

        assertNotNull(result);
        verify(cryptoLib, never()).hash(anyString());
    }

    @Test
    @DisplayName("createUser - when mercury creation fails - should throw RuntimeException")
    void createUser_whenMercuryCreationFails_shouldThrowRuntimeException() {
        User newUser = User.builder()
                .loginName("newuser")
                .companyId(1000)
                .build();

        when(userDao.addUser(any(InttraPrincipal.class), any(User.class)))
                .thenThrow(new RuntimeException("Database error"));

        assertThrows(RuntimeException.class, () -> service.createUser(principal, newUser));
    }

    @Test
    @DisplayName("createUser - when legacy creation fails - should throw RuntimeException")
    void createUser_whenLegacyCreationFails_shouldThrowRuntimeException() {
        User newUser = User.builder()
                .loginName("newuser")
                .companyId(1000)
                .userId(100)
                .build();

        when(userDao.addUser(any(InttraPrincipal.class), any(User.class))).thenReturn(newUser);
        doThrow(new RuntimeException("Legacy creation failed")).when(legacyUserDao).createLegacyUser(any(User.class));

        assertThrows(RuntimeException.class, () -> service.createUser(principal, newUser));
    }

    // ==================== updateMecuryUser Tests ====================

    @Test
    @DisplayName("updateMecuryUser - when user not found - should throw WebApplicationException")
    void updateMecuryUser_whenUserNotFound_shouldThrowWebApplicationException() {
        testUser.setUserId(999);
        when(userDao.getUserById(eq(999), anyBoolean())).thenReturn(null);
        when(legacyUserDao.getUserDetails(eq(999))).thenReturn(null);

        assertThrows(WebApplicationException.class,
                () -> service.updateMecuryUser(principal, testUser));
    }

    @Test
    @DisplayName("updateMecuryUser - with profile changes - should update profile")
    void updateMecuryUser_withProfileChanges_shouldUpdateProfile() {
        User existingUser = User.builder()
                .userId(100)
                .firstName("OldName")
                .companyId(1000)
                .networkParticipantId(500)
                .build();

        testUser.setFirstName("NewName");

        when(userDao.getUserById(eq(100), anyBoolean())).thenReturn(existingUser);
        when(legacyUserDao.getUserDetails(eq(100))).thenReturn(null);
        setupUserCompaniesForPrepareUser();
        when(userDao.getEntitlementModules(anyString())).thenReturn(new HashSet<>());
        when(userDao.getUserRoles(anyInt())).thenReturn(Collections.emptyList());

        User result = service.updateMecuryUser(principal, testUser);

        verify(userDao).updateUserProfile(any(User.class));
        assertNotNull(result);
    }

    @Test
    @DisplayName("updateMecuryUser - with role changes - should update roles")
    void updateMecuryUser_withRoleChanges_shouldUpdateRoles() {
        User existingUser = User.builder()
                .userId(100)
                .firstName("Test")
                .roles(new HashSet<>(Arrays.asList("OLD_ROLE")))
                .companyId(1000)
                .networkParticipantId(500)
                .build();

        testUser.setRoles(new HashSet<>(Arrays.asList("NEW_ROLE")));

        when(userDao.getUserById(eq(100), anyBoolean())).thenReturn(existingUser);
        when(legacyUserDao.getUserDetails(eq(100))).thenReturn(null);
        setupUserCompaniesForPrepareUser();
        when(userDao.getEntitlementModules(anyString())).thenReturn(new HashSet<>());
        when(userDao.getUserRoles(anyInt())).thenReturn(Collections.emptyList());

        User result = service.updateMecuryUser(principal, testUser);

        verify(userDao).updateUserRoles(eq(100), any(List.class));
        assertNotNull(result);
    }

    @Test
    @DisplayName("updateMecuryUser - with linked company changes - should update successfully")
    void updateMecuryUser_withLinkedCompanyChanges_shouldUpdateSuccessfully() {
        User existingUser = User.builder()
                .userId(100)
                .firstName("Test")
                .surName("User")
                .emailAddress("test@example.com")
                .roles(new HashSet<>(Arrays.asList("NETWORK_USER")))
                .linkedCompanies(new HashSet<>(Arrays.asList(1001)))
                .companyId(1001)  // Different from INTTRA_ADMIN
                .networkParticipantId(500)
                .build();

        testUser.setFirstName("Test");
        testUser.setSurName("User");
        testUser.setEmailAddress("test@example.com");
        testUser.setCompanyId(1001);
        testUser.setLinkedCompanies(new HashSet<>(Arrays.asList(1002, 1003)));

        when(userDao.getUserById(eq(100), anyBoolean())).thenReturn(existingUser);
        when(legacyUserDao.getUserDetails(eq(100))).thenReturn(null);
        setupUserCompaniesForPrepareUser();
        when(userDao.getEntitlementModules(anyString())).thenReturn(new HashSet<>());
        when(userDao.getUserRoles(anyInt())).thenReturn(Collections.emptyList());

        User result = service.updateMecuryUser(principal, testUser);

        assertNotNull(result);
    }

    @Test
    @DisplayName("updateMecuryUser - with null roles - should not fail")
    void updateMecuryUser_withNullRoles_shouldNotFail() {
        User existingUser = User.builder()
                .userId(100)
                .firstName("Test")
                .companyId(1000)
                .networkParticipantId(500)
                .build();

        testUser.setRoles(null);

        when(userDao.getUserById(eq(100), anyBoolean())).thenReturn(existingUser);
        when(legacyUserDao.getUserDetails(eq(100))).thenReturn(null);
        setupUserCompaniesForPrepareUser();
        when(userDao.getEntitlementModules(anyString())).thenReturn(new HashSet<>());
        when(userDao.getUserRoles(anyInt())).thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> service.updateMecuryUser(principal, testUser));
    }

    @Test
    @DisplayName("updateMecuryUser - for INTTRA_ADMIN company - should not update linked companies")
    void updateMecuryUser_forInttraAdmin_shouldNotUpdateLinkedCompanies() {
        User existingUser = User.builder()
                .userId(100)
                .firstName("OldName")
                .companyId(1000)
                .networkParticipantId(500)
                .build();

        testUser.setFirstName("NewName");
        testUser.setCompanyId(1000); // INTTRA_ADMIN = 1000
        testUser.setLinkedCompanies(new HashSet<>(Arrays.asList(1001, 1002)));

        when(userDao.getUserById(eq(100), anyBoolean())).thenReturn(existingUser);
        when(legacyUserDao.getUserDetails(eq(100))).thenReturn(null);
        setupUserCompaniesForPrepareUser();
        when(userDao.getEntitlementModules(anyString())).thenReturn(new HashSet<>());
        when(userDao.getUserRoles(anyInt())).thenReturn(Collections.emptyList());

        User result = service.updateMecuryUser(principal, testUser);

        verify(userDao).updateUserProfile(any(User.class));
        verify(userDao, never()).updateUserLinkedCompanies(anyInt(), any(List.class));
        assertNotNull(result);
    }

    // ==================== updateLegacyUser Tests ====================

    @Test
    @DisplayName("updateLegacyUser - with valid legacy user id - should update")
    void updateLegacyUser_withValidLegacyUserId_shouldUpdate() {
        testUser.setLegacyUserId(200);

        service.updateLegacyUser(principal, testUser);

        verify(legacyUserDao).updateLegacyUser(any(User.class));
        assertNotNull(testUser.getLastModifiedBy());
        assertNotNull(testUser.getLastModifiedDateUtc());
    }

    @Test
    @DisplayName("updateLegacyUser - with null legacy user id - should not update")
    void updateLegacyUser_withNullLegacyUserId_shouldNotUpdate() {
        testUser.setLegacyUserId(null);

        service.updateLegacyUser(principal, testUser);

        verify(legacyUserDao, never()).updateLegacyUser(any(User.class));
    }

    @Test
    @DisplayName("updateLegacyUser - with zero legacy user id - should not update")
    void updateLegacyUser_withZeroLegacyUserId_shouldNotUpdate() {
        testUser.setLegacyUserId(0);

        service.updateLegacyUser(principal, testUser);

        verify(legacyUserDao, never()).updateLegacyUser(any(User.class));
    }

    // ==================== getUserDetailsByMercuryUserId Tests ====================

    @Test
    @DisplayName("getUserDetailsByMercuryUserId - with valid user id - should return details")
    void getUserDetailsByMercuryUserId_withValidUserId_shouldReturnDetails() {
        List<LegacyUserDetails> expected = Arrays.asList(new LegacyUserDetails());
        when(legacyUserDao.getUserDetailsByNewUserId(100)).thenReturn(expected);

        List<LegacyUserDetails> result = service.getUserDetailsByMercuryUserId(100);

        assertEquals(expected, result);
        verify(legacyUserDao).getUserDetailsByNewUserId(100);
    }

    // ==================== createLegacyUser Tests ====================

    @Test
    @DisplayName("createLegacyUser - with valid user - should create with modified login name")
    void createLegacyUser_withValidUser_shouldCreateWithModifiedLoginName() {
        testUser.setLoginName("testuser");
        testUser.setCompanyId(1000);

        service.createLegacyUser(testUser);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(legacyUserDao).createLegacyUser(captor.capture());
        assertEquals("1000_testuser", captor.getValue().getLoginName());
    }

    // ==================== getInttraCompanyIdForUserLogin Tests ====================

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - with valid login - should return company id")
    void getInttraCompanyIdForUserLogin_withValidLogin_shouldReturnCompanyId() {
        when(userDao.getInttraCompanyIdForUserLogin("testuser")).thenReturn("1000");

        String result = service.getInttraCompanyIdForUserLogin("testuser");

        verify(userDao).getInttraCompanyIdForUserLogin("testuser");
    }

    // ==================== emailAddressExists Tests ====================

    @Test
    @DisplayName("emailAddressExists - when email exists - should return true")
    void emailAddressExists_whenEmailExists_shouldReturnTrue() {
        when(userDao.getUserByLoginName("test@example.com")).thenReturn(testUser);

        boolean result = service.emailAddressExists("test@example.com");

        assertTrue(result);
    }

    @Test
    @DisplayName("emailAddressExists - when email does not exist - should return false")
    void emailAddressExists_whenEmailDoesNotExist_shouldReturnFalse() {
        when(userDao.getUserByLoginName("notfound@example.com")).thenReturn(null);

        boolean result = service.emailAddressExists("notfound@example.com");

        assertFalse(result);
    }

    // ==================== getUserDetailsByLogin Tests ====================

    @Test
    @DisplayName("getUserDetailsByLogin - with valid login - should return details")
    void getUserDetailsByLogin_withValidLogin_shouldReturnDetails() {
        LegacyUserDetails expected = new LegacyUserDetails();
        when(legacyUserDao.getUserDetailsForLoginName("testuser")).thenReturn(expected);

        LegacyUserDetails result = service.getUserDetailsByLogin("testuser");

        assertEquals(expected, result);
    }

    // ==================== checkLoginExists Tests ====================

    @Test
    @DisplayName("checkLoginExists - when login exists - should return true")
    void checkLoginExists_whenLoginExists_shouldReturnTrue() {
        when(userDao.validateLoginName("testuser", "email")).thenReturn(testUser);

        boolean result = service.checkLoginExists("testuser", "email");

        assertTrue(result);
    }

    @Test
    @DisplayName("checkLoginExists - when login does not exist - should return false")
    void checkLoginExists_whenLoginDoesNotExist_shouldReturnFalse() {
        when(userDao.validateLoginName("notfound", "email")).thenReturn(null);

        boolean result = service.checkLoginExists("notfound", "email");

        assertFalse(result);
    }

    @Test
    @DisplayName("checkLoginExists - with null login name - should throw WebApplicationException")
    void checkLoginExists_withNullLoginName_shouldThrowWebApplicationException() {
        assertThrows(WebApplicationException.class,
                () -> service.checkLoginExists(null, "email"));
    }

    @Test
    @DisplayName("checkLoginExists - with empty login name - should throw WebApplicationException")
    void checkLoginExists_withEmptyLoginName_shouldThrowWebApplicationException() {
        assertThrows(WebApplicationException.class,
                () -> service.checkLoginExists("", "email"));
    }

    @Test
    @DisplayName("checkLoginExists - with null idp provider - should throw WebApplicationException")
    void checkLoginExists_withNullIdpProvider_shouldThrowWebApplicationException() {
        assertThrows(WebApplicationException.class,
                () -> service.checkLoginExists("testuser", null));
    }

    @Test
    @DisplayName("checkLoginExists - with empty idp provider - should throw WebApplicationException")
    void checkLoginExists_withEmptyIdpProvider_shouldThrowWebApplicationException() {
        assertThrows(WebApplicationException.class,
                () -> service.checkLoginExists("testuser", ""));
    }

    // ==================== getUserStatus Tests ====================

    @ParameterizedTest
    @ValueSource(strings = {"ACT", "LKD", "SUS", "DEL"})
    @DisplayName("getUserStatus - with valid legacy status - should return correct status")
    void getUserStatus_withValidLegacyStatus_shouldReturnCorrectStatus(String legacyStatus) {
        LegacyUserDetails details = new LegacyUserDetails();
        details.setUserAccountStatus(legacyStatus);
        details.setLoginName("test");
        details.setInttraCompanyId("1000");
        details.setUserId(100);

        when(legacyUserDao.getUserDetails(100)).thenReturn(details);
        when(userDao.getEntitlements("1000")).thenReturn(Collections.emptyList());

        User result = service.getUserById(100);

        assertNotNull(result);
        assertNotNull(result.getUserStatus());
    }

    // ==================== getCompaniesFromLegacyUser Tests ====================

    @Test
    @DisplayName("getCompaniesFromLegacyUser - with valid user - should return companies")
    void getCompaniesFromLegacyUser_withValidUser_shouldReturnCompanies() {
        Set<Integer> expected = new HashSet<>(Arrays.asList(1000, 1001));
        when(legacyUserDao.getCompaniesFromLegacyUser(100)).thenReturn(expected);

        Set<Integer> result = service.getCompaniesFromLegacyUser(100);

        assertEquals(expected, result);
    }

    @Test
    @DisplayName("getCompaniesFromLegacyUser - when null returned - should return empty set")
    void getCompaniesFromLegacyUser_whenNullReturned_shouldReturnEmptySet() {
        when(legacyUserDao.getCompaniesFromLegacyUser(100)).thenReturn(null);

        Set<Integer> result = service.getCompaniesFromLegacyUser(100);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ==================== getUserLinkedCompanies Tests ====================

    @Test
    @DisplayName("getUserLinkedCompanies - with linked companies - should return non-preferred companies")
    void getUserLinkedCompanies_withLinkedCompanies_shouldReturnNonPreferredCompanies() {
        List<UserCompany> companies = Arrays.asList(
                UserCompany.builder().inttraCompanyId(1000).preferred(true).build(),
                UserCompany.builder().inttraCompanyId(1001).preferred(false).build(),
                UserCompany.builder().inttraCompanyId(1002).preferred(false).build()
        );
        when(userDao.getUserCompanies(100, true)).thenReturn(companies);

        Set<Integer> result = service.getUserLinkedCompanies(100);

        assertEquals(2, result.size());
        assertTrue(result.contains(1001));
        assertTrue(result.contains(1002));
        assertFalse(result.contains(1000));
    }

    @Test
    @DisplayName("getUserLinkedCompanies - when null returned - should return empty set")
    void getUserLinkedCompanies_whenNullReturned_shouldReturnEmptySet() {
        when(userDao.getUserCompanies(100, true)).thenReturn(null);

        Set<Integer> result = service.getUserLinkedCompanies(100);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ==================== getUserCompanies Tests ====================

    @Test
    @DisplayName("getUserCompanies - with valid user - should return companies")
    void getUserCompanies_withValidUser_shouldReturnCompanies() {
        List<UserCompany> expected = Arrays.asList(new UserCompany());
        when(userDao.getUserCompanies(100, true)).thenReturn(expected);

        List<UserCompany> result = service.getUserCompanies(100);

        assertEquals(expected, result);
    }

    // ==================== addUserCompany Tests ====================

    @Test
    @DisplayName("addUserCompany - with valid company - should set user id and add")
    void addUserCompany_withValidCompany_shouldSetUserIdAndAdd() {
        UserCompany company = UserCompany.builder().inttraCompanyId(1001).build();

        service.addUserCompany(company, 100);

        assertEquals(100, company.getUserId());
        verify(userDao).addUserCompany(company);
    }

    // ==================== updateUserCompany Tests ====================

    @Test
    @DisplayName("updateUserCompany - with valid company - should set user id and update")
    void updateUserCompany_withValidCompany_shouldSetUserIdAndUpdate() {
        UserCompany company = UserCompany.builder().inttraCompanyId(1001).build();

        service.updateUserCompany(company, 100);

        assertEquals(100, company.getUserId());
        verify(userDao).updateUserCompany(company);
    }

    // ==================== deleteUserCompany Tests ====================

    @Test
    @DisplayName("deleteUserCompany - with valid ids - should delete")
    void deleteUserCompany_withValidIds_shouldDelete() {
        service.deleteUserCompany(100, 1001);

        verify(userDao).deleteUserCompany(100, 1001);
    }

    // ==================== getLatestUserOfacStatusForUserId Tests ====================

    @Test
    @DisplayName("getLatestUserOfacStatusForUserId - with valid user - should return status")
    void getLatestUserOfacStatusForUserId_withValidUser_shouldReturnStatus() {
        UserOfacStatus expected = new UserOfacStatus();
        when(userDao.getLatestUserOfacStatusForUserId(100)).thenReturn(expected);

        UserOfacStatus result = service.getLatestUserOfacStatusForUserId(100);

        assertEquals(expected, result);
    }

    // ==================== getUserById Tests ====================

    @Test
    @DisplayName("getUserById - with legacy user - should return user with legacy details")
    void getUserById_withLegacyUser_shouldReturnUserWithLegacyDetails() {
        LegacyUserDetails legacyDetails = createLegacyUserDetails();
        when(legacyUserDao.getUserDetails(100)).thenReturn(legacyDetails);
        when(userDao.getEntitlements("1000")).thenReturn(Collections.emptyList());
        when(userDao.getLegacyUserRole(100)).thenReturn(Collections.emptyList());
        when(userDao.getUserCompanyFunctions(1000)).thenReturn(new ArrayList<>());
        when(userDao.getMigratedModulesForCompany(1000)).thenReturn(new ArrayList<>());

        User result = service.getUserById(100);

        assertNotNull(result);
        assertEquals("testuser", result.getLoginName());
        assertTrue(result.isLegacyUser());
        verify(legacyUserDao).getUserDetails(100);
    }

    @Test
    @DisplayName("getUserById - with mercury user - should return user with entitlements")
    void getUserById_withMercuryUser_shouldReturnUserWithEntitlements() {
        when(legacyUserDao.getUserDetails(100)).thenReturn(null);
        when(userDao.getUserById(eq(100), anyBoolean())).thenReturn(testUser);
        setupUserCompaniesForPrepareUser();
        when(userDao.getEntitlementModules("1000")).thenReturn(new HashSet<>(Arrays.asList("Booking")));
        when(userDao.getUserRoles(100)).thenReturn(Collections.emptyList());

        User result = service.getUserById(100);

        assertNotNull(result);
        assertNull(result.getPassword());
        assertEquals("100", result.getId());
        verify(userDao).getUserById(eq(100), anyBoolean());
    }

    @Test
    @DisplayName("getUserById - when user not found - should throw WebApplicationException")
    void getUserById_whenUserNotFound_shouldThrowWebApplicationException() {
        when(legacyUserDao.getUserDetails(999)).thenReturn(null);
        when(userDao.getUserById(eq(999), anyBoolean())).thenReturn(null);

        assertThrows(WebApplicationException.class, () -> service.getUserById(999));
    }

    @Test
    @DisplayName("getUserById - with writeConsistent true - should use write consistent read")
    void getUserById_withWriteConsistentTrue_shouldUseWriteConsistentRead() {
        when(legacyUserDao.getUserDetails(100)).thenReturn(null);
        when(userDao.getUserById(100, true)).thenReturn(testUser);
        setupUserCompaniesForPrepareUser();
        when(userDao.getEntitlementModules("1000")).thenReturn(new HashSet<>());
        when(userDao.getUserRoles(100)).thenReturn(Collections.emptyList());

        User result = service.getUserById(100, true);

        assertNotNull(result);
        verify(userDao).getUserById(100, true);
    }

    // ==================== getUserByLoginName Tests ====================

    @Test
    @DisplayName("getUserByLoginName - with existing login - should return user")
    void getUserByLoginName_withExistingLogin_shouldReturnUser() {
        when(userDao.getUserByLoginName("testuser")).thenReturn(testUser);

        User result = service.getUserByLoginName("testuser");

        assertNotNull(result);
        assertEquals("testuser", result.getLoginName());
    }

    @Test
    @DisplayName("getUserByLoginName - with non-existing login - should throw WebApplicationException")
    void getUserByLoginName_withNonExistingLogin_shouldThrowWebApplicationException() {
        when(userDao.getUserByLoginName("notfound")).thenReturn(null);

        assertThrows(WebApplicationException.class, () -> service.getUserByLoginName("notfound"));
    }

    // ==================== addUserOfacStatus Tests ====================

    @Test
    @DisplayName("addUserOfacStatus - with valid status - should add")
    void addUserOfacStatus_withValidStatus_shouldAdd() {
        UserOfacStatus status = new UserOfacStatus();

        service.addUserOfacStatus(status);

        verify(userDao).addUserOfacStatus(status);
    }

    // ==================== updateUserOfacStatus Tests ====================

    @Test
    @DisplayName("updateUserOfacStatus - with valid status - should update")
    void updateUserOfacStatus_withValidStatus_shouldUpdate() {
        UserOfacStatus status = new UserOfacStatus();

        service.updateUserOfacStatus(status);

        verify(userDao).updateUserOfacStatus(status);
    }

    // ==================== activateUser Tests ====================

    @Test
    @DisplayName("activateUser - with valid user id - should activate")
    void activateUser_withValidUserId_shouldActivate() {
        service.activateUser(testUser);

        verify(userDao).activateUser(100);
    }

    @Test
    @DisplayName("activateUser - with null user id - should not activate")
    void activateUser_withNullUserId_shouldNotActivate() {
        testUser.setUserId(null);

        service.activateUser(testUser);

        verify(userDao, never()).activateUser(anyInt());
    }

    // ==================== addLinkedUser Tests ====================

    @Test
    @DisplayName("addLinkedUser - with valid users - should create link")
    void addLinkedUser_withValidUsers_shouldCreateLink() {
        when(userDao.getUserById(100, true)).thenReturn(testUser);
        when(userDao.getUserById(200, true)).thenReturn(testUser);
        when(userDao.getLinkedUser(100, 200)).thenReturn(null);

        LinkedUser expected = LinkedUser.builder().id(1).userId(100).linkedUserId(200).build();
        when(userDao.addLinkedUser(any(LinkedUser.class))).thenReturn(expected);

        LinkedUser result = service.addLinkedUser(principal, 100, 200);

        assertNotNull(result);
        verify(userDao).addLinkedUser(any(LinkedUser.class));
    }

    @Test
    @DisplayName("addLinkedUser - when user id not found - should throw NotFoundException")
    void addLinkedUser_whenUserIdNotFound_shouldThrowNotFoundException() {
        when(userDao.getUserById(100, true)).thenReturn(null);

        assertThrows(NotFoundException.class,
                () -> service.addLinkedUser(principal, 100, 200));
    }

    @Test
    @DisplayName("addLinkedUser - when linked user id not found - should throw NotFoundException")
    void addLinkedUser_whenLinkedUserIdNotFound_shouldThrowNotFoundException() {
        when(userDao.getUserById(100, true)).thenReturn(testUser);
        when(userDao.getUserById(200, true)).thenReturn(null);

        assertThrows(NotFoundException.class,
                () -> service.addLinkedUser(principal, 100, 200));
    }

    @Test
    @DisplayName("addLinkedUser - when link already exists - should throw BadRequestException")
    void addLinkedUser_whenLinkAlreadyExists_shouldThrowBadRequestException() {
        when(userDao.getUserById(100, true)).thenReturn(testUser);
        when(userDao.getUserById(200, true)).thenReturn(testUser);
        when(userDao.getLinkedUser(100, 200)).thenReturn(LinkedUser.builder().build());

        assertThrows(BadRequestException.class,
                () -> service.addLinkedUser(principal, 100, 200));
    }

    // ==================== updateLinkedUser Tests ====================

    @Test
    @DisplayName("updateLinkedUser - with valid linked user - should update")
    void updateLinkedUser_withValidLinkedUser_shouldUpdate() {
        LinkedUser linkedUser = LinkedUser.builder()
                .id(1)
                .userId(100)
                .linkedUserId(200)
                .build();

        when(userDao.getLinkedUserById(1)).thenReturn(linkedUser);
        when(userDao.getLinkedUser(100, 200)).thenReturn(null);
        when(userDao.getUserById(100, true)).thenReturn(testUser);
        when(userDao.getUserById(200, true)).thenReturn(testUser);

        LinkedUser expected = LinkedUser.builder().id(1).userId(100).linkedUserId(200).build();
        when(userDao.updateLinkedUser(any(LinkedUser.class))).thenReturn(expected);

        LinkedUser result = service.updateLinkedUser(principal, linkedUser);

        assertNotNull(result);
        verify(userDao).updateLinkedUser(any(LinkedUser.class));
    }

    @Test
    @DisplayName("updateLinkedUser - with null linked user - should throw IllegalArgumentException")
    void updateLinkedUser_withNullLinkedUser_shouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> service.updateLinkedUser(principal, null));
    }

    @Test
    @DisplayName("updateLinkedUser - with zero id - should throw IllegalArgumentException")
    void updateLinkedUser_withZeroId_shouldThrowIllegalArgumentException() {
        LinkedUser linkedUser = LinkedUser.builder().id(0).build();

        assertThrows(IllegalArgumentException.class,
                () -> service.updateLinkedUser(principal, linkedUser));
    }

    @Test
    @DisplayName("updateLinkedUser - when not found - should throw NotFoundException")
    void updateLinkedUser_whenNotFound_shouldThrowNotFoundException() {
        LinkedUser linkedUser = LinkedUser.builder().id(999).build();
        when(userDao.getLinkedUserById(999)).thenReturn(null);

        assertThrows(NotFoundException.class,
                () -> service.updateLinkedUser(principal, linkedUser));
    }

    @Test
    @DisplayName("updateLinkedUser - when link already exists - should throw BadRequestException")
    void updateLinkedUser_whenLinkAlreadyExists_shouldThrowBadRequestException() {
        LinkedUser linkedUser = LinkedUser.builder()
                .id(1)
                .userId(100)
                .linkedUserId(200)
                .build();

        when(userDao.getLinkedUserById(1)).thenReturn(linkedUser);
        when(userDao.getLinkedUser(100, 200)).thenReturn(LinkedUser.builder().build());

        assertThrows(BadRequestException.class,
                () -> service.updateLinkedUser(principal, linkedUser));
    }

    // ==================== deleteLinkedUser Tests ====================

    @Test
    @DisplayName("deleteLinkedUser - with valid id - should delete")
    void deleteLinkedUser_withValidId_shouldDelete() {
        LinkedUser linkedUser = LinkedUser.builder().id(1).build();
        when(userDao.getLinkedUserById(1)).thenReturn(linkedUser);

        service.deleteLinkedUser(1);

        verify(userDao).deleteLinkedUser(1);
    }

    @Test
    @DisplayName("deleteLinkedUser - with zero id - should throw IllegalArgumentException")
    void deleteLinkedUser_withZeroId_shouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> service.deleteLinkedUser(0));
    }

    @Test
    @DisplayName("deleteLinkedUser - when not found - should throw NotFoundException")
    void deleteLinkedUser_whenNotFound_shouldThrowNotFoundException() {
        when(userDao.getLinkedUserById(999)).thenReturn(null);

        assertThrows(NotFoundException.class,
                () -> service.deleteLinkedUser(999));
    }

    // ==================== getLinkedUserById Tests ====================

    @Test
    @DisplayName("getLinkedUserById - with valid id - should return linked user")
    void getLinkedUserById_withValidId_shouldReturnLinkedUser() {
        LinkedUser expected = LinkedUser.builder().id(1).build();
        when(userDao.getLinkedUserById(1)).thenReturn(expected);

        LinkedUser result = service.getLinkedUserById(1);

        assertEquals(expected, result);
    }

    // ==================== updatePayCargoLegal Tests ====================

    @Test
    @DisplayName("updatePayCargoLegal - with legacy user accepted - should insert attribute")
    void updatePayCargoLegal_withLegacyUserAccepted_shouldInsertAttribute() {
        testUser.setLegacyUser(true);
        testUser.setLegacyUserId(200);

        boolean result = service.updatePayCargoLegal(testUser, true);

        assertTrue(result);
        ArgumentCaptor<UserAttribute> captor = ArgumentCaptor.forClass(UserAttribute.class);
        verify(userDao).insertOrUpdateUserAttribute(captor.capture());
        assertEquals(200, captor.getValue().getUserId());
        assertEquals("true", captor.getValue().getValue());
    }

    @Test
    @DisplayName("updatePayCargoLegal - with mercury user not accepted - should insert attribute")
    void updatePayCargoLegal_withMercuryUserNotAccepted_shouldInsertAttribute() {
        testUser.setLegacyUser(false);
        testUser.setUserId(100);

        boolean result = service.updatePayCargoLegal(testUser, false);

        assertTrue(result);
        ArgumentCaptor<UserAttribute> captor = ArgumentCaptor.forClass(UserAttribute.class);
        verify(userDao).insertOrUpdateUserAttribute(captor.capture());
        assertEquals(100, captor.getValue().getUserId());
        assertEquals("false", captor.getValue().getValue());
    }

    // ==================== removeUser Tests ====================

    @Test
    @DisplayName("removeUser - with valid user id - should remove")
    void removeUser_withValidUserId_shouldRemove() {
        service.removeUser(100);

        verify(userDao).removeUser(100);
    }

    // ==================== upsertCookieConsentAttributes Tests ====================

    @Test
    @DisplayName("upsertCookieConsentAttributes - with legacy user - should use legacy user id")
    void upsertCookieConsentAttributes_withLegacyUser_shouldUseLegacyUserId() {
        testUser.setLegacyUser(true);
        testUser.setLegacyUserId(200);

        LegacyUserDetails legacyDetails = createLegacyUserDetails();
        legacyDetails.setUserId(200);

        when(legacyUserDao.getUserDetails(100)).thenReturn(legacyDetails);
        when(userDao.getEntitlements(anyString())).thenReturn(Collections.emptyList());
        when(userDao.getLegacyUserRole(anyInt())).thenReturn(Collections.emptyList());
        when(userDao.getUserCompanyFunctions(anyInt())).thenReturn(new ArrayList<>());
        when(userDao.getMigratedModulesForCompany(anyInt())).thenReturn(new ArrayList<>());

        Map<CookieConsentAttributeType, Object> attributes = new HashMap<>();
        attributes.put(CookieConsentAttributeType.Performance_Cookie_Consent, true);

        service.upsertCookieConsentAttributes(100, attributes);

        ArgumentCaptor<UserAttribute> captor = ArgumentCaptor.forClass(UserAttribute.class);
        verify(userDao, times(2)).insertOrUpdateUserAttribute(captor.capture());
        List<UserAttribute> captured = captor.getAllValues();
        assertTrue(captured.stream().anyMatch(attr -> attr.getUserId() == 200));
    }

    @Test
    @DisplayName("upsertCookieConsentAttributes - with mercury user - should use user id")
    void upsertCookieConsentAttributes_withMercuryUser_shouldUseUserId() {
        testUser.setLegacyUser(false);
        testUser.setUserId(100);

        when(legacyUserDao.getUserDetails(100)).thenReturn(null);
        when(userDao.getUserById(eq(100), anyBoolean())).thenReturn(testUser);
        setupUserCompaniesForPrepareUser();
        when(userDao.getEntitlementModules(anyString())).thenReturn(new HashSet<>());
        when(userDao.getUserRoles(anyInt())).thenReturn(Collections.emptyList());

        Map<CookieConsentAttributeType, Object> attributes = new HashMap<>();
        attributes.put(CookieConsentAttributeType.Performance_Cookie_Consent, true);

        service.upsertCookieConsentAttributes(100, attributes);

        ArgumentCaptor<UserAttribute> captor = ArgumentCaptor.forClass(UserAttribute.class);
        verify(userDao, times(2)).insertOrUpdateUserAttribute(captor.capture());
        List<UserAttribute> captured = captor.getAllValues();
        assertTrue(captured.stream().anyMatch(attr -> attr.getUserId() == 100));
    }

    @Test
    @DisplayName("upsertCookieConsentAttributes - should force Cookie_Consent to true")
    void upsertCookieConsentAttributes_shouldForceCookieConsentToTrue() {
        testUser.setLegacyUser(false);

        when(legacyUserDao.getUserDetails(100)).thenReturn(null);
        when(userDao.getUserById(eq(100), anyBoolean())).thenReturn(testUser);
        setupUserCompaniesForPrepareUser();
        when(userDao.getEntitlementModules(anyString())).thenReturn(new HashSet<>());
        when(userDao.getUserRoles(anyInt())).thenReturn(Collections.emptyList());

        Map<CookieConsentAttributeType, Object> attributes = new HashMap<>();
        attributes.put(CookieConsentAttributeType.Performance_Cookie_Consent, false);

        service.upsertCookieConsentAttributes(100, attributes);

        ArgumentCaptor<UserAttribute> captor = ArgumentCaptor.forClass(UserAttribute.class);
        verify(userDao, times(2)).insertOrUpdateUserAttribute(captor.capture());
        List<UserAttribute> captured = captor.getAllValues();
        assertTrue(captured.stream().anyMatch(attr ->
                attr.getAttributeTypeCode().equals("Cookie_Consent") && attr.getValue().equals("true")));
    }

    @Test
    @DisplayName("upsertCookieConsentAttributes - with null value - should default to false")
    void upsertCookieConsentAttributes_withNullValue_shouldDefaultToFalse() {
        testUser.setLegacyUser(false);

        when(legacyUserDao.getUserDetails(100)).thenReturn(null);
        when(userDao.getUserById(eq(100), anyBoolean())).thenReturn(testUser);
        setupUserCompaniesForPrepareUser();
        when(userDao.getEntitlementModules(anyString())).thenReturn(new HashSet<>());
        when(userDao.getUserRoles(anyInt())).thenReturn(Collections.emptyList());

        Map<CookieConsentAttributeType, Object> attributes = new HashMap<>();
        attributes.put(CookieConsentAttributeType.Performance_Cookie_Consent, null);

        service.upsertCookieConsentAttributes(100, attributes);

        ArgumentCaptor<UserAttribute> captor = ArgumentCaptor.forClass(UserAttribute.class);
        verify(userDao, times(2)).insertOrUpdateUserAttribute(captor.capture());
        List<UserAttribute> captured = captor.getAllValues();
        assertTrue(captured.stream().anyMatch(attr ->
                attr.getAttributeTypeCode().equals("Performance_Cookie_Consent") && attr.getValue().equals("false")));
    }

    // ==================== getCookieConsentAttributes Tests ====================

    @Test
    @DisplayName("getCookieConsentAttributes - with legacy user - should return attributes")
    void getCookieConsentAttributes_withLegacyUser_shouldReturnAttributes() {
        testUser.setLegacyUser(true);
        testUser.setLegacyUserId(200);

        UserAttribute attr1 = UserAttribute.builder()
                .attributeTypeCode("Cookie_Consent")
                .value("true")
                .build();

        when(userDao.getSingleUserAttribute(eq(200), eq(true), anyString()))
                .thenReturn(Optional.of(attr1))
                .thenReturn(Optional.empty());

        Map<CookieConsentAttributeType, Object> result = service.getCookieConsentAttributes(testUser);

        assertNotNull(result);
        assertTrue(result.containsKey(CookieConsentAttributeType.Cookie_Consent));
        assertEquals(true, result.get(CookieConsentAttributeType.Cookie_Consent));
    }

    @Test
    @DisplayName("getCookieConsentAttributes - with mercury user - should return attributes")
    void getCookieConsentAttributes_withMercuryUser_shouldReturnAttributes() {
        testUser.setLegacyUser(false);
        testUser.setUserId(100);

        UserAttribute attr1 = UserAttribute.builder()
                .attributeTypeCode("Cookie_Consent")
                .value("false")
                .build();

        when(userDao.getSingleUserAttribute(eq(100), eq(false), anyString()))
                .thenReturn(Optional.of(attr1))
                .thenReturn(Optional.empty());

        Map<CookieConsentAttributeType, Object> result = service.getCookieConsentAttributes(testUser);

        assertNotNull(result);
        assertTrue(result.containsKey(CookieConsentAttributeType.Cookie_Consent));
        assertEquals(false, result.get(CookieConsentAttributeType.Cookie_Consent));
    }

    // ==================== getCompanyAdmins Tests ====================

    @Test
    @DisplayName("getCompanyAdmins - with valid network participant - should return admins")
    void getCompanyAdmins_withValidNetworkParticipant_shouldReturnAdmins() {
        List<User> expected = Arrays.asList(testUser);
        when(userDao.getCompanyAdmins(500)).thenReturn(expected);

        List<User> result = service.getCompanyAdmins(500);

        assertEquals(expected, result);
        verify(userDao).getCompanyAdmins(500);
    }

    // ==================== isWhitelistedDomain Tests ====================

    @Test
    @DisplayName("isWhitelistedDomain - with whitelisted domain - should return true")
    void isWhitelistedDomain_withWhitelistedDomain_shouldReturnTrue() {
        CompanyDomainWhitelist whitelist = new CompanyDomainWhitelist();
        when(userDao.getDomainWhitelist("example.com", 1000)).thenReturn(whitelist);

        boolean result = service.isWhitelistedDomain("test@example.com", 1000);

        assertTrue(result);
    }

    @Test
    @DisplayName("isWhitelistedDomain - with non-whitelisted domain - should return false")
    void isWhitelistedDomain_withNonWhitelistedDomain_shouldReturnFalse() {
        when(userDao.getDomainWhitelist("example.com", 1000)).thenReturn(null);

        boolean result = service.isWhitelistedDomain("test@example.com", 1000);

        assertFalse(result);
    }

    @Test
    @DisplayName("isWhitelistedDomain - with spaces in domain - should trim and check")
    void isWhitelistedDomain_withSpacesInDomain_shouldTrimAndCheck() {
        CompanyDomainWhitelist whitelist = new CompanyDomainWhitelist();
        when(userDao.getDomainWhitelist("example.com", 1000)).thenReturn(whitelist);

        boolean result = service.isWhitelistedDomain("test@  example.com  ", 1000);

        assertTrue(result);
        verify(userDao).getDomainWhitelist("example.com", 1000);
    }

    @Test
    @DisplayName("isWhitelistedDomain - should convert domain to lowercase")
    void isWhitelistedDomain_shouldConvertDomainToLowercase() {
        CompanyDomainWhitelist whitelist = new CompanyDomainWhitelist();
        when(userDao.getDomainWhitelist("example.com", 1000)).thenReturn(whitelist);

        boolean result = service.isWhitelistedDomain("test@EXAMPLE.COM", 1000);

        assertTrue(result);
        verify(userDao).getDomainWhitelist("example.com", 1000);
    }

    // ==================== Private Method Tests (via public methods) ====================

    @Test
    @DisplayName("buildUserFromLegacyUser - with legacy admin - should include admin role")
    void buildUserFromLegacyUser_withLegacyAdmin_shouldIncludeAdminRole() {
        LegacyUserDetails legacyDetails = createLegacyUserDetails();
        legacyDetails.setAdmin(true);

        when(legacyUserDao.getUserDetails(100)).thenReturn(legacyDetails);
        when(userDao.getEntitlements("1000")).thenReturn(Collections.emptyList());
        when(userDao.getLegacyUserRole(100)).thenReturn(Collections.emptyList());
        when(userDao.getUserCompanyFunctions(1000)).thenReturn(new ArrayList<>());
        when(userDao.getMigratedModulesForCompany(1000)).thenReturn(new ArrayList<>());

        User result = service.getUserById(100);

        assertNotNull(result);
        assertTrue(result.getRoles().contains("COMPANY_USER_ADMIN"));
    }

    @Test
    @DisplayName("prepareLegacyUser - with entitlements from company - should include in user")
    void prepareLegacyUser_withEntitlementsFromCompany_shouldIncludeInUser() {
        LegacyUserDetails legacyDetails = createLegacyUserDetails();

        List<Entitlement> entitlements = Arrays.asList(
                Entitlement.builder().module("Booking").build(),
                Entitlement.builder().module("Network").build()
        );

        when(legacyUserDao.getUserDetails(100)).thenReturn(legacyDetails);
        when(userDao.getEntitlements("1000")).thenReturn(entitlements);
        when(userDao.getLegacyUserRole(100)).thenReturn(Collections.emptyList());
        when(userDao.getUserCompanyFunctions(1000)).thenReturn(new ArrayList<>());
        when(userDao.getMigratedModulesForCompany(1000)).thenReturn(new ArrayList<>());

        User result = service.getUserById(100);

        assertNotNull(result);
        assertTrue(result.getEntitlements().contains("Booking"));
        assertTrue(result.getEntitlements().contains("Network"));
    }

    @Test
    @DisplayName("getRolesForMigratedUser - with carrier VO function - should include CPD role")
    void getRolesForMigratedUser_withCarrierVOFunction_shouldIncludeCPDRole() {
        LegacyUserDetails legacyDetails = createLegacyUserDetails();

        when(legacyUserDao.getUserDetails(100)).thenReturn(legacyDetails);
        when(userDao.getEntitlements("1000")).thenReturn(Collections.emptyList());
        when(userDao.getLegacyUserRole(100)).thenReturn(Collections.emptyList());
        when(userDao.getUserCompanyFunctions(1000)).thenReturn(new ArrayList<>(Arrays.asList("Carrier_VO")));
        when(userDao.getMigratedModulesForCompany(1000)).thenReturn(new ArrayList<>());

        User result = service.getUserById(100);

        assertNotNull(result);
        assertTrue(result.getRoles().contains("BOOKING_CPD"));
    }

    @Test
    @DisplayName("getRolesForMigratedUser - with carrier NVO function - should include CPD role")
    void getRolesForMigratedUser_withCarrierNVOFunction_shouldIncludeCPDRole() {
        LegacyUserDetails legacyDetails = createLegacyUserDetails();

        when(legacyUserDao.getUserDetails(100)).thenReturn(legacyDetails);
        when(userDao.getEntitlements("1000")).thenReturn(Collections.emptyList());
        when(userDao.getLegacyUserRole(100)).thenReturn(Collections.emptyList());
        when(userDao.getUserCompanyFunctions(1000)).thenReturn(new ArrayList<>(Arrays.asList("Carrier_NVO")));
        when(userDao.getMigratedModulesForCompany(1000)).thenReturn(new ArrayList<>());

        User result = service.getUserById(100);

        assertNotNull(result);
        assertTrue(result.getRoles().contains("BOOKING_CPD"));
    }

    @Test
    @DisplayName("getRolesForMigratedUser - with Booking module migrated - should include RAC role")
    void getRolesForMigratedUser_withBookingModuleMigrated_shouldIncludeRACRole() {
        LegacyUserDetails legacyDetails = createLegacyUserDetails();

        when(legacyUserDao.getUserDetails(100)).thenReturn(legacyDetails);
        when(userDao.getEntitlements("1000")).thenReturn(Collections.emptyList());
        when(userDao.getLegacyUserRole(100)).thenReturn(Collections.emptyList());
        when(userDao.getUserCompanyFunctions(1000)).thenReturn(new ArrayList<>());
        when(userDao.getMigratedModulesForCompany(1000)).thenReturn(new ArrayList<>(Arrays.asList("Booking")));

        User result = service.getUserById(100);

        assertNotNull(result);
        assertTrue(result.getRoles().contains("BOOKING_RAC"));
    }

    @Test
    @DisplayName("getRolesForMigratedUser - with INTTRA company - should include admin and sudo roles")
    void getRolesForMigratedUser_withInttraCompany_shouldIncludeAdminRoles() {
        LegacyUserDetails legacyDetails = createLegacyUserDetails();
        legacyDetails.setInttraCompanyId("1000"); // INTTRA_COMPANY_ID constant

        when(legacyUserDao.getUserDetails(100)).thenReturn(legacyDetails);
        when(userDao.getEntitlements("1000")).thenReturn(Collections.emptyList());
        when(userDao.getLegacyUserRole(100)).thenReturn(Collections.emptyList());
        when(userDao.getUserCompanyFunctions(1000)).thenReturn(new ArrayList<>(Arrays.asList("INTTRA")));
        when(userDao.getMigratedModulesForCompany(1000)).thenReturn(new ArrayList<>(Arrays.asList("Booking")));

        User result = service.getUserById(100);

        assertNotNull(result);
        assertTrue(result.getRoles().contains("NETWORK_ADMIN"));
        assertTrue(result.getRoles().contains("SUDO_ADMIN"));
        assertTrue(result.getRoles().contains("BOOKING_RAC"));
    }

    @Test
    @DisplayName("getUserStatus - with invalid status - should throw InputMismatchException")
    void getUserStatus_withInvalidStatus_shouldThrowInputMismatchException() {
        LegacyUserDetails legacyDetails = createLegacyUserDetails();
        legacyDetails.setUserAccountStatus("INVALID");

        when(legacyUserDao.getUserDetails(100)).thenReturn(legacyDetails);

        assertThrows(InputMismatchException.class, () -> service.getUserById(100));
    }

    // ==================== Helper Methods ====================

    private LegacyUserDetails createLegacyUserDetails() {
        LegacyUserDetails details = new LegacyUserDetails();
        details.setUserId(100);
        details.setLoginName("testuser");
        details.setInttraCompanyId("1000");
        details.setNetworkParticipantId(500);
        details.setCompanyName("Test Company");
        details.setEmailAddress("test@example.com");
        details.setFirstName("Test");
        details.setSurname("User");
        details.setPrimaryPhone("1234567890");
        details.setUserAccountStatus("ACT");
        details.setAdmin(false);
        details.setMigrated(false);
        return details;
    }

    private void setupUserCompaniesForPrepareUser() {
        List<UserCompany> companies = Arrays.asList(
                UserCompany.builder()
                        .inttraCompanyId(1000)
                        .networkParticipantId(500)
                        .preferred(true)
                        .legacyUserId(200)
                        .build(),
                UserCompany.builder()
                        .inttraCompanyId(1001)
                        .preferred(false)
                        .build()
        );
        when(userDao.getUserCompanies(anyInt(), anyBoolean())).thenReturn(companies);
    }
}
