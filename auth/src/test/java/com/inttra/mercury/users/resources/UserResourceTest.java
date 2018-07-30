package com.inttra.mercury.users.resources;

import com.google.inject.AbstractModule;
import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.model.TokenWrapper;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.persistence.TokenDao;
import com.inttra.mercury.auth.persistence.TokenDynamoDao;
import com.inttra.mercury.auth.persistence.mapper.aurora.TokenMapper;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.clients.persistence.mapper.aurora.ClientMapper;
import com.inttra.mercury.security.CryptoLib;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserMgmtService;
import com.inttra.mercury.users.service.AccuityValidationService;
import com.inttra.mercury.users.service.PasswordValidationService;
import com.inttra.mercury.config.*;
import com.inttra.mercury.entitlements.persistence.mapper.aurora.EntitlementsMapper;
import com.inttra.mercury.legalagreement.persistence.LegalAgreementDao;
import com.inttra.mercury.legalagreement.persistence.mapper.aurora.LegalAgreementMapper;
import com.inttra.mercury.users.model.UserLegalAgreement;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapper;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.users.providers.okta.OktaUserService;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora.PTUIUserMapper;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import com.inttra.mercury.utils.email.EmailSender;
import com.inttra.mercury.utils.email.EmailValidator;
import org.junit.*;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.SecurityContext;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;
import static org.mockito.Mockito.when;

public class UserResourceTest {

    public static final String USER_ALREADY_EXISTS_ERROR_MESSAGE = "User Already Exists";
    public static final String MISSING_COMPANY_ID_ERROR_MESSAGE = "Missing Company Id";
    public static final String LOGIN_SHOULD_BE_VALID_EMAIL_ADDRESS_ERROR_MESSAGE = "Login Should be valid Email Address";
    public static final String EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE = "Email Address should be valid";
    public static final String SECONDARY_EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE = "Secondary Email should be valid";
    public static final String USER_CREATION_FAILED_ERROR_MESSAGE = "User Creation Failed";
    public static final String ROLE_CREATION_FAILED_ERROR_MESSAGE = "Role Creation Failed";

    private static UserResource instance;

    private static UserLegalAgreementResource ulaInstance;

    private static UserRolesResource urInstance;

    private static User expectedUserResult;

    private static Set<String> userRoles = new HashSet<>();

    private static List<Integer> userIds;

    private static UserDao userDao;

    private static OktaUserService oktaUserService;

    private static UserService userService;

    private static EmailValidator emailValidator;

    private static TokenService tokenService;

    private static User user;

    private static AuthServiceConfig applicationConfiguration;

    private static OktaConfig oktaConfig;

    private static LegalAgreementDao legalAgreementDao;

    private  static PTUIUserService ptuiUserService;

    private static PasswordValidationService passwordValidator;

