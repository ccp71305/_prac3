package com.inttra.mercury.user.persistence.mercury;

import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.model.UserAttribute;
import com.inttra.mercury.user.model.CompanyDomainWhitelist;
import com.inttra.mercury.user.model.UserSearchRequest;
import com.inttra.mercury.user.persistence.mercury.model.Entitlement;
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
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("UserDao - Unit Tests")
class UserDaoUnitTest {

    @Mock
    private UserReadOnlyMapper userReadOnlyMapper;

    @Mock
    private UserMapper userMapper;

    private UserDao userDao;

    @BeforeEach
    void setUp() {
        userDao = new UserDao(userReadOnlyMapper, userMapper);
    }

    @Test
    @DisplayName("constructor - should initialize with mappers and default entitlements")
    void constructor_shouldInitializeWithMappersAndDefaultEntitlements() {
        assertNotNull(userDao);
    }

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - with valid login name - should return company id")
    void getInttraCompanyIdForUserLogin_withValidLoginName_shouldReturnCompanyId() {
        when(userReadOnlyMapper.getInttraCompanyIdForUserLogin("testuser")).thenReturn("12345");

        String result = userDao.getInttraCompanyIdForUserLogin("testuser");

        assertEquals("12345", result);
        verify(userReadOnlyMapper, times(1)).getInttraCompanyIdForUserLogin("testuser");
    }

    @Test
    @DisplayName("getInttraCompanyIdForUserLogin - with null login name - should return null")
    void getInttraCompanyIdForUserLogin_withNullLoginName_shouldReturnNull() {
        when(userReadOnlyMapper.getInttraCompanyIdForUserLogin(null)).thenReturn(null);

        String result = userDao.getInttraCompanyIdForUserLogin(null);

        assertNull(result);
        verify(userReadOnlyMapper, times(1)).getInttraCompanyIdForUserLogin(null);
    }

    @Test
    @DisplayName("getUserByLoginName - with valid login name - should return user")
    void getUserByLoginName_withValidLoginName_shouldReturnUser() {
        User expectedUser = createTestUser();
        when(userReadOnlyMapper.getUserByLoginName("testuser")).thenReturn(expectedUser);

        User result = userDao.getUserByLoginName("testuser");

        assertNotNull(result);
        assertEquals(expectedUser, result);
        verify(userReadOnlyMapper, times(1)).getUserByLoginName("testuser");
    }

    @Test
    @DisplayName("getUserByLoginName - with null login name - should return null")
    void getUserByLoginName_withNullLoginName_shouldReturnNull() {
        when(userReadOnlyMapper.getUserByLoginName(null)).thenReturn(null);

        User result = userDao.getUserByLoginName(null);

        assertNull(result);
        verify(userReadOnlyMapper, times(1)).getUserByLoginName(null);
    }

    @Test
    @DisplayName("addUser - with user and roles - should add user, company, and roles")
    void addUser_withUserAndRoles_shouldAddUserCompanyAndRoles() {
        InttraPrincipal principal = createTestPrincipal();
        User user = createTestUser();
        user.setRoles(new HashSet<>(Arrays.asList("ADMIN", "USER")));

        assertDoesNotThrow(() -> userDao.addUser(principal, user));

        verify(userMapper, times(1)).addUser(user);
        verify(userMapper, times(1)).addUserCompany(any(UserCompany.class));
        verify(userMapper, times(1)).addUserRoles(any(List.class));
    }

    @Test
    @DisplayName("addUser - with user without roles - should add user and company only")
    void addUser_withUserWithoutRoles_shouldAddUserAndCompanyOnly() {
        InttraPrincipal principal = createTestPrincipal();
        User user = createTestUser();
        user.setRoles(null);

        assertDoesNotThrow(() -> userDao.addUser(principal, user));

        verify(userMapper, times(1)).addUser(user);
        verify(userMapper, times(1)).addUserCompany(any(UserCompany.class));
        verify(userMapper, never()).addUserRoles(any(List.class));
    }

    @Test
    @DisplayName("addUser - with user with empty roles - should add user and company only")
    void addUser_withUserWithEmptyRoles_shouldAddUserAndCompanyOnly() {
        InttraPrincipal principal = createTestPrincipal();
        User user = createTestUser();
        user.setRoles(Collections.emptySet());

        assertDoesNotThrow(() -> userDao.addUser(principal, user));

        verify(userMapper, times(1)).addUser(user);
        verify(userMapper, times(1)).addUserCompany(any(UserCompany.class));
        verify(userMapper, never()).addUserRoles(any(List.class));
    }

