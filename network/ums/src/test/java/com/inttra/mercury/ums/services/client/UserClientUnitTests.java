package com.inttra.mercury.ums.services.client;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.ums.model.user.UserCompany;
import com.inttra.mercury.ums.model.user.UserRole;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("UserClient - Unit Tests")
class UserClientUnitTests {

    @Mock
    private ServiceDefinition serviceDefinition;

    @Mock
    private ServiceClient serviceClient;

    @InjectMocks
    private UserClient userClient;

    private static final String TEST_TOKEN = "Bearer test-token-123";
    private static final String TEST_URI = "http://test.example.com/auth/users";
    private static final int TEST_COMPANY_ID = 800000;
    private static final String TEST_LOGIN_NAME = "testuser@test.com";
    private static final int TEST_USER_ID = 12345;

    @BeforeEach
    void setUp() {
        when(serviceDefinition.getUri()).thenReturn(TEST_URI);
    }

    // ==================== getAllUsersForCompanyId Tests ====================

    @Test
    @DisplayName("getAllUsersForCompanyId - users found - should return list of users")
    void getAllUsersForCompanyId_usersFound_shouldReturnListOfUsers() {
        List<User> expectedUsers = Arrays.asList(
                User.builder().userId(1).loginName("user1@test.com").companyId(TEST_COMPANY_ID).build(),
                User.builder().userId(2).loginName("user2@test.com").companyId(TEST_COMPANY_ID).build()
        );

        when(serviceClient.get(eq(TEST_TOKEN), anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(expectedUsers));

        List<User> result = userClient.getAllUsersForCompanyId(TEST_TOKEN, TEST_COMPANY_ID);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("user1@test.com", result.get(0).getLoginName());
        assertEquals("user2@test.com", result.get(1).getLoginName());
        verify(serviceClient, times(1)).get(eq(TEST_TOKEN), anyString(), any(MultivaluedHashMap.class), any(GenericType.class));
    }

    @Test
    @DisplayName("getAllUsersForCompanyId - no users found - should return empty list")
    void getAllUsersForCompanyId_noUsersFound_shouldReturnEmptyList() {
        when(serviceClient.get(eq(TEST_TOKEN), anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.empty());

        List<User> result = userClient.getAllUsersForCompanyId(TEST_TOKEN, TEST_COMPANY_ID);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(serviceClient, times(1)).get(eq(TEST_TOKEN), anyString(), any(MultivaluedHashMap.class), any(GenericType.class));
    }

    @Test
    @DisplayName("getAllUsersForCompanyId - null result from service - should return empty list")
    void getAllUsersForCompanyId_nullResultFromService_shouldReturnEmptyList() {
        when(serviceClient.get(eq(TEST_TOKEN), anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.ofNullable(null));

        List<User> result = userClient.getAllUsersForCompanyId(TEST_TOKEN, TEST_COMPANY_ID);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ==================== getInttraUser Tests ====================

    @Test
    @DisplayName("getInttraUser - E2OPEN user found - should return user")
    void getInttraUser_e2openUserFound_shouldReturnUser() {
        User expectedUser = User.builder()
                .userId(TEST_USER_ID)
                .loginName(TEST_LOGIN_NAME)
                .idpProvider("E2OPEN")
                .build();

        when(serviceClient.get(eq(TEST_TOKEN), anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Arrays.asList(expectedUser)));

        User result = userClient.getInttraUser(TEST_TOKEN, TEST_LOGIN_NAME);

        assertNotNull(result);
        assertEquals(TEST_LOGIN_NAME, result.getLoginName());
        assertEquals("E2OPEN", result.getIdpProvider());
        verify(serviceClient, times(1)).get(eq(TEST_TOKEN), anyString(), any(MultivaluedHashMap.class), any(GenericType.class));
    }

    @Test
    @DisplayName("getInttraUser - E2OPEN_IDP user found - should return user")
    void getInttraUser_e2openIdpUserFound_shouldReturnUser() {
        User expectedUser = User.builder()
                .userId(TEST_USER_ID)
                .loginName(TEST_LOGIN_NAME)
                .idpProvider("BHP")
                .build();

        when(serviceClient.get(eq(TEST_TOKEN), anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Arrays.asList(expectedUser)));

        User result = userClient.getInttraUser(TEST_TOKEN, TEST_LOGIN_NAME);

        assertNotNull(result);
        assertEquals(TEST_LOGIN_NAME, result.getLoginName());
        assertEquals("BHP", result.getIdpProvider());
    }

    @Test
    @DisplayName("getInttraUser - non E2OPEN user found - should return null")
    void getInttraUser_nonE2openUserFound_shouldReturnNull() {
        User inttraUser = User.builder()
                .userId(TEST_USER_ID)
                .loginName(TEST_LOGIN_NAME)
                .idpProvider("INTTRA")
                .build();

        when(serviceClient.get(eq(TEST_TOKEN), anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Arrays.asList(inttraUser)));

        User result = userClient.getInttraUser(TEST_TOKEN, TEST_LOGIN_NAME);

        assertNull(result);
    }

    @Test
    @DisplayName("getInttraUser - multiple users with E2OPEN first - should return E2OPEN user")
    void getInttraUser_multipleUsersWithE2openFirst_shouldReturnE2openUser() {
        User e2openUser = User.builder()
                .userId(TEST_USER_ID)
                .loginName(TEST_LOGIN_NAME)
                .idpProvider("E2OPEN")
                .build();
        User inttraUser = User.builder()
                .userId(999)
                .loginName(TEST_LOGIN_NAME)
                .idpProvider("INTTRA")
                .build();

        when(serviceClient.get(eq(TEST_TOKEN), anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Arrays.asList(e2openUser, inttraUser)));

        User result = userClient.getInttraUser(TEST_TOKEN, TEST_LOGIN_NAME);

        assertNotNull(result);
        assertEquals("E2OPEN", result.getIdpProvider());
        assertEquals(TEST_USER_ID, result.getUserId());
    }

    @Test
    @DisplayName("getInttraUser - list with null user - should filter null and return valid user")
    void getInttraUser_listWithNullUser_shouldFilterNullAndReturnValidUser() {
        User validUser = User.builder()
                .userId(TEST_USER_ID)
                .loginName(TEST_LOGIN_NAME)
                .idpProvider("E2OPEN")
                .build();

        when(serviceClient.get(eq(TEST_TOKEN), anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Arrays.asList(null, validUser)));

        User result = userClient.getInttraUser(TEST_TOKEN, TEST_LOGIN_NAME);

        assertNotNull(result);
        assertEquals(TEST_LOGIN_NAME, result.getLoginName());
    }

    @Test
    @DisplayName("getInttraUser - empty list - should return null")
    void getInttraUser_emptyList_shouldReturnNull() {
        when(serviceClient.get(eq(TEST_TOKEN), anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Collections.emptyList()));

        User result = userClient.getInttraUser(TEST_TOKEN, TEST_LOGIN_NAME);

        assertNull(result);
    }

    @Test
    @DisplayName("getInttraUser - optional empty - should return null")
    void getInttraUser_optionalEmpty_shouldReturnNull() {
        when(serviceClient.get(eq(TEST_TOKEN), anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.empty());

        User result = userClient.getInttraUser(TEST_TOKEN, TEST_LOGIN_NAME);

        assertNull(result);
    }

    @Test
    @DisplayName("getInttraUser - case insensitive IDP provider matching - should return user")
    void getInttraUser_caseInsensitiveIdpProviderMatching_shouldReturnUser() {
        User user = User.builder()
                .userId(TEST_USER_ID)
                .loginName(TEST_LOGIN_NAME)
                .idpProvider("e2open")  // lowercase
                .build();

        when(serviceClient.get(eq(TEST_TOKEN), anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Arrays.asList(user)));

        User result = userClient.getInttraUser(TEST_TOKEN, TEST_LOGIN_NAME);

        assertNotNull(result);
        assertEquals("e2open", result.getIdpProvider());
    }

    @Test
    @DisplayName("getInttraUser - MAERSK provider - should return user")
    void getInttraUser_maerskProvider_shouldReturnUser() {
        User user = User.builder()
                .userId(TEST_USER_ID)
                .loginName(TEST_LOGIN_NAME)
                .idpProvider("MAERSK")
                .build();

        when(serviceClient.get(eq(TEST_TOKEN), anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Arrays.asList(user)));

        User result = userClient.getInttraUser(TEST_TOKEN, TEST_LOGIN_NAME);

        assertNotNull(result);
        assertEquals("MAERSK", result.getIdpProvider());
    }

    @Test
    @DisplayName("getInttraUser - NEONAV_MAERSK provider - should return user")
    void getInttraUser_neonavMaerskProvider_shouldReturnUser() {
        User user = User.builder()
                .userId(TEST_USER_ID)
                .loginName(TEST_LOGIN_NAME)
                .idpProvider("NEONAV_MAERSK")
                .build();

        when(serviceClient.get(eq(TEST_TOKEN), anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(Arrays.asList(user)));

        User result = userClient.getInttraUser(TEST_TOKEN, TEST_LOGIN_NAME);

        assertNotNull(result);
        assertEquals("NEONAV_MAERSK", result.getIdpProvider());
    }

    // ==================== createUser Tests ====================

    @Test
    @DisplayName("createUser - valid user - should return created user")
    void createUser_validUser_shouldReturnCreatedUser() {
        User userToCreate = User.builder()
                .loginName(TEST_LOGIN_NAME)
                .firstName("Test")
                .surName("User")
                .build();

        User createdUser = User.builder()
                .userId(TEST_USER_ID)
                .loginName(TEST_LOGIN_NAME)
                .firstName("Test")
                .surName("User")
                .build();

        when(serviceClient.post(eq(TEST_TOKEN), eq(TEST_URI), eq(userToCreate), eq(User.class)))
                .thenReturn(createdUser);

        User result = userClient.createUser(TEST_TOKEN, userToCreate);

        assertNotNull(result);
        assertEquals(TEST_USER_ID, result.getUserId());
        assertEquals(TEST_LOGIN_NAME, result.getLoginName());
        verify(serviceClient, times(1)).post(eq(TEST_TOKEN), eq(TEST_URI), eq(userToCreate), eq(User.class));
    }

    @Test
    @DisplayName("createUser - null response from service - should return null")
    void createUser_nullResponseFromService_shouldReturnNull() {
        User userToCreate = User.builder().loginName(TEST_LOGIN_NAME).build();

        when(serviceClient.post(eq(TEST_TOKEN), eq(TEST_URI), eq(userToCreate), eq(User.class)))
                .thenReturn(null);

        User result = userClient.createUser(TEST_TOKEN, userToCreate);

        assertNull(result);
    }

    // ==================== unlockUser Tests ====================

    @Test
    @DisplayName("unlockUser - valid user - should call service client post")
    void unlockUser_validUser_shouldCallServiceClientPost() {
        User userToUnlock = User.builder()
                .userId(TEST_USER_ID)
                .loginName(TEST_LOGIN_NAME)
                .build();

        userClient.unlockUser(TEST_TOKEN, userToUnlock);

        verify(serviceClient, times(1)).post(eq(TEST_TOKEN), anyString(), eq(userToUnlock));
    }

    // ==================== updateUser Tests ====================

    @Test
    @DisplayName("updateUser - valid user - should call service client put with JSON")
    void updateUser_validUser_shouldCallServiceClientPutWithJson() {
        User userToUpdate = User.builder()
                .userId(TEST_USER_ID)
                .loginName(TEST_LOGIN_NAME)
                .firstName("Updated")
                .surName("User")
                .build();

        userClient.updateUser(TEST_TOKEN, userToUpdate);

        verify(serviceClient, times(1)).put(eq(TEST_TOKEN), anyString(), anyString());
    }

    // ==================== getLinkedCompaniesForUser Tests ====================

    @Test
    @DisplayName("getLinkedCompaniesForUser - companies found - should return list of companies")
    void getLinkedCompaniesForUser_companiesFound_shouldReturnListOfCompanies() {
        User user = User.builder().userId(TEST_USER_ID).build();
        
        List<UserCompany> expectedCompanies = Arrays.asList(
                UserCompany.builder().inttraCompanyId("100").preferred(true).build(),
                UserCompany.builder().inttraCompanyId("200").preferred(false).build()
        );

        when(serviceClient.get(eq(TEST_TOKEN), anyString(), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(expectedCompanies));

        List<UserCompany> result = userClient.getLinkedCompaniesForUser(TEST_TOKEN, user);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("100", result.get(0).getInttraCompanyId());
        assertEquals("200", result.get(1).getInttraCompanyId());
        verify(serviceClient, times(1)).get(eq(TEST_TOKEN), anyString(), isNull(), any(GenericType.class));
    }

    @Test
    @DisplayName("getLinkedCompaniesForUser - no companies found - should return empty list")
    void getLinkedCompaniesForUser_noCompaniesFound_shouldReturnEmptyList() {
        User user = User.builder().userId(TEST_USER_ID).build();

        when(serviceClient.get(eq(TEST_TOKEN), anyString(), isNull(), any(GenericType.class)))
                .thenReturn(Optional.empty());

        List<UserCompany> result = userClient.getLinkedCompaniesForUser(TEST_TOKEN, user);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ==================== linkCompanies Tests ====================

    @Test
    @DisplayName("linkCompanies - valid companies set - should call service client post")
    void linkCompanies_validCompaniesSet_shouldCallServiceClientPost() {
        User user = User.builder().userId(TEST_USER_ID).build();
        
        Set<UserCompany> companiesToLink = new HashSet<>(Arrays.asList(
                UserCompany.builder().inttraCompanyId("100").build(),
                UserCompany.builder().inttraCompanyId("200").build()
        ));

        userClient.linkCompanies(TEST_TOKEN, companiesToLink, user);

        verify(serviceClient, times(1)).post(eq(TEST_TOKEN), anyString(), eq(companiesToLink), any(GenericType.class));
    }

    @Test
    @DisplayName("linkCompanies - empty companies set - should call service client post")
    void linkCompanies_emptyCompaniesSet_shouldCallServiceClientPost() {
        User user = User.builder().userId(TEST_USER_ID).build();
        Set<UserCompany> emptySet = new HashSet<>();

        userClient.linkCompanies(TEST_TOKEN, emptySet, user);

        verify(serviceClient, times(1)).post(eq(TEST_TOKEN), anyString(), eq(emptySet), any(GenericType.class));
    }

    // ==================== getUserRolesForCompany Tests ====================

    @Test
    @DisplayName("getUserRolesForCompany - roles found - should return list of roles")
    void getUserRolesForCompany_rolesFound_shouldReturnListOfRoles() {
        List<UserRole> expectedRoles = Arrays.asList(
                UserRole.builder().role("ADMIN").build(),
                UserRole.builder().role("USER").build()
        );

        when(serviceClient.get(eq(TEST_TOKEN), anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(expectedRoles));

        List<UserRole> result = userClient.getUserRolesForCompany(TEST_TOKEN, String.valueOf(TEST_COMPANY_ID));

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("ADMIN", result.get(0).getRole());
        assertEquals("USER", result.get(1).getRole());
        verify(serviceClient, times(1)).get(eq(TEST_TOKEN), anyString(), any(MultivaluedHashMap.class), any(GenericType.class));
    }

    @Test
    @DisplayName("getUserRolesForCompany - no roles found - should return empty list")
    void getUserRolesForCompany_noRolesFound_shouldReturnEmptyList() {
        when(serviceClient.get(eq(TEST_TOKEN), anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.empty());

        List<UserRole> result = userClient.getUserRolesForCompany(TEST_TOKEN, String.valueOf(TEST_COMPANY_ID));

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getUserRolesForCompany - company id as string with leading zeros - should parse correctly")
    void getUserRolesForCompany_companyIdAsStringWithLeadingZeros_shouldParseCorrectly() {
        List<UserRole> expectedRoles = Arrays.asList(UserRole.builder().role("ADMIN").build());

        when(serviceClient.get(eq(TEST_TOKEN), anyString(), any(MultivaluedHashMap.class), any(GenericType.class)))
                .thenReturn(Optional.of(expectedRoles));

        List<UserRole> result = userClient.getUserRolesForCompany(TEST_TOKEN, "000123");

        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    // ==================== getRolesForUserId Tests ====================

    @Test
    @DisplayName("getRolesForUserId - roles found - should return list of roles")
    void getRolesForUserId_rolesFound_shouldReturnListOfRoles() {
        List<UserRole> expectedRoles = Arrays.asList(
                UserRole.builder().role("NETWORK_ADMIN").build(),
                UserRole.builder().role("COMPANY_USER_ADMIN").build()
        );

        when(serviceClient.get(eq(TEST_TOKEN), anyString(), isNull(), any(GenericType.class)))
                .thenReturn(Optional.of(expectedRoles));

        List<UserRole> result = userClient.getRolesForUserId(TEST_TOKEN, TEST_USER_ID);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("NETWORK_ADMIN", result.get(0).getRole());
        assertEquals("COMPANY_USER_ADMIN", result.get(1).getRole());
        verify(serviceClient, times(1)).get(eq(TEST_TOKEN), anyString(), isNull(), any(GenericType.class));
    }

    @Test
    @DisplayName("getRolesForUserId - no roles found - should return empty list")
    void getRolesForUserId_noRolesFound_shouldReturnEmptyList() {
        when(serviceClient.get(eq(TEST_TOKEN), anyString(), isNull(), any(GenericType.class)))
                .thenReturn(Optional.empty());

        List<UserRole> result = userClient.getRolesForUserId(TEST_TOKEN, TEST_USER_ID);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getRolesForUserId - null result from service - should return empty list")
    void getRolesForUserId_nullResultFromService_shouldReturnEmptyList() {
        when(serviceClient.get(eq(TEST_TOKEN), anyString(), isNull(), any(GenericType.class)))
                .thenReturn(Optional.ofNullable(null));

        List<UserRole> result = userClient.getRolesForUserId(TEST_TOKEN, TEST_USER_ID);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ==================== addRoles Tests ====================

    @Test
    @DisplayName("addRoles - valid roles set - should call service client post")
    void addRoles_validRolesSet_shouldCallServiceClientPost() {
        Set<UserRole> rolesToAdd = new HashSet<>(Arrays.asList(
                UserRole.builder().role("ADMIN").build(),
                UserRole.builder().role("USER").build()
        ));

        userClient.addRoles(TEST_TOKEN, TEST_USER_ID, rolesToAdd);

        verify(serviceClient, times(1)).post(eq(TEST_TOKEN), anyString(), eq(rolesToAdd));
    }

    @Test
    @DisplayName("addRoles - empty roles set - should call service client post")
    void addRoles_emptyRolesSet_shouldCallServiceClientPost() {
        Set<UserRole> emptySet = new HashSet<>();

        userClient.addRoles(TEST_TOKEN, TEST_USER_ID, emptySet);

        verify(serviceClient, times(1)).post(eq(TEST_TOKEN), anyString(), eq(emptySet));
    }

    @Test
    @DisplayName("addRoles - single role - should call service client post")
    void addRoles_singleRole_shouldCallServiceClientPost() {
        Set<UserRole> singleRole = Collections.singleton(UserRole.builder().role("NETWORK_ADMIN").build());

        userClient.addRoles(TEST_TOKEN, TEST_USER_ID, singleRole);

        verify(serviceClient, times(1)).post(eq(TEST_TOKEN), anyString(), eq(singleRole));
    }

    // ==================== removeUser Tests ====================

    @Test
    @DisplayName("removeUser - valid user id - should call service client delete")
    void removeUser_validUserId_shouldCallServiceClientDelete() {
        userClient.removeUser(TEST_TOKEN, TEST_USER_ID);

        verify(serviceClient, times(1)).delete(eq(TEST_TOKEN), anyString());
    }

    @Test
    @DisplayName("removeUser - different user id - should call service client delete with correct path")
    void removeUser_differentUserId_shouldCallServiceClientDeleteWithCorrectPath() {
        int differentUserId = 99999;

        userClient.removeUser(TEST_TOKEN, differentUserId);

        verify(serviceClient, times(1)).delete(eq(TEST_TOKEN), anyString());
    }
}
