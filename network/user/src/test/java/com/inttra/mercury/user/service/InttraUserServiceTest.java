package com.inttra.mercury.user.service;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.user.persistence.inttra.InttraUserDao;
import com.inttra.mercury.user.persistence.inttra.model.ESDataSecurityDetail;
import com.inttra.mercury.user.persistence.inttra.model.ESUser;
import com.inttra.mercury.user.persistence.inttra.model.ESUserContact;
import com.inttra.mercury.util.ResourceHelper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class InttraUserServiceTest {

  private InttraUserDao inttraUserDao;
  private InttraUserService inttraUserService;

  private static final String adminUserId = "999999";

  @Before
  public void setUp() throws Exception {

    this.inttraUserDao = mock(InttraUserDao.class);
    this.inttraUserService = new InttraUserService(inttraUserDao, adminUserId);

  }

  @Test
  public void createUser() {

    when(inttraUserDao.getUserGroupIdForCompany("802441")).thenReturn(101L);
    when(inttraUserDao.getNextESUserId()).thenReturn(1001L);
    when(inttraUserDao.getNextSecurityKeyValue()).thenReturn(1002L);
    when(inttraUserDao.getNextESContactId()).thenReturn(1003L);
    when(inttraUserDao.adminUserExists(Long.parseLong(adminUserId))).thenReturn(true);
    when(inttraUserDao.loginNameExist(anyString())).thenReturn(false);

    User user = ResourceHelper.getJsonResource("newuser.json", User.class);
    User newUser = inttraUserService.createUser(user);

    Assert.assertNotNull(newUser);
    Assert.assertEquals(1001, (int) newUser.getLegacyUserId());

    verify(inttraUserDao, times(1)).adminUserExists(Long.parseLong(adminUserId));
    verify(inttraUserDao, times(1)).getNextESUserId();
    verify(inttraUserDao, times(1)).getNextSecurityKeyValue();
    verify(inttraUserDao, times(1)).getNextESContactId();
    verify(inttraUserDao, times(1)).getUserGroupIdForCompany("802441");

    verify(inttraUserDao, times(1)).insertESDataSecurity(1002L, 13);
    verify(inttraUserDao, times(1)).insertESDataSecurityDetail(any(ESDataSecurityDetail.class));
    verify(inttraUserDao, times(1)).insertESContact(any(ESUserContact.class));
    verify(inttraUserDao, times(1)).loginNameExist(anyString());
    verify(inttraUserDao, times(1)).insertESUser(any(ESUser.class));
    verify(inttraUserDao, times(1)).updateUserIdOnDataSecurityDetail(1001L, Long.parseLong(adminUserId), 802441L, 1002L);
    verify(inttraUserDao, times(1)).insertToGroupUsers(1001L, 101L);
    verify(inttraUserDao, times(1)).insertESRoles(1001L, 101L, 802441L, Arrays.asList(3002L, 3001L));
    verifyNoMoreInteractions(inttraUserDao);

  }


  @Test
  public void createUserWithUsedLegacyLogin() {

    when(inttraUserDao.getUserGroupIdForCompany("802441")).thenReturn(101L);
    when(inttraUserDao.getNextESUserId()).thenReturn(1001L);
    when(inttraUserDao.getNextSecurityKeyValue()).thenReturn(1002L);
    when(inttraUserDao.getNextESContactId()).thenReturn(1003L);
    when(inttraUserDao.adminUserExists(Long.parseLong(adminUserId))).thenReturn(true);
    when(inttraUserDao.loginNameExist(anyString())).thenReturn(true);

    User user = ResourceHelper.getJsonResource("newuser.json", User.class);
    User newUser = null;
    try {
      newUser = inttraUserService.createUser(user);
      Assert.fail();
    }
    catch (Exception ex) {
      System.out.println(ex);
    }
    Assert.assertNull(newUser);
    verify(inttraUserDao, times(10)).loginNameExist(anyString());
  }


}
