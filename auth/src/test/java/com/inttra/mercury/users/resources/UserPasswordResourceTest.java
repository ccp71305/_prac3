package com.inttra.mercury.users.resources;

import com.amazonaws.services.simpleemail.AmazonSimpleEmailService;
import com.amazonaws.services.simpleemail.AmazonSimpleEmailServiceClient;
import com.google.inject.AbstractModule;
import com.inttra.mercury.auth.model.AuthRequest;
import com.inttra.mercury.auth.model.PasswordValidation;
import com.inttra.mercury.auth.model.TokenWrapper;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.persistence.TokenDao;
import com.inttra.mercury.auth.persistence.TokenDynamoDao;
import com.inttra.mercury.auth.persistence.mapper.aurora.RolesMapper;
import com.inttra.mercury.auth.persistence.mapper.aurora.TokenMapper;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.clients.persistence.mapper.aurora.ClientMapper;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.MailConfig;
import com.inttra.mercury.config.OktaConfig;
import com.inttra.mercury.config.SecurityResources;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.email.service.EmailTemplatesLoader;
import com.inttra.mercury.email.service.HandlebarsTemplateEmailSender;
import com.inttra.mercury.email.service.SimpleEmailSender;
import com.inttra.mercury.entitlements.persistence.mapper.aurora.EntitlementsMapper;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.legalagreement.persistence.LegalAgreementDao;
import com.inttra.mercury.legalagreement.persistence.mapper.aurora.LegalAgreementMapper;
import com.inttra.mercury.security.CryptoLib;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapper;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.users.providers.okta.OktaUserService;
import com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora.PTUIUserMapper;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserMgmtService;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import com.inttra.mercury.users.service.AccuityValidationService;
import com.inttra.mercury.users.service.PasswordValidationService;
import com.inttra.mercury.utils.email.EmailSender;
import com.inttra.mercury.utils.email.EmailValidator;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class UserPasswordResourceTest {

    private static UserPasswordResource instance;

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
        when(oktaUserService.getUser("joecoder@dev.org")).thenReturn(User.builder().loginName("joecoder@dev.org").lastLogin(new Date()).userStatus("ACTIVE").build());
        when(oktaUserService.getUser("devtest@inttra.com")).thenReturn(User.builder().loginName("devtest@inttra.com").lastLogin(new Date()).userStatus("ACTIVE").build());

        emailValidator = new EmailValidator();
        legalAgreementDao = databaseRule.getInstance(LegalAgreementDao.class);
        ptuiUserService = databaseRule.getInstance(PTUIUserService.class);
        passwordValidator = databaseRule.getInstance(PasswordValidationService.class);

        oktaConfig = new OktaConfig("https://dev-931225-admin.oktapreview.com", "00KLFCs2_d1ru4n8c6oIpj2ZVM8ka9dOY-gN24-IGG", "/api/v1/users/loginName/lifecycle/reset_password?sendEmail=true", "/api/v1/authn/recovery/unlock", "/api/v1/users/loginName/credentials/change_password", "/api/v1/users/loginName", "/api/v1/users/loginName/lifecycle/suspend", "/api/v1/users/loginName/lifecycle/unsuspend", "/api/v1/users/loginName/lifecycle/activate?sendEmail=false");

        applicationConfiguration = mock(ApplicationConfiguration.class);
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources( "uri", "uri", "uri", "uri", "uri", "7", "uri", "7", "", "", ""));
        when(applicationConfiguration.getOktaConfig()).thenReturn(oktaConfig);
        when(applicationConfiguration.getMailConfig()).thenReturn(MailConfig.builder().senderEmailAddress("raghul.nandagopal@inttra.com").build());

        EmailSender templateEmailSender = mock(EmailSender.class);

        userService = new UserService(applicationConfiguration, userDao, mock(EntitlementsService.class), mock(PTUIUserService.class), mock(PTUIUserMgmtService.class), mock(TokenService.class),
                mock(AccuityValidationService.class), templateEmailSender, mock(EmailValidator.class), mock(PasswordValidationService.class), new CryptoLib());

        instance = new UserPasswordResource(applicationConfiguration, oktaUserService, userService,
                databaseRule.getInstance(TokenService.class), templateEmailSender, ptuiUserService, passwordValidator);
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

}