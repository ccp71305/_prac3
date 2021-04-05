package com.inttra.mercury.user.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.security.CryptoLib;
import com.inttra.mercury.user.persistence.mercury.LegacyUserDao;
import com.inttra.mercury.user.persistence.mercury.UserDao;
import com.inttra.mercury.util.ResourceHelper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import javax.ws.rs.core.SecurityContext;
import java.util.Arrays;
import java.util.HashSet;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class MercuryUserServiceTest {

  private UserDao userDao;
  private LegacyUserDao legacyUserDao;
  private final CryptoLib cryptoLib = new CryptoLib();
  private MercuryUserService mercuryUserService;
  private SecurityContext securityContext;


  @Before
  public void setUp() throws Exception {
    this.userDao = mock(UserDao.class);
    this.legacyUserDao = mock(LegacyUserDao.class);
    this.mercuryUserService = new MercuryUserService(userDao, legacyUserDao, cryptoLib);

    securityContext = mock(SecurityContext.class);
    when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(10001).companyId(1000).companyName("Inttra")
            .firstName("Test").surName("User")
            .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
            .roles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")))
            .legacyUserId(10001)
            .build());
  }

  @Test
  public void createUser() {
    User user = ResourceHelper.getJsonResource("newuser.json", User.class);
    when(userDao.addUser(any(InttraPrincipal.class), any(User.class))).thenAnswer(new Answer<User>() {
      @Override
      public User answer(InvocationOnMock invocationOnMock) throws Throwable {
        User input = invocationOnMock.getArgument(1);
        input.setUserId(1001);
        return input;
      }
    });
    when(userDao.prepUserForUpsert(any(User.class))).thenReturn(user);

    User newUser = mercuryUserService.createUser((InttraPrincipal) securityContext.getUserPrincipal(), user);
    Assert.assertNotNull(newUser);
    Assert.assertEquals(1001, (int) user.getUserId());

    verify(userDao, times(1)).addUser(any(), any(User.class));
    verify(legacyUserDao, times(1)).createLegacyUser(any(User.class));
    verify(userDao, times(1)).prepUserForUpsert(any(User.class));
    verifyNoMoreInteractions(userDao, legacyUserDao);

  }
}
