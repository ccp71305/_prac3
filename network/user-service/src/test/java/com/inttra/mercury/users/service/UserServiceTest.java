package com.inttra.mercury.users.service;

import com.inttra.mercury.users.persistence.UserDao;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class UserServiceTest {

  private UserService userService;
  private UserDao userDao;

  @Before
  public void setUp() throws Exception {
    userDao = mock(UserDao.class);
    userService = new UserService(userDao);
  }

  @Test
  public void getInttraCompanyIdForUserLogin() {
    String userLogin = "testUser";
    String inttraCompanyId = "1000";
    when(userDao.getInttraCompanyIdForUserLogin(eq(userLogin))).thenReturn(inttraCompanyId);

    String resultInttraCompanyId = userService.getInttraCompanyIdForUserLogin(userLogin);
    Assert.assertNotNull(resultInttraCompanyId);
    Assert.assertEquals(resultInttraCompanyId, inttraCompanyId);

    verify(userDao, times(1)).getInttraCompanyIdForUserLogin(eq(userLogin));
    verifyNoMoreInteractions(userDao);
  }
}