    private static SecurityContext securityContext;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            true,
            Arrays.asList(TokenWrapper.class),
            Arrays.asList(UserMapper.class, EntitlementsMapper.class, TokenMapper.class, LegalAgreementMapper.class, PTUIUserMapper.class),
            Arrays.asList(new AbstractModule() {
                @Override
                protected void configure() {
                    bind(TokenDao.class).to(TokenDynamoDao.class);
                }
            }),
            ServiceName.NETWORK_PARTICIPANT, ServiceName.AUTH
    );


    @BeforeClass
    public static void setUp() throws Exception {
        userDao = databaseRule.getInstance(UserDao.class);
        oktaUserService = mock(OktaUserService.class);
        emailValidator = new EmailValidator();
        tokenService = databaseRule.getInstance(TokenService.class);

        when(oktaUserService.getUser("joecoder@dev.org")).thenReturn(User.builder().loginName("joecoder@dev.org").lastLogin(new Date()).userStatus("ACTIVE").build());
        when(oktaUserService.getUser("devtest@inttra.com")).thenReturn(User.builder().loginName("devtest@inttra.com").lastLogin(new Date()).userStatus("ACTIVE").build());

        legalAgreementDao = databaseRule.getInstance(LegalAgreementDao.class);
        ptuiUserService = databaseRule.getInstance(PTUIUserService.class);
        passwordValidator = databaseRule.getInstance(PasswordValidationService.class);

        oktaConfig = new OktaConfig("https://dev-931225-admin.oktapreview.com", "00KLFCs2_d1ru4n8c6oIpj2ZVM8ka9dOY-gN24-IGG", "/api/v1/users/loginName/lifecycle/reset_password?sendEmail=true", "/api/v1/authn/recovery/unlock", "/api/v1/users/loginName/credentials/change_password", "/api/v1/users/loginName", "/api/v1/users/loginName/lifecycle/suspend", "/api/v1/users/loginName/lifecycle/unsuspend", "/api/v1/users/loginName/lifecycle/activate?sendEmail=false");

        applicationConfiguration = mock(AuthServiceConfig.class);
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources( "uri", "uri", "uri", "uri", "uri", "7", "uri", "7", "", "", ""));
        when(applicationConfiguration.getOktaConfig()).thenReturn(oktaConfig);
        when(applicationConfiguration.getMailConfig()).thenReturn(MailConfig.builder().senderEmailAddress("raghul.nandagopal@inttra.com").build());

        EmailSender templateEmailSender = mock(EmailSender.class);

        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().companyId(1000).companyName("Inttra").firstName("Test").surName("User").entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking"))).build());

            PTUIUserMgmtService ptuiUserMgmtService = mock(PTUIUserMgmtService.class);
            when(ptuiUserMgmtService.createUser(any(User.class))).thenReturn(User.builder().legacyUserId(123456).build());

        userService = new UserService(applicationConfiguration, userDao, mock(EntitlementsService.class), mock(PTUIUserService.class), ptuiUserMgmtService, tokenService,
                mock(AccuityValidationService.class), templateEmailSender, emailValidator, passwordValidator, new CryptoLib());

        instance = new UserResource(userDao, userService,
                databaseRule.getInstance(EntitlementsService.class), databaseRule.getInstance(TokenService.class), ptuiUserService);

        ulaInstance = new UserLegalAgreementResource(applicationConfiguration, userDao, legalAgreementDao, ptuiUserService);

        user = User.builder().userId(1).firstName("Joe").surName("Coder").companyId(1000).loginName("joecoder@dev.org")
                .emailAddress("joe.coder@dev.org").primaryPhone("+1 (973) 906 3906").companyName("dev org").lastLogin(new Date()).userStatus("ACTIVE").build();

        userRoles.add("NETWORK_USER");
        userRoles.add("OCEANSCHEDULE_USER");

        user.setRoles(userRoles);

        expectedUserResult = instance.addUser(securityContext, user);
        userIds = Arrays.asList(expectedUserResult.getUserId());

        assertTrue(expectedUserResult.getRoles().size() == 2);
        assertTrue(expectedUserResult.getNetworkParticipantId() == 119);

        when(ptuiUserMgmtService.getUserRoles(expectedUserResult.getUserId(), expectedUserResult.getUserId(), expectedUserResult.getCompanyId())).thenReturn(Arrays.asList(UserRole.builder().role("800150").build(), UserRole.builder().role("3009").build()));

        urInstance = new UserRolesResource(applicationConfiguration, userDao, userService, ptuiUserMgmtService);
    }

    @Test
    public void validateBeforeCreate() throws Exception {
        User user = User.builder().firstName("test").surName("me").secondaryEmailAddress("test")
                .primaryPhone("+1 (973) 906 3906").companyName("dev org").build();
        try {
            instance.addUser(securityContext, user);
        } catch (WebApplicationException wae) {
            assertTrue(400 == wae.getResponse().getStatus());
        }

        user.setLoginName("sdbsd");

        try {
            instance.addUser(securityContext, user);
        } catch (WebApplicationException wae) {
            assertTrue(400 == wae.getResponse().getStatus());
            assertTrue(wae.getMessage().equals(MISSING_COMPANY_ID_ERROR_MESSAGE));
        }

        user.setCompanyId(1000);

        try {
            instance.addUser(securityContext, user);
        } catch (WebApplicationException wae) {
            assertTrue(400 == wae.getResponse().getStatus());
            assertTrue(wae.getMessage().equals(LOGIN_SHOULD_BE_VALID_EMAIL_ADDRESS_ERROR_MESSAGE));
        }

        user.setLoginName("joecoder@dev.org");
        user.setEmailAddress("abc");

        try {
            instance.addUser(securityContext, user);
        } catch (WebApplicationException wae) {
            assertTrue(400 == wae.getResponse().getStatus());
            assertTrue(wae.getMessage().equals(EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE));
        }

        user.setEmailAddress("sa@ba.com");
        user.setSecondaryEmailAddress("bhah");

        try {
            instance.addUser(securityContext, user);
        } catch (WebApplicationException wae) {
            assertTrue(400 == wae.getResponse().getStatus());
            assertTrue(wae.getMessage().equals(SECONDARY_EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE));
        }

        user.setSecondaryEmailAddress("a@b.com");

        try {
            instance.addUser(securityContext, user);
        } catch (WebApplicationException wae) {
            assertTrue(400 == wae.getResponse().getStatus());
            assertTrue(wae.getMessage().equals(USER_ALREADY_EXISTS_ERROR_MESSAGE));
        }

        user.setLoginName("a@b.com");
        user.setRoles(userRoles);
        user.getRoles().add("Wrong Role");

        try {
            instance.addUser(securityContext, user);
        } catch (WebApplicationException wae) {
            assertTrue(400 == wae.getResponse().getStatus());
            assertTrue(wae.getMessage().equals(ROLE_CREATION_FAILED_ERROR_MESSAGE));
        }

    }

    @Test
    public void getUser() throws Exception {
        User user = instance.getUser(expectedUserResult.getUserId());
        assertEquals(expectedUserResult.getLoginName(), user.getLoginName());
    }

    @Test
    public void getUserRoles() throws Exception {
        List<UserRole> userRolesResult = urInstance.getUserRoles(expectedUserResult.getUserId());
        assertEquals(userRoles.size(), userRolesResult.size());
        for (UserRole role : userRolesResult) {
            assertTrue(userRoles.contains(role.getRole()));
        }
    }

    @Test
    public void addUserLegalAgreement() {
        ulaInstance.addUserLegalAgreement(expectedUserResult.getUserId(), UserLegalAgreement.builder().lastLegalAgreementId(1).build());
        UserLegalAgreement userLegalAgreement = ulaInstance.getUserLegalAgreement(expectedUserResult.getUserId());
        Assert.assertTrue(userLegalAgreement.getLastLegalAgreementId() == 1);
//        Assert.assertTrue(userLegalAgreement.getLastLegalAgreementDate().before(new Date()));

        ulaInstance.addUserLegalAgreement(123456, UserLegalAgreement.builder().lastLegalAgreementId(1).build());
        UserLegalAgreement userLegalAgreement1 = ulaInstance.getUserLegalAgreement(123456);
        Assert.assertTrue(userLegalAgreement1.getLastLegalAgreementId() == 1);
//        Assert.assertTrue(userLegalAgreement1.getLastLegalAgreementDate().before(new Date()));
    }

    @Test
    public void validateLatestUserLegalAgreement() {
        ulaInstance.addUserLegalAgreement(expectedUserResult.getUserId(), UserLegalAgreement.builder().lastLegalAgreementId(7).build());
        Assert.assertTrue(ulaInstance.validateLatestUserLegalAgreement(expectedUserResult.getUserId()).getLastLegalAgreementId() == 7);

        ulaInstance.addUserLegalAgreement(expectedUserResult.getUserId(), UserLegalAgreement.builder().lastLegalAgreementId(6).build());
        try {
            ulaInstance.validateLatestUserLegalAgreement(expectedUserResult.getUserId());
            Assert.assertTrue(false);
        } catch (WebApplicationException we) {
            Assert.assertTrue(true);
        }

    }

    @Test
    public void listUsers() {
        System.out.println(instance.listUsersForACompany(1000, null, null, null, null, null, null));
        Assert.assertTrue(instance.listUsersForACompany(1000, null, null, null, null, null, null).size() > 0);
    }

    @Test
    public void listUserRoles() {
        AtomicBoolean inttraResult = new AtomicBoolean(true);
        List<UserRole> inttraRoles = instance.listUserRoles(securityContext, 1000);
        inttraRoles.forEach(userRole -> {
            if (userRole.getType().equals("legacy")) {
                if (!userRole.getCategory().equals("INTTRA")) {
                    inttraResult.set(false);
                }
            }});

        Assert.assertTrue(inttraResult.get());

        AtomicBoolean companyResult = new AtomicBoolean(true);
        List<UserRole> companyRoles = instance.listUserRoles(securityContext, 834286);

        companyRoles.forEach(userRole -> {
            if (userRole.getType().equals("legacy")) {
                if (!userRole.getCategory().equals("CUSTOMER")) {
                    companyResult.set(false);
                }
            }});

        Assert.assertTrue(companyResult.get());

        AtomicBoolean carrierResult = new AtomicBoolean(true);
        List<UserRole> carrierRoles = instance.listUserRoles(securityContext, 800000);

        carrierRoles.forEach(userRole -> {
            if (userRole.getType().equals("legacy")) {
                if (!userRole.getCategory().equals("CARRIER")) {
                    carrierResult.set(false);
                }
            }});

        Assert.assertTrue(carrierResult.get());
    }

    @AfterClass
    public static void after() throws Exception {
        urInstance.deleteUserRoles(expectedUserResult.getUserId());
    }
}