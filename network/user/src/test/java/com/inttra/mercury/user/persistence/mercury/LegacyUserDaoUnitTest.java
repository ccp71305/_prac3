package com.inttra.mercury.user.persistence.mercury;

import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.user.persistence.mercury.model.LegacyUserDetails;
import com.inttra.mercury.user.persistence.mercury.model.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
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
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("LegacyUserDao - Unit Tests")
class LegacyUserDaoUnitTest {

    @Mock
    private LegacyUserMapper mapper;

    @Mock
    private LegacyUserReadOnlyMapper readOnlyMapper;

    @InjectMocks
    private LegacyUserDao legacyUserDao;

    @Captor
    private ArgumentCaptor<List<UserRole>> userRolesCaptor;

    private static final int TEST_USER_ID = 100;
    private static final int TEST_NEW_USER_ID = 200;
    private static final int TEST_COMPANY_ID = 12345;
    private static final String TEST_LOGIN_NAME = "testuser@example.com";
    private static final String TEST_CREATED_BY = "admin";
    private static final String TEST_ROLE_1 = "ROLE_ADMIN";
    private static final String TEST_ROLE_2 = "ROLE_USER";
    private static final int TEST_NETWORK_PARTICIPANT_ID = 500;

    @BeforeEach
    void setUp() {
        // Setup common mock behaviors
        when(mapper.getUserDetailsById(anyInt())).thenReturn(createTestLegacyUserDetails());
        when(readOnlyMapper.getUserDetailsByLogin(anyString())).thenReturn(Collections.singletonList(createTestLegacyUserDetails()));
        when(readOnlyMapper.getUserDetailsByNewUserId(anyInt())).thenReturn(Collections.singletonList(createTestLegacyUserDetails()));
        when(mapper.getCompaniesFromLegacyUser(anyInt())).thenReturn(Collections.singleton(TEST_COMPANY_ID));
    }

    @Test
    @DisplayName("createLegacyUser - with valid user and roles - should create user and roles")
    void createLegacyUser_withValidUserAndRoles_shouldCreateUserAndRoles() {
        // Given
        User user = createTestUser();
        user.setLegacyRoles(new HashSet<>(Arrays.asList(TEST_ROLE_1, TEST_ROLE_2)));
        LegacyUserDetails expectedDetails = createTestLegacyUserDetails();
        when(mapper.getUserDetailsById(user.getLegacyUserId())).thenReturn(expectedDetails);

        // When
        LegacyUserDetails result = legacyUserDao.createLegacyUser(user);

        // Then
        assertNotNull(result);
        assertEquals(expectedDetails.getUserId(), result.getUserId());
        verify(mapper, times(1)).insertUser(user);
        verify(mapper, times(1)).insertLegacyUserRoles(userRolesCaptor.capture());
        
        List<UserRole> capturedRoles = userRolesCaptor.getValue();
        assertEquals(2, capturedRoles.size());
        
        Set<String> capturedRoleNames = new HashSet<>();
        for (UserRole role : capturedRoles) {
            capturedRoleNames.add(role.getRole());
        }
        assertTrue(capturedRoleNames.contains(TEST_ROLE_1));
        assertTrue(capturedRoleNames.contains(TEST_ROLE_2));
        
        verify(mapper, times(1)).getUserDetailsById(user.getLegacyUserId());
        assertNotNull(user.getCreatedDateUtc());
    }

    @Test
    @DisplayName("createLegacyUser - with valid user without roles - should create user only")
    void createLegacyUser_withValidUserWithoutRoles_shouldCreateUserOnly() {
        // Given
        User user = createTestUser();
        user.setLegacyRoles(null);
        LegacyUserDetails expectedDetails = createTestLegacyUserDetails();
        when(mapper.getUserDetailsById(user.getLegacyUserId())).thenReturn(expectedDetails);

        // When
        LegacyUserDetails result = legacyUserDao.createLegacyUser(user);

        // Then
        assertNotNull(result);
        verify(mapper, times(1)).insertUser(user);
        verify(mapper, never()).insertLegacyUserRoles(anyList());
        verify(mapper, times(1)).getUserDetailsById(user.getLegacyUserId());
    }

