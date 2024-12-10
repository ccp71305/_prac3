package com.inttra.mercury.users.providers.inttra;

import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.config.OfacCheckType;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.model.UserAttribute;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.config.MailConfig;
import com.inttra.mercury.config.SecurityResources;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.rps.model.Action;
import com.inttra.mercury.rps.model.BusinessKey;
import com.inttra.mercury.rps.model.IntegrationMessageControl;
import com.inttra.mercury.rps.model.PartnerInboundRequest;
import com.inttra.mercury.rps.model.PartnerOut;
import com.inttra.mercury.rps.model.PartnerOutboundResponse;
import com.inttra.mercury.rps.model.RpsStatus;
import com.inttra.mercury.rps.service.RestrictedPartyScreeningService;
import com.inttra.mercury.security.CryptoLib;
import com.inttra.mercury.users.model.CookieConsentAttributeType;
import com.inttra.mercury.users.model.GLVParticipantModule;
import com.inttra.mercury.users.model.UserCompany;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.model.ValidateEmailAddressResponse;
import com.inttra.mercury.users.persistence.InttraUserDao;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserMgmtService;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import com.inttra.mercury.users.service.AccuityValidationService;
import com.inttra.mercury.users.service.PasswordValidationService;
import com.inttra.mercury.utils.email.EmailSender;
import com.inttra.mercury.utils.email.EmailValidator;
import com.inttra.mercury.xlog.service.XlogService;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.WebApplicationException;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;

