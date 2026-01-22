package com.inttra.mercury.users.persistence;

import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.model.UserAttribute;
import com.inttra.mercury.users.model.ChangePasswordRequest;
import com.inttra.mercury.users.model.CompanyDomainWhitelist;
import com.inttra.mercury.users.model.GLVParticipantModule;
import com.inttra.mercury.users.model.UserCompany;
import com.inttra.mercury.users.model.UserOfacStatus;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.model.UserSearchRequest;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapper;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapperReadOnly;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for UserDao.
 * Uses Mockito to mock UserMapper and UserMapperReadOnly dependencies.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class UserDaoUnitTest {

    @Mock
    private UserMapper mapper;

    @Mock
    private UserMapperReadOnly mapperReadOnly;

    @InjectMocks
    private UserDao userDao;

    private User testUser;
    private Address testAddress;

    @Before
    public void setUp() {
        testUser = User.builder()
                .userId(12345)
                .loginName("testuser@example.com")
                .firstName("Test")
                .surName("User")
                .companyId(1000)
                .networkParticipantId(100)
                .build();

        testAddress = Address.builder()
                .street1("123 Main St")
                .city("New York")
                .country("US")
                .build();
    }

    /**
     * Test getUserById returns user with address when networkParticipantId is present.
     */
    @Test
    public void testGetUserById_WithAddress() {
        // Arrange
        when(mapperReadOnly.getUserById(eq(12345))).thenReturn(testUser);
        when(mapperReadOnly.getAddress(eq(100))).thenReturn(testAddress);

        // Act
        User result = userDao.getUserById(12345);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(Integer.valueOf(12345), result.getUserId());
        Assert.assertEquals(testAddress, result.getAddress());
        verify(mapperReadOnly, times(1)).getUserById(eq(12345));
        verify(mapperReadOnly, times(1)).getAddress(eq(100));
    }

    /**
     * Test getUserById returns user without address when networkParticipantId is null.
     */
    @Test
    public void testGetUserById_WithoutAddress() {
        // Arrange
        User userWithoutNP = User.builder().userId(12345).loginName("test@example.com").build();
        when(mapperReadOnly.getUserById(eq(12345))).thenReturn(userWithoutNP);

        // Act
        User result = userDao.getUserById(12345);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(Integer.valueOf(12345), result.getUserId());
        Assert.assertNull(result.getAddress());
        verify(mapperReadOnly, times(1)).getUserById(eq(12345));
        verify(mapperReadOnly, never()).getAddress(anyInt());
    }

    /**
     * Test getUserById returns null when user not found.
     */
    @Test
    public void testGetUserById_NotFound() {
        // Arrange
        when(mapperReadOnly.getUserById(eq(99999))).thenReturn(null);

        // Act
        User result = userDao.getUserById(99999);

        // Assert
        Assert.assertNull(result);
        verify(mapperReadOnly, times(1)).getUserById(eq(99999));
    }

    /**
     * Test getUserAttributes returns empty list.
     */
    @Test
    public void testGetUserAttributes() {
        // Act
        List<UserAttribute> result = userDao.getUserAttributes(12345, false);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertTrue(result.isEmpty());
    }

    /**
     * Test getUserbyLogin returns user with address.
     */
    @Test
    public void testGetUserbyLogin_WithAddress() {
        // Arrange
        when(mapperReadOnly.getUserByLogin(eq("testuser@example.com"))).thenReturn(testUser);
        when(mapperReadOnly.getAddress(eq(100))).thenReturn(testAddress);

        // Act
        User result = userDao.getUserbyLogin("testuser@example.com");

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals("testuser@example.com", result.getLoginName());
        Assert.assertEquals(testAddress, result.getAddress());
        verify(mapperReadOnly, times(1)).getUserByLogin(eq("testuser@example.com"));
        verify(mapperReadOnly, times(1)).getAddress(eq(100));
    }

    /**
     * Test getUserbyLogin returns null when user not found.
     */
    @Test
    public void testGetUserbyLogin_NotFound() {
        // Arrange
        when(mapperReadOnly.getUserByLogin(eq("nonexistent@example.com"))).thenReturn(null);

        // Act
        User result = userDao.getUserbyLogin("nonexistent@example.com");

        // Assert
        Assert.assertNull(result);
        verify(mapperReadOnly, times(1)).getUserByLogin(eq("nonexistent@example.com"));
    }

    /**
     * Test getUserbyLogin with idpProvider.
     */
    @Test
    public void testGetUserbyLogin_WithIdpProvider() {
        // Arrange
        when(mapperReadOnly.getUserByLoginAndProvider(eq("testuser@example.com"), eq("OKTA"))).thenReturn(testUser);
        when(mapperReadOnly.getAddress(eq(100))).thenReturn(testAddress);

        // Act
        User result = userDao.getUserbyLogin("testuser@example.com", "OKTA");

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals("testuser@example.com", result.getLoginName());
        Assert.assertEquals(testAddress, result.getAddress());
        verify(mapperReadOnly, times(1)).getUserByLoginAndProvider(eq("testuser@example.com"), eq("OKTA"));
    }

    /**
     * Test validateLoginName.
     */
    @Test
    public void testValidateLoginName() {
        // Arrange
        when(mapperReadOnly.validateUserLoginName(eq("testuser@example.com"))).thenReturn(testUser);

        // Act
        User result = userDao.validateLoginName("testuser@example.com");

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals("testuser@example.com", result.getLoginName());
        verify(mapperReadOnly, times(1)).validateUserLoginName(eq("testuser@example.com"));
    }

    /**
     * Test getUserForLogin.
     */
    @Test
    public void testGetUserForLogin() {
        // Arrange
        when(mapperReadOnly.getUserForLogin(eq("testuser@example.com"))).thenReturn(testUser);

        // Act
        User result = userDao.getUserForLogin("testuser@example.com");

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals("testuser@example.com", result.getLoginName());
        verify(mapperReadOnly, times(1)).getUserForLogin(eq("testuser@example.com"));
    }

    /**
     * Test searchUsers returns users with addresses.
     */
    @Test
    public void testSearchUsers() {
        // Arrange
        User user1 = User.builder().userId(1).loginName("user1@example.com").networkParticipantId(100).build();
        User user2 = User.builder().userId(2).loginName("user2@example.com").networkParticipantId(200).build();
        UserSearchRequest request = new UserSearchRequest();
        request.setFirstName("Test");
        
        when(mapperReadOnly.searchUsers(eq(request))).thenReturn(Arrays.asList(user1, user2));
        when(mapperReadOnly.getAddress(eq(100))).thenReturn(testAddress);
        when(mapperReadOnly.getAddress(eq(200))).thenReturn(testAddress);

        // Act
        List<User> result = userDao.searchUsers(request);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        verify(mapperReadOnly, times(1)).searchUsers(eq(request));
        verify(mapperReadOnly, times(2)).getAddress(anyInt());
    }

    /**
     * Test searchUsers with empty results.
     */
    @Test
    public void testSearchUsers_EmptyResults() {
        // Arrange
        UserSearchRequest request = new UserSearchRequest();
        when(mapperReadOnly.searchUsers(eq(request))).thenReturn(Collections.emptyList());

        // Act
        List<User> result = userDao.searchUsers(request);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertTrue(result.isEmpty());
        verify(mapperReadOnly, times(1)).searchUsers(eq(request));
    }

    /**
     * Test addUser successfully creates user with roles.
     */
    @Test
    public void testAddUser_WithRoles() {
        // Arrange
        User inputUser = User.builder()
                .loginName("newuser@example.com")
                .firstName("New")
                .surName("User")
                .companyId(1000)
                .networkParticipantId(100)
                .roles(new HashSet<>(Arrays.asList("NETWORK_USER", "BOOKING_USER")))
                .build();
        
        User createdUser = User.builder()
                .userId(99999)
                .loginName("newuser@example.com")
                .companyId(1000)
                .networkParticipantId(100)
                .build();

        doAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setUserId(99999);
            return null;
        }).when(mapper).addUser(any(User.class));
        
        when(mapper.getUserById(eq(99999))).thenReturn(createdUser);
        when(mapper.getAddress(eq(100))).thenReturn(testAddress);

        // Act
        User result = userDao.addUser(inputUser);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(Integer.valueOf(99999), result.getUserId());
        verify(mapper, times(1)).addUser(any(User.class));
        verify(mapper, times(1)).addUserCompany(any(UserCompany.class));
        verify(mapper, times(2)).addUserRole(any(UserRole.class));
    }

    /**
     * Test addUser with invalid company throws exception and rolls back.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testAddUser_InvalidCompany() {
        // Arrange
        User inputUser = User.builder()
                .loginName("newuser@example.com")
                .companyId(1000)
                .build();
        
        User createdUser = User.builder()
                .userId(99999)
                .loginName("newuser@example.com")
                .companyId(null)
                .build();

        doAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setUserId(99999);
            return null;
        }).when(mapper).addUser(any(User.class));
        
        when(mapper.getUserById(eq(99999))).thenReturn(createdUser);

        // Act
        userDao.addUser(inputUser);

        // Should throw IllegalArgumentException and call deleteUser
    }

    /**
     * Test updateUser.
     */
    @Test
    public void testUpdateUser() {
        // Arrange
        when(mapper.getUserById(eq(12345))).thenReturn(testUser);
        when(mapper.getAddress(eq(100))).thenReturn(testAddress);

        // Act
        User result = userDao.updateUser(testUser);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(Integer.valueOf(12345), result.getUserId());
        verify(mapper, times(1)).updateUser(eq(testUser));
        verify(mapper, times(1)).getUserById(eq(12345));
    }

    /**
     * Test updateIdpProvider.
     */
    @Test
    public void testUpdateIdpProvider() {
        // Arrange
        when(mapper.getUserById(eq(12345))).thenReturn(testUser);
        when(mapper.getAddress(eq(100))).thenReturn(testAddress);

        // Act
        User result = userDao.updateIdpProvider(testUser);

        // Assert
        Assert.assertNotNull(result);
        verify(mapper, times(1)).updateIdpProvider(eq(testUser));
    }

    /**
     * Test deleteUser removes roles, companies, and user.
     */
    @Test
    public void testDeleteUser() {
        // Act
        userDao.deleteUser(12345);

        // Assert
        verify(mapper, times(1)).deleteRoles(eq(12345));
        verify(mapper, times(1)).deleteUserCompanies(eq(12345));
        verify(mapper, times(1)).deleteUser(eq(12345));
    }

    /**
     * Test getAllRoles with displayOnly true.
     */
    @Test
    public void testGetAllRoles_DisplayOnly() {
        // Arrange
        List<UserRole> displayRoles = Arrays.asList(
                UserRole.builder().role("NETWORK_USER").build(),
                UserRole.builder().role("BOOKING_USER").build()
        );
        when(mapperReadOnly.getAllDisplayRoles()).thenReturn(displayRoles);

        // Act
        List<UserRole> result = userDao.getAllRoles(true);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        verify(mapperReadOnly, times(1)).getAllDisplayRoles();
        verify(mapperReadOnly, never()).getAllRoles();
    }

    /**
     * Test getAllRoles with displayOnly false.
     */
    @Test
    public void testGetAllRoles_AllRoles() {
        // Arrange
        List<UserRole> allRoles = Arrays.asList(
                UserRole.builder().role("NETWORK_USER").build(),
                UserRole.builder().role("NETWORK_ADMIN").build(),
                UserRole.builder().role("SSO_ADMIN").build()
        );
        when(mapperReadOnly.getAllRoles()).thenReturn(allRoles);

        // Act
        List<UserRole> result = userDao.getAllRoles(false);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(3, result.size());
        verify(mapperReadOnly, times(1)).getAllRoles();
        verify(mapperReadOnly, never()).getAllDisplayRoles();
    }

    /**
     * Test getAllRoles (cloud roles).
     */
    @Test
    public void testGetAllCloudRoles() {
        // Arrange
        List<String> cloudRoles = Arrays.asList("CLOUD_USER", "CLOUD_ADMIN");
        when(mapperReadOnly.getAllCloudRoles()).thenReturn(cloudRoles);

        // Act
        List<String> result = userDao.getAllRoles();

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        verify(mapperReadOnly, times(1)).getAllCloudRoles();
    }

    /**
     * Test getUserRoles.
     */
    @Test
    public void testGetUserRoles() {
        // Arrange
        List<UserRole> userRoles = Arrays.asList(
                UserRole.builder().userId(12345).role("NETWORK_USER").build()
        );
        when(mapperReadOnly.getUserRoles(any(UserCompany.class))).thenReturn(userRoles);

        // Act
        List<UserRole> result = userDao.getUserRoles(12345);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        verify(mapperReadOnly, times(1)).getUserRoles(any(UserCompany.class));
    }

    /**
     * Test addUserRole.
     */
    @Test
    public void testAddUserRole() {
        // Arrange
        UserRole userRole = UserRole.builder().userId(12345).role("BOOKING_USER").build();

        // Act
        userDao.addUserRole(userRole);

        // Assert
        verify(mapper, times(1)).addUserRole(eq(userRole));
    }

    /**
     * Test deleteRoles.
     */
    @Test
    public void testDeleteRoles() {
        // Act
        userDao.deleteRoles(12345);

        // Assert
        verify(mapper, times(1)).deleteRoles(eq(12345));
    }

    /**
     * Test updateUserLegalAgreement sets date.
     */
    @Test
    public void testUpdateUserLegalAgreement() {
        // Act
        userDao.updateUserLegalAgreement(testUser);

        // Assert
        Assert.assertNotNull(testUser.getLastLegalAgreementDate());
        verify(mapper, times(1)).updateUserLegalAgreement(eq(testUser));
    }

    /**
     * Test getPasswordCommonWords.
     */
    @Test
    public void testGetPasswordCommonWords() {
        // Arrange
        List<String> commonWords = Arrays.asList("password", "admin");
        when(mapperReadOnly.getPasswordCommonWordMatches(eq("password123"))).thenReturn(commonWords);

        // Act
        List<String> result = userDao.getPasswordCommonWords("password123");

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        verify(mapperReadOnly, times(1)).getPasswordCommonWordMatches(eq("password123"));
    }

    /**
     * Test getPasswordSequences.
     */
    @Test
    public void testGetPasswordSequences() {
        // Arrange
        List<String> sequences = Arrays.asList("12345", "abcde");
        when(mapperReadOnly.getPasswordSequenceMatches(eq("%abc123%"))).thenReturn(sequences);

        // Act
        List<String> result = userDao.getPasswordSequences("abc123");

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        verify(mapperReadOnly, times(1)).getPasswordSequenceMatches(eq("%abc123%"));
    }

    /**
     * Test getUserCompanies returns companies with addresses.
     */
    @Test
    public void testGetUserCompanies() {
        // Arrange
        UserCompany uc1 = UserCompany.builder().userId(12345).inttraCompanyId(1000).networkParticipantId(100).build();
        UserCompany uc2 = UserCompany.builder().userId(12345).inttraCompanyId(2000).networkParticipantId(200).build();
        
        when(mapperReadOnly.getUserCompanies(eq(12345))).thenReturn(Arrays.asList(uc1, uc2));
        when(mapperReadOnly.getAddress(eq(100))).thenReturn(testAddress);
        when(mapperReadOnly.getAddress(eq(200))).thenReturn(testAddress);

        // Act
        List<UserCompany> result = userDao.getUserCompanies(12345);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        verify(mapperReadOnly, times(1)).getUserCompanies(eq(12345));
        verify(mapperReadOnly, times(2)).getAddress(anyInt());
    }

    /**
     * Test addUserCompany.
     */
    @Test
    public void testAddUserCompany() {
        // Arrange
        UserCompany uc = UserCompany.builder().userId(12345).inttraCompanyId(1000).build();

        // Act
        userDao.addUserCompany(uc);

        // Assert
        verify(mapper, times(1)).addUserCompany(eq(uc));
    }

    /**
     * Test updateUserCompany.
     */
    @Test
    public void testUpdateUserCompany() {
        // Arrange
        UserCompany uc = UserCompany.builder().userId(12345).inttraCompanyId(1000).build();

        // Act
        userDao.updateUserCompany(uc);

        // Assert
        verify(mapper, times(1)).updateUserCompany(eq(uc));
    }

    /**
     * Test deleteUserCompany.
     */
    @Test
    public void testDeleteUserCompany() {
        // Act
        userDao.deleteUserCompany(12345, 1000);

        // Assert
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(mapper, times(1)).deleteUserCompany(captor.capture());
        Assert.assertEquals(Integer.valueOf(12345), captor.getValue().getUserId());
        Assert.assertEquals(Integer.valueOf(1000), captor.getValue().getCompanyId());
    }

    /**
     * Test getMigratedModulesForCompany.
     */
    @Test
    public void testGetMigratedModulesForCompany() {
        // Arrange
        List<String> modules = Arrays.asList("BOOKING", "OCEANSCHEDULES");
        when(mapperReadOnly.getMigratedModulesForCompany(eq(1000))).thenReturn(modules);

        // Act
        List<String> result = userDao.getMigratedModulesForCompany(1000);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        verify(mapperReadOnly, times(1)).getMigratedModulesForCompany(eq(1000));
    }

    /**
     * Test getUserCompanyFunctions.
     */
    @Test
    public void testGetUserCompanyFunctions() {
        // Arrange
        List<String> functions = Arrays.asList("CONSIGNEE", "SHIPPER");
        when(mapperReadOnly.getUserCompanyFunctions(eq(1000))).thenReturn(functions);

        // Act
        List<String> result = userDao.getUserCompanyFunctions(1000);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        verify(mapperReadOnly, times(1)).getUserCompanyFunctions(eq(1000));
    }

    /**
     * Test getUserOfacStatus.
     */
    @Test
    public void testGetUserOfacStatus() {
        // Arrange
        List<UserOfacStatus> statuses = Arrays.asList(
                UserOfacStatus.builder().userId(1).build(),
                UserOfacStatus.builder().userId(2).build()
        );
        when(mapperReadOnly.getUserOfacStatus()).thenReturn(statuses);

        // Act
        List<UserOfacStatus> result = userDao.getUserOfacStatus();

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        verify(mapperReadOnly, times(1)).getUserOfacStatus();
    }

    /**
     * Test getUserOfacStatusForUserId.
     */
    @Test
    public void testGetUserOfacStatusForUserId() {
        // Arrange
        List<UserOfacStatus> statuses = Arrays.asList(
                UserOfacStatus.builder().userId(12345).build()
        );
        when(mapperReadOnly.getUserOfacStatusForUser(eq(12345))).thenReturn(statuses);

        // Act
        List<UserOfacStatus> result = userDao.getUserOfacStatusForUserId(12345);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        verify(mapperReadOnly, times(1)).getUserOfacStatusForUser(eq(12345));
    }

    /**
     * Test getLatestUserOfacStatusForUserId.
     */
    @Test
    public void testGetLatestUserOfacStatusForUserId() {
        // Arrange
        UserOfacStatus status = UserOfacStatus.builder().userId(12345).build();
        when(mapperReadOnly.getLatestUserOfacStatusForUser(eq(12345))).thenReturn(status);

        // Act
        UserOfacStatus result = userDao.getLatestUserOfacStatusForUserId(12345);

        // Assert
        Assert.assertNotNull(result);
        verify(mapperReadOnly, times(1)).getLatestUserOfacStatusForUser(eq(12345));
    }

    /**
     * Test getUserOfacStatusById.
     */
    @Test
    public void testGetUserOfacStatusById() {
        // Arrange
        UserOfacStatus status = UserOfacStatus.builder().id(100).build();
        when(mapperReadOnly.getUserOfacStatusById(eq(100))).thenReturn(status);

        // Act
        UserOfacStatus result = userDao.getUserOfacStatusById(100);

        // Assert
        Assert.assertNotNull(result);
        verify(mapperReadOnly, times(1)).getUserOfacStatusById(eq(100));
    }

    /**
     * Test addUserOfacStatus.
     */
    @Test
    public void testAddUserOfacStatus() {
        // Arrange
        UserOfacStatus status = UserOfacStatus.builder().userId(12345).build();

        // Act
        userDao.addUserOfacStatus(status);

        // Assert
        verify(mapper, times(1)).insertOfacStatusForUser(eq(status));
    }

    /**
     * Test updateUserOfacStatus sets lastModifiedDateUtc.
     */
    @Test
    public void testUpdateUserOfacStatus() {
        // Arrange
        UserOfacStatus status = UserOfacStatus.builder().userId(12345).build();

        // Act
        userDao.updateUserOfacStatus(status);

        // Assert
        Assert.assertNotNull(status.getLastModifiedDateUtc());
        verify(mapper, times(1)).updateOfacStatusForUser(eq(status));
    }

    /**
     * Test updateLastLoginDate.
     */
    @Test
    public void testUpdateLastLoginDate() {
        // Act
        userDao.updateLastLoginDate(12345);

        // Assert
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(mapper, times(1)).updateLastLoginDate(captor.capture());
        Assert.assertEquals(Integer.valueOf(12345), captor.getValue().getUserId());
        Assert.assertNotNull(captor.getValue().getLastLogin());
    }

    /**
     * Test incrementLoginFailCounterAndLockUser.
     */
    @Test
    public void testIncrementLoginFailCounterAndLockUser() {
        // Act
        userDao.incrementLoginFailCounterAndLockUser(12345);

        // Assert
        verify(mapper, times(1)).incrementLoginFailCounter(eq(12345));
        verify(mapper, times(1)).lockUser(eq(12345));
    }

    /**
     * Test resetLoginFailCounter.
     */
    @Test
    public void testResetLoginFailCounter() {
        // Act
        userDao.resetLoginFailCounter(12345);

        // Assert
        verify(mapper, times(1)).resetLoginFailCounter(eq(12345));
    }

    /**
     * Test suspendUser.
     */
    @Test
    public void testSuspendUser() {
        // Act
        userDao.suspendUser(12345);

        // Assert
        verify(mapper, times(1)).suspendUser(eq(12345));
    }

    /**
     * Test unsuspendUser.
     */
    @Test
    public void testUnsuspendUser() {
        // Act
        userDao.unsuspendUser(12345);

        // Assert
        verify(mapper, times(1)).activateUserById(eq(12345));
    }

    /**
     * Test undeleteUser.
     */
    @Test
    public void testUndeleteUser() {
        // Arrange
        when(mapper.getUserById(eq(12345))).thenReturn(testUser);
        when(mapper.getAddress(eq(100))).thenReturn(testAddress);

        // Act
        User result = userDao.undeleteUser(12345);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(Integer.valueOf(12345), result.getUserId());
        verify(mapper, times(1)).undeleteUserById(eq(12345));
        verify(mapper, times(1)).getUserById(eq(12345));
    }

    /**
     * Test activateUser by loginName.
     */
    @Test
    public void testActivateUser_ByLoginName() {
        // Act
        userDao.activateUser("testuser@example.com");

        // Assert
        verify(mapper, times(1)).activateUser(eq("testuser@example.com"));
    }

    /**
     * Test activateUser by userId.
     */
    @Test
    public void testActivateUser_ByUserId() {
        // Arrange
        when(mapper.getUserById(eq(12345))).thenReturn(testUser);
        when(mapper.getAddress(eq(100))).thenReturn(testAddress);

        // Act
        User result = userDao.activateUser(12345);

        // Assert
        Assert.assertNotNull(result);
        verify(mapper, times(1)).activateUserById(eq(12345));
    }

    /**
     * Test unlockUser.
     */
    @Test
    public void testUnlockUser() {
        // Act
        userDao.unlockUser("testuser@example.com");

        // Assert
        verify(mapper, times(1)).activateUser(eq("testuser@example.com"));
    }

    /**
     * Test setPassword.
     */
    @Test
    public void testSetPassword() {
        // Arrange
        ChangePasswordRequest request = ChangePasswordRequest.builder()
                .loginName("testuser@example.com")
                .newPassword("newPassword123")
                .build();

        // Act
        userDao.setPassword(request);

        // Assert
        verify(mapper, times(1)).setPassword(eq(request));
    }

    /**
     * Test setPasswordAndActivateUser.
     */
    @Test
    public void testSetPasswordAndActivateUser() {
        // Arrange
        ChangePasswordRequest request = ChangePasswordRequest.builder()
                .loginName("testuser@example.com")
                .newPassword("newPassword123")
                .build();

        // Act
        userDao.setPasswordAndActivateUser(request);

        // Assert
        verify(mapper, times(1)).setPasswordAndActivateUser(eq(request));
    }

    /**
     * Test getCompany with address.
     */
    @Test
    public void testGetCompany_WithAddress() {
        // Arrange
        UserCompany company = UserCompany.builder()
                .inttraCompanyId(1000)
                .networkParticipantId(100)
                .build();
        
        when(mapperReadOnly.getCompanyName(eq(1000))).thenReturn(company);
        when(mapperReadOnly.getAddress(eq(100))).thenReturn(testAddress);

        // Act
        UserCompany result = userDao.getCompany(1000);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(testAddress, result.getAddress());
        verify(mapperReadOnly, times(1)).getCompanyName(eq(1000));
        verify(mapperReadOnly, times(1)).getAddress(eq(100));
    }

    /**
     * Test getCompany without address.
     */
    @Test
    public void testGetCompany_WithoutAddress() {
        // Arrange
        UserCompany company = UserCompany.builder()
                .inttraCompanyId(1000)
                .networkParticipantId(0)
                .build();
        
        when(mapperReadOnly.getCompanyName(eq(1000))).thenReturn(company);

        // Act
        UserCompany result = userDao.getCompany(1000);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertNull(result.getAddress());
        verify(mapperReadOnly, times(1)).getCompanyName(eq(1000));
        verify(mapperReadOnly, never()).getAddress(anyInt());
    }

    /**
     * Test validateRelatedCompany returns true when related.
     */
    @Test
    public void testValidateRelatedCompany_Related() {
        // Arrange
        when(mapperReadOnly.getRelatedCompanies(eq(100))).thenReturn(Arrays.asList(100, 200, 300));

        // Act
        boolean result = userDao.validateRelatedCompany(100, 200);

        // Assert
        Assert.assertTrue(result);
        verify(mapperReadOnly, times(1)).getRelatedCompanies(eq(100));
    }

    /**
     * Test validateRelatedCompany returns false when not related.
     */
    @Test
    public void testValidateRelatedCompany_NotRelated() {
        // Arrange
        when(mapperReadOnly.getRelatedCompanies(eq(100))).thenReturn(Arrays.asList(100, 200));

        // Act
        boolean result = userDao.validateRelatedCompany(100, 300);

        // Assert
        Assert.assertFalse(result);
        verify(mapperReadOnly, times(1)).getRelatedCompanies(eq(100));
    }

    /**
     * Test validateChildCompany returns true when is child.
     */
    @Test
    public void testValidateChildCompany_IsChild() {
        // Arrange
        when(mapperReadOnly.getChildrenInttraCompanyIds(eq(1000))).thenReturn(Arrays.asList(2000, 3000));

        // Act
        boolean result = userDao.validateChildCompany(1000, 2000);

        // Assert
        Assert.assertTrue(result);
        verify(mapperReadOnly, times(1)).getChildrenInttraCompanyIds(eq(1000));
    }

    /**
     * Test validateChildCompany returns false when not child.
     */
    @Test
    public void testValidateChildCompany_NotChild() {
        // Arrange
        when(mapperReadOnly.getChildrenInttraCompanyIds(eq(1000))).thenReturn(Arrays.asList(2000, 3000));

        // Act
        boolean result = userDao.validateChildCompany(1000, 4000);

        // Assert
        Assert.assertFalse(result);
        verify(mapperReadOnly, times(1)).getChildrenInttraCompanyIds(eq(1000));
    }

    /**
     * Test setPreferredLanguage.
     */
    @Test
    public void testSetPreferredLanguage() {
        // Act
        userDao.setPreferredLanguage(testUser);

        // Assert
        verify(mapper, times(1)).setPreferredLanguage(eq(testUser));
    }

    /**
     * Test softDeleteUser.
     */
    @Test
    public void testSoftDeleteUser() {
        // Act
        userDao.softDeleteUser(12345, "admin@example.com");

        // Assert
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(mapper, times(1)).softDeleteUser(captor.capture());
        Assert.assertEquals(Integer.valueOf(12345), captor.getValue().getUserId());
        Assert.assertEquals("admin@example.com", captor.getValue().getLastModifiedBy());
    }

    /**
     * Test getGLVParticipant.
     */
    @Test
    public void testGetGLVParticipant() {
        // Arrange
        GLVParticipantModule glvModule = GLVParticipantModule.builder().inttraCompanyId("1000").build();
        when(mapperReadOnly.getGLVParticipant(eq(1000))).thenReturn(glvModule);

        // Act
        GLVParticipantModule result = userDao.getGLVParticipant(1000);

        // Assert
        Assert.assertNotNull(result);
        verify(mapperReadOnly, times(1)).getGLVParticipant(eq(1000));
    }

    /**
     * Test getEntityIdForLoginName with idpProvider.
     */
    @Test
    public void testGetEntityIdForLoginName_WithProvider() {
        // Arrange
        User user = User.builder().loginName("testuser@example.com").idpProvider("OKTA").build();
        when(mapperReadOnly.getUserByLogin(eq("testuser@example.com"))).thenReturn(user);
        when(mapperReadOnly.getEntityIdForProvider(eq("OKTA"))).thenReturn("http://okta.example.com");

        // Act
        String result = userDao.getEntityIdForLoginName("testuser@example.com");

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals("http://okta.example.com", result);
        verify(mapperReadOnly, times(1)).getEntityIdForProvider(eq("OKTA"));
    }

    /**
     * Test getEntityIdForLoginName without idpProvider.
     */
    @Test
    public void testGetEntityIdForLoginName_WithoutProvider() {
        // Arrange
        User user = User.builder().loginName("testuser@example.com").build();
        when(mapperReadOnly.getUserByLogin(eq("testuser@example.com"))).thenReturn(user);

        // Act
        String result = userDao.getEntityIdForLoginName("testuser@example.com");

        // Assert
        Assert.assertNull(result);
        verify(mapperReadOnly, never()).getEntityIdForProvider(anyString());
    }

    /**
     * Test getUserAttribute.
     */
    @Test
    public void testGetUserAttribute() {
        // Arrange
        UserAttribute attr = UserAttribute.builder().userId(12345).build();
        when(mapperReadOnly.getUserAttribute(eq(12345), eq(false), eq("PHONE"))).thenReturn(attr);

        // Act
        UserAttribute result = userDao.getUserAttribute(12345, false, "PHONE");

        // Assert
        Assert.assertNotNull(result);
        verify(mapperReadOnly, times(1)).getUserAttribute(eq(12345), eq(false), eq("PHONE"));
    }

    /**
     * Test getAllLegacyRoles.
     */
    @Test
    public void testGetAllLegacyRoles() {
        // Arrange
        List<String> legacyRoles = Arrays.asList("LEGACY_USER", "LEGACY_ADMIN");
        when(mapperReadOnly.getAllLegacyUsers()).thenReturn(legacyRoles);

        // Act
        List<String> result = userDao.getAllLegacyRoles();

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        verify(mapperReadOnly, times(1)).getAllLegacyUsers();
    }

    /**
     * Test getAllLegacyRolesToCheck.
     */
    @Test
    public void testGetAllLegacyRolesToCheck() {
        // Arrange
        List<String> rolesToCheck = Arrays.asList("ROLE1", "ROLE2");
        when(mapperReadOnly.getAllLegacyRoles()).thenReturn(rolesToCheck);

        // Act
        List<String> result = userDao.getAllLegacyRolesToCheck();

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
        verify(mapperReadOnly, times(1)).getAllLegacyRoles();
    }

    /**
     * Test getChildrenInttraCompanyIds.
     */
    @Test
    public void testGetChildrenInttraCompanyIds() {
        // Arrange
        List<Integer> childIds = Arrays.asList(2000, 3000, 4000);
        when(mapperReadOnly.getChildrenInttraCompanyIds(eq(1000))).thenReturn(childIds);

        // Act
        List<Integer> result = userDao.getChildrenInttraCompanyIds(1000);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(3, result.size());
        verify(mapperReadOnly, times(1)).getChildrenInttraCompanyIds(eq(1000));
    }

    /**
     * Test getUserPassword.
     */
    @Test
    public void testGetUserPassword() {
        // Arrange
        when(mapperReadOnly.getUserPassword(eq(12345))).thenReturn("hashedPassword123");

        // Act
        String result = userDao.getUserPassword(12345);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals("hashedPassword123", result);
        verify(mapperReadOnly, times(1)).getUserPassword(eq(12345));
    }

    /**
     * Test getLegacyUserPassword.
     */
    @Test
    public void testGetLegacyUserPassword() {
        // Arrange
        when(mapperReadOnly.getLegacyUserPassword(eq(99999))).thenReturn("legacyHash456");

        // Act
        String result = userDao.getLegacyUserPassword(99999);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals("legacyHash456", result);
        verify(mapperReadOnly, times(1)).getLegacyUserPassword(eq(99999));
    }

    /**
     * Test getDomainWhitelist.
     */
    @Test
    public void testGetDomainWhitelist() {
        // Arrange
        CompanyDomainWhitelist whitelist = CompanyDomainWhitelist.builder()
                .domain("example.com")
                .inttraCompanyId(1000)
                .build();
        when(mapperReadOnly.getDomainWhitelist(eq("example.com"), eq(1000))).thenReturn(whitelist);

        // Act
        CompanyDomainWhitelist result = userDao.getDomainWhitelist("example.com", 1000);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals("example.com", result.getDomain());
        verify(mapperReadOnly, times(1)).getDomainWhitelist(eq("example.com"), eq(1000));
    }

    /**
     * Test getAllRelatedINTTRACompanyIds.
     */
    @Test
    public void testGetAllRelatedINTTRACompanyIds() {
        // Arrange
        List<Integer> companyIds = Arrays.asList(1000, 2000, 3000);
        when(mapperReadOnly.getAllRelatedINTTRACompanyIds(eq(100))).thenReturn(companyIds);

        // Act
        List<Integer> result = userDao.getAllRelatedINTTRACompanyIds(100);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(3, result.size());
        verify(mapperReadOnly, times(1)).getAllRelatedINTTRACompanyIds(eq(100));
    }

    /**
     * Test getNetworkParticipantIdForCompany.
     */
    @Test
    public void testGetNetworkParticipantIdForCompany() {
        // Arrange
        when(mapperReadOnly.getNetworkParticipantIdForCompany(eq(1000))).thenReturn(100);

        // Act
        int result = userDao.getNetworkParticipantIdForCompany(1000);

        // Assert
        Assert.assertEquals(100, result);
        verify(mapperReadOnly, times(1)).getNetworkParticipantIdForCompany(eq(1000));
    }

    /**
     * Test auditSuspendOrUnSuspendedUser.
     */
    @Test
    public void testAuditSuspendOrUnSuspendedUser() {
        // Act
        userDao.auditSuspendOrUnSuspendedUser(12345, "admin@example.com");

        // Assert
        verify(mapper, times(1)).auditSuspendOrUnSuspendedUser(eq(12345), eq("admin@example.com"));
    }

    /**
     * Test getNetworkParticipantIdentifier.
     */
    @Test
    public void testGetNetworkParticipantIdentifier() {
        // Arrange
        when(mapperReadOnly.getNetworkParticipantIdentifier(eq(100), eq("SCAC"))).thenReturn("ABCD");

        // Act
        String result = userDao.getNetworkParticipantIdentifier(100, "SCAC");

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals("ABCD", result);
        verify(mapperReadOnly, times(1)).getNetworkParticipantIdentifier(eq(100), eq("SCAC"));
    }
}
