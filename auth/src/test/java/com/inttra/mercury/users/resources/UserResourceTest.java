package com.inttra.mercury.users.resources;

import com.amazonaws.services.simpleemail.AmazonSimpleEmailService;
import com.amazonaws.services.simpleemail.AmazonSimpleEmailServiceClient;
import com.inttra.mercury.auth.model.AuthRequest;
import com.inttra.mercury.auth.model.PasswordValidation;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.persistence.mapper.aurora.TokenMapper;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.users.service.PasswordValidationService;
import com.inttra.mercury.config.*;
import com.inttra.mercury.email.service.EmailTemplatesLoader;
import com.inttra.mercury.email.service.HandlebarsTemplateEmailSender;
import com.inttra.mercury.email.service.SimpleEmailSender;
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

    private static User expectedUserResult;

    private static Set<String> userRoles = new HashSet<>();

    private static List<Integer> userIds;

    private static UserDao userDao;

    private static OktaUserService oktaUserService;

    private static UserService userService;

    private static EmailValidator emailValidator;

    private static TokenService tokenService;

    private static User user;

    private static ApplicationConfiguration applicationConfiguration;

    private static OktaConfig oktaConfig;

    private static LegalAgreementDao legalAgreementDao;

    private  static PTUIUserService ptuiUserService;

    private static PasswordValidationService passwordValidator;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(UserMapper.class, EntitlementsMapper.class, TokenMapper.class, LegalAgreementMapper.class, PTUIUserMapper.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT, ServiceName.AUTH
    );

    @BeforeClass
    public static void setUp() throws Exception {
        userDao = databaseRule.getInstance(UserDao.class);
        oktaUserService = mock(OktaUserService.class);

        userService = new UserService(userDao, mock(EntitlementsService.class), oktaUserService);
        when(oktaUserService.getUser("joecoder@dev.org")).thenReturn(User.builder().loginName("joecoder@dev.org").lastLogin(new Date()).userStatus("ACTIVE").build());
        when(oktaUserService.getUser("devtest@inttra.com")).thenReturn(User.builder().loginName("devtest@inttra.com").lastLogin(new Date()).userStatus("ACTIVE").build());

        emailValidator = new EmailValidator();
        legalAgreementDao = databaseRule.getInstance(LegalAgreementDao.class);
        ptuiUserService = databaseRule.getInstance(PTUIUserService.class);
        passwordValidator = databaseRule.getInstance(PasswordValidationService.class);

        oktaConfig = new OktaConfig("https://dev-931225-admin.oktapreview.com", "00KLFCs2_d1ru4n8c6oIpj2ZVM8ka9dOY-gN24-IGG", "/api/v1/users/loginName/lifecycle/reset_password?sendEmail=true", "/api/v1/authn/recovery/unlock", "/api/v1/users/loginName/credentials/change_password", "/api/v1/users/loginName", "/api/v1/users/loginName/lifecycle/suspend", "/api/v1/users/loginName/lifecycle/unsuspend", "/api/v1/users/loginName/lifecycle/activate?sendEmail=false");

        applicationConfiguration = mock(ApplicationConfiguration.class);
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources( "uri", "uri", "uri", "uri", "uri", "7", "", ""));
        when(applicationConfiguration.getOktaConfig()).thenReturn(oktaConfig);
        when(applicationConfiguration.getMailConfig()).thenReturn(MailConfig.builder().senderEmailAddress("raghul.nandagopal@inttra.com").build());

        AmazonSimpleEmailService amazonSimpleEmailService = AmazonSimpleEmailServiceClient.builder()
                .build();
        SimpleEmailSender simpleEmailSender = new SimpleEmailSender(amazonSimpleEmailService);
        EmailTemplatesLoader emailTemplatesLoader = new EmailTemplatesLoader();
        EmailSender templateEmailSender = new EmailSender(new HandlebarsTemplateEmailSender(simpleEmailSender, emailTemplatesLoader));

        templateEmailSender = mock(EmailSender.class);

        instance = new UserResource(applicationConfiguration, userDao, emailValidator, oktaUserService, userService,
                databaseRule.getInstance(EntitlementsService.class), databaseRule.getInstance(TokenService.class),
                templateEmailSender, legalAgreementDao, ptuiUserService, passwordValidator);

        user = User.builder().userId(1).firstName("Joe").surName("Coder").companyId(1000).loginName("joecoder@dev.org")
                .emailAddress("joe.coder@dev.org").primaryPhone("+1 (973) 906 3906").companyName("dev org").lastLogin(new Date()).userStatus("ACTIVE").build();

        userRoles.add("NETWORK_USER");
        userRoles.add("OCEANSCHEDULE_USER");

        user.setRoles(userRoles);

        expectedUserResult = instance.addUser(user);
        userIds = Arrays.asList(expectedUserResult.getUserId());

        assertTrue(expectedUserResult.getRoles().size() == 2);
        assertTrue(expectedUserResult.getNetworkParticipantId() == 119);
    }

    @Test
    public void validateBeforeCreate() throws Exception {
        User user = User.builder().firstName("test").surName("me").secondaryEmailAddress("test")
                .primaryPhone("+1 (973) 906 3906").companyName("dev org").build();
        try {
            instance.addUser(user);
        } catch (WebApplicationException wae) {
            assertTrue(400 == wae.getResponse().getStatus());
        }

        user.setLoginName("sdbsd");

        try {
            instance.addUser(user);
        } catch (WebApplicationException wae) {
            assertTrue(400 == wae.getResponse().getStatus());
            assertTrue(wae.getMessage().equals(MISSING_COMPANY_ID_ERROR_MESSAGE));
        }

        user.setCompanyId(1000);

        try {
            instance.addUser(user);
        } catch (WebApplicationException wae) {
            assertTrue(400 == wae.getResponse().getStatus());
            assertTrue(wae.getMessage().equals(LOGIN_SHOULD_BE_VALID_EMAIL_ADDRESS_ERROR_MESSAGE));
        }

        user.setLoginName("joecoder@dev.org");
        user.setEmailAddress("abc");

        try {
            instance.addUser(user);
        } catch (WebApplicationException wae) {
            assertTrue(400 == wae.getResponse().getStatus());
            assertTrue(wae.getMessage().equals(EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE));
        }

        user.setEmailAddress("sa@ba.com");
        user.setSecondaryEmailAddress("bhah");

        try {
            instance.addUser(user);
        } catch (WebApplicationException wae) {
            assertTrue(400 == wae.getResponse().getStatus());
            assertTrue(wae.getMessage().equals(SECONDARY_EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE));
        }

        user.setSecondaryEmailAddress("a@b.com");

        try {
            instance.addUser(user);
        } catch (WebApplicationException wae) {
            assertTrue(400 == wae.getResponse().getStatus());
            assertTrue(wae.getMessage().equals(USER_ALREADY_EXISTS_ERROR_MESSAGE));
        }

        user.setLoginName("a@b.com");
        user.setRoles(userRoles);
        user.getRoles().add("Wrong Role");

        try {
            instance.addUser(user);
        } catch (WebApplicationException wae) {
            assertTrue(400 == wae.getResponse().getStatus());
            assertTrue(wae.getMessage().equals(ROLE_CREATION_FAILED_ERROR_MESSAGE));
        }

    }

    @Test
    public void getUser() throws Exception {
        User user = instance.getUser(expectedUserResult.getLoginName());
        assertEquals(expectedUserResult.getLoginName(), user.getLoginName());
    }

    @Test
    public void getUserRoles() throws Exception {
        List<UserRole> userRolesResult = instance.getUserRoles(expectedUserResult.getUserId(), Integer.valueOf(1000));
        assertEquals(userRoles.size(), userRolesResult.size());
        for (UserRole role : userRolesResult) {
            assertTrue(userRoles.contains(role.getRole()));
        }
    }

    @AfterClass
    public static void after() throws Exception {
        instance.deleteUserRoles(expectedUserResult.getUserId());
    }

    @Test
    public void addUserLegalAgreement() {
        instance.addUserLegalAgreement(expectedUserResult.getUserId(), UserLegalAgreement.builder().lastLegalAgreementId(1).build());
        UserLegalAgreement userLegalAgreement = instance.getUserLegalAgreement(expectedUserResult.getUserId());
        Assert.assertTrue(userLegalAgreement.getLastLegalAgreementId() == 1);
//        Assert.assertTrue(userLegalAgreement.getLastLegalAgreementDate().before(new Date()));

        instance.addUserLegalAgreement(123456, UserLegalAgreement.builder().lastLegalAgreementId(1).build());
        UserLegalAgreement userLegalAgreement1 = instance.getUserLegalAgreement(123456);
        Assert.assertTrue(userLegalAgreement1.getLastLegalAgreementId() == 1);
//        Assert.assertTrue(userLegalAgreement1.getLastLegalAgreementDate().before(new Date()));
    }

    @Test
    public void validateLatestUserLegalAgreement() {
        instance.addUserLegalAgreement(expectedUserResult.getUserId(), UserLegalAgreement.builder().lastLegalAgreementId(7).build());
        Assert.assertTrue(instance.validateLatestUserLegalAgreement(expectedUserResult.getUserId()).getLastLegalAgreementId() == 7);

        instance.addUserLegalAgreement(expectedUserResult.getUserId(), UserLegalAgreement.builder().lastLegalAgreementId(6).build());
        try {
            instance.validateLatestUserLegalAgreement(expectedUserResult.getUserId());
            Assert.assertTrue(false);
        } catch (WebApplicationException we) {
            Assert.assertTrue(true);
        }

    }

    @Test
    public void testPasswordValidity() {
        Assert.assertFalse(checkPasswordValidationSuccess(instance.validatePassword(AuthRequest.builder().build())));
        Assert.assertFalse(checkPasswordValidationSuccess(instance.validatePassword(AuthRequest.builder().password("a1A").build())));
        Assert.assertFalse(checkPasswordValidationSuccess(instance.validatePassword(AuthRequest.builder().password("abcdABCD1234abcdABCD1234qw").build())));
        Assert.assertFalse(checkPasswordValidationSuccess(instance.validatePassword(AuthRequest.builder().password("abcdABCD").build())));
        Assert.assertFalse(checkPasswordValidationSuccess(instance.validatePassword(AuthRequest.builder().password("abcd1234").build())));
        Assert.assertTrue(checkPasswordValidationSuccess(instance.validatePassword(AuthRequest.builder().password("abcdABCD1234").build())));
    }

    private boolean checkPasswordValidationSuccess(List<PasswordValidation> passwordValidations){
        AtomicBoolean validationSuccess = new AtomicBoolean(true);
        passwordValidations.forEach(passwordValidation -> {
            if (!passwordValidation.isValidationStatus()) {
                validationSuccess.set(false);
            }
        });
        return(validationSuccess.get());
    }


    @Test
    public void listUsers() {
        Assert.assertTrue(instance.listUsersForACompany("1000").size() > 0);
    }
}