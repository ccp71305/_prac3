package com.inttra.mercury.user.service;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.user.persistence.mercury.UserDao;
import com.inttra.mercury.user.utils.EmailValidator;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class UserServiceTest {

  private UserService userService;
  private UserDao userDao;
  private EmailValidator emailValidator;

  @Before
  public void setUp() throws Exception {
    emailValidator = new EmailValidator();
    userDao = mock(UserDao.class);
    userService = new UserService(userDao, emailValidator);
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

  @Test
  public void validateUserEmailAddress() {

    String validEmailAddress = "test@existing.com";
    String emailWithBlacklistedDomain = "test@10minutemail.com";

    Assert.assertTrue(userService.validateUserEmailAddress(validEmailAddress));
    Assert.assertFalse(userService.validateUserEmailAddress(emailWithBlacklistedDomain));

  }

  @Test
  public void emailAddressExists() {
    String existingEmailAddress = "test@existing.com";
    String newEmailAddress = "test@new.com";

    when(userDao.getUserByLoginName(eq(existingEmailAddress))).thenReturn(User.builder().userId(1000).build());
    when(userDao.getUserByLoginName(eq(newEmailAddress))).thenReturn(null);

    Assert.assertTrue(userService.emailAddressExists(existingEmailAddress));
    Assert.assertFalse(userService.emailAddressExists(newEmailAddress));
  }
}