    @Test
    @DisplayName("createLegacyUser - with empty roles list - should create user only")
    void createLegacyUser_withEmptyRolesList_shouldCreateUserOnly() {
        // Given
        User user = createTestUser();
        user.setLegacyRoles(Collections.emptySet());
        LegacyUserDetails expectedDetails = createTestLegacyUserDetails();
        when(mapper.getUserDetailsById(user.getLegacyUserId())).thenReturn(expectedDetails);

        // When
        LegacyUserDetails result = legacyUserDao.createLegacyUser(user);

        // Then
        assertNotNull(result);
        verify(mapper, times(1)).insertUser(user);
        verify(mapper, never()).insertLegacyUserRoles(anyList());
        verify(mapper, times(1)).getUserDetailsById(user.getLegacyUserId());
    }

    @Test
    @DisplayName("createLegacyUser - with single role - should create user and role")
    void createLegacyUser_withSingleRole_shouldCreateUserAndRole() {
        // Given
        User user = createTestUser();
        user.setLegacyRoles(Collections.singleton(TEST_ROLE_1));
        LegacyUserDetails expectedDetails = createTestLegacyUserDetails();
        when(mapper.getUserDetailsById(user.getLegacyUserId())).thenReturn(expectedDetails);

        // When
        LegacyUserDetails result = legacyUserDao.createLegacyUser(user);

        // Then
        assertNotNull(result);
        verify(mapper, times(1)).insertUser(user);
        verify(mapper, times(1)).insertLegacyUserRoles(userRolesCaptor.capture());
        
        List<UserRole> capturedRoles = userRolesCaptor.getValue();
        assertEquals(1, capturedRoles.size());
        assertEquals(TEST_ROLE_1, capturedRoles.get(0).getRole());
    }

    @Test
    @DisplayName("createLegacyUser - sets created date - should set date before insertion")
    void createLegacyUser_setsCreatedDate_shouldSetDateBeforeInsertion() {
        // Given
        User user = createTestUser();
        user.setCreatedDateUtc(null);
        user.setLegacyRoles(null);
        when(mapper.getUserDetailsById(user.getLegacyUserId())).thenReturn(createTestLegacyUserDetails());

        // When
        legacyUserDao.createLegacyUser(user);

        // Then
        assertNotNull(user.getCreatedDateUtc());
        verify(mapper, times(1)).insertUser(user);
    }

    @Test
    @DisplayName("updateLegacyUser - with valid user and roles - should update user and roles")
    void updateLegacyUser_withValidUserAndRoles_shouldUpdateUserAndRoles() {
        // Given
        User user = createTestUser();
        user.setLegacyRoles(new HashSet<>(Arrays.asList(TEST_ROLE_1, TEST_ROLE_2)));
        LegacyUserDetails expectedDetails = createTestLegacyUserDetails();
        when(mapper.getUserDetailsById(user.getLegacyUserId())).thenReturn(expectedDetails);

        // When
        LegacyUserDetails result = legacyUserDao.updateLegacyUser(user);

        // Then
        assertNotNull(result);
        assertEquals(expectedDetails.getUserId(), result.getUserId());
        verify(mapper, times(1)).updateUser(user, user.getLegacyUserId());
        verify(mapper, times(1)).deleteLegacyUserRoles(user.getLegacyUserId());
        verify(mapper, times(1)).insertLegacyUserRoles(userRolesCaptor.capture());
        
        List<UserRole> capturedRoles = userRolesCaptor.getValue();
        assertEquals(2, capturedRoles.size());
        
        verify(mapper, times(1)).getUserDetailsById(user.getLegacyUserId());
    }

    @Test
    @DisplayName("updateLegacyUser - with null roles - should update user only")
    void updateLegacyUser_withNullRoles_shouldUpdateUserOnly() {
        // Given
        User user = createTestUser();
        user.setLegacyRoles(null);
        LegacyUserDetails expectedDetails = createTestLegacyUserDetails();
        when(mapper.getUserDetailsById(user.getLegacyUserId())).thenReturn(expectedDetails);

        // When
        LegacyUserDetails result = legacyUserDao.updateLegacyUser(user);

        // Then
        assertNotNull(result);
        verify(mapper, times(1)).updateUser(user, user.getLegacyUserId());
        verify(mapper, never()).deleteLegacyUserRoles(anyInt());
        verify(mapper, never()).insertLegacyUserRoles(anyList());
        verify(mapper, times(1)).getUserDetailsById(user.getLegacyUserId());
    }

    @Test
    @DisplayName("updateLegacyUser - with empty roles list - should update user only")
    void updateLegacyUser_withEmptyRolesList_shouldUpdateUserOnly() {
        // Given
        User user = createTestUser();
        user.setLegacyRoles(Collections.emptySet());
        LegacyUserDetails expectedDetails = createTestLegacyUserDetails();
        when(mapper.getUserDetailsById(user.getLegacyUserId())).thenReturn(expectedDetails);

        // When
        LegacyUserDetails result = legacyUserDao.updateLegacyUser(user);

        // Then
        assertNotNull(result);
        verify(mapper, times(1)).updateUser(user, user.getLegacyUserId());
        verify(mapper, never()).deleteLegacyUserRoles(anyInt());
        verify(mapper, never()).insertLegacyUserRoles(anyList());
    }

    @Test
    @DisplayName("getUserDetailsForLoginName - with existing login - should return user details with address")
    void getUserDetailsForLoginName_withExistingLogin_shouldReturnUserDetailsWithAddress() {
        // Given
        LegacyUserDetails userDetails = createTestLegacyUserDetails();
        userDetails.setLoginName(TEST_LOGIN_NAME);
        userDetails.setNetworkParticipantId(TEST_NETWORK_PARTICIPANT_ID);
        Address address = createTestAddress();
        
        when(readOnlyMapper.getUserDetailsByLogin(TEST_LOGIN_NAME)).thenReturn(Collections.singletonList(userDetails));
        when(readOnlyMapper.getAddress(TEST_NETWORK_PARTICIPANT_ID)).thenReturn(address);

        // When
        LegacyUserDetails result = legacyUserDao.getUserDetailsForLoginName(TEST_LOGIN_NAME);

        // Then
        assertNotNull(result);
        assertEquals(TEST_LOGIN_NAME, result.getLoginName());
        assertNotNull(result.getAddress());
        assertEquals(address, result.getAddress());
        verify(readOnlyMapper, times(1)).getUserDetailsByLogin(TEST_LOGIN_NAME);
        verify(readOnlyMapper, times(1)).getAddress(TEST_NETWORK_PARTICIPANT_ID);
    }

    @Test
    @DisplayName("getUserDetailsForLoginName - with existing login but no network participant - should return user details without address")
    void getUserDetailsForLoginName_withExistingLoginButNoNetworkParticipant_shouldReturnUserDetailsWithoutAddress() {
        // Given
        LegacyUserDetails userDetails = createTestLegacyUserDetails();
        userDetails.setLoginName(TEST_LOGIN_NAME);
        userDetails.setNetworkParticipantId(null);
        
        when(readOnlyMapper.getUserDetailsByLogin(TEST_LOGIN_NAME)).thenReturn(Collections.singletonList(userDetails));

        // When
        LegacyUserDetails result = legacyUserDao.getUserDetailsForLoginName(TEST_LOGIN_NAME);

        // Then
        assertNotNull(result);
        assertEquals(TEST_LOGIN_NAME, result.getLoginName());
        verify(readOnlyMapper, times(1)).getUserDetailsByLogin(TEST_LOGIN_NAME);
        verify(readOnlyMapper, never()).getAddress(anyInt());
    }

    @Test
    @DisplayName("getUserDetailsForLoginName - with non-existing login - should return null")
    void getUserDetailsForLoginName_withNonExistingLogin_shouldReturnNull() {
        // Given
        when(readOnlyMapper.getUserDetailsByLogin("nonexistent@example.com")).thenReturn(Collections.emptyList());

        // When
        LegacyUserDetails result = legacyUserDao.getUserDetailsForLoginName("nonexistent@example.com");

        // Then
        assertNull(result);
        verify(readOnlyMapper, times(1)).getUserDetailsByLogin("nonexistent@example.com");
    }

    @Test
    @DisplayName("getUserDetailsForLoginName - with null result from mapper - should return null")
    void getUserDetailsForLoginName_withNullResultFromMapper_shouldReturnNull() {
        // Given
        when(readOnlyMapper.getUserDetailsByLogin("test@example.com")).thenReturn(null);

        // When
        LegacyUserDetails result = legacyUserDao.getUserDetailsForLoginName("test@example.com");

        // Then
        assertNull(result);
        verify(readOnlyMapper, times(1)).getUserDetailsByLogin("test@example.com");
    }