import java.net.MalformedURLException;
import java.rmi.RemoteException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static com.inttra.mercury.util.CommonConstants.CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE;
import static com.inttra.mercury.util.CommonConstants.COMPANY_USER_ADMIN_ROLE;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class UserServiceTest {


    private UserService userService;
    private EmailValidator emailValidator;
    private UserDao userDao;
    private AuthServiceConfig applicationConfiguration;
    private PTUIUserService ptuiUserService;
    private PTUIUserMgmtService ptuiUserMgmtService;
    private EntitlementsService entitlementsService;
    private RestrictedPartyScreeningService rpsService;
    private AccuityValidationService accuityValidationService;

    private final String emailAddress1 = "testOne@email.com";
    private final String emailAddress2 = "testTwo@email.com";
    private final String emailAddress3 = "testThree@email.com";
    private final int migratedCompany = 834286;
    private final int nonMigratedCompany = 834288;
    static DomainWhiteListService domainWhiteListService;

    @Rule
    public ExpectedException exceptionRule = ExpectedException.none();

    @Before
    public void setUp() throws Exception {

        emailValidator = mock(EmailValidator.class);
        userDao = mock(UserDao.class);
        ptuiUserService = mock(PTUIUserService.class);
        ptuiUserMgmtService = mock(PTUIUserMgmtService.class);
        entitlementsService = mock(EntitlementsService.class);
        rpsService = mock(RestrictedPartyScreeningService.class);
        domainWhiteListService= mock(DomainWhiteListService.class);
        accuityValidationService = mock(AccuityValidationService.class);
        when(emailValidator.validate(emailAddress1)).thenReturn(true);
        when(emailValidator.validate(emailAddress2)).thenReturn(false);
        when(emailValidator.validate(emailAddress3)).thenReturn(true);
        when(userDao.validateLoginName(emailAddress1)).thenReturn(new User());
        when(userDao.getUserById(1000)).thenReturn(User.builder().userId(1000).build());
        when(userDao.getUserCompanies(1000)).thenReturn(Collections.singletonList(UserCompany.builder()
                .inttraCompanyId(80000).networkParticipantId(123).preferred(true).build()));
        when(userDao.validateLoginName(emailAddress3)).thenReturn(null);
        applicationConfiguration = mock(AuthServiceConfig.class);
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources( "uri", "uri", "uri", "uri", "7", "uri", "7", "", ""));
        when(applicationConfiguration.getMailConfig()).thenReturn(MailConfig.builder().senderEmailAddress("testOne@inttra.com").build());
        when(userDao.getGLVParticipant(anyInt())).thenReturn(GLVParticipantModule.builder().active(true).build());
        when(userDao.getEntityIdForLoginName(anyString())).thenReturn("TEST.IDP.COM");
        when(applicationConfiguration.getOfacCheckType()).thenReturn("RPS");
        when(domainWhiteListService.isWhitelistedDomain(any(String.class),any(Integer.class))).thenReturn(true);
        userService = new UserService(applicationConfiguration, userDao,
                entitlementsService, ptuiUserService, ptuiUserMgmtService,
                mock(TokenService.class), accuityValidationService, mock(EmailSender.class),
                emailValidator, mock(PasswordValidationService.class), new CryptoLib(), mock(XlogService.class), mock(InttraUserDao.class), rpsService,domainWhiteListService);
    }
    
    @Test
    public void getRolesForMigratedUser_MigratedBookingRoles() {
        List<String> migratedModules = Collections.singletonList(UserService.BOOKING_MODULE);

        when(userDao.getMigratedModulesForCompany(migratedCompany)).thenReturn(migratedModules);
        
        
        when(userDao.getUserCompanyFunctions(migratedCompany)).thenReturn(Collections.emptyList());
        Set<String> roles = userService.getRolesForMigratedUser(migratedCompany, false);
        
        Assert.assertTrue(roles.contains(UserService.BOOKING_RAC_ROLE));
        
        when(userDao.getMigratedModulesForCompany(nonMigratedCompany)).thenReturn(Collections.emptyList());

        when(userDao.getUserCompanyFunctions(migratedCompany)).thenReturn(Collections.singletonList(UserService.CARRIER_VO_FUNCTION));
        roles = userService.getRolesForMigratedUser(migratedCompany, false);

        Assert.assertTrue(roles.contains(UserService.BOOKING_CPD_ROLE));

        when(userDao.getUserCompanyFunctions(migratedCompany)).thenReturn(Collections.singletonList(UserService.CARRIER_NVO_FUNCTION));
        roles = userService.getRolesForMigratedUser(migratedCompany, false);

        Assert.assertTrue(roles.contains(UserService.BOOKING_CPD_ROLE));
    }

    @Test
    public void validateEmailAddressForRegistration_UserExist() {
        ValidateEmailAddressResponse response = userService.validateEmailAddressForRegistration(emailAddress1);
        Assert.assertNotNull(response);
        Assert.assertTrue(!response.isValid());
    }

    @Test(expected = WebApplicationException.class)
    public void validateEmailAddressForRegistration_InvalidEmail() {
        ValidateEmailAddressResponse response = userService.validateEmailAddressForRegistration(emailAddress2);
    }

    @Test
    public void validateEmailAddressForRegistration() {
        ValidateEmailAddressResponse response = userService.validateEmailAddressForRegistration(emailAddress3);
        Assert.assertNotNull(response);
        Assert.assertTrue(response.isValid());
    }

    @Test
    public void isGLVEnabled() {
        Assert.assertEquals(true, userService.isGLVEnabled(User.builder().companyId(1000).build()));
    }

    @Test
    public void testScope() {
        when(userDao.getUserAttribute(anyInt(), anyBoolean(), anyString()))
                .thenReturn(UserAttribute.builder()
                        .attributeTypeCode(CookieConsentAttributeType.Cookie_Consent.name())
                        .value(Boolean.TRUE.toString())
                        .build());
        String scope = userService.getScope(userService.getUserById(1000));
        Assert.assertTrue(scope.contains(CookieConsentAttributeType.Cookie_Consent.name()));
    }

    @Test
    public void getEntityIdForLoginName() {
        Assert.assertEquals("TEST.IDP.COM", userService.getEntityIdForLoginName("TestLoginName"));
    }

    @Test(expected = WebApplicationException.class)
    public void validateEmptyLoginName() {
        userService.validateUserBeforeAdd(User.builder().loginName(" ").build());
    }

    @Test
    public void getUserById() {
        int userId = 1000;
        User user = userService.getUserById(userId);
        Assert.assertNotNull(user);
        verify(ptuiUserService).getUserDetailsByUserId(userId);
        verify(userDao).getUserById(userId);
        verify(userDao).getUserCompanies(userId);
        verify(entitlementsService).getEntitlements(123);
        verify(userDao).getUserRoles(userId);
        verifyNoMoreInteractions(ptuiUserService, entitlementsService);
        //verify(userDao).getUserAttributes(1000, false);
    }

    @Test
    public void userOfacCheckAccuity_NoHit() throws MalformedURLException, RemoteException {
        User user = User.builder().userId(999).emailAddress("testUser@email.com").firstName("testf").middleName("testm").surName("tests").loginName("testUser@email.com")
                .userStatus("Active")
                .primaryPhone("1234567").mobilePhone("1233421312").build();
        when(applicationConfiguration.getOfacCheckType()).thenReturn(OfacCheckType.ACCUITY.toString());
        when(accuityValidationService.checkOFACHit("testf", "testm", "tests", 999)).thenReturn(Boolean.FALSE);

        UserService testUserService = new UserService(applicationConfiguration, userDao,
                entitlementsService, ptuiUserService, ptuiUserMgmtService,
                mock(TokenService.class), accuityValidationService, mock(EmailSender.class),
                emailValidator, mock(PasswordValidationService.class), new CryptoLib(), mock(XlogService.class), mock(InttraUserDao.class), rpsService,domainWhiteListService);

        boolean ofacStatus =  testUserService.checkOFACHit(user, "123");
        Assert.assertFalse(ofacStatus);

        verify(accuityValidationService, times(1)).checkOFACHit("testf", "testm", "tests", 999);
        verifyNoMoreInteractions(accuityValidationService, rpsService);

    }

    @Test(expected = WebApplicationException.class)
    public void userOfacCheckAccuity_WithHit() throws MalformedURLException, RemoteException {
        User user = User.builder().userId(999).emailAddress("testUser@email.com").firstName("testf").middleName("testm").surName("tests").loginName("testUser@email.com")
                .userStatus("Active")
                .primaryPhone("1234567").mobilePhone("1233421312").build();
        when(applicationConfiguration.getOfacCheckType()).thenReturn(OfacCheckType.ACCUITY.toString());
        when(userDao.getUserById(anyInt())).thenReturn(user);
        when(accuityValidationService.checkOFACHit("testf", "testm", "tests", 999)).thenReturn(Boolean.TRUE);
        UserService testUserService = new UserService(applicationConfiguration, userDao,
                entitlementsService, ptuiUserService, ptuiUserMgmtService,
                mock(TokenService.class), accuityValidationService, mock(EmailSender.class),
                emailValidator, mock(PasswordValidationService.class), new CryptoLib(), mock(XlogService.class), mock(InttraUserDao.class), rpsService,domainWhiteListService);
        testUserService.checkOFACHit(user, "123");
    }


    @Test
    public void userOfacCheckRPS_NoHit() throws MalformedURLException, RemoteException {
        User user = User.builder().userId(999).emailAddress("testUser@email.com").firstName("testf").middleName("testm").surName("tests").loginName("testUser@email.com")
                .userStatus("Active")
                .primaryPhone("1234567").mobilePhone("1233421312").build();
        when(applicationConfiguration.getOfacCheckType()).thenReturn(OfacCheckType.RPS.toString());
        PartnerOutboundResponse response = PartnerOutboundResponse.builder()
                .integrationMessageControl(IntegrationMessageControl.builder().action(Action.PARTIAL_UPDATE).businessKey(BusinessKey.builder().partnerId("999").build()).build())
                .partnerOut(PartnerOut.builder().status(RpsStatus.PASS).build()).build();

        when(rpsService.screenParty(any(PartnerInboundRequest.class))).thenReturn(response);

        boolean ofacStatus =  userService.checkOFACHit(user, "123");
        Assert.assertFalse(ofacStatus);

        verify(rpsService, times(1)).screenParty(any(PartnerInboundRequest.class));
        verifyNoMoreInteractions(accuityValidationService, rpsService);

    }

    @Test(expected = ForbiddenException.class)
    public void updateUserWithSameEmailAddress() {
        User user = User.builder().userId(999).emailAddress("testOne@email.com").firstName("testf").middleName("testm").surName("tests").loginName("testUser@email.com")
                .userStatus("Active")
                .primaryPhone("1234567").mobilePhone("1233421312").build();

        when(userDao.getUserById(999)).thenReturn(user);
        userService.updateUser(user, user);
    }

    @Test(expected = WebApplicationException.class)
    public void userOfacCheckRPS_WithHit() throws MalformedURLException, RemoteException {
        User user = User.builder().userId(999).emailAddress("testUser@email.com").firstName("testf").middleName("testm").surName("tests").loginName("testUser@email.com")
                .userStatus("Active")
                .primaryPhone("1234567").mobilePhone("1233421312").build();
        when(applicationConfiguration.getOfacCheckType()).thenReturn(OfacCheckType.RPS.toString());
        when(userDao.getUserById(anyInt())).thenReturn(user);
        PartnerOutboundResponse response = PartnerOutboundResponse.builder()
                .integrationMessageControl(IntegrationMessageControl.builder().action(Action.PARTIAL_UPDATE).businessKey(BusinessKey.builder().partnerId("999").build()).build())
                .partnerOut(PartnerOut.builder().status(RpsStatus.HOLD).build()).build();

        when(rpsService.screenParty(any(PartnerInboundRequest.class))).thenReturn(response);
        userService.checkOFACHit(user, "123");
    }

    @Test
    public void testActivateSSOUser() {
        User user = User.builder().userId(999).emailAddress("testUser@email.com").firstName("testf").middleName("testm").surName("tests").loginName("testUser@email.com")
                .userStatus("Active")
                .primaryPhone("1234567").mobilePhone("1233421312").build();
        userService.activateSSOUser(user);
        verify(userDao, times(0)).activateUser(999);

        user.setIdpProvider("GOOGLE");
        userService.activateSSOUser(user);
        verify(userDao, times(1)).activateUser(999);
    }


    @Test
    public void testAddUserCompaniesForbiddenException() {
        InttraPrincipal loggedInUser = getTestUser();
        int requestedUserId = Integer.parseInt(loggedInUser.getId());
        when(userDao.getUserRoles(requestedUserId)).thenReturn(Collections.singletonList(UserRole.builder().role(COMPANY_USER_ADMIN_ROLE).build()));
        when(userDao.getUserById(requestedUserId)).thenReturn((User) loggedInUser);
        when(userDao.getUserCompanies(requestedUserId)).thenReturn(Arrays.asList(UserCompany.builder().inttraCompanyId(802441).preferred(true).networkParticipantId(123).build(), UserCompany.builder().inttraCompanyId(802442).preferred(false).networkParticipantId(124).build()));
        when(userDao.getAllRelatedINTTRACompanyIds(anyInt())).thenReturn(Arrays.asList(802441, 802442));
        List<UserCompany> requestedUserCompanies = Arrays.asList(UserCompany.builder().inttraCompanyId(802441).preferred(true).networkParticipantId(123).build(), UserCompany.builder().inttraCompanyId(802443).networkParticipantId(125).build());
        exceptionRule.expect(ForbiddenException.class);
        exceptionRule.expectMessage("User does not have access to link company: 802443");
        userService.addUserCompanies(loggedInUser, requestedUserId, requestedUserCompanies);
    }

    @Test
    public void testAddUserCompaniesRoleAccessException() {
        InttraPrincipal loggedInUser = getTestUser();
        int requestedUserId = Integer.parseInt(loggedInUser.getId());
        when(userDao.getUserRoles(requestedUserId)).thenReturn(Collections.singletonList(UserRole.builder().role(CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE).build()));
        when(userDao.getUserById(requestedUserId)).thenReturn((User) loggedInUser);
        when(userDao.getUserCompanies(requestedUserId)).thenReturn(Arrays.asList(UserCompany.builder().inttraCompanyId(802441).preferred(true).networkParticipantId(123).build(), UserCompany.builder().inttraCompanyId(802442).preferred(false).networkParticipantId(124).build()));
        List<UserCompany> requestedUserCompanies = Arrays.asList(UserCompany.builder().inttraCompanyId(802441).preferred(true).networkParticipantId(123).build(), UserCompany.builder().inttraCompanyId(802443).networkParticipantId(125).build());
        exceptionRule.expect(ForbiddenException.class);
        exceptionRule.expectMessage("Logged user is not allowed to perform this action.");
        userService.addUserCompanies(loggedInUser, requestedUserId, requestedUserCompanies);
    }

    @Test
    public void testAddUserCompaniesBadRequestException() {
        InttraPrincipal loggedInUser = getTestUser();
        int requestedUserId = Integer.parseInt(loggedInUser.getId());
        when(userDao.getUserRoles(requestedUserId)).thenReturn(Collections.singletonList(UserRole.builder().role(COMPANY_USER_ADMIN_ROLE).build()));
        when(userDao.getUserById(requestedUserId)).thenReturn((User) loggedInUser);
        when(userDao.getUserCompanies(requestedUserId)).thenReturn(Arrays.asList(UserCompany.builder().inttraCompanyId(802441).preferred(true).networkParticipantId(123).build(), UserCompany.builder().inttraCompanyId(802442).preferred(false).networkParticipantId(124).build()));
        List<UserCompany> requestedUserCompanies = Arrays.asList(UserCompany.builder().inttraCompanyId(802442).preferred(true).networkParticipantId(123).build(), UserCompany.builder().inttraCompanyId(802441).preferred(false).networkParticipantId(125).build());
        exceptionRule.expect(BadRequestException.class);
        exceptionRule.expectMessage("Primary company Updates are not supported");
        userService.addUserCompanies(loggedInUser, requestedUserId, requestedUserCompanies);
    }

    private InttraPrincipal getTestUser() {
        return (InttraPrincipal) User.builder().userId(new Random().nextInt(100)).networkParticipantId(101).companyId(802441).firstName("Test").roles(Collections.singleton(COMPANY_USER_ADMIN_ROLE)).surName("user").build();
    }
}
