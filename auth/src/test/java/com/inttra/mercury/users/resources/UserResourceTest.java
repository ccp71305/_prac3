package com.inttra.mercury.users.resources;

import com.amazonaws.services.simpleemail.AmazonSimpleEmailService;
import com.amazonaws.services.simpleemail.AmazonSimpleEmailServiceClient;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.persistence.mapper.aurora.TokenMapper;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.config.*;
import com.inttra.mercury.email.service.EmailTemplatesLoader;
import com.inttra.mercury.email.service.HandlebarsTemplateEmailSender;
import com.inttra.mercury.email.service.SimpleEmailSender;
import com.inttra.mercury.email.service.TemplateEmailSender;
import com.inttra.mercury.entitlements.persistence.mapper.aurora.EntitlementsMapper;
import com.inttra.mercury.legalagreement.model.LegalAgreement;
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

    private static EmailValidator emailValidator;

    private static TokenService tokenService;

    private static User user;

    private static ApplicationConfiguration applicationConfiguration;

    private static OktaConfig oktaConfig;

    private static LegalAgreementDao legalAgreementDao;

    private  static PTUIUserService ptuiUserService;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(UserMapper.class, EntitlementsMapper.class, TokenMapper.class, LegalAgreementMapper.class, PTUIUserMapper.class),
            Collections.emptyList(),
            ServiceName.AUTH, ServiceName.NETWORK_PARTICIPANT
    );

    @BeforeClass
    public static void setUp() throws Exception {
        userDao = databaseRule.getInstance(UserDao.class);
        oktaUserService = mock(OktaUserService.class);
        emailValidator = new EmailValidator();
        legalAgreementDao = databaseRule.getInstance(LegalAgreementDao.class);
        ptuiUserService = databaseRule.getInstance(PTUIUserService.class);

        oktaConfig = new OktaConfig("https://dev-931225-admin.oktapreview.com", "00KLFCs2_d1ru4n8c6oIpj2ZVM8ka9dOY-gN24-IGG");

        applicationConfiguration = mock(ApplicationConfiguration.class);
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources( "uri", "uri", "uri", "uri", "uri", "7", ""));
        when(applicationConfiguration.getOktaConfig()).thenReturn(oktaConfig);
        when(applicationConfiguration.getMailConfig()).thenReturn(MailConfig.builder().senderEmailAddress("raghul.nandagopal@inttra.com").build());

        AmazonSimpleEmailService amazonSimpleEmailService = AmazonSimpleEmailServiceClient.builder()
                .build();
        SimpleEmailSender simpleEmailSender = new SimpleEmailSender(amazonSimpleEmailService);
        EmailTemplatesLoader emailTemplatesLoader = new EmailTemplatesLoader();
        EmailSender templateEmailSender = new EmailSender(new HandlebarsTemplateEmailSender(simpleEmailSender, emailTemplatesLoader));

        instance = new UserResource(applicationConfiguration, userDao, emailValidator, oktaUserService,
                databaseRule.getInstance(EntitlementsService.class), databaseRule.getInstance(TokenService.class),
                templateEmailSender, legalAgreementDao, ptuiUserService);

        user = User.builder().userId(1).firstName("Joe").surName("Coder").companyId(1000).loginName("joecoder@dev.org")
                .emailAddress("joe.coder@dev.org").primaryPhone("+1 (973) 906 3906").companyName("dev org").build();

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
        User user = User.builder().secondaryEmailAddress("test")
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
        List<UserRole> userRolesResult = instance.getUserRoles(expectedUserResult.getUserId());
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
        UserLegalAgreement userLegalAgreement = UserLegalAgreement.builder().legalAgreementId(1).userId(expectedUserResult.getUserId()).signedDate(new Date()).build();
        instance.addUserLegalAgreement(expectedUserResult.getUserId(), userLegalAgreement);
        Assert.assertTrue(instance.getAllUserLegalAgreements(expectedUserResult.getUserId()).size() > 0);

        UserLegalAgreement userLegalAgreement1 = UserLegalAgreement.builder().legalAgreementId(1).userId(123456).signedDate(new Date()).build();
        instance.addUserLegalAgreement(123456, userLegalAgreement1);
        Assert.assertTrue(instance.getAllUserLegalAgreements(123456).size() > 0);
    }

    @Test
    public void getLatestUserLegalAgreement() {
        UserLegalAgreement userLegalAgreement = UserLegalAgreement.builder().legalAgreementId(2).userId(expectedUserResult.getUserId()).signedDate(new Date()).build();
        instance.addUserLegalAgreement(expectedUserResult.getUserId(), userLegalAgreement);
        List<UserLegalAgreement> userLegalAgreements = instance.getAllUserLegalAgreements(expectedUserResult.getUserId());
        UserLegalAgreement latestAgreement = Collections.max(userLegalAgreements, Comparator.comparing(c -> c.getSignedDate()));
        Assert.assertTrue(instance.getLatestUserLegalAgreement(expectedUserResult.getUserId()).getLegalAgreementId() == latestAgreement.getLegalAgreementId());
    }

    @Test
    public void validateLatestUserLegalAgreement() {
        UserLegalAgreement userLegalAgreement = UserLegalAgreement.builder().legalAgreementId(7).userId(expectedUserResult.getUserId()).signedDate(new Date()).build();
        instance.addUserLegalAgreement(expectedUserResult.getUserId(), userLegalAgreement);
        List<UserLegalAgreement> userLegalAgreements = instance.getAllUserLegalAgreements(expectedUserResult.getUserId());
        UserLegalAgreement latestAgreement = Collections.max(userLegalAgreements, Comparator.comparing(c -> c.getSignedDate()));
        Assert.assertTrue(instance.validateLatestUserLegalAgreement(expectedUserResult.getUserId()).getLegalAgreementId() == latestAgreement.getLegalAgreementId());
    }

}