package com.inttra.mercury.user.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.model.UserAttribute;
import com.inttra.mercury.security.CryptoLib;
import com.inttra.mercury.user.model.CookieConsentAttributeType;
import com.inttra.mercury.user.persistence.mercury.LegacyUserDao;
import com.inttra.mercury.user.persistence.mercury.UserDao;
import com.inttra.mercury.user.persistence.mercury.model.LinkedUser;
import com.inttra.mercury.user.persistence.mercury.model.UserCompany;
import com.inttra.mercury.user.persistence.mercury.model.UserRole;
import com.inttra.mercury.user.utils.Constants;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.util.ResourceHelper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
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

  @Test
  public void getCompaniesFromLegacyUser() {
    when(legacyUserDao.getCompaniesFromLegacyUser(anyInt())).thenReturn(new HashSet<>(Arrays.asList(802441, 802442, 802443)));
    Set<Integer> companies = mercuryUserService.getCompaniesFromLegacyUser(1001);
    Assert.assertNotNull(companies);
    Assert.assertEquals(3, companies.size());
    Assert.assertTrue(companies.contains(802441));
    Assert.assertTrue(companies.contains(802442));
    Assert.assertTrue(companies.contains(802443));
  }

  @Test
  public void getUserLinkedCompanies() {
    List<UserCompany> companyList = new ArrayList<>();
    companyList.add(UserCompany.builder().inttraCompanyId(1001).preferred(false).build());
    companyList.add(UserCompany.builder().inttraCompanyId(1002).preferred(true).build());
    when(userDao.getUserCompanies(anyInt(), eq(true))).thenReturn(companyList);
    Set<Integer> linkedCompanyIds = mercuryUserService.getUserLinkedCompanies(101);
    Assert.assertNotNull(linkedCompanyIds);
    Assert.assertEquals(1, linkedCompanyIds.size());
    Assert.assertTrue(linkedCompanyIds.contains(1001));


  }

  @Test
  public void addUserCompany() {
    mercuryUserService.addUserCompany(UserCompany.builder().build(), 101);
    verify(userDao, times(1)).addUserCompany(any(UserCompany.class));
  }

  @Test
  public void updateUserCompany() {
    mercuryUserService.updateUserCompany(UserCompany.builder().build(), 101);
    verify(userDao, times(1)).updateUserCompany(any(UserCompany.class));
  }

  @Test
  public void deleteUserCompany() {
    mercuryUserService.deleteUserCompany(101, 102);
    verify(userDao, times(1)).deleteUserCompany(101, 102);
  }

  @Test
  public void addLinkedUser() {
    InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
    when(userDao.addLinkedUser(any(LinkedUser.class))).thenAnswer(new Answer<LinkedUser>() {
      @Override
      public LinkedUser answer(InvocationOnMock invocation) throws Throwable {
        LinkedUser linkedUser = invocation.getArgument(0);
        linkedUser.setId(1001);
        return linkedUser;
      }
    });
    when(userDao.getUserById(10001, true)).thenReturn(User.builder().userId(10001).build());
    when(userDao.getUserById(10002, true)).thenReturn(User.builder().userId(10002).build());
    LinkedUser linkedUser = mercuryUserService.addLinkedUser(loggedInUser, 10001, 10002);
    Assert.assertNotNull(linkedUser);
    Assert.assertEquals(1001, linkedUser.getId());
    verify(userDao, times(1)).addLinkedUser(any(LinkedUser.class));
    verify(userDao, times(2)).getUserById(anyInt(), anyBoolean());
    verify(userDao, times(1)).getLinkedUser(anyInt(), anyInt());
    verifyNoMoreInteractions(userDao);
  }

  @Test
  public void updateLinkedUser() {
    InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
    when(userDao.getUserById(10001, true)).thenReturn(User.builder().userId(10001).build());
    when(userDao.getUserById(10003, true)).thenReturn(User.builder().userId(10003).build());
    when(userDao.getLinkedUserById(1001)).thenReturn(getTestLinkedUser());
    when(userDao.updateLinkedUser(any(LinkedUser.class))).thenAnswer(new Answer<LinkedUser>() {
      @Override
      public LinkedUser answer(InvocationOnMock invocation) throws Throwable {
        return invocation.getArgument(0);
      }
    });
    LinkedUser linkedUserToUpdate =  getTestLinkedUser();
    linkedUserToUpdate.setLinkedUserId(10003);
    linkedUserToUpdate.setActive(false);
    LinkedUser updatedLinkedUser = mercuryUserService.updateLinkedUser(loggedInUser, linkedUserToUpdate);
    Assert.assertNotNull(updatedLinkedUser);
    Assert.assertEquals(10003, updatedLinkedUser.getLinkedUserId());
    Assert.assertFalse(updatedLinkedUser.isActive());
    verify(userDao, times(1)).updateLinkedUser(any(LinkedUser.class));
    verify(userDao, times(2)).getUserById(anyInt(), anyBoolean());
    verify(userDao, times(1)).getLinkedUserById(1001);
    verify(userDao, times(1)).getLinkedUser(anyInt(), anyInt());
    verifyNoMoreInteractions(userDao);
  }

  private LinkedUser getTestLinkedUser() {
    return LinkedUser.builder()
            .id(1001)
            .userId(10001)
            .linkedUserId(10002)
            .active(true)
            .createdDate(new Date())
            .lastModifiedDate(new Date())
            .build();
  }

  @Test
  public void shouldMatchPaycargoAttributeCodeValue() {
    User user = User.builder().userId(100).legacyUser(false).legacyUserId(200).build();
    boolean result = mercuryUserService.updatePayCargoLegal(user, true);
    ArgumentCaptor<UserAttribute> userArgumentCaptor = ArgumentCaptor.forClass(UserAttribute.class);
    verify(userDao, times(1)).insertOrUpdateUserAttribute(userArgumentCaptor.capture());
    UserAttribute userAttribute = userArgumentCaptor.getValue();
    Assert.assertEquals(userAttribute.getAttributeTypeCode(), Constants.PAYCARGO_PAYNOW_LEGAL_AGREEMENT_ATTR_CODE);
    Assert.assertEquals(userAttribute.getValue(), "true");
    Assert.assertEquals(true, result);
  }

  @Test
  public void addCookieConsent() {
    Map<CookieConsentAttributeType, Object> consentAttributes = new HashMap<>();
    consentAttributes.put(CookieConsentAttributeType.Cookie_Consent, true);
    consentAttributes.put(CookieConsentAttributeType.Functional_Cookie_Consent, true);
    consentAttributes.put(CookieConsentAttributeType.Performance_Cookie_Consent, true);
    User user = (User) securityContext.getUserPrincipal();
    UserCompany userCompany = UserCompany.builder()
            .id(10002)
            .inttraCompanyId(1000)
            .companyName("Test Company")
            .preferred(true)
            .build();
    when(userDao.getUserById(10001, false)).thenReturn(user);
    when(userDao.getUserCompanies(10001, false)).thenReturn(Collections.singletonList(userCompany));
    when(userDao.getEntitlementModules("1000")).thenReturn(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")));
    when(userDao.getUserRoles(10001)).thenReturn(Arrays.asList(UserRole.builder().role("BOOKING_USER").build()));
    mercuryUserService.upsertCookieConsentAttributes(10001, consentAttributes);
    verify(userDao, times(1)).getUserById(10001, false);
    verify(userDao, times(1)).getUserCompanies(10001, false);
    verify(userDao, times(1)).getEntitlementModules("1000");
    verify(userDao, times(1)).getUserRoles(10001);
    verify(userDao, times(3)).insertOrUpdateUserAttribute(any(UserAttribute.class));
    verifyNoMoreInteractions(userDao);
  }

  @Test(expected = WebApplicationException.class)
  public void addCookieConsentException() {
    Map<CookieConsentAttributeType, Object> consentAttributes = new HashMap<>();
    consentAttributes.put(CookieConsentAttributeType.Cookie_Consent, true);
    consentAttributes.put(CookieConsentAttributeType.Functional_Cookie_Consent, true);
    consentAttributes.put(CookieConsentAttributeType.Performance_Cookie_Consent, true);
    mercuryUserService.upsertCookieConsentAttributes(10002, consentAttributes);
  }

  @Test
  public void getCookieConsent() {
    User user = (User) securityContext.getUserPrincipal();
    when(userDao.getSingleUserAttribute(10001, false, CookieConsentAttributeType.Cookie_Consent.name()))
            .thenReturn(Optional.of(UserAttribute.builder().attributeTypeCode(CookieConsentAttributeType.Cookie_Consent.name())
                    .value(String.valueOf(true)).build()));
    when(userDao.getSingleUserAttribute(10001, false, CookieConsentAttributeType.Functional_Cookie_Consent.name()))
            .thenReturn(Optional.of(UserAttribute.builder().attributeTypeCode(CookieConsentAttributeType.Functional_Cookie_Consent.name())
                    .value(String.valueOf(true)).build()));
    when(userDao.getSingleUserAttribute(10001, false, CookieConsentAttributeType.Performance_Cookie_Consent.name()))
            .thenReturn(Optional.of(UserAttribute.builder().attributeTypeCode(CookieConsentAttributeType.Performance_Cookie_Consent.name())
                    .value(String.valueOf(true)).build()));
    Map<CookieConsentAttributeType, Object> consentAttributes = mercuryUserService.getCookieConsentAttributes(user);
    verify(userDao,times(3)).getSingleUserAttribute(eq(10001), eq(false),anyString());
    Assert.assertNotNull(consentAttributes);
    Assert.assertEquals(3, consentAttributes.size());
    System.out.println(JsonSupport.toJson(consentAttributes));
  }
}