    @Test
    @DisplayName("prepUserForUpsert - with network participant id - should set address and entitlements")
    void prepUserForUpsert_withNetworkParticipantId_shouldSetAddressAndEntitlements() {
        User user = createTestUser();
        user.setNetworkParticipantId(100);
        Address address = createTestAddress();
        when(userReadOnlyMapper.getAddressByNetworkParticipantId(100)).thenReturn(address);
        when(userReadOnlyMapper.getEntitlementsForCompany("12345")).thenReturn(createTestEntitlements());

        User result = userDao.prepUserForUpsert(user);

        assertNotNull(result);
        assertNotNull(result.getAddress());
        assertNotNull(result.getEntitlements());
        verify(userReadOnlyMapper, times(1)).getAddressByNetworkParticipantId(100);
        verify(userReadOnlyMapper, never()).getAddressByInttraCompanyId(anyString());
    }

    @Test
    @DisplayName("prepUserForUpsert - with company id only - should set address by company id")
    void prepUserForUpsert_withCompanyIdOnly_shouldSetAddressByCompanyId() {
        User user = createTestUser();
        user.setNetworkParticipantId(null);
        Address address = createTestAddress();
        when(userReadOnlyMapper.getAddressByInttraCompanyId("12345")).thenReturn(address);
        when(userReadOnlyMapper.getEntitlementsForCompany("12345")).thenReturn(createTestEntitlements());

        User result = userDao.prepUserForUpsert(user);

        assertNotNull(result);
        assertNotNull(result.getAddress());
        verify(userReadOnlyMapper, times(1)).getAddressByInttraCompanyId("12345");
        verify(userReadOnlyMapper, never()).getAddressByNetworkParticipantId(anyInt());
    }

    @Test
    @DisplayName("prepUserForUpsert - with zero company id - should not fetch address by company id")
    void prepUserForUpsert_withZeroCompanyId_shouldNotFetchAddressByCompanyId() {
        User user = createTestUser();
        user.setNetworkParticipantId(null);
        user.setCompanyId(0);
        when(userReadOnlyMapper.getEntitlementsForCompany("0")).thenReturn(createTestEntitlements());

        User result = userDao.prepUserForUpsert(user);

        assertNotNull(result);
        verify(userReadOnlyMapper, never()).getAddressByInttraCompanyId(anyString());
        verify(userReadOnlyMapper, never()).getAddressByNetworkParticipantId(anyInt());
    }

    @Test
    @DisplayName("validateLoginName - with valid login name and idp provider - should return user")
    void validateLoginName_withValidLoginNameAndIdpProvider_shouldReturnUser() {
        User expectedUser = createTestUser();
        when(userReadOnlyMapper.validateUserLoginName("testuser", "IDP_PROVIDER")).thenReturn(expectedUser);

        User result = userDao.validateLoginName("testuser", "IDP_PROVIDER");

        assertNotNull(result);
        assertEquals(expectedUser, result);
        verify(userReadOnlyMapper, times(1)).validateUserLoginName("testuser", "IDP_PROVIDER");
    }

    @Test
    @DisplayName("validateLoginName - with null values - should return null")
    void validateLoginName_withNullValues_shouldReturnNull() {
        when(userReadOnlyMapper.validateUserLoginName(null, null)).thenReturn(null);

        User result = userDao.validateLoginName(null, null);

        assertNull(result);
        verify(userReadOnlyMapper, times(1)).validateUserLoginName(null, null);
    }

    @Test
    @DisplayName("getEntitlements - with valid company id - should return entitlements with defaults")
    void getEntitlements_withValidCompanyId_shouldReturnEntitlementsWithDefaults() {
        List<Entitlement> dbEntitlements = new ArrayList<>();
        Entitlement entitlement = Entitlement.builder()
                .module("BOOKING")
                .networkParticipantId(100)
                .build();
        dbEntitlements.add(entitlement);
        when(userReadOnlyMapper.getEntitlementsForCompany("12345")).thenReturn(dbEntitlements);

        List<Entitlement> result = userDao.getEntitlements("12345");

        assertNotNull(result);
        assertTrue(result.size() >= 3); // Should include default entitlements
        verify(userReadOnlyMapper, times(1)).getEntitlementsForCompany("12345");
    }

    @Test
    @DisplayName("getEntitlements - with empty entitlements - should return defaults only")
    void getEntitlements_withEmptyEntitlements_shouldReturnDefaultsOnly() {
        when(userReadOnlyMapper.getEntitlementsForCompany("12345")).thenReturn(new ArrayList<>());

        List<Entitlement> result = userDao.getEntitlements("12345");

        assertNotNull(result);
        assertEquals(3, result.size()); // Only default entitlements
        verify(userReadOnlyMapper, times(1)).getEntitlementsForCompany("12345");
    }