    @Test
    @DisplayName("getUserDetailsForLoginName - with multiple results - should return matching login")
    void getUserDetailsForLoginName_withMultipleResults_shouldReturnMatchingLogin() {
        // Given
        LegacyUserDetails user1 = createTestLegacyUserDetails();
        user1.setLoginName("other@example.com");
        
        LegacyUserDetails user2 = createTestLegacyUserDetails();
        user2.setLoginName(TEST_LOGIN_NAME);
        user2.setNetworkParticipantId(TEST_NETWORK_PARTICIPANT_ID);
        
        when(readOnlyMapper.getUserDetailsByLogin(TEST_LOGIN_NAME)).thenReturn(Arrays.asList(user1, user2));
        when(readOnlyMapper.getAddress(TEST_NETWORK_PARTICIPANT_ID)).thenReturn(createTestAddress());

        // When
        LegacyUserDetails result = legacyUserDao.getUserDetailsForLoginName(TEST_LOGIN_NAME);

        // Then
        assertNotNull(result);
        assertEquals(TEST_LOGIN_NAME, result.getLoginName());
    }

    @Test
    @DisplayName("getUserDetails - with existing user - should return user details with address")
    void getUserDetails_withExistingUser_shouldReturnUserDetailsWithAddress() {
        // Given
        LegacyUserDetails userDetails = createTestLegacyUserDetails();
        userDetails.setNetworkParticipantId(TEST_NETWORK_PARTICIPANT_ID);
        Address address = createTestAddress();
        
        when(mapper.getUserDetailsById(TEST_USER_ID)).thenReturn(userDetails);
        when(mapper.getAddress(TEST_NETWORK_PARTICIPANT_ID)).thenReturn(address);

        // When
        LegacyUserDetails result = legacyUserDao.getUserDetails(TEST_USER_ID);

        // Then
        assertNotNull(result);
        assertEquals(TEST_USER_ID, result.getUserId());
        assertNotNull(result.getAddress());
        assertEquals(address, result.getAddress());
        verify(mapper, times(1)).getUserDetailsById(TEST_USER_ID);
        verify(mapper, times(1)).getAddress(TEST_NETWORK_PARTICIPANT_ID);
    }

    @Test
    @DisplayName("getUserDetails - with existing user but no network participant - should return user details without address")
    void getUserDetails_withExistingUserButNoNetworkParticipant_shouldReturnUserDetailsWithoutAddress() {
        // Given
        LegacyUserDetails userDetails = createTestLegacyUserDetails();
        userDetails.setNetworkParticipantId(null);
        
        when(mapper.getUserDetailsById(TEST_USER_ID)).thenReturn(userDetails);

        // When
        LegacyUserDetails result = legacyUserDao.getUserDetails(TEST_USER_ID);

        // Then
        assertNotNull(result);
        assertEquals(TEST_USER_ID, result.getUserId());
        verify(mapper, times(1)).getUserDetailsById(TEST_USER_ID);
        verify(mapper, never()).getAddress(anyInt());
    }

