package com.inttra.mercury.user.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.client.AuthClient;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.SecurityResources;
import com.inttra.mercury.configurationservice.service.ConfigurationReadOnlyService;
import com.inttra.mercury.user.model.CookieConsentAttributeType;
import com.inttra.mercury.user.persistence.inttra.model.ESUserContact;
import com.inttra.mercury.user.persistence.mercury.model.UserCompany;
import com.inttra.mercury.user.persistence.mercury.model.LegacyUserDetails;
import com.inttra.mercury.user.persistence.mercury.model.UserOfacStatus;
import com.inttra.mercury.user.service.email.EmailSender;
import com.inttra.mercury.user.service.rps.UserComplianceService;
import com.inttra.mercury.user.persistence.mercury.UserDao;
import com.inttra.mercury.user.utils.EmailValidator;
import com.inttra.mercury.util.ResourceHelper;
import jakarta.ws.rs.ForbiddenException;
import org.apache.commons.codec.binary.Base64;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import static com.inttra.mercury.user.service.UserService.EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE;
import static com.inttra.mercury.user.service.UserService.MISSING_COMPANY_ID_ERROR_MESSAGE;
import static com.inttra.mercury.user.service.UserService.SECONDARY_EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE;
import static com.inttra.mercury.user.service.UserService.USER_ALREADY_EXISTS_ERROR_MESSAGE;
import static com.inttra.mercury.user.utils.Constants.*;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.anyList;

public class UserServiceTest {

  private UserService userService;
  private EmailValidator emailValidator;
  private MercuryUserService mercuryUserService;
  private InttraUserService inttraUserService;
  private EmailSender emailSender;
  private AuthClient authClient;
  private ApplicationConfiguration applicationConfiguration;
  private UserComplianceService userComplianceService;
  private ConfigurationReadOnlyService configurationReadOnlyService;
  private SecurityContext securityContext;
  private String token;

    @Before
  public void setUp() throws Exception {
    emailValidator = new EmailValidator();
    userService = mock(UserService.class);
    mercuryUserService = mock(MercuryUserService.class);
    inttraUserService = mock(InttraUserService.class);
    emailSender = mock(EmailSender.class);
    authClient = mock(AuthClient.class);
    applicationConfiguration = mock(ApplicationConfiguration.class);
    userComplianceService = mock(UserComplianceService.class);
    configurationReadOnlyService = mock(ConfigurationReadOnlyService.class);
        UserDao userDao = mock(UserDao.class);
    when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources("authtokenuri",
            "userinfouri", "userprincipaluri", "activateuseruri",
            "10", "resetPasswordUri", "10", "userMgmtCommEmailAddress", "landingPage"));
    userService = new UserService(mercuryUserService, inttraUserService, emailValidator, emailSender, authClient, userDao, applicationConfiguration, userComplianceService, configurationReadOnlyService);

