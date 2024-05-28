package com.inttra.mercury.users.resources;

import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.model.AuthRequest;
import com.inttra.mercury.auth.model.PasswordValidation;
import com.inttra.mercury.auth.model.TokenWrapper;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.config.MailConfig;
import com.inttra.mercury.config.SecurityResources;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.entitlements.persistence.mapper.aurora.EntitlementsMapper;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.legalagreement.persistence.mapper.aurora.LegalAgreementMapper;
import com.inttra.mercury.rps.service.RestrictedPartyScreeningService;
import com.inttra.mercury.security.CryptoLib;
import com.inttra.mercury.storedconfiguration.service.UIConfigurationService;
import com.inttra.mercury.users.persistence.InttraUserDao;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapper;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapperReadOnly;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora.PTUIUserMapper;
import com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora.PTUIUserMapperReadOnly;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserMgmtService;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import com.inttra.mercury.users.service.AccuityValidationService;
import com.inttra.mercury.users.service.PasswordValidationService;
import com.inttra.mercury.utils.email.EmailSender;
import com.inttra.mercury.utils.email.EmailValidator;
import com.inttra.mercury.xlog.service.XlogService;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class UserPasswordResourceTest {

    private static UserPasswordResource instance;

    private static User expectedUserResult;

    private static Set<String> userRoles = new HashSet<>();

    private static List<Integer> userIds;

    private static UserDao userDao;

    private static UserService userService;

    private static EmailValidator emailValidator;

    private static TokenService tokenService;

    private static User user;

    private static AuthServiceConfig applicationConfiguration;

    private  static PTUIUserService ptuiUserService;

    private static PasswordValidationService passwordValidator;

    private static UIConfigurationService uiConfigurationService;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            true,
            Arrays.asList(TokenWrapper.class),
            Arrays.asList(UserMapper.class, UserMapperReadOnly.class, EntitlementsMapper.class,
                    LegalAgreementMapper.class, PTUIUserMapper.class, PTUIUserMapperReadOnly.class),
            Arrays.asList(),
            ServiceName.NETWORK_PARTICIPANT, ServiceName.AUTH
    );

    @BeforeClass
    public static void setUp() throws Exception {
        userDao = databaseRule.getInstance(UserDao.class);

        emailValidator = new EmailValidator();
        ptuiUserService = databaseRule.getInstance(PTUIUserService.class);
        passwordValidator = databaseRule.getInstance(PasswordValidationService.class);

        applicationConfiguration = mock(AuthServiceConfig.class);
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources( "uri", "uri", "uri", "uri", "7", "uri", "7", "", ""));
        when(applicationConfiguration.getMailConfig()).thenReturn(MailConfig.builder().senderEmailAddress("raghul.nandagopal@inttra.com").build());
        when(applicationConfiguration.getOfacCheckType()).thenReturn("ACCUITY");

        EmailSender templateEmailSender = mock(EmailSender.class);

        userService = new UserService(applicationConfiguration, userDao, mock(EntitlementsService.class), mock(PTUIUserService.class), mock(PTUIUserMgmtService.class), mock(TokenService.class),
                mock(AccuityValidationService.class), templateEmailSender, mock(EmailValidator.class), mock(PasswordValidationService.class), new CryptoLib(),
                mock(XlogService.class), mock(InttraUserDao.class), mock(RestrictedPartyScreeningService.class));

        uiConfigurationService = mock(UIConfigurationService.class);
        when(uiConfigurationService.getDomainSwitchFlag()).thenReturn(false);

        instance = new UserPasswordResource(applicationConfiguration, userService,
                databaseRule.getInstance(TokenService.class), templateEmailSender, ptuiUserService, passwordValidator,
                uiConfigurationService);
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