    @Test
    @DisplayName("getUserDetails - with non-existing user - should return null")
    void getUserDetails_withNonExistingUser_shouldReturnNull() {
        // Given
        when(mapper.getUserDetailsById(999)).thenReturn(null);

        // When
        LegacyUserDetails result = legacyUserDao.getUserDetails(999);

        // Then
        assertNull(result);
        verify(mapper, times(1)).getUserDetailsById(999);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, -1, 100, 999999})
    @DisplayName("getUserDetails - with various user IDs - should not throw")
    void getUserDetails_withVariousUserIds_shouldNotThrow(int userId) {
        assertDoesNotThrow(() -> legacyUserDao.getUserDetails(userId));
        verify(mapper).getUserDetailsById(userId);
    }

    @Test
    @DisplayName("getUserDetailsByNewUserId - with existing new user ID - should return list of user details")
    void getUserDetailsByNewUserId_withExistingNewUserId_shouldReturnListOfUserDetails() {
        // Given
        List<LegacyUserDetails> expectedList = Arrays.asList(createTestLegacyUserDetails(), createTestLegacyUserDetails());
        when(readOnlyMapper.getUserDetailsByNewUserId(TEST_NEW_USER_ID)).thenReturn(expectedList);

        // When
        List<LegacyUserDetails> result = legacyUserDao.getUserDetailsByNewUserId(TEST_NEW_USER_ID);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(readOnlyMapper, times(1)).getUserDetailsByNewUserId(TEST_NEW_USER_ID);
    }

    @Test
    @DisplayName("getUserDetailsByNewUserId - with non-existing new user ID - should return empty list")
    void getUserDetailsByNewUserId_withNonExistingNewUserId_shouldReturnEmptyList() {
        // Given
        when(readOnlyMapper.getUserDetailsByNewUserId(999)).thenReturn(Collections.emptyList());

        // When
        List<LegacyUserDetails> result = legacyUserDao.getUserDetailsByNewUserId(999);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(readOnlyMapper, times(1)).getUserDetailsByNewUserId(999);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, -1, 100, 999999})
    @DisplayName("getUserDetailsByNewUserId - with various new user IDs - should not throw")
    void getUserDetailsByNewUserId_withVariousNewUserIds_shouldNotThrow(int newUserId) {
        assertDoesNotThrow(() -> legacyUserDao.getUserDetailsByNewUserId(newUserId));
        verify(readOnlyMapper).getUserDetailsByNewUserId(newUserId);
    }

    @Test
    @DisplayName("getCompaniesFromLegacyUser - with existing new user ID - should return set of company IDs")
    void getCompaniesFromLegacyUser_withExistingNewUserId_shouldReturnSetOfCompanyIds() {
        // Given
        Set<Integer> expectedCompanies = new HashSet<>(Arrays.asList(12345, 67890));
        when(mapper.getCompaniesFromLegacyUser(TEST_NEW_USER_ID)).thenReturn(expectedCompanies);

        // When
        Set<Integer> result = legacyUserDao.getCompaniesFromLegacyUser(TEST_NEW_USER_ID);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(12345));
        assertTrue(result.contains(67890));
        verify(mapper, times(1)).getCompaniesFromLegacyUser(TEST_NEW_USER_ID);
    }

    @Test
    @DisplayName("getCompaniesFromLegacyUser - with non-existing new user ID - should return empty set")
    void getCompaniesFromLegacyUser_withNonExistingNewUserId_shouldReturnEmptySet() {
        // Given
        when(mapper.getCompaniesFromLegacyUser(999)).thenReturn(Collections.emptySet());

        // When
        Set<Integer> result = legacyUserDao.getCompaniesFromLegacyUser(999);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mapper, times(1)).getCompaniesFromLegacyUser(999);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, -1, 100, 999999})
    @DisplayName("getCompaniesFromLegacyUser - with various new user IDs - should not throw")
    void getCompaniesFromLegacyUser_withVariousNewUserIds_shouldNotThrow(int newUserId) {
        assertDoesNotThrow(() -> legacyUserDao.getCompaniesFromLegacyUser(newUserId));
        verify(mapper).getCompaniesFromLegacyUser(newUserId);
    }

    @Test
    @DisplayName("createLegacyUser - role mapping - should map all role properties correctly")
    void createLegacyUser_roleMapping_shouldMapAllRolePropertiesCorrectly() {
        // Given
        User user = createTestUser();
        user.setLegacyRoles(Collections.singleton(TEST_ROLE_1));
        when(mapper.getUserDetailsById(user.getLegacyUserId())).thenReturn(createTestLegacyUserDetails());

        // When
        legacyUserDao.createLegacyUser(user);

        // Then
        verify(mapper).insertLegacyUserRoles(userRolesCaptor.capture());
        List<UserRole> roles = userRolesCaptor.getValue();
        
        assertEquals(1, roles.size());
        UserRole role = roles.get(0);
        assertEquals(user.getLegacyUserId(), role.getUserId());
        assertEquals(user.getCompanyId(), role.getInttraCompanyId());
        assertEquals(TEST_ROLE_1, role.getRole());
        assertEquals(user.getCreatedBy(), role.getLastModifiedBy());
    }

    @Test
    @DisplayName("updateLegacyUser - role mapping - should map all role properties correctly")
    void updateLegacyUser_roleMapping_shouldMapAllRolePropertiesCorrectly() {
        // Given
        User user = createTestUser();
        user.setLegacyRoles(Collections.singleton(TEST_ROLE_2));
        user.setLastModifiedBy("modifier");
        when(mapper.getUserDetailsById(user.getLegacyUserId())).thenReturn(createTestLegacyUserDetails());

        // When
        legacyUserDao.updateLegacyUser(user);

        // Then
        verify(mapper).insertLegacyUserRoles(userRolesCaptor.capture());
        List<UserRole> roles = userRolesCaptor.getValue();
        
        assertEquals(1, roles.size());
        UserRole role = roles.get(0);
        assertEquals(user.getLegacyUserId(), role.getUserId());
        assertEquals(user.getCompanyId(), role.getInttraCompanyId());
        assertEquals(TEST_ROLE_2, role.getRole());
        assertEquals("modifier", role.getLastModifiedBy());
    }

    @Test
    @DisplayName("constructor - should create instance successfully")
    void constructor_shouldCreateInstanceSuccessfully() {
        // When
        LegacyUserDao instance = assertDoesNotThrow(() -> new LegacyUserDao(mapper, readOnlyMapper));

        // Then
        assertNotNull(instance);
    }

    @Test
    @DisplayName("getUserDetailsForLoginName - with no matching login in results - should return null")
    void getUserDetailsForLoginName_withNoMatchingLoginInResults_shouldReturnNull() {
        // Given
        LegacyUserDetails user = createTestLegacyUserDetails();
        user.setLoginName("different@example.com");
        when(readOnlyMapper.getUserDetailsByLogin(TEST_LOGIN_NAME)).thenReturn(Collections.singletonList(user));

        // When
        LegacyUserDetails result = legacyUserDao.getUserDetailsForLoginName(TEST_LOGIN_NAME);

        // Then
        assertNull(result);
    }

    @Test
    @DisplayName("createLegacyUser - with multiple roles - should create all roles with correct mapping")
    void createLegacyUser_withMultipleRoles_shouldCreateAllRolesWithCorrectMapping() {
        // Given
        User user = createTestUser();
        Set<String> roles = new HashSet<>(Arrays.asList(TEST_ROLE_1, TEST_ROLE_2, "ROLE_MANAGER"));
        user.setLegacyRoles(roles);
        when(mapper.getUserDetailsById(user.getLegacyUserId())).thenReturn(createTestLegacyUserDetails());

        // When
        legacyUserDao.createLegacyUser(user);

        // Then
        verify(mapper).insertLegacyUserRoles(userRolesCaptor.capture());
        List<UserRole> capturedRoles = userRolesCaptor.getValue();
        
        assertEquals(3, capturedRoles.size());
        Set<String> capturedRoleNames = new HashSet<>();
        for (UserRole role : capturedRoles) {
            capturedRoleNames.add(role.getRole());
            assertEquals(user.getLegacyUserId(), role.getUserId());
            assertEquals(user.getCompanyId(), role.getInttraCompanyId());
        }
        assertTrue(capturedRoleNames.containsAll(roles));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "test@example.com", " ", "admin@test.com"})
    @DisplayName("getUserDetailsForLoginName - with various login names - should not throw")
    void getUserDetailsForLoginName_withVariousLoginNames_shouldNotThrow(String loginName) {
        assertDoesNotThrow(() -> legacyUserDao.getUserDetailsForLoginName(loginName));
        verify(readOnlyMapper).getUserDetailsByLogin(loginName);
    }

    // Helper methods
    private User createTestUser() {
        User user = new User();
        user.setLegacyUserId(TEST_USER_ID);
        user.setCompanyId(TEST_COMPANY_ID);
        user.setCreatedBy(TEST_CREATED_BY);
        user.setLastModifiedBy(TEST_CREATED_BY);
        return user;
    }

    private LegacyUserDetails createTestLegacyUserDetails() {
        return LegacyUserDetails.builder()
                .userId(TEST_USER_ID)
                .newUserId(TEST_NEW_USER_ID)
                .loginName(TEST_LOGIN_NAME)
                .userAccountStatus("ACTIVE")
                .networkParticipantId(TEST_NETWORK_PARTICIPANT_ID)
                .build();
    }

    private Address createTestAddress() {
        Address address = new Address();
        address.setCity("Test City");
        address.setCountry("Test Country");
        return address;
    }
}