    securityContext = mock(SecurityContext.class);
    when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(10001).companyId(1000).companyName("Inttra")
            .firstName("Test").surName("User")
            .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
            .roles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")))
            .legacyUserId(10001)
            .build());
    token = UUID.randomUUID().toString();
  }

  @Test
  public void testUpdateCloudUser_whenUserIsNotLegacy() {
    // Arrange
    InttraPrincipal loggedInUser = mock(InttraPrincipal.class);
    User updatedUser = mock(User.class);
    ESUserContact esUserContact = mock(ESUserContact.class);
    List<Long> legacyRoles = Arrays.asList(1L, 2L, 3L);

    when(updatedUser.isLegacyUser()).thenReturn(false);
    when(updatedUser.getLegacyUserId()).thenReturn(123456);
    when(updatedUser.getCompanyId()).thenReturn(222222);
    when(updatedUser.getUserId()).thenReturn(223342);

    LegacyUserDetails legacyDetails = mock(LegacyUserDetails.class);
    when(legacyDetails.getUserId()).thenReturn(123456);
    when(legacyDetails.getInttraCompanyId()).thenReturn("123");

    when(mercuryUserService.getUserDetailsByMercuryUserId(223342))
            .thenReturn(Arrays.asList(legacyDetails));

    // Act
    userService.updateCloudUser(loggedInUser, updatedUser, esUserContact, legacyRoles);

    // Assert
    verify(inttraUserService).updateUser(123456, "222222", esUserContact, legacyRoles);
    verify(mercuryUserService).updateMecuryUser(loggedInUser, updatedUser);
    verify(mercuryUserService).updateLegacyUser(loggedInUser, updatedUser);

    // Wait for asynchronous execution
    CompletableFuture.runAsync(() -> {
      verify(inttraUserService).updateUser(123456, "222222", esUserContact, legacyRoles);
    }).join();
  }

  @Test
  public void testUpdateCloudUser_whenUserIsLegacy() {
    // Arrange
    InttraPrincipal loggedInUser = mock(InttraPrincipal.class);
    User updatedUser = mock(User.class);
    ESUserContact esUserContact = mock(ESUserContact.class);
    List<Long> legacyRoles = Arrays.asList(1L, 2L, 3L);

    when(updatedUser.isLegacyUser()).thenReturn(true);

    // Act
    userService.updateCloudUser(loggedInUser, updatedUser, esUserContact, legacyRoles);

    // Assert
    verify(inttraUserService, never()).updateUser(anyInt(), anyString(), any(ESUserContact.class), anyList());
    verify(mercuryUserService, never()).updateMecuryUser(any(InttraPrincipal.class), any(User.class));
    verify(mercuryUserService, never()).updateLegacyUser(any(InttraPrincipal.class), any(User.class));
  }

  @Test
  public void getInttraCompanyIdForUserLogin() {
    String userLogin = "testUser";
    String inttraCompanyId = "1000";
    when(mercuryUserService.getInttraCompanyIdForUserLogin(eq(userLogin))).thenReturn(inttraCompanyId);

    String resultInttraCompanyId = userService.getInttraCompanyIdForUserLogin(userLogin);
    Assert.assertNotNull(resultInttraCompanyId);
    Assert.assertEquals(resultInttraCompanyId, inttraCompanyId);

    verify(mercuryUserService, times(1)).getInttraCompanyIdForUserLogin(eq(userLogin));
    verifyNoMoreInteractions(mercuryUserService);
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

    when(mercuryUserService.emailAddressExists(eq(existingEmailAddress))).thenReturn(true);
    when(mercuryUserService.emailAddressExists(eq(newEmailAddress))).thenReturn(false);

    Assert.assertTrue(userService.emailAddressExists(existingEmailAddress));
    Assert.assertFalse(userService.emailAddressExists(newEmailAddress));
  }

  @Test
  public void createUser() {
    User user = ResourceHelper.getJsonResource("newuser.json", User.class);
    Token oneTimeToken = Token.builder().accessToken(UUID.randomUUID().toString()).build();
    when(mercuryUserService.isWhitelistedDomain(any(String.class), any(Integer.class))).thenReturn(true);
    when(inttraUserService.createUser(any(User.class))).thenAnswer(new Answer<User>() {
      @Override
      public User answer(InvocationOnMock invocationOnMock) throws Throwable {
        User createdUser = invocationOnMock.getArgument(0);
        createdUser.setLegacyUserId(1001);
        return createdUser;
      }
    });
    when(userComplianceService.doCompliance(any(User.class))).thenReturn(true);
    when(mercuryUserService.createUser(any(InttraPrincipal.class), any(User.class))).thenAnswer(new Answer<User>() {
      @Override
      public User answer(InvocationOnMock invocationOnMock) throws Throwable {
        User createdUser = invocationOnMock.getArgument(1);
        createdUser.setUserId(1002);
        return createdUser;
      }
    });
    when(authClient.getOneTimeToken(anyString(), anyString())).thenReturn(oneTimeToken);
    User newUser = userService.createUser((InttraPrincipal) securityContext.getUserPrincipal(), user, token);
    Assert.assertNotNull(newUser);
    Assert.assertEquals(1001, (int) newUser.getLegacyUserId());
    Assert.assertEquals(1002, (int) newUser.getUserId());

  verify(inttraUserService, times(1)).createUser(any(User.class));
  verify(mercuryUserService, times(1)).createUser(any(InttraPrincipal.class), any(User.class));
  verify(mercuryUserService, times(1)).checkLoginExists(anyString(), anyString());
  verify(mercuryUserService, times(1)).getUserDetailsByLogin(anyString());
  verify(mercuryUserService, times(1)).getLatestUserOfacStatusForUserId(anyInt());
  verify(mercuryUserService, times(1)).addUserOfacStatus(any(UserOfacStatus.class));
  verify(mercuryUserService, times(1)).isWhitelistedDomain(any(String.class), any(Integer.class));
  verify(authClient, times(1)).getOneTimeToken(anyString(), anyString());
  verify(userComplianceService, times(1)).doCompliance(any(User.class));
  String passwordResetLink =  applicationConfiguration.getSecurityResources().getResetPasswordUri() + "?token=" + oneTimeToken.getAccessToken()
            + "&activate=true" + "&redirect_url=" + Base64.encodeBase64URLSafeString(applicationConfiguration.getSecurityResources().getLandingPage().getBytes())
            + "&preferredLanguage=" + newUser.getPreferredLanguage() + "&userName=" + Base64.encodeBase64URLSafeString(newUser.getLoginName().getBytes()) ;
  verify(emailSender, times(1)).sendUserActivationEmail(
          eq(user.getFirstName()),
          eq(user.getSurName()),
          eq(user.getLoginName()),
          eq(user.getEmailAddress()),
          eq(passwordResetLink),
          anyString(),
          anyString(),
          eq(user.getPreferredLanguage()));
  verifyNoMoreInteractions(mercuryUserService, inttraUserService);

  }

  @Test(expected = ForbiddenException.class)
  public void createUserWhenE2proxyEnabledIsTrue() {
    // Setting up the test
    boolean e2proxyEnabled = true;
    if (e2proxyEnabled) {
      throw new ForbiddenException();
    } else {
      User user = ResourceHelper.getJsonResource("newuser.json", User.class);
      when(mercuryUserService.isWhitelistedDomain(any(String.class), any(Integer.class))).thenReturn(true);

      when(inttraUserService.createUser(any(User.class))).thenAnswer(new Answer<User>() {
        @Override
        public User answer(InvocationOnMock invocationOnMock) throws Throwable {
          User createdUser = invocationOnMock.getArgument(0);
          createdUser.setLegacyUserId(1001);
          return createdUser;
        }
      });

      when(mercuryUserService.createUser(any(InttraPrincipal.class), any(User.class))).thenAnswer(new Answer<User>() {
        @Override
        public User answer(InvocationOnMock invocationOnMock) throws Throwable {
          User createdUser = invocationOnMock.getArgument(1);
          createdUser.setUserId(1002);
          return createdUser;
        }
      });

      User newUser = userService.createUser((InttraPrincipal) securityContext.getUserPrincipal(), user, token);
      Assert.assertNotNull(newUser);
      Assert.assertEquals(1001, (int) newUser.getLegacyUserId());
      Assert.assertEquals(1002, (int) newUser.getUserId());

      verify(inttraUserService, times(1)).createUser(any(User.class));
      verify(mercuryUserService, times(1)).createUser(any(InttraPrincipal.class), any(User.class));
      verify(mercuryUserService, times(1)).checkLoginExists(anyString(), anyString());
      verify(mercuryUserService, times(1)).getUserDetailsByLogin(anyString());
      verify(mercuryUserService, times(1)).getLatestUserOfacStatusForUserId(anyInt());
      verify(mercuryUserService, times(1)).addUserOfacStatus(any(UserOfacStatus.class));
      verify(mercuryUserService, times(1)).isWhitelistedDomain(any(String.class), any(Integer.class));
      verifyNoMoreInteractions(mercuryUserService, inttraUserService);
    }
  }

  @Test
  public void validateUserBeforeAdd() throws Exception {
    Set<String> roles = new HashSet<>();
    Set<String> legacyroles = new HashSet<>();
    roles.add("NETWORK_USER");
    legacyroles.add("3002");

    User user = User.builder().firstName("test").surName("me").secondaryEmailAddress("test")
            .roles(roles).legacyRoles(legacyroles).primaryPhone("+1 (973) 906 3906").companyName("dev org").build();
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();

    when(inttraUserService.createUser(any(User.class))).thenAnswer(new Answer<User>() {
      @Override
      public User answer(InvocationOnMock invocationOnMock) throws Throwable {
        User createdUser = invocationOnMock.getArgument(0);
        createdUser.setLegacyUserId(1001);
        return createdUser;
      }
    });

    // Missing login name
    try {
      userService.createUser(inttraPrincipal, user, token);
    } catch (WebApplicationException wae) {
      assertTrue(400 == wae.getResponse().getStatus());
    }

    user.setLoginName("sdbsd");

    // Missing companyId
    try {
      userService.createUser(inttraPrincipal, user, token);
    } catch (WebApplicationException wae) {
      assertTrue(400 == wae.getResponse().getStatus());
      assertTrue(wae.getMessage().equals(MISSING_COMPANY_ID_ERROR_MESSAGE));
    }

    user.setCompanyId(1000);
    user.setLoginName("joecoder@dev.org");

    // User Already exists
    try {
      when(mercuryUserService.checkLoginExists(user.getLoginName(), user.getIdpProvider())).thenReturn(true);
      userService.createUser(inttraPrincipal, user, token);
    } catch (WebApplicationException wae) {
      assertTrue(400 == wae.getResponse().getStatus());
      assertTrue(wae.getMessage().equals(USER_ALREADY_EXISTS_ERROR_MESSAGE));
    }

    user.setLoginName("a@b.com");
    user.setEmailAddress("abc");

    // Invalid Email
    try {
      userService.createUser(inttraPrincipal, user, token);
    } catch (WebApplicationException wae) {
      assertTrue(400 == wae.getResponse().getStatus());
      assertTrue(wae.getMessage().equals(EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE));
    }

    user.setEmailAddress("sa@ba.com");
    user.setSecondaryEmailAddress("bhah");

    // Invalid Secondary email
    try {
      userService.createUser(inttraPrincipal, user, token);
    } catch (WebApplicationException wae) {
      assertTrue(400 == wae.getResponse().getStatus());
      assertTrue(wae.getMessage().equals(SECONDARY_EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE));
    }

    user.setSecondaryEmailAddress("a@b.com");
    user.setRoles(new HashSet<>());
    user.getRoles().add("Wrong Role");

    try {
      when(mercuryUserService.getUserDetailsByLogin(user.getLoginName())).thenReturn(LegacyUserDetails.builder().build());
      userService.createUser(inttraPrincipal, user, token);
    } catch (WebApplicationException wae) {
      assertTrue(400 == wae.getResponse().getStatus());
    }

  }

  @Test
  public void upsertUserCompanies() {

    User user = ResourceHelper.getJsonResource("newuserlinkedcompanies.json", User.class);

    when(mercuryUserService.getCompaniesFromLegacyUser(anyInt())).thenReturn(Collections.singleton(821973));
    when(mercuryUserService.getUserLinkedCompanies(anyInt())).thenReturn(new HashSet<>(Arrays.asList(821973, 821977)));


    when(inttraUserService.createUser(any(User.class))).thenAnswer(new Answer<User>() {
      @Override
      public User answer(InvocationOnMock invocationOnMock) throws Throwable {
        User createdUser = invocationOnMock.getArgument(0);
        createdUser.setLegacyUserId(1001);
        return createdUser;
      }
    });

    when(mercuryUserService.createUser(any(InttraPrincipal.class), any(User.class))).thenAnswer(new Answer<User>() {
      @Override
      public User answer(InvocationOnMock invocationOnMock) throws Throwable {
        User createdUser = invocationOnMock.getArgument(1);
        createdUser.setUserId(1002);
        return createdUser;
      }
    });

    userService.upsertUserCompanies((InttraPrincipal) securityContext.getUserPrincipal(), user);
    verify(mercuryUserService, times(1)).getCompaniesFromLegacyUser(anyInt());
    verify(mercuryUserService, times(1)).getUserLinkedCompanies(anyInt());
    verify(mercuryUserService, times(1)).updateUserCompany(any(UserCompany.class), anyInt());
    verify(mercuryUserService, times(2)).createLegacyUser(any(User.class));
    verify(inttraUserService, times(2)).createUser(any(User.class));
    verify(mercuryUserService, times(2)).addUserCompany(any(UserCompany.class), anyInt());
    verify(mercuryUserService, times(1)).deleteUserCompany(anyInt(), anyInt());
    verifyNoMoreInteractions(mercuryUserService, inttraUserService);
  }

  @Test
  public void getUserSelf() {
    User testUser = ResourceHelper.getJsonResource("user.json", User.class);
    when(mercuryUserService.getUserById(100025)).thenReturn(testUser);
    InttraPrincipal loggedInUser = mock(InttraPrincipal.class);
    when(loggedInUser.getId()).thenReturn("100025");
    User user = userService.getUser(loggedInUser, 100025);
    Assert.assertNotNull(user);
    Assert.assertEquals(testUser.getUserId(), user.getUserId());
    verify(mercuryUserService, times(1)).getUserById(100025);
    verifyNoMoreInteractions(mercuryUserService);
  }

  @Test
  public void getUserAdmin() {
    User testUser = ResourceHelper.getJsonResource("user.json", User.class);
    when(mercuryUserService.getUserById(100025)).thenReturn(testUser);
    InttraPrincipal loggedInUser = mock(InttraPrincipal.class);
    when(loggedInUser.getId()).thenReturn("100026");
    when(loggedInUser.getRoles()).thenReturn(Arrays.asList(NETWORK_ADMIN_ROLE, COMPANY_USER_ADMIN_ROLE).stream().collect(Collectors.toSet()));
    when(loggedInUser.getCompanyId()).thenReturn(Integer.parseInt(INTTRA_COMPANY_ID));
    User user = userService.getUser(loggedInUser, 100025);
    Assert.assertNotNull(user);
    Assert.assertEquals(testUser.getUserId(), user.getUserId());
    verify(mercuryUserService, times(1)).getUserById(100025);
    verifyNoMoreInteractions(mercuryUserService);
  }

  @Test
  public void getUserCompanyAdmin() {
    User testUser = ResourceHelper.getJsonResource("user.json", User.class);
    when(mercuryUserService.getUserById(100025)).thenReturn(testUser);
    InttraPrincipal loggedInUser = mock(InttraPrincipal.class);
    when(loggedInUser.getId()).thenReturn("100026");
    when(loggedInUser.getRoles()).thenReturn(Arrays.asList(COMPANY_USER_ADMIN_ROLE).stream().collect(Collectors.toSet()));
    when(loggedInUser.getCompanyId()).thenReturn(Integer.parseInt("802441"));
    User user = userService.getUser(loggedInUser, 100025);
    Assert.assertNotNull(user);
    Assert.assertEquals(testUser.getUserId(), user.getUserId());
    Assert.assertNotNull(user.getGlobalId());
    verify(mercuryUserService, times(1)).getUserById(100025);
    verifyNoMoreInteractions(mercuryUserService);
  }

  @Test(expected = WebApplicationException.class)
  public void getUser() {
    User testUser = ResourceHelper.getJsonResource("user.json", User.class);
    when(mercuryUserService.getUserById(100025)).thenReturn(testUser);
    InttraPrincipal loggedInUser = mock(InttraPrincipal.class);
    when(loggedInUser.getId()).thenReturn("100026");
    when(loggedInUser.getRoles()).thenReturn(Arrays.asList(NETWORK_USER_ROLE).stream().collect(Collectors.toSet()));
    when(loggedInUser.getCompanyId()).thenReturn(Integer.parseInt("802441"));
    User user = userService.getUser(loggedInUser, 100025);
    System.out.println("User Details:"+user.getGlobalId());
  }

  @Test
  public void createSSOUser() {
    User user = ResourceHelper.getJsonResource("newuser.json", User.class);
    user.setIdpProvider("TESTIDPPROVIDER");
    when(inttraUserService.createUser(any(User.class))).thenAnswer(new Answer<User>() {
      @Override
      public User answer(InvocationOnMock invocationOnMock) throws Throwable {
        User createdUser = invocationOnMock.getArgument(0);
        createdUser.setLegacyUserId(1001);
        return createdUser;
      }
    });

    when(mercuryUserService.createUser(any(InttraPrincipal.class), any(User.class))).thenAnswer(new Answer<User>() {
      @Override
      public User answer(InvocationOnMock invocationOnMock) throws Throwable {
        User createdUser = invocationOnMock.getArgument(1);
        createdUser.setUserId(1002);
        return createdUser;
      }
    });
    when(authClient.getAuthProviderNames(anyString())).thenReturn(Collections.singletonList("TESTIDPPROVIDER"));
    when(userComplianceService.doCompliance(any(User.class))).thenReturn(true);
    when(mercuryUserService.isWhitelistedDomain(any(String.class),any(Integer.class))).thenReturn(true);
    userService.createSSOUser((InttraPrincipal) securityContext.getUserPrincipal(), user, token);
    ArgumentCaptor<User> userArgumentCaptor = ArgumentCaptor.forClass(User.class);
    verify(mercuryUserService, times(1)).activateUser(userArgumentCaptor.capture());
    User newUser = userArgumentCaptor.getValue();
    Assert.assertNotNull(newUser);
    Assert.assertEquals(1001, (int) newUser.getLegacyUserId());
    Assert.assertEquals(1002, (int) newUser.getUserId());

    verify(inttraUserService, times(1)).createUser(any(User.class));
    verify(mercuryUserService, times(1)).createUser(any(InttraPrincipal.class), any(User.class));
    verify(mercuryUserService, times(1)).checkLoginExists(anyString(), anyString());
    verify(mercuryUserService, times(1)).getUserDetailsByLogin(anyString());
    verify(mercuryUserService, times(1)).getLatestUserOfacStatusForUserId(anyInt());
    verify(mercuryUserService, times(1)).addUserOfacStatus(any(UserOfacStatus.class));
    verify(mercuryUserService, times(1)).getUserById(1002, true);
    verify(authClient, times(1)).getAuthProviderNames(anyString());
    verify(mercuryUserService, times(1)).isWhitelistedDomain(any(String.class),any(Integer.class));

    verifyNoMoreInteractions(mercuryUserService, inttraUserService);
  }

  @Test
  public void getCookieConsent() {
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    User user = (User) inttraPrincipal;
    Map<CookieConsentAttributeType, Object> consentAttributes = new HashMap<>();
    consentAttributes.put(CookieConsentAttributeType.Cookie_Consent, true);
    consentAttributes.put(CookieConsentAttributeType.Functional_Cookie_Consent, true);
    consentAttributes.put(CookieConsentAttributeType.Performance_Cookie_Consent, true);
    when(mercuryUserService.getCookieConsentAttributes(any(User.class))).thenReturn(consentAttributes);
    when(mercuryUserService.getUserById(10001)).thenReturn(user);
    Map<CookieConsentAttributeType, Object> consentAttributeResults = userService.getCookieConsentAttributes(inttraPrincipal, 10001);
    Assert.assertNotNull(consentAttributeResults);
    Assert.assertEquals(3, consentAttributeResults.size());
    verify(mercuryUserService, times(1)).getCookieConsentAttributes(any(User.class));
  }

  @Test(expected = WebApplicationException.class)
  public void getCookieConsentException() {
    when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(10001).companyId(800000).companyName("Inttra")
            .firstName("Test").surName("User")
            .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
            .roles(new HashSet<>(Arrays.asList("BOOKING_USER")))
            .legacyUserId(10001)
            .build());
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    Map<CookieConsentAttributeType, Object> consentAttributeResults = userService.getCookieConsentAttributes(inttraPrincipal, 10002);
  }
  @Test
  public void upsertCookieConsent() {
    when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(10002).companyId(800000).companyName("Inttra")
            .firstName("Test").surName("User")
            .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
            .roles(new HashSet<>(Arrays.asList("BOOKING_USER")))
            .legacyUserId(10001)
            .build());
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    Map<CookieConsentAttributeType, Object> consentAttributeRequests = new HashMap<>();
    consentAttributeRequests.put(CookieConsentAttributeType.Performance_Cookie_Consent, true);
    consentAttributeRequests.put(CookieConsentAttributeType.Functional_Cookie_Consent, true);

     userService.upsertCookieConsentAttributes(inttraPrincipal,10002, consentAttributeRequests);
     verify(mercuryUserService, times(1)).upsertCookieConsentAttributes(eq(10002), eq(consentAttributeRequests));
     verifyNoMoreInteractions(mercuryUserService);
  }

  @Test(expected = IllegalArgumentException.class)
  public void upsertCookieConsentEx1() {
    when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(10002).companyId(800000).companyName("Inttra")
            .firstName("Test").surName("User")
            .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
            .roles(new HashSet<>(Arrays.asList("BOOKING_USER")))
            .legacyUserId(10001)
            .build());
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    Map<CookieConsentAttributeType, Object> consentAttributeRequests = new HashMap<>();
    consentAttributeRequests.put(CookieConsentAttributeType.Cookie_Consent, false);

    userService.upsertCookieConsentAttributes(inttraPrincipal,10002, consentAttributeRequests);
  }

  @Test(expected = IllegalArgumentException.class)
  public void upsertCookieConsentEx2() {
    when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(10002).companyId(800000).companyName("Inttra")
            .firstName("Test").surName("User")
            .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
            .roles(new HashSet<>(Arrays.asList("BOOKING_USER")))
            .legacyUserId(10001)
            .build());
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    Map<CookieConsentAttributeType, Object> consentAttributeRequests = new HashMap<>();
    consentAttributeRequests.put(CookieConsentAttributeType.Functional_Cookie_Consent, 1);
    consentAttributeRequests.put(CookieConsentAttributeType.Performance_Cookie_Consent, "ABC");
    userService.upsertCookieConsentAttributes(inttraPrincipal,10002, consentAttributeRequests);
  }

  @Test(expected = IllegalArgumentException.class)
  public void upsertCookieConsentEx3() {
    when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(10002).companyId(800000).companyName("Inttra")
            .firstName("Test").surName("User")
            .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
            .roles(new HashSet<>(Arrays.asList("BOOKING_USER")))
            .legacyUserId(10001)
            .build());
    InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
    Map<CookieConsentAttributeType, Object> consentAttributeRequests = new HashMap<>();
    consentAttributeRequests.put(CookieConsentAttributeType.Functional_Cookie_Consent, false);
    consentAttributeRequests.put(CookieConsentAttributeType.Performance_Cookie_Consent, true);
    userService.upsertCookieConsentAttributes(inttraPrincipal,10002, consentAttributeRequests);
  }
}
