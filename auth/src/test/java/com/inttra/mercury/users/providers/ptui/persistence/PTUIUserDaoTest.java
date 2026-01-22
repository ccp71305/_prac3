package com.inttra.mercury.users.providers.ptui.persistence;

import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.users.model.ChangePasswordRequest;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.model.UserSearchRequest;
import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;
import com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora.PTUIUserMapper;
import com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora.PTUIUserMapperReadOnly;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class PTUIUserDaoTest {

  private PTUIUserMapper mapper;
  private PTUIUserMapperReadOnly mapperReadOnly;

  private PTUIUserDao ptuiUserDao;

  @Before
  public void setUp(){
    mapper = mock(PTUIUserMapper.class);
    mapperReadOnly = mock(PTUIUserMapperReadOnly.class);

    SecurityContext securityContext = mock(SecurityContext.class);
    when(securityContext.getUserPrincipal()).thenReturn(User.builder().companyId(1000).companyName("Inttra").firstName("Test").surName("User").entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking"))).build());
    ptuiUserDao = new PTUIUserDao(mapper, mapperReadOnly);
  }

  @Test
  public void createLegacyUser() {

    User user = User.builder()
            .userId(1)
            .firstName("Joe")
            .surName("Coder")
            .companyId(1000)
            .loginName("joecoder@dev.org")
            .emailAddress("joe.coder@dev.org")
            .primaryPhone("+1 (973) 906 3906")
            .companyName("dev org")
            .lastLogin(new Date())
            .userStatus("ACTIVE")
            .legacyRoles(Collections.singleton("3000"))
            .legacyUserId(1000)
            .build();
    ptuiUserDao.createLegacyUser(user);
    verify(mapper, times(1)).insertUser(user);
    verify(mapper, times(1)).insertLegacyUserRoles(anyList());
    verify(mapper, times(1)).getUserDetailsById(anyInt());
    verifyNoMoreInteractions(mapper, mapperReadOnly);

  }

  @Test
  public void getLegacyUserRoleForId() {
    when(mapperReadOnly.getLegacyRoles(1000)).thenReturn(Collections.singletonList(UserRole.builder().role("30000").build()));
    List<UserRole> userRoleList = ptuiUserDao.getLegacyUserRole(1000);
    Assert.assertNotNull(userRoleList);
    Assert.assertEquals(1, userRoleList.size());
    Assert.assertEquals("30000", userRoleList.get(0).getRole());

    verify(mapperReadOnly, times(1)).getLegacyRoles(1000);
    verifyNoMoreInteractions(mapperReadOnly, mapper);
  }

  @Test
  public void updateLegacyUserRoles() {

    List<UserRole> rolesFromDB = Arrays.asList(UserRole.builder().userId(1000).role("30000").build(), UserRole.builder().userId(1000).role("30001").build());
    List<UserRole> rolesToUpdate = Arrays.asList(UserRole.builder().userId(1000).role("30001").build(), UserRole.builder().userId(1000).role("30002").build());
    when(mapper.getLegacyRoles(1000)).thenReturn(rolesFromDB);

    ptuiUserDao.updateLegacyUserRoles(rolesToUpdate, 1000);
    verify(mapper, times(1)).getLegacyRoles(1000);
    verify(mapper, times(1)).deleteLegacyUserRoles(Collections.singletonList(UserRole.builder().userId(1000).role("30000").build()),1000);
    verify(mapper, times(1)).insertLegacyUserRoles(Collections.singletonList(UserRole.builder().userId(1000).role("30002").build()));
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void updateLegacyUserRolesOnlyAdd() {

    List<UserRole> rolesFromDB = Arrays.asList(UserRole.builder().userId(1000).role("30000").build(), UserRole.builder().userId(1000).role("30001").build());
    List<UserRole> rolesToUpdate = Arrays.asList(UserRole.builder().userId(1000).role("30000").build(), UserRole.builder().userId(1000).role("30001").build(), UserRole.builder().userId(1000).role("30002").build());
    when(mapper.getLegacyRoles(1000)).thenReturn(rolesFromDB);

    ptuiUserDao.updateLegacyUserRoles(rolesToUpdate, 1000);
    verify(mapper, times(1)).getLegacyRoles(1000);
    verify(mapper, times(1)).insertLegacyUserRoles(Collections.singletonList(UserRole.builder().userId(1000).role("30002").build()));
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void updateLegacyUserRolesOnlyDelete() {

    List<UserRole> rolesFromDB = Arrays.asList(UserRole.builder().userId(1000).role("30000").build(), UserRole.builder().userId(1000).role("30001").build());
    List<UserRole> rolesToUpdate = new ArrayList<>();
    when(mapper.getLegacyRoles(1000)).thenReturn(rolesFromDB);

    ptuiUserDao.updateLegacyUserRoles(rolesToUpdate, 1000);
    verify(mapper, times(1)).getLegacyRoles(1000);
    verify(mapper, times(1)).deleteLegacyUserRoles(rolesFromDB,1000);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void updateLegacyUserRolesNoChanges() {

    List<UserRole> rolesFromDB = Arrays.asList(UserRole.builder().userId(1000).role("30000").build(), UserRole.builder().userId(1000).role("30001").build());
    List<UserRole> rolesToUpdate = Arrays.asList(UserRole.builder().userId(1000).role("30000").build(), UserRole.builder().userId(1000).role("30001").build());
    when(mapper.getLegacyRoles(1000)).thenReturn(rolesFromDB);

    ptuiUserDao.updateLegacyUserRoles(rolesToUpdate, 1000);
    verify(mapper, times(1)).getLegacyRoles(1000);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testGetUserDetailsForLoginName_Success() {
    String loginName = "testuser@example.com";
    PTUIUserDetails userDetails = PTUIUserDetails.builder()
            .userId(100)
            .loginName(loginName)
            .networkParticipantId(500)
            .build();
    Address address = Address.builder().city("New York").build();

    when(mapperReadOnly.getUserDetailsByLogin(loginName)).thenReturn(Collections.singletonList(userDetails));
    when(mapperReadOnly.getAddress(500)).thenReturn(address);

    PTUIUserDetails result = ptuiUserDao.getUserDetailsForLoginName(loginName);

    Assert.assertNotNull(result);
    Assert.assertEquals(loginName, result.getLoginName());
    Assert.assertEquals(address, result.getAddress());
    verify(mapperReadOnly, times(1)).getUserDetailsByLogin(loginName);
    verify(mapperReadOnly, times(1)).getAddress(500);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testGetUserDetailsForLoginName_NullList() {
    String loginName = "testuser@example.com";
    when(mapperReadOnly.getUserDetailsByLogin(loginName)).thenReturn(null);

    PTUIUserDetails result = ptuiUserDao.getUserDetailsForLoginName(loginName);

    Assert.assertNull(result);
    verify(mapperReadOnly, times(1)).getUserDetailsByLogin(loginName);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testGetUserDetailsForLoginName_EmptyList() {
    String loginName = "testuser@example.com";
    when(mapperReadOnly.getUserDetailsByLogin(loginName)).thenReturn(Collections.emptyList());

    PTUIUserDetails result = ptuiUserDao.getUserDetailsForLoginName(loginName);

    Assert.assertNull(result);
    verify(mapperReadOnly, times(1)).getUserDetailsByLogin(loginName);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testGetUserDetailsForLoginName_NoMatch() {
    String loginName = "testuser@example.com";
    PTUIUserDetails differentUser = PTUIUserDetails.builder()
            .userId(100)
            .loginName("otheruser@example.com")
            .build();

    when(mapperReadOnly.getUserDetailsByLogin(loginName)).thenReturn(Collections.singletonList(differentUser));

    PTUIUserDetails result = ptuiUserDao.getUserDetailsForLoginName(loginName);

    Assert.assertNull(result);
    verify(mapperReadOnly, times(1)).getUserDetailsByLogin(loginName);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testGetUserDetailsForLoginName_NoNetworkParticipantId() {
    String loginName = "testuser@example.com";
    PTUIUserDetails userDetails = PTUIUserDetails.builder()
            .userId(100)
            .loginName(loginName)
            .networkParticipantId(null)
            .build();

    when(mapperReadOnly.getUserDetailsByLogin(loginName)).thenReturn(Collections.singletonList(userDetails));

    PTUIUserDetails result = ptuiUserDao.getUserDetailsForLoginName(loginName);

    Assert.assertNotNull(result);
    Assert.assertEquals(loginName, result.getLoginName());
    Assert.assertNull(result.getAddress());
    verify(mapperReadOnly, times(1)).getUserDetailsByLogin(loginName);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testGetUserDetailsForLoginName_MultipleUsersInList() {
    String loginName = "testuser@example.com";
    PTUIUserDetails matchingUser = PTUIUserDetails.builder()
            .userId(100)
            .loginName(loginName)
            .networkParticipantId(500)
            .build();
    PTUIUserDetails otherUser = PTUIUserDetails.builder()
            .userId(101)
            .loginName("otheruser@example.com")
            .networkParticipantId(501)
            .build();
    Address address = Address.builder().city("Miami").build();

    when(mapperReadOnly.getUserDetailsByLogin(loginName)).thenReturn(Arrays.asList(otherUser, matchingUser));
    when(mapperReadOnly.getAddress(500)).thenReturn(address);

    PTUIUserDetails result = ptuiUserDao.getUserDetailsForLoginName(loginName);

    Assert.assertNotNull(result);
    Assert.assertEquals(loginName, result.getLoginName());
    Assert.assertEquals(address, result.getAddress());
    verify(mapperReadOnly, times(1)).getUserDetailsByLogin(loginName);
    verify(mapperReadOnly, times(1)).getAddress(500);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testGetUserForLogin() {
    String loginName = "testuser@example.com";
    List<PTUIUserDetails> userDetailsList = Arrays.asList(
            PTUIUserDetails.builder().userId(100).loginName(loginName).build(),
            PTUIUserDetails.builder().userId(101).loginName(loginName).build()
    );

    when(mapperReadOnly.getUserForLogin(loginName)).thenReturn(userDetailsList);

    List<PTUIUserDetails> result = ptuiUserDao.getUserForLogin(loginName);

    Assert.assertNotNull(result);
    Assert.assertEquals(2, result.size());
    verify(mapperReadOnly, times(1)).getUserForLogin(loginName);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testGetUserDetailsForUserId_Success() {
    int userId = 100;
    PTUIUserDetails userDetails = PTUIUserDetails.builder()
            .userId(userId)
            .networkParticipantId(500)
            .build();
    Address address = Address.builder().city("Boston").build();

    when(mapperReadOnly.getUserDetailsById(userId)).thenReturn(userDetails);
    when(mapperReadOnly.getAddress(500)).thenReturn(address);

    PTUIUserDetails result = ptuiUserDao.getUserDetailsForUserId(userId);

    Assert.assertNotNull(result);
    Assert.assertEquals(address, result.getAddress());
    verify(mapperReadOnly, times(1)).getUserDetailsById(userId);
    verify(mapperReadOnly, times(1)).getAddress(500);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testGetUserDetailsForUserId_NullUser() {
    int userId = 100;
    when(mapperReadOnly.getUserDetailsById(userId)).thenReturn(null);

    PTUIUserDetails result = ptuiUserDao.getUserDetailsForUserId(userId);

    Assert.assertNull(result);
    verify(mapperReadOnly, times(1)).getUserDetailsById(userId);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testGetUserDetailsForUserId_NoNetworkParticipantId() {
    int userId = 100;
    PTUIUserDetails userDetails = PTUIUserDetails.builder()
            .userId(userId)
            .networkParticipantId(null)
            .build();

    when(mapperReadOnly.getUserDetailsById(userId)).thenReturn(userDetails);

    PTUIUserDetails result = ptuiUserDao.getUserDetailsForUserId(userId);

    Assert.assertNotNull(result);
    Assert.assertNull(result.getAddress());
    verify(mapperReadOnly, times(1)).getUserDetailsById(userId);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testGetLegacyUser() {
    Integer userId = 100;
    Integer inttraCompanyId = 200;
    PTUIUserDetails userDetails = PTUIUserDetails.builder()
            .userId(userId)
            .inttraCompanyId(String.valueOf(inttraCompanyId))
            .build();

    when(mapperReadOnly.getMigratedUser(any(User.class))).thenReturn(userDetails);

    PTUIUserDetails result = ptuiUserDao.getLegacyUser(userId, inttraCompanyId);

    Assert.assertNotNull(result);
    Assert.assertEquals(userId.intValue(), result.getUserId());
    Assert.assertEquals(String.valueOf(inttraCompanyId), result.getInttraCompanyId());
    verify(mapperReadOnly, times(1)).getMigratedUser(any(User.class));
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testGetLegacyUserId() {
    Integer userId = 100;
    Integer inttraCompanyId = 200;
    Integer legacyUserId = 999;

    when(mapperReadOnly.getLegacyUserId(any(User.class))).thenReturn(legacyUserId);

    Integer result = ptuiUserDao.getLegacyUserId(userId, inttraCompanyId);

    Assert.assertEquals(legacyUserId, result);
    verify(mapperReadOnly, times(1)).getLegacyUserId(any(User.class));
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testUpdateUserLegalAgreement() {
    PTUIUserDetails userDetails = PTUIUserDetails.builder()
            .userId(100)
            .build();

    ptuiUserDao.updateUserLegalAgreement(userDetails);

    Assert.assertNotNull(userDetails.getLastLegalAgreementDate());
    verify(mapper, times(1)).updatePTUIUserLegalAgreement(userDetails);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testListUsersOfCompany() {
    String inttraCompanyId = "1000";
    List<Integer> userIds = Arrays.asList(1, 2, 3, 4);

    when(mapperReadOnly.listUsersOfCompany(inttraCompanyId)).thenReturn(userIds);

    List<Integer> result = ptuiUserDao.listUsersOfCompany(inttraCompanyId);

    Assert.assertNotNull(result);
    Assert.assertEquals(4, result.size());
    verify(mapperReadOnly, times(1)).listUsersOfCompany(inttraCompanyId);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testUpdateLastLoginDate() {
    Integer userId = 100;

    ptuiUserDao.updateLastLoginDate(userId);

    verify(mapper, times(1)).updateLastLoginDate(any(PTUIUserDetails.class));
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testIncrementLoginFailCounterAndLockUser() {
    Integer userId = 100;

    ptuiUserDao.incrementLoginFailCounterAndLockUser(userId);

    verify(mapper, times(1)).incrementLoginFailCounter(userId);
    verify(mapper, times(1)).lockUser(userId);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testResetLoginFailCounter() {
    Integer userId = 100;

    ptuiUserDao.resetLoginFailCounter(userId);

    verify(mapper, times(1)).resetLoginFailCounter(userId);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testSuspendUser() {
    int userId = 100;

    ptuiUserDao.suspendUser(userId);

    verify(mapper, times(1)).suspendUser(userId);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testUnsuspendUser() {
    int userId = 100;

    ptuiUserDao.unsuspendUser(userId);

    verify(mapper, times(1)).activateUserById(userId);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testUndeleteUser() {
    int userId = 100;
    PTUIUserDetails userDetails = PTUIUserDetails.builder()
            .userId(userId)
            .networkParticipantId(500)
            .build();
    Address address = Address.builder().city("Chicago").build();

    when(mapper.getUserDetailsById(userId)).thenReturn(userDetails);
    when(mapper.getAddress(500)).thenReturn(address);

    PTUIUserDetails result = ptuiUserDao.undeleteUser(userId);

    Assert.assertNotNull(result);
    Assert.assertEquals(userId, result.getUserId());
    Assert.assertEquals(address, result.getAddress());
    verify(mapper, times(1)).undeleteById(userId);
    verify(mapper, times(1)).getUserDetailsById(userId);
    verify(mapper, times(1)).getAddress(500);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testUndeleteUser_NoNetworkParticipantId() {
    int userId = 100;
    PTUIUserDetails userDetails = PTUIUserDetails.builder()
            .userId(userId)
            .networkParticipantId(null)
            .build();

    when(mapper.getUserDetailsById(userId)).thenReturn(userDetails);

    PTUIUserDetails result = ptuiUserDao.undeleteUser(userId);

    Assert.assertNotNull(result);
    Assert.assertNull(result.getAddress());
    verify(mapper, times(1)).undeleteById(userId);
    verify(mapper, times(1)).getUserDetailsById(userId);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testUnlockUser() {
    String loginName = "testuser@example.com";

    ptuiUserDao.unlockUser(loginName);

    verify(mapper, times(1)).activateUser(loginName);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testSetPassword() {
    ChangePasswordRequest request = ChangePasswordRequest.builder()
            .loginName("testuser@example.com")
            .newPassword("newPass123")
            .build();

    ptuiUserDao.setPassword(request);

    verify(mapper, times(1)).setPassword(request);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testSearchUsers_Success() {
    UserSearchRequest request = UserSearchRequest.builder()
            .firstName("John")
            .build();
    PTUIUserDetails user1 = PTUIUserDetails.builder()
            .userId(100)
            .networkParticipantId(500)
            .build();
    PTUIUserDetails user2 = PTUIUserDetails.builder()
            .userId(101)
            .networkParticipantId(501)
            .build();
    Address address1 = Address.builder().city("NYC").build();
    Address address2 = Address.builder().city("LA").build();

    when(mapperReadOnly.searchUsers(request)).thenReturn(Arrays.asList(user1, user2));
    when(mapperReadOnly.getAddress(500)).thenReturn(address1);
    when(mapperReadOnly.getAddress(501)).thenReturn(address2);

    List<PTUIUserDetails> result = ptuiUserDao.searchUsers(request);

    Assert.assertNotNull(result);
    Assert.assertEquals(2, result.size());
    Assert.assertEquals(address1, result.get(0).getAddress());
    Assert.assertEquals(address2, result.get(1).getAddress());
    verify(mapperReadOnly, times(1)).searchUsers(request);
    verify(mapperReadOnly, times(1)).getAddress(500);
    verify(mapperReadOnly, times(1)).getAddress(501);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testSearchUsers_NoNetworkParticipantId() {
    UserSearchRequest request = UserSearchRequest.builder()
            .firstName("John")
            .build();
    PTUIUserDetails user1 = PTUIUserDetails.builder()
            .userId(100)
            .networkParticipantId(null)
            .build();

    when(mapperReadOnly.searchUsers(request)).thenReturn(Collections.singletonList(user1));

    List<PTUIUserDetails> result = ptuiUserDao.searchUsers(request);

    Assert.assertNotNull(result);
    Assert.assertEquals(1, result.size());
    Assert.assertNull(result.get(0).getAddress());
    verify(mapperReadOnly, times(1)).searchUsers(request);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testSearchUsers_EmptyResult() {
    UserSearchRequest request = UserSearchRequest.builder()
            .firstName("NonExistent")
            .build();

    when(mapperReadOnly.searchUsers(request)).thenReturn(Collections.emptyList());

    List<PTUIUserDetails> result = ptuiUserDao.searchUsers(request);

    Assert.assertNotNull(result);
    Assert.assertEquals(0, result.size());
    verify(mapperReadOnly, times(1)).searchUsers(request);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testGetLegacyUsersForNetworkUser() {
    Integer userId = 100;
    List<PTUIUserDetails> legacyUsers = Arrays.asList(
            PTUIUserDetails.builder().userId(200).build(),
            PTUIUserDetails.builder().userId(201).build()
    );

    when(mapperReadOnly.getLegacyUsersForNetworkUser(userId)).thenReturn(legacyUsers);

    List<PTUIUserDetails> result = ptuiUserDao.getLegacyUsersForNetworkUser(userId);

    Assert.assertNotNull(result);
    Assert.assertEquals(2, result.size());
    verify(mapperReadOnly, times(1)).getLegacyUsersForNetworkUser(userId);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testUpdateLegacyUser() {
    User user = User.builder()
            .userId(100)
            .legacyUserId(200)
            .firstName("Updated")
            .build();
    PTUIUserDetails updatedDetails = PTUIUserDetails.builder()
            .userId(200)
            .networkParticipantId(500)
            .build();
    Address address = Address.builder().city("Seattle").build();

    when(mapper.getUserDetailsById(200)).thenReturn(updatedDetails);
    when(mapper.getAddress(500)).thenReturn(address);

    PTUIUserDetails result = ptuiUserDao.updateLegacyUser(user);

    Assert.assertNotNull(result);
    Assert.assertEquals(address, result.getAddress());
    verify(mapper, times(1)).updateUser(user);
    verify(mapper, times(1)).getUserDetailsById(200);
    verify(mapper, times(1)).getAddress(500);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testMergeUser() {
    User user = User.builder()
            .userId(100)
            .build();
    Integer legacyUserToMerge = 200;
    PTUIUserDetails mergedDetails = PTUIUserDetails.builder()
            .userId(200)
            .networkParticipantId(500)
            .build();
    Address address = Address.builder().city("Austin").build();

    when(mapper.getUserDetailsById(200)).thenReturn(mergedDetails);
    when(mapper.getAddress(500)).thenReturn(address);

    PTUIUserDetails result = ptuiUserDao.mergeUser(user, legacyUserToMerge);

    Assert.assertNotNull(result);
    Assert.assertEquals(Integer.valueOf(200), user.getLegacyUserId());
    Assert.assertEquals(address, result.getAddress());
    verify(mapper, times(1)).updateMigrationStatus(user);
    verify(mapper, times(1)).getUserDetailsById(200);
    verify(mapper, times(1)).getAddress(500);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testUnlinkUser() {
    Integer legacyUserId = 200;

    ptuiUserDao.unlinkUser(legacyUserId);

    verify(mapper, times(1)).unlinkUser(legacyUserId);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testSetPreferredLanguage() {
    User user = User.builder()
            .userId(100)
            .preferredLanguage("es")
            .build();

    ptuiUserDao.setPreferredLanguage(user);

    verify(mapper, times(1)).setPreferredLanguage(user);
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }

  @Test
  public void testSoftDeleteUser() {
    Integer userId = 100;
    String requestingPrincipal = "admin@example.com";

    ptuiUserDao.softDeleteUser(userId, requestingPrincipal);

    verify(mapper, times(1)).softDeleteUser(any(User.UserBuilder.class));
    verifyNoMoreInteractions(mapper, mapperReadOnly);
  }
}
