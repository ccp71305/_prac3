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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static com.inttra.mercury.util.CommonConstants.CARRIER_ACCOUNT_APPROVAL_LEGACY_ROLE;
import static com.inttra.mercury.util.CommonConstants.COMPANY_USER_ADMIN_ROLE;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class UserServiceTest {


    private UserService userService;
    private EmailValidator emailValidator;
    private UserDao userDao;
    private InttraUserDao inttraUserDao;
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
        inttraUserDao = mock(InttraUserDao.class);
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
                emailValidator, mock(PasswordValidationService.class), new CryptoLib(), mock(XlogService.class), inttraUserDao, rpsService,domainWhiteListService);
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

    @Test
    public void testUpdateUser_EsContactDetailsPresent_NonLegacyUser() {
        // Arrange
        User userToUpdate = User.builder()
                .firstName("John")
                .surName("Doe")
                .middleName("Michael")
                .emailAddress("john.doe@example.com")
                .primaryPhone("123-456-7890")
                .mobilePhone("098-765-4321")
                .fax("123-456-7891")
                .build();

        User existingUser = User.builder()
                .userId(456)
                .legacyUserId(123)
                .legacyUser(false)
                .companyId(802441)
                .loginName("john.doe@example.com")
                .build();

        when(emailValidator.validate("john.doe@example.com")).thenReturn(true);
        when(domainWhiteListService.isWhitelistedDomain("john.doe@example.com", 802441)).thenReturn(true);
        when(inttraUserDao.getESContactDetails(123)).thenReturn(1);
        when(userDao.updateUser(any(User.class))).thenReturn(userToUpdate);

        // Act
        User result = userService.updateUser(userToUpdate, existingUser);

        // Assert
        verify(inttraUserDao, times(1)).getESContactDetails(123);
        verify(inttraUserDao, times(1)).updateESContact(any(), eq(1));
        verify(userDao, times(1)).updateUser(any(User.class));
        verify(ptuiUserService, times(0)).updateUser(any(User.class));
        Assert.assertEquals(userToUpdate, result);
    }

    @Test
    public void testUpdateUser_EsContactDetailsNotPresent_NonLegacyUser() {
        // Arrange
        User userToUpdate = User.builder()
                .firstName("Jane")
                .surName("Smith")
                .emailAddress("jane.smith@example.com")
                .build();

        User existingUser = User.builder()
                .userId(789)
                .legacyUserId(456)
                .legacyUser(false)
                .companyId(802442)
                .loginName("jane.smith@example.com")
                .build();

        when(emailValidator.validate("jane.smith@example.com")).thenReturn(true);
        when(domainWhiteListService.isWhitelistedDomain("jane.smith@example.com", 802442)).thenReturn(true);
        when(inttraUserDao.getESContactDetails(456)).thenReturn(0);
        when(userDao.updateUser(any(User.class))).thenReturn(userToUpdate);

        // Act
        User result = userService.updateUser(userToUpdate, existingUser);

        // Assert
        verify(inttraUserDao, times(1)).getESContactDetails(456);
        verify(inttraUserDao, times(0)).updateESContact(any(), anyInt());
        verify(userDao, times(1)).updateUser(any(User.class));
        verify(ptuiUserService, times(0)).updateUser(any(User.class));
        Assert.assertEquals(userToUpdate, result);
    }

    @Test
    public void testUpdateUser_EsContactDetailsPresent_LegacyUser() {
        // Arrange
        User userToUpdate = User.builder()
                .firstName("Bob")
                .surName("Johnson")
                .emailAddress("bob.johnson@example.com")
                .primaryPhone("555-0123")
                .build();

        User existingUser = User.builder()
                .userId(101)
                .legacyUserId(202)
                .legacyUser(true)
                .companyId(802443)
                .loginName("bob.johnson@example.com")
                .build();

        when(emailValidator.validate("bob.johnson@example.com")).thenReturn(true);
        when(domainWhiteListService.isWhitelistedDomain("bob.johnson@example.com", 802443)).thenReturn(true);
        when(inttraUserDao.getESContactDetails(202)).thenReturn(2);
        when(ptuiUserService.updateUser(any(User.class))).thenReturn(userToUpdate);

        // Act
        User result = userService.updateUser(userToUpdate, existingUser);

        // Assert
        verify(inttraUserDao, times(1)).getESContactDetails(202);
        verify(inttraUserDao, times(1)).updateESContact(any(), eq(2));
        verify(userDao, times(0)).updateUser(any(User.class));
        verify(ptuiUserService, times(1)).updateUser(any(User.class));
        Assert.assertEquals(userToUpdate, result);
    }

    @Test
    public void testUpdateUser_EsContactDetailsNotPresent_LegacyUser() {
        // Arrange
        User userToUpdate = User.builder()
                .firstName("Alice")
                .surName("Wilson")
                .emailAddress("alice.wilson@example.com")
                .build();

        User existingUser = User.builder()
                .userId(303)
                .legacyUserId(404)
                .legacyUser(true)
                .companyId(802444)
                .loginName("alice.wilson@example.com")
                .build();

        when(emailValidator.validate("alice.wilson@example.com")).thenReturn(true);
        when(domainWhiteListService.isWhitelistedDomain("alice.wilson@example.com", 802444)).thenReturn(true);
        when(inttraUserDao.getESContactDetails(404)).thenReturn(0);
        when(ptuiUserService.updateUser(any(User.class))).thenReturn(userToUpdate);

        // Act
        User result = userService.updateUser(userToUpdate, existingUser);

        // Assert
        verify(inttraUserDao, times(1)).getESContactDetails(404);
        verify(inttraUserDao, times(0)).updateESContact(any(), anyInt());
        verify(userDao, times(0)).updateUser(any(User.class));
        verify(ptuiUserService, times(1)).updateUser(any(User.class));
        Assert.assertEquals(userToUpdate, result);
    }

    @Test(expected = WebApplicationException.class)
    public void testUpdateUser_InvalidEmail() {
        // Arrange
        User userToUpdate = User.builder()
                .firstName("John")
                .surName("Doe")
                .emailAddress("invalid-email")
                .build();

        User existingUser = User.builder()
                .userId(456)
                .legacyUserId(123)
                .legacyUser(false)
                .companyId(802441)
                .loginName("valid@example.com")
                .build();

        when(emailValidator.validate("invalid-email")).thenReturn(false);

        // Act - This should throw WebApplicationException
        userService.updateUser(userToUpdate, existingUser);
    }

    @Test(expected = WebApplicationException.class)
    public void testUpdateUser_NonWhitelistedDomain() {
        // Arrange
        User userToUpdate = User.builder()
                .firstName("John")
                .surName("Doe")
                .emailAddress("john@blacklisted.com")
                .build();

        User existingUser = User.builder()
                .userId(456)
                .legacyUserId(123)
                .legacyUser(false)
                .companyId(802441)
                .loginName("john@valid.com")
                .build();

        when(emailValidator.validate("john@blacklisted.com")).thenReturn(true);
        when(domainWhiteListService.isWhitelistedDomain("john@blacklisted.com", 802441)).thenReturn(false);

        // Act - This should throw WebApplicationException
        userService.updateUser(userToUpdate, existingUser);
    }

    @Test(expected = WebApplicationException.class)
    public void testUpdateUser_MissingFirstName() {
        // Arrange
        User userToUpdate = User.builder()
                .surName("Doe")
                .build();

        User existingUser = User.builder()
                .userId(456)
                .legacyUserId(123)
                .legacyUser(false)
                .companyId(802441)
                .loginName("john@valid.com")
                .build();

        // Act - This should throw WebApplicationException due to missing first name
        userService.updateUser(userToUpdate, existingUser);
    }

    @Test(expected = WebApplicationException.class)
    public void testUpdateUser_MissingSurName() {
        // Arrange
        User userToUpdate = User.builder()
                .firstName("John")
                .build();

        User existingUser = User.builder()
                .userId(456)
                .legacyUserId(123)
                .legacyUser(false)
                .companyId(802441)
                .loginName("john@valid.com")
                .build();

        // Act - This should throw WebApplicationException due to missing surname
        userService.updateUser(userToUpdate, existingUser);
    }

    @Test
    public void testUpdateUser_VerifyESContactBuildingWithAllFields() {
        // Arrange - User with all possible fields to test buildESContactForUserUpdate
        User userToUpdate = User.builder()
                .firstName("John")
                .surName("Doe")
                .middleName("Michael")
                .primaryPhone("123-456-7890")
                .mobilePhone("098-765-4321")
                .fax("123-456-7891")
                .build();

        User existingUser = User.builder()
                .userId(456)
                .legacyUserId(123)
                .legacyUser(false)
                .companyId(802441)
                .loginName("john.doe@example.com")
                .build();

        when(inttraUserDao.getESContactDetails(123)).thenReturn(5);
        when(userDao.updateUser(any(User.class))).thenReturn(userToUpdate);

        // Act
        userService.updateUser(userToUpdate, existingUser);

        // Assert
        verify(inttraUserDao, times(1)).getESContactDetails(123);
        verify(inttraUserDao, times(1)).updateESContact(any(), eq(5));
        verify(userDao, times(1)).updateUser(any(User.class));

        // Verify that userId and legacyUserId are set from existingUser
        Assert.assertEquals((Integer) 456, userToUpdate.getUserId());
        Assert.assertEquals((Integer) 123, userToUpdate.getLegacyUserId());
    }

    @Test
    public void testUpdateUser_VerifyESContactBuildingWithMinimalFields() {
        // Arrange - User with minimal fields (firstName and surName only)
        User userToUpdate = User.builder()
                .firstName("Jane")
                .surName("Smith")
                .build();

        User existingUser = User.builder()
                .userId(789)
                .legacyUserId(456)
                .legacyUser(true)
                .companyId(802442)
                .loginName("jane.smith@example.com")
                .build();

        when(inttraUserDao.getESContactDetails(456)).thenReturn(3);
        when(ptuiUserService.updateUser(any(User.class))).thenReturn(userToUpdate);

        // Act
        userService.updateUser(userToUpdate, existingUser);

        // Assert
        verify(inttraUserDao, times(1)).getESContactDetails(456);
        verify(inttraUserDao, times(1)).updateESContact(any(), eq(3));
        verify(ptuiUserService, times(1)).updateUser(any(User.class));

        // Verify that userId and legacyUserId are set from existingUser
        Assert.assertEquals((Integer) 789, userToUpdate.getUserId());
        Assert.assertEquals((Integer) 456, userToUpdate.getLegacyUserId());
    }

    private InttraPrincipal getTestUser() {
        return (InttraPrincipal) User.builder().userId(new Random().nextInt(100)).networkParticipantId(101).companyId(802441).firstName("Test").roles(Collections.singleton(COMPANY_USER_ADMIN_ROLE)).surName("user").build();
    }

    // Additional coverage tests for uncovered methods

    @Test
    public void testGetResetTokenTTLSeconds() {
        int result = userService.getResetTokenTTLSeconds();
        Assert.assertEquals(604800, result); // 7 days in seconds
    }

    @Test
    public void testVerifyUserCompany_InttraUser() {
        InttraPrincipal loggedInUser = User.builder().companyId(1000).build(); // INTTRA company
        User user = User.builder().companyId(500).build();
        
        // Should not throw exception for INTTRA user
        userService.verifyUserCompany(loggedInUser, user);
    }

    @Test
    public void testVerifyUserCompany_SameCompany() {
        InttraPrincipal loggedInUser = User.builder().companyId(100).build();
        User user = User.builder().companyId(100).build();
        
        // Should not throw exception for same company
        userService.verifyUserCompany(loggedInUser, user);
    }

    @Test(expected = WebApplicationException.class)
    public void testVerifyUserCompany_DifferentCompany() {
        InttraPrincipal loggedInUser = User.builder().companyId(100).build();
        User user = User.builder().companyId(200).build();
        
        userService.verifyUserCompany(loggedInUser, user);
    }

    @Test
    public void testSendChangePwdConfEmail() {
        User user = User.builder()
                .firstName("John")
                .surName("Doe")
                .loginName("john@example.com")
                .emailAddress("john@example.com")
                .preferredLanguage("en")
                .build();
        
        userService.sendChangePwdConfEmail(user);
        // Just verify no exception is thrown
    }

    @Test
    public void testSendMigrationConfirmationEmail() {
        User user = User.builder()
                .firstName("Jane")
                .surName("Smith")
                .loginName("jane@example.com")
                .emailAddress("jane@example.com")
                .preferredLanguage("en")
                .build();
        
        userService.sendMigrationConfirmationEmail(user);
        // Just verify no exception is thrown
    }

    @Test
    public void testGetConsolidatedRoleObjects() {
        User user = User.builder()
                .userId(100)
                .legacyUserId(200)
                .build();
        
        List<UserRole> inttraRoles = new ArrayList<>(Arrays.asList(UserRole.builder().role("ROLE1").build()));
        List<UserRole> legacyRoles = Arrays.asList(UserRole.builder().role("LEGACY_ROLE").build());
        
        when(userDao.getUserRoles(100)).thenReturn(inttraRoles);
        when(ptuiUserService.getUserRoles(200)).thenReturn(legacyRoles);
        
        List<UserRole> result = userService.getConsolidatedRoleObjects(user);
        
        Assert.assertNotNull(result);
        Assert.assertEquals(2, result.size());
    }

    @Test
    public void testGetLegacyRoleObjects() {
        User user = User.builder()
                .userId(100)
                .legacyUserId(200)
                .build();
        
        List<UserRole> legacyRoles = Arrays.asList(UserRole.builder().role("LEGACY_ROLE").build());
        when(ptuiUserService.getUserRoles(200)).thenReturn(legacyRoles);
        
        List<UserRole> result = userService.getLegacyRoleObjects(user);
        
        Assert.assertEquals(1, result.size());
    }

    @Test
    public void testGetUserCompanyFunctions() {
        List<String> functions = Arrays.asList("BOOKING", "SHIPPING");
        when(userDao.getUserCompanyFunctions(100)).thenReturn(functions);
        
        List<String> result = userService.getUserCompanyFunctions(100);
        
        Assert.assertEquals(2, result.size());
    }

    @Test
    public void testGetUserCompanyFunctions_InttraCompany() {
        List<String> functions = new ArrayList<>(Arrays.asList("BOOKING"));
        when(userDao.getUserCompanyFunctions(1000)).thenReturn(functions);
        
        List<String> result = userService.getUserCompanyFunctions(1000);
        
        Assert.assertTrue(result.contains("INTTRA"));
        Assert.assertEquals(2, result.size());
    }

    @Test
    public void testGetCompany() {
        UserCompany company = UserCompany.builder().inttraCompanyId(100).build();
        when(userDao.getCompany(100)).thenReturn(company);
        
        UserCompany result = userService.getCompany(100);
        
        Assert.assertNotNull(result);
        Assert.assertEquals((Integer) 100, result.getInttraCompanyId());
    }

    @Test
    public void testDeleteUser() {
        userService.deleteUser(100);
        verify(userDao, times(1)).deleteUser(100);
    }

    @Test
    public void testGetUserCompaniesForUser() {
        List<UserCompany> companies = Arrays.asList(
                UserCompany.builder().inttraCompanyId(100).build(),
                UserCompany.builder().inttraCompanyId(200).build()
        );
        when(userDao.getUserCompanies(100)).thenReturn(companies);
        
        List<UserCompany> result = userService.getUserCompanies(100);
        
        Assert.assertEquals(2, result.size());
    }

    @Test
    public void testGetAllRelatedINTTRACompanyIds() {
        List<Integer> companyIds = Arrays.asList(100, 200, 300);
        when(userDao.getAllRelatedINTTRACompanyIds(50)).thenReturn(companyIds);
        
        List<Integer> result = userService.getAllRelatedINTTRACompanyIds(50);
        
        Assert.assertEquals(3, result.size());
    }

    @Test
    public void testAddUserCompany() {
        userService.addUserCompany(100, 200);
        verify(userDao, times(1)).addUserCompany(any(UserCompany.class));
    }

    @Test
    public void testSoftDeleteUser() {
        userService.softDeleteUser(100, "admin@example.com");
        verify(userDao, times(1)).softDeleteUser(100, "admin@example.com");
    }

    @Test
    public void testIsGLVEnabled_True() {
        User user = User.builder().companyId(100).build();
        GLVParticipantModule glvModule = GLVParticipantModule.builder().active(true).build();
        when(userDao.getGLVParticipant(100)).thenReturn(glvModule);
        
        boolean result = userService.isGLVEnabled(user);
        
        Assert.assertTrue(result);
    }

    @Test
    public void testIsGLVEnabled_False() {
        User user = User.builder().companyId(100).build();
        GLVParticipantModule glvModule = GLVParticipantModule.builder().active(false).build();
        when(userDao.getGLVParticipant(100)).thenReturn(glvModule);
        
        boolean result = userService.isGLVEnabled(user);
        
        Assert.assertFalse(result);
    }

    @Test
    public void testIsGLVEnabledForCompanyId_True() {
        GLVParticipantModule glvModule = GLVParticipantModule.builder().active(true).build();
        when(userDao.getGLVParticipant(100)).thenReturn(glvModule);
        
        boolean result = userService.isGLVEnabledForCompanyId(100);
        
        Assert.assertTrue(result);
    }

    @Test
    public void testIsGLVEnabledForCompanyId_False() {
        GLVParticipantModule glvModule = GLVParticipantModule.builder().active(false).build();
        when(userDao.getGLVParticipant(100)).thenReturn(glvModule);
        
        boolean result = userService.isGLVEnabledForCompanyId(100);
        
        Assert.assertFalse(result);
    }

    @Test
    public void testGetEntityIdForLoginName() {
        when(userDao.getEntityIdForLoginName("test@example.com")).thenReturn("ENTITY123");
        
        String result = userService.getEntityIdForLoginName("test@example.com");
        
        Assert.assertEquals("ENTITY123", result);
    }

    @Test
    public void testGetScope_WithGLVEnabled() {
        User user = User.builder()
                .userId(100)
                .companyId(200)
                .roles(Collections.singleton("ROLE1"))
                .entitlements(Collections.singleton("ENT1"))
                .build();
        
        GLVParticipantModule glvModule = GLVParticipantModule.builder().active(true).build();
        when(userDao.getGLVParticipant(200)).thenReturn(glvModule);
        when(userDao.getUserAttribute(anyInt(), anyBoolean(), anyString())).thenReturn(null);
        
        String scope = userService.getScope(user);
        
        Assert.assertNotNull(scope);
        Assert.assertTrue(scope.contains("GLV"));
    }

    @Test
    public void testGetScope_WithoutGLVEnabled() {
        User user = User.builder()
                .userId(100)
                .companyId(200)
                .roles(Collections.singleton("ROLE1"))
                .entitlements(Collections.singleton("ENT1"))
                .build();
        
        GLVParticipantModule glvModule = GLVParticipantModule.builder().active(false).build();
        when(userDao.getGLVParticipant(200)).thenReturn(glvModule);
        when(userDao.getUserAttribute(anyInt(), anyBoolean(), anyString())).thenReturn(null);
        
        String scope = userService.getScope(user);
        
        Assert.assertNotNull(scope);
        Assert.assertFalse(scope.contains("GLV"));
    }

    @Test(expected = WebApplicationException.class)
    public void testGetUserByLogin_NullLoginName() {
        userService.getUserByLogin(null);
    }

    @Test(expected = WebApplicationException.class)
    public void testGetUserByLogin_EmptyLoginName() {
        userService.getUserByLogin("");
    }

    @Test(expected = WebApplicationException.class)
    public void testGetUserByLogin_NotFound() {
        when(ptuiUserService.getUserDetailsByLogin("notfound")).thenReturn(null);
        when(userDao.getUserbyLogin("notfound")).thenReturn(null);
        
        userService.getUserByLogin("notfound");
    }

    @Test(expected = WebApplicationException.class)
    public void testGetUserById_NotFound() {
        when(ptuiUserService.getUserDetailsByUserId(999)).thenReturn(null);
        when(userDao.getUserById(999)).thenReturn(null);
        
        userService.getUserById(999);
    }

    @Test(expected = WebApplicationException.class)
    public void testGetSSOUserByLogin_NullLoginName() {
        userService.getSSOUserByLogin(null, "OKTA");
    }

    @Test(expected = WebApplicationException.class)
    public void testGetSSOUserByLogin_NullProvider() {
        userService.getSSOUserByLogin("ssouser", null);
    }

    @Test(expected = WebApplicationException.class)
    public void testGetSSOUserByLogin_NotFound() {
        when(userDao.getUserbyLogin("notfound", "OKTA")).thenReturn(null);
        
        userService.getSSOUserByLogin("notfound", "OKTA");
    }

    @Test
    public void testCheckLoginExists_True() {
        when(userDao.validateLoginName("existinguser")).thenReturn(mock(User.class));
        
        boolean result = userService.checkLoginExists("existinguser");
        
        Assert.assertTrue(result);
    }

    @Test
    public void testCheckLoginExists_False() {
        when(userDao.validateLoginName("newuser")).thenReturn(null);
        
        boolean result = userService.checkLoginExists("newuser");
        
        Assert.assertFalse(result);
    }

    @Test(expected = WebApplicationException.class)
    public void testCheckLoginExists_NullLoginName() {
        userService.checkLoginExists(null);
    }

    @Test
    public void testSuspendUser_Success() {
        User user = User.builder()
                .userId(100)
                .userStatus("ACTIVE")
                .build();
        
        when(userDao.getUserById(100)).thenReturn(user);
        
        userService.suspendUser(100);
        
        verify(userDao).suspendUser(100);
    }

    @Test(expected = WebApplicationException.class)
    public void testSuspendUser_AlreadySuspended() {
        User user = User.builder()
                .userId(100)
                .userStatus("SUSPENDED")
                .build();
        
        when(userDao.getUserById(100)).thenReturn(user);
        
        userService.suspendUser(100);
    }

    @Test
    public void testUnsuspendUser_Success() {
        User user = User.builder()
                .userId(100)
                .userStatus("SUSPENDED")
                .build();
        
        when(userDao.getUserById(100)).thenReturn(user);
        
        userService.unsuspendUser(100);
        
        verify(userDao).unsuspendUser(100);
    }

    @Test(expected = WebApplicationException.class)
    public void testUnsuspendUser_AlreadyActive() {
        User user = User.builder()
                .userId(100)
                .userStatus("ACTIVE")
                .build();
        
        when(userDao.getUserById(100)).thenReturn(user);
        
        userService.unsuspendUser(100);
    }

    @Test
    public void testUnlockUser() {
        userService.unlockUser("lockeduser");
        
        verify(userDao).unlockUser("lockeduser");
    }

    @Test
    public void testSetLastLogin() {
        userService.setLastLogin(100);
        
        verify(userDao).updateLastLoginDate(100);
    }

    @Test
    public void testValidateCompanyForUser_Valid() {
        UserCompany company = UserCompany.builder()
                .inttraCompanyId(200)
                .userId(100)
                .build();
        
        when(userDao.getUserCompanies(100)).thenReturn(Arrays.asList(company));
        
        boolean result = userService.validateCompanyForUser(100, 200);
        
        Assert.assertTrue(result);
    }

    @Test
    public void testValidateCompanyForUser_Invalid() {
        UserCompany company = UserCompany.builder()
                .inttraCompanyId(200)
                .userId(100)
                .build();
        
        when(userDao.getUserCompanies(100)).thenReturn(Arrays.asList(company));
        
        boolean result = userService.validateCompanyForUser(100, 300);
        
        Assert.assertFalse(result);
    }

    @Test
    public void testActivateSSOUser_ValidSSOUser() {
        User user = User.builder()
                .userId(100)
                .idpProvider("OKTA")
                .build();
        
        userService.activateSSOUser(user);
        
        verify(userDao).activateUser(100);
    }

    @Test
    public void testActivateSSOUser_InttraProvider() {
        User user = User.builder()
                .userId(100)
                .idpProvider("INTTRA")
                .build();
        
        userService.activateSSOUser(user);
        
        verify(userDao, never()).activateUser(anyInt());
    }

    @Test
    public void testActivateSSOUser_NullUser() {
        userService.activateSSOUser(null);
        
        verify(userDao, never()).activateUser(anyInt());
    }

    @Test
    public void testActivateSSOUser_NullProvider() {
        User user = User.builder()
                .userId(100)
                .build();
        
        userService.activateSSOUser(user);
        
        verify(userDao, never()).activateUser(anyInt());
    }

    @Test
    public void testGetCompany1() {
        UserCompany company = UserCompany.builder()
                .inttraCompanyId(200)
                .build();
        
        when(userDao.getCompany(200)).thenReturn(company);
        
        UserCompany result = userService.getCompany(200);
        
        Assert.assertNotNull(result);
        Assert.assertEquals(200, result.getInttraCompanyId().intValue());
    }

    @Test
    public void testDeleteUser1() {
        userService.deleteUser(100);
        
        verify(userDao).deleteUser(100);
    }

    @Test
    public void testGetUserCompanies() {
        UserCompany company = UserCompany.builder()
                .inttraCompanyId(200)
                .userId(100)
                .build();
        
        when(userDao.getUserCompanies(100)).thenReturn(Arrays.asList(company));
        
        List<UserCompany> result = userService.getUserCompanies(100);
        
        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        Assert.assertEquals(200, result.get(0).getInttraCompanyId().intValue());
    }

    @Test
    public void testIsUserSuperAdmin_True() {
        User user = User.builder()
                .userId(100)
                .roles(new HashSet<>(Arrays.asList("SUPER_ADMIN")))
                .build();
        
        boolean result = userService.isUserSuperAdmin(user);
        
        Assert.assertTrue(result);
    }

    @Test
    public void testIsUserSuperAdmin_False() {
        User user = User.builder()
                .userId(100)
                .roles(new HashSet<>(Arrays.asList("USER")))
                .build();
        
        boolean result = userService.isUserSuperAdmin(user);
        
        Assert.assertFalse(result);
    }

    @Test
    public void testIsGLVEnabled_True1() {
        User user = User.builder()
                .userId(100)
                .companyId(200)
                .build();
        
        GLVParticipantModule glvModule = GLVParticipantModule.builder().active(true).build();
        when(userDao.getGLVParticipant(200)).thenReturn(glvModule);
        
        boolean result = userService.isGLVEnabled(user);
        
        Assert.assertTrue(result);
    }

    @Test
    public void testIsGLVEnabled_False1() {
        User user = User.builder()
                .userId(100)
                .companyId(200)
                .build();
        
        GLVParticipantModule glvModule = GLVParticipantModule.builder().active(false).build();
        when(userDao.getGLVParticipant(200)).thenReturn(glvModule);
        
        boolean result = userService.isGLVEnabled(user);
        
        Assert.assertFalse(result);
    }

    @Test
    public void testIsGLVEnabled_NullModule() {
        User user = User.builder()
                .userId(100)
                .companyId(200)
                .build();
        
        when(userDao.getGLVParticipant(200)).thenReturn(null);
        
        boolean result = userService.isGLVEnabled(user);
        
        Assert.assertFalse(result);
    }

    @Test
    public void testGetEntityIdForLoginName1() {
        when(userDao.getEntityIdForLoginName("test@example.com")).thenReturn("entity123");
        
        String result = userService.getEntityIdForLoginName("test@example.com");
        
        Assert.assertEquals("entity123", result);
    }
}