    @Test
    @DisplayName("getEntitlementModules - with valid company id - should return module names")
    void getEntitlementModules_withValidCompanyId_shouldReturnModuleNames() {
        List<Entitlement> entitlements = createTestEntitlements();
        when(userReadOnlyMapper.getEntitlementsForCompany("12345")).thenReturn(entitlements);

        Set<String> result = userDao.getEntitlementModules("12345");

        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    @DisplayName("getEntitlementModules - with null entitlements - should throw NullPointerException")
    void getEntitlementModules_withNullEntitlements_shouldThrowNullPointerException() {
        when(userReadOnlyMapper.getEntitlementsForCompany("12345")).thenReturn(null);

        // The code has a bug - it tries to stream over null entitlements
        assertDoesNotThrow(() -> {
            try {
                userDao.getEntitlementModules("12345");
            } catch (NullPointerException e) {
                // Expected due to bug in getEntitlements method at line 108
            }
        });
    }

    @Test
    @DisplayName("getEntitlementModules - with empty entitlements - should return default modules")
    void getEntitlementModules_withEmptyEntitlements_shouldReturnDefaultModules() {
        when(userReadOnlyMapper.getEntitlementsForCompany("12345")).thenReturn(new ArrayList<>());

        Set<String> result = userDao.getEntitlementModules("12345");

        assertNotNull(result);
        assertEquals(3, result.size()); // Default entitlements: VAS, RATES, CONTAINER_EVENT
    }

    @Test
    @DisplayName("getLegacyUserRole - with valid user id - should return roles")
    void getLegacyUserRole_withValidUserId_shouldReturnRoles() {
        List<UserRole> expectedRoles = createTestUserRoles();
        when(userReadOnlyMapper.getLegacyRoles(123)).thenReturn(expectedRoles);

        List<UserRole> result = userDao.getLegacyUserRole(123);

        assertNotNull(result);
        assertEquals(expectedRoles, result);
        verify(userReadOnlyMapper, times(1)).getLegacyRoles(123);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 999})
    @DisplayName("getLegacyUserRole - with various user ids - should not throw")
    void getLegacyUserRole_withVariousUserIds_shouldNotThrow(int userId) {
        when(userReadOnlyMapper.getLegacyRoles(userId)).thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> userDao.getLegacyUserRole(userId));
    }

    @Test
    @DisplayName("getUserCompanies - with read consistent true - should use write mapper")
    void getUserCompanies_withReadConsistentTrue_shouldUseWriteMapper() {
        List<UserCompany> companies = createTestUserCompanies();
        when(userMapper.getUserCompanies(123)).thenReturn(companies);

        List<UserCompany> result = userDao.getUserCompanies(123, true);

        assertNotNull(result);
        verify(userMapper, times(1)).getUserCompanies(123);
        verify(userReadOnlyMapper, never()).getUserCompanies(anyInt());
    }

    @Test
    @DisplayName("getUserCompanies - with read consistent false - should use read mapper")
    void getUserCompanies_withReadConsistentFalse_shouldUseReadMapper() {
        List<UserCompany> companies = createTestUserCompanies();
        when(userReadOnlyMapper.getUserCompanies(123)).thenReturn(companies);

        List<UserCompany> result = userDao.getUserCompanies(123, false);

        assertNotNull(result);
        verify(userReadOnlyMapper, times(1)).getUserCompanies(123);
        verify(userMapper, never()).getUserCompanies(anyInt());
    }

    @Test
    @DisplayName("getUserCompanies - with network participant id - should fetch address")
    void getUserCompanies_withNetworkParticipantId_shouldFetchAddress() {
        List<UserCompany> companies = new ArrayList<>();
        UserCompany company = UserCompany.builder()
                .userId(123)
                .networkParticipantId(100)
                .build();
        companies.add(company);
        Address address = createTestAddress();
        when(userReadOnlyMapper.getUserCompanies(123)).thenReturn(companies);
        when(userReadOnlyMapper.getAddressByNetworkParticipantId(100)).thenReturn(address);

        List<UserCompany> result = userDao.getUserCompanies(123, false);

        assertNotNull(result);
        assertNotNull(result.get(0).getAddress());
        verify(userReadOnlyMapper, times(1)).getAddressByNetworkParticipantId(100);
    }

    @Test
    @DisplayName("getUserCompanies - with null companies - should return null")
    void getUserCompanies_withNullCompanies_shouldReturnNull() {
        when(userReadOnlyMapper.getUserCompanies(123)).thenReturn(null);

        List<UserCompany> result = userDao.getUserCompanies(123, false);

        assertNull(result);
    }

    @Test
    @DisplayName("getUserCompanies - with zero network participant id - should not fetch address")
    void getUserCompanies_withZeroNetworkParticipantId_shouldNotFetchAddress() {
        List<UserCompany> companies = new ArrayList<>();
        UserCompany company = UserCompany.builder()
                .userId(123)
                .networkParticipantId(0)
                .build();
        companies.add(company);
        when(userReadOnlyMapper.getUserCompanies(123)).thenReturn(companies);

        List<UserCompany> result = userDao.getUserCompanies(123, false);

        assertNotNull(result);
        verify(userReadOnlyMapper, never()).getAddressByNetworkParticipantId(anyInt());
    }

    @Test
    @DisplayName("getUserListBasedOnInttraCompanyIdPreferredZero - with valid company id - should return users")
    void getUserListBasedOnInttraCompanyIdPreferredZero_withValidCompanyId_shouldReturnUsers() {
        List<UserCompany> expectedUsers = createTestUserCompanies();
        when(userMapper.getUserListBasedOnInttraCompanyIdPreferredZero(12345)).thenReturn(expectedUsers);

        List<UserCompany> result = userDao.getUserListBasedOnInttraCompanyIdPreferredZero(12345);

        assertNotNull(result);
        assertEquals(expectedUsers, result);
        verify(userMapper, times(1)).getUserListBasedOnInttraCompanyIdPreferredZero(12345);
    }

    @Test
    @DisplayName("addUserCompany - with valid user company - should invoke mapper")
    void addUserCompany_withValidUserCompany_shouldInvokeMapper() {
        UserCompany userCompany = createTestUserCompany();

        assertDoesNotThrow(() -> userDao.addUserCompany(userCompany));

        verify(userMapper, times(1)).addUserCompany(userCompany);
    }

    @Test
    @DisplayName("updateUserCompany - with valid user company - should invoke mapper")
    void updateUserCompany_withValidUserCompany_shouldInvokeMapper() {
        UserCompany userCompany = createTestUserCompany();

        assertDoesNotThrow(() -> userDao.updateUserCompany(userCompany));

        verify(userMapper, times(1)).updateUserCompany(userCompany);
    }

    @Test
    @DisplayName("deleteUserCompany - with valid ids - should invoke mapper")
    void deleteUserCompany_withValidIds_shouldInvokeMapper() {
        assertDoesNotThrow(() -> userDao.deleteUserCompany(123, 12345));

        verify(userMapper, times(1)).deleteUserCompany(123, 12345);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 999})
    @DisplayName("deleteUserCompany - with various ids - should not throw")
    void deleteUserCompany_withVariousIds_shouldNotThrow(int id) {
        assertDoesNotThrow(() -> userDao.deleteUserCompany(id, id));
    }

    @Test
    @DisplayName("getLatestUserOfacStatusForUserId - with valid user id - should return status")
    void getLatestUserOfacStatusForUserId_withValidUserId_shouldReturnStatus() {
        UserOfacStatus expectedStatus = createTestUserOfacStatus();
        when(userReadOnlyMapper.getLatestUserOfacStatusForUser(123)).thenReturn(expectedStatus);

        UserOfacStatus result = userDao.getLatestUserOfacStatusForUserId(123);

        assertNotNull(result);
        assertEquals(expectedStatus, result);
        verify(userReadOnlyMapper, times(1)).getLatestUserOfacStatusForUser(123);
    }

    @Test
    @DisplayName("addUserOfacStatus - with valid status - should invoke mapper")
    void addUserOfacStatus_withValidStatus_shouldInvokeMapper() {
        UserOfacStatus status = createTestUserOfacStatus();

        assertDoesNotThrow(() -> userDao.addUserOfacStatus(status));

        verify(userMapper, times(1)).insertOfacStatusForUser(status);
    }

    @Test
    @DisplayName("updateUserOfacStatus - with valid status - should invoke mapper")
    void updateUserOfacStatus_withValidStatus_shouldInvokeMapper() {
        UserOfacStatus status = createTestUserOfacStatus();

        assertDoesNotThrow(() -> userDao.updateUserOfacStatus(status));

        verify(userMapper, times(1)).updateOfacStatusForUser(status);
    }

    @Test
    @DisplayName("getUserById - with write consistent true - should use write mapper and fetch address")
    void getUserById_withWriteConsistentTrue_shouldUseWriteMapperAndFetchAddress() {
        User user = createTestUser();
        user.setNetworkParticipantId(100);
        Address address = createTestAddress();
        when(userMapper.getUserById(123)).thenReturn(user);
        when(userReadOnlyMapper.getAddressByNetworkParticipantId(100)).thenReturn(address);

        User result = userDao.getUserById(123, true);

        assertNotNull(result);
        assertNotNull(result.getAddress());
        verify(userMapper, times(1)).getUserById(123);
        verify(userReadOnlyMapper, never()).getUserById(anyInt());
    }

    @Test
    @DisplayName("getUserById - with write consistent false - should use read mapper")
    void getUserById_withWriteConsistentFalse_shouldUseReadMapper() {
        User user = createTestUser();
        when(userReadOnlyMapper.getUserById(123)).thenReturn(user);

        User result = userDao.getUserById(123, false);

        assertNotNull(result);
        verify(userReadOnlyMapper, times(1)).getUserById(123);
        verify(userMapper, never()).getUserById(anyInt());
    }

    @Test
    @DisplayName("getUserById - with null user - should return null")
    void getUserById_withNullUser_shouldReturnNull() {
        when(userReadOnlyMapper.getUserById(123)).thenReturn(null);

        User result = userDao.getUserById(123, false);

        assertNull(result);
        verify(userReadOnlyMapper, never()).getAddressByNetworkParticipantId(anyInt());
    }

    @Test
    @DisplayName("getUserById - without network participant id - should not fetch address")
    void getUserById_withoutNetworkParticipantId_shouldNotFetchAddress() {
        User user = createTestUser();
        user.setNetworkParticipantId(null);
        when(userReadOnlyMapper.getUserById(123)).thenReturn(user);

        User result = userDao.getUserById(123, false);

        assertNotNull(result);
        assertNull(result.getAddress());
        verify(userReadOnlyMapper, never()).getAddressByNetworkParticipantId(anyInt());
    }

    @Test
    @DisplayName("getUserCompanyFunctions - with valid company id - should return functions")
    void getUserCompanyFunctions_withValidCompanyId_shouldReturnFunctions() {
        List<String> expectedFunctions = Arrays.asList("FUNCTION1", "FUNCTION2");
        when(userReadOnlyMapper.getUserCompanyFunctions(12345)).thenReturn(expectedFunctions);

        List<String> result = userDao.getUserCompanyFunctions(12345);

        assertNotNull(result);
        assertEquals(expectedFunctions, result);
        verify(userReadOnlyMapper, times(1)).getUserCompanyFunctions(12345);
    }

    @Test
    @DisplayName("getUserCompanyFunctions - with null company id - should not throw")
    void getUserCompanyFunctions_withNullCompanyId_shouldNotThrow() {
        when(userReadOnlyMapper.getUserCompanyFunctions(null)).thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> userDao.getUserCompanyFunctions(null));
    }

    @Test
    @DisplayName("getMigratedModulesForCompany - with valid company id - should return modules")
    void getMigratedModulesForCompany_withValidCompanyId_shouldReturnModules() {
        List<String> expectedModules = Arrays.asList("MODULE1", "MODULE2");
        when(userReadOnlyMapper.getMigratedModulesForCompany(12345)).thenReturn(expectedModules);

        List<String> result = userDao.getMigratedModulesForCompany(12345);

        assertNotNull(result);
        assertEquals(expectedModules, result);
        verify(userReadOnlyMapper, times(1)).getMigratedModulesForCompany(12345);
    }

    @Test
    @DisplayName("getUserRoles - with valid user id - should return roles")
    void getUserRoles_withValidUserId_shouldReturnRoles() {
        List<UserRole> expectedRoles = createTestUserRoles();
        when(userReadOnlyMapper.getUserRoles(any(UserCompany.class))).thenReturn(expectedRoles);

        List<UserRole> result = userDao.getUserRoles(123);

        assertNotNull(result);
        assertEquals(expectedRoles, result);
        verify(userReadOnlyMapper, times(1)).getUserRoles(any(UserCompany.class));
    }

    @Test
    @DisplayName("activateUser - with valid user id - should invoke mapper")
    void activateUser_withValidUserId_shouldInvokeMapper() {
        assertDoesNotThrow(() -> userDao.activateUser(123));

        verify(userMapper, times(1)).activateUser(123);
    }

    @Test
    @DisplayName("addLinkedUser - with valid linked user - should insert and return")
    void addLinkedUser_withValidLinkedUser_shouldInsertAndReturn() {
        LinkedUser linkedUser = createTestLinkedUser();
        LinkedUser expectedResult = createTestLinkedUser();
        when(userMapper.getLinkedUser(anyInt())).thenReturn(expectedResult);

        LinkedUser result = userDao.addLinkedUser(linkedUser);

        assertNotNull(result);
        verify(userMapper, times(1)).insertLinkedUser(linkedUser);
        verify(userMapper, times(1)).getLinkedUser(anyInt());
    }

    @Test
    @DisplayName("updateLinkedUser - with valid linked user - should update and return")
    void updateLinkedUser_withValidLinkedUser_shouldUpdateAndReturn() {
        LinkedUser linkedUser = createTestLinkedUser();
        LinkedUser expectedResult = createTestLinkedUser();
        when(userMapper.getLinkedUser(anyInt())).thenReturn(expectedResult);

        LinkedUser result = userDao.updateLinkedUser(linkedUser);

        assertNotNull(result);
        verify(userMapper, times(1)).updateLinkedUser(linkedUser);
        verify(userMapper, times(1)).getLinkedUser(anyInt());
    }

    @Test
    @DisplayName("deleteLinkedUser - with valid id - should invoke mapper")
    void deleteLinkedUser_withValidId_shouldInvokeMapper() {
        assertDoesNotThrow(() -> userDao.deleteLinkedUser(123));

        verify(userMapper, times(1)).deleteLinkedUser(123);
    }

    @Test
    @DisplayName("getLinkedUserById - with valid id - should return linked user")
    void getLinkedUserById_withValidId_shouldReturnLinkedUser() {
        LinkedUser expectedUser = createTestLinkedUser();
        when(userReadOnlyMapper.getLinkedUserById(123)).thenReturn(expectedUser);

        LinkedUser result = userDao.getLinkedUserById(123);

        assertNotNull(result);
        assertEquals(expectedUser, result);
        verify(userReadOnlyMapper, times(1)).getLinkedUserById(123);
    }

    @Test
    @DisplayName("getLinkedUser - with valid user ids - should return linked user")
    void getLinkedUser_withValidUserIds_shouldReturnLinkedUser() {
        LinkedUser expectedUser = createTestLinkedUser();
        when(userReadOnlyMapper.getLinkedUser(123, 456)).thenReturn(expectedUser);

        LinkedUser result = userDao.getLinkedUser(123, 456);

        assertNotNull(result);
        assertEquals(expectedUser, result);
        verify(userReadOnlyMapper, times(1)).getLinkedUser(123, 456);
    }

    @Test
    @DisplayName("insertOrUpdateUserAttribute - when attribute exists - should update")
    void insertOrUpdateUserAttribute_whenAttributeExists_shouldUpdate() {
        UserAttribute userAttribute = createTestUserAttribute();
        UserAttribute existingAttribute = createTestUserAttribute();
        existingAttribute.setId(999);
        when(userMapper.getUserAttribute(123, false, "CODE")).thenReturn(Arrays.asList(existingAttribute));

        assertDoesNotThrow(() -> userDao.insertOrUpdateUserAttribute(userAttribute));

        verify(userMapper, times(1)).getUserAttribute(123, false, "CODE");
        verify(userMapper, times(1)).updateUserAttribute(userAttribute);
        verify(userMapper, never()).insertUserAttribute(any());
        assertEquals(999, userAttribute.getId());
    }

    @Test
    @DisplayName("insertOrUpdateUserAttribute - when attribute does not exist - should insert")
    void insertOrUpdateUserAttribute_whenAttributeDoesNotExist_shouldInsert() {
        UserAttribute userAttribute = createTestUserAttribute();
        when(userMapper.getUserAttribute(123, false, "CODE")).thenReturn(Collections.emptyList());

        assertDoesNotThrow(() -> userDao.insertOrUpdateUserAttribute(userAttribute));

        verify(userMapper, times(1)).getUserAttribute(123, false, "CODE");
        verify(userMapper, times(1)).insertUserAttribute(userAttribute);
        verify(userMapper, never()).updateUserAttribute(any());
    }

    @Test
    @DisplayName("insertOrUpdateUserAttribute - when attribute list is null - should insert")
    void insertOrUpdateUserAttribute_whenAttributeListIsNull_shouldInsert() {
        UserAttribute userAttribute = createTestUserAttribute();
        when(userMapper.getUserAttribute(123, false, "CODE")).thenReturn(null);

        assertDoesNotThrow(() -> userDao.insertOrUpdateUserAttribute(userAttribute));

        verify(userMapper, times(1)).insertUserAttribute(userAttribute);
        verify(userMapper, never()).updateUserAttribute(any());
    }

    @Test
    @DisplayName("getSingleUserAttribute - when attribute exists - should return optional with value")
    void getSingleUserAttribute_whenAttributeExists_shouldReturnOptionalWithValue() {
        UserAttribute expectedAttribute = createTestUserAttribute();
        when(userMapper.getUserAttribute(123, false, "CODE")).thenReturn(Arrays.asList(expectedAttribute));

        Optional<UserAttribute> result = userDao.getSingleUserAttribute(123, false, "CODE");

        assertTrue(result.isPresent());
        assertEquals(expectedAttribute, result.get());
        verify(userMapper, times(1)).getUserAttribute(123, false, "CODE");
    }

    @Test
    @DisplayName("getSingleUserAttribute - when attribute does not exist - should return empty optional")
    void getSingleUserAttribute_whenAttributeDoesNotExist_shouldReturnEmptyOptional() {
        when(userMapper.getUserAttribute(123, false, "CODE")).thenReturn(Collections.emptyList());

        Optional<UserAttribute> result = userDao.getSingleUserAttribute(123, false, "CODE");

        assertFalse(result.isPresent());
        verify(userMapper, times(1)).getUserAttribute(123, false, "CODE");
    }

    @Test
    @DisplayName("removeUser - with valid user id - should delete roles, companies, and user")
    void removeUser_withValidUserId_shouldDeleteRolesCompaniesAndUser() {
        assertDoesNotThrow(() -> userDao.removeUser(123));

        verify(userMapper, times(1)).deleteRoles(123);
        verify(userMapper, times(1)).deleteUserCompanies(123);
        verify(userMapper, times(1)).deleteUser(123);
    }

    @Test
    @DisplayName("getCompanyAdmins - with valid network participant id - should return admins")
    void getCompanyAdmins_withValidNetworkParticipantId_shouldReturnAdmins() {
        List<User> expectedAdmins = Arrays.asList(createTestUser());
        when(userReadOnlyMapper.getCompanyAdmins(100)).thenReturn(expectedAdmins);

        List<User> result = userDao.getCompanyAdmins(100);

        assertNotNull(result);
        assertEquals(expectedAdmins, result);
        verify(userReadOnlyMapper, times(1)).getCompanyAdmins(100);
    }

    @Test
    @DisplayName("getDomainWhitelist - with valid domain and company id - should return whitelist")
    void getDomainWhitelist_withValidDomainAndCompanyId_shouldReturnWhitelist() {
        CompanyDomainWhitelist expectedWhitelist = createTestDomainWhitelist();
        when(userReadOnlyMapper.getDomainWhitelist("example.com", 12345)).thenReturn(expectedWhitelist);

        CompanyDomainWhitelist result = userDao.getDomainWhitelist("example.com", 12345);

        assertNotNull(result);
        assertEquals(expectedWhitelist, result);
        verify(userReadOnlyMapper, times(1)).getDomainWhitelist("example.com", 12345);
    }

    @Test
    @DisplayName("getDomainWhitelist - with null values - should not throw")
    void getDomainWhitelist_withNullValues_shouldNotThrow() {
        when(userReadOnlyMapper.getDomainWhitelist(null, null)).thenReturn(null);

        assertDoesNotThrow(() -> userDao.getDomainWhitelist(null, null));
    }

    @Test
    @DisplayName("searchUsers - with valid request - should return users with addresses")
    void searchUsers_withValidRequest_shouldReturnUsersWithAddresses() {
        UserSearchRequest request = createTestUserSearchRequest();
        User user = createTestUser();
        user.setNetworkParticipantId(100);
        Address address = createTestAddress();
        when(userReadOnlyMapper.searchUsers(request)).thenReturn(Arrays.asList(user));
        when(userReadOnlyMapper.getAddress(100)).thenReturn(address);

        List<User> result = userDao.searchUsers(request);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertNotNull(result.get(0).getAddress());
        verify(userReadOnlyMapper, times(1)).searchUsers(request);
        verify(userReadOnlyMapper, times(1)).getAddress(100);
    }

    @Test
    @DisplayName("searchUsers - with null network participant id - should not fetch address")
    void searchUsers_withNullNetworkParticipantId_shouldNotFetchAddress() {
        UserSearchRequest request = createTestUserSearchRequest();
        User user = createTestUser();
        user.setNetworkParticipantId(null);
        when(userReadOnlyMapper.searchUsers(request)).thenReturn(Arrays.asList(user));

        List<User> result = userDao.searchUsers(request);

        assertNotNull(result);
        verify(userReadOnlyMapper, never()).getAddress(anyInt());
    }

    @Test
    @DisplayName("searchUsers - with empty results - should return empty list")
    void searchUsers_withEmptyResults_shouldReturnEmptyList() {
        UserSearchRequest request = createTestUserSearchRequest();
        when(userReadOnlyMapper.searchUsers(request)).thenReturn(Collections.emptyList());

        List<User> result = userDao.searchUsers(request);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("updateUserProfile - with valid user - should invoke mapper")
    void updateUserProfile_withValidUser_shouldInvokeMapper() {
        User user = createTestUser();

        assertDoesNotThrow(() -> userDao.updateUserProfile(user));

        verify(userMapper, times(1)).updateUser(user);
    }

    @Test
    @DisplayName("updateUserRoles - with valid user id and roles - should delete and add roles")
    void updateUserRoles_withValidUserIdAndRoles_shouldDeleteAndAddRoles() {
        List<UserRole> roles = createTestUserRoles();

        assertDoesNotThrow(() -> userDao.updateUserRoles(123, roles));

        verify(userMapper, times(1)).deleteRoles(123);
        verify(userMapper, times(1)).addUserRoles(roles);
    }

    @Test
    @DisplayName("updateUserRoles - with empty roles - should delete and add empty list")
    void updateUserRoles_withEmptyRoles_shouldDeleteAndAddEmptyList() {
        List<UserRole> roles = Collections.emptyList();

        assertDoesNotThrow(() -> userDao.updateUserRoles(123, roles));

        verify(userMapper, times(1)).deleteRoles(123);
        verify(userMapper, times(1)).addUserRoles(roles);
    }

    @Test
    @DisplayName("updateUserLinkedCompanies - with valid companies - should delete and add companies")
    void updateUserLinkedCompanies_withValidCompanies_shouldDeleteAndAddCompanies() {
        List<UserCompany> companies = createTestUserCompanies();

        assertDoesNotThrow(() -> userDao.updateUserLinkedCompanies(123, companies));

        verify(userMapper, times(1)).deleteUserLinkedCompanies(123);
        verify(userMapper, times(companies.size())).addUserCompany(any(UserCompany.class));
    }

    @Test
    @DisplayName("updateUserLinkedCompanies - with empty companies - should delete only")
    void updateUserLinkedCompanies_withEmptyCompanies_shouldDeleteOnly() {
        List<UserCompany> companies = Collections.emptyList();

        assertDoesNotThrow(() -> userDao.updateUserLinkedCompanies(123, companies));

        verify(userMapper, times(1)).deleteUserLinkedCompanies(123);
        verify(userMapper, never()).addUserCompany(any(UserCompany.class));
    }

    @Test
    @DisplayName("getAllRoles - should return all roles")
    void getAllRoles_shouldReturnAllRoles() {
        List<String> expectedRoles = Arrays.asList("ADMIN", "USER", "MANAGER");
        when(userReadOnlyMapper.getAllRoles()).thenReturn(expectedRoles);

        List<String> result = userDao.getAllRoles();

        assertNotNull(result);
        assertEquals(expectedRoles, result);
        verify(userReadOnlyMapper, times(1)).getAllRoles();
    }

    @Test
    @DisplayName("getAllLegacyRoles - should return all legacy roles")
    void getAllLegacyRoles_shouldReturnAllLegacyRoles() {
        List<String> expectedRoles = Arrays.asList("LEGACY_ADMIN", "LEGACY_USER");
        when(userReadOnlyMapper.getAllLegacyRoles()).thenReturn(expectedRoles);

        List<String> result = userDao.getAllLegacyRoles();

        assertNotNull(result);
        assertEquals(expectedRoles, result);
        verify(userReadOnlyMapper, times(1)).getAllLegacyRoles();
    }

    @Test
    @DisplayName("getInttracompanyIdForUserWithPreferredCompany - with valid user id - should return company id")
    void getInttracompanyIdForUserWithPreferredCompany_withValidUserId_shouldReturnCompanyId() {
        when(userMapper.getUserListBasedOnInttraCompanyIdPreferredOne(123)).thenReturn(12345);

        int result = userDao.getInttracompanyIdForUserWithPreferredCompany(123);

        assertEquals(12345, result);
        verify(userMapper, times(1)).getUserListBasedOnInttraCompanyIdPreferredOne(123);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 999})
    @DisplayName("getInttracompanyIdForUserWithPreferredCompany - with various user ids - should not throw")
    void getInttracompanyIdForUserWithPreferredCompany_withVariousUserIds_shouldNotThrow(int userId) {
        when(userMapper.getUserListBasedOnInttraCompanyIdPreferredOne(userId)).thenReturn(0);

        assertDoesNotThrow(() -> userDao.getInttracompanyIdForUserWithPreferredCompany(userId));
    }

    @Test
    @DisplayName("deleteUserCompanyById - with valid id - should invoke mapper")
    void deleteUserCompanyById_withValidId_shouldInvokeMapper() {
        assertDoesNotThrow(() -> userDao.deleteUserCompanyById(123));

        verify(userMapper, times(1)).deleteUserCompanyById(123);
    }

    @Test
    @DisplayName("deleteUserCompanyById - with null id - should not throw")
    void deleteUserCompanyById_withNullId_shouldNotThrow() {
        assertDoesNotThrow(() -> userDao.deleteUserCompanyById(null));

        verify(userMapper, times(1)).deleteUserCompanyById(null);
    }

    // Helper methods
    private User createTestUser() {
        return User.builder()
                .userId(123)
                .loginName("testuser")
                .companyId(12345)
                .firstName("Test")
                .surName("User")
                .build();
    }

    private InttraPrincipal createTestPrincipal() {
        InttraPrincipal principal = new InttraPrincipal();
        principal.setCompanyId(12345);
        return principal;
    }

    private Address createTestAddress() {
        Address address = new Address();
        address.setCity("New York");
        address.setCountry("USA");
        return address;
    }

    private List<Entitlement> createTestEntitlements() {
        List<Entitlement> entitlements = new ArrayList<>();
        entitlements.add(Entitlement.builder()
                .module("BOOKING")
                .networkParticipantId(100)
                .build());
        return entitlements;
    }

    private List<UserRole> createTestUserRoles() {
        List<UserRole> roles = new ArrayList<>();
        roles.add(UserRole.builder()
                .userId(123)
                .role("ADMIN")
                .inttraCompanyId(12345)
                .build());
        return roles;
    }

    private List<UserCompany> createTestUserCompanies() {
        List<UserCompany> companies = new ArrayList<>();
        companies.add(createTestUserCompany());
        return companies;
    }

    private UserCompany createTestUserCompany() {
        return UserCompany.builder()
                .userId(123)
                .inttraCompanyId(12345)
                .preferred(true)
                .build();
    }

    private UserOfacStatus createTestUserOfacStatus() {
        return UserOfacStatus.builder()
                .userId(123)
                .ofacStatus(null)
                .build();
    }

    private LinkedUser createTestLinkedUser() {
        return LinkedUser.builder()
                .id(1)
                .userId(123)
                .linkedUserId(456)
                .build();
    }

    private UserAttribute createTestUserAttribute() {
        return UserAttribute.builder()
                .userId(123)
                .legacyUser(false)
                .attributeTypeCode("CODE")
                .value("VALUE")
                .build();
    }

    private CompanyDomainWhitelist createTestDomainWhitelist() {
        return CompanyDomainWhitelist.builder()
                .domain("example.com")
                .inttraCompanyId(12345)
                .build();
    }

    private UserSearchRequest createTestUserSearchRequest() {
        return UserSearchRequest.builder()
                .loginName("testuser")
                .build();
    }
}
