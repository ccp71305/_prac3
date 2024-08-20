package com.inttra.mercury.users.providers.ptui.persistence;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.users.model.UserRole;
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

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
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
}
