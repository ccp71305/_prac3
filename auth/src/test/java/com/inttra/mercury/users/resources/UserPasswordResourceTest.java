package com.inttra.mercury.users.resources;

import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.model.AuthRequest;
import com.inttra.mercury.auth.model.PasswordValidation;
import com.inttra.mercury.auth.model.PasswordValidationType;
import com.inttra.mercury.auth.model.TokenWrapper;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.persistence.TokenDao;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.base.BaseMyBatisDynamoIT;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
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
import com.inttra.mercury.users.providers.inttra.DomainWhiteListService;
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
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Integration test for UserPasswordResource using AWS SDK 2.x and BaseMyBatisDynamoIT.
 */
@Category(IntegrationTest.class)
public class UserPasswordResourceTest extends BaseMyBatisDynamoIT {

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

    static DomainWhiteListService domainWhiteListService;
    private static TokenDao tokenDao;
    
    @BeforeClass
    public static void setUpClass() throws Exception {
        startDynamoDb();
        setupMyBatisAndGuice(
                Arrays.asList(UserMapper.class, UserMapperReadOnly.class, EntitlementsMapper.class,
                        LegalAgreementMapper.class, PTUIUserMapper.class, PTUIUserMapperReadOnly.class),
                Arrays.asList(),
                ServiceName.NETWORK_PARTICIPANT, ServiceName.AUTH);
    }

    @Before
    public void setUpTest() throws Exception {
        initializeDynamoDbClients();
        createTable("token", TokenWrapper.class);

        final DynamoRepositoryConfig repositoryConfig = DynamoRepositoryConfig.builder()
                .domainType(TokenWrapper.class)
                .isFindAllUnpaginatedScanEnabled(true)
                .build();
        
        final DatabaseRepository<TokenWrapper, DefaultPartitionKey<String>> tokenRepository =
                new EnhancedDynamoRepository<>(
                        dynamoDbClient,
                        enhancedClient,
                        "token",
                        TokenWrapper.class,
                        repositoryConfig);
        tokenDao = new TokenDao(tokenRepository);
        tokenService = new TokenService(tokenDao);

        userDao = getInstance(UserDao.class);
        emailValidator = new EmailValidator();
        ptuiUserService = getInstance(PTUIUserService.class);
        passwordValidator = getInstance(PasswordValidationService.class);
        uiConfigurationService = mock(UIConfigurationService.class);
        domainWhiteListService = mock(DomainWhiteListService.class);
        applicationConfiguration = mock(AuthServiceConfig.class);
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources("uri", "uri", "uri", "uri", "7", "uri", "7", "", ""));
        when(applicationConfiguration.getMailConfig()).thenReturn(MailConfig.builder().senderEmailAddress("raghul.nandagopal@inttra.com").build());
        when(applicationConfiguration.getOfacCheckType()).thenReturn("ACCUITY");
        when(domainWhiteListService.isWhitelistedDomain(any(String.class), any(Integer.class))).thenReturn(true);
        final EmailSender templateEmailSender = mock(EmailSender.class);

        userService = new UserService(applicationConfiguration, userDao, mock(EntitlementsService.class), mock(PTUIUserService.class), mock(PTUIUserMgmtService.class), tokenService,
                mock(AccuityValidationService.class), templateEmailSender, mock(EmailValidator.class), passwordValidator, new CryptoLib(),
                mock(XlogService.class), mock(InttraUserDao.class), mock(RestrictedPartyScreeningService.class), domainWhiteListService);

        instance = new UserPasswordResource(applicationConfiguration, userService,
                tokenService, templateEmailSender, ptuiUserService, uiConfigurationService);
    }

    @After
    public void tearDown() {
        teardownDynamoDb();
    }

    @AfterClass
    public static void tearDownClass() {
        teardownMyBatis();
    }

    @Test
    public void testPasswordValidity() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        Assert.assertFalse(checkPasswordValidationSuccess(instance.validatePassword(AuthRequest.builder().build())));
        Assert.assertFalse(checkPasswordValidationSuccess(instance.validatePassword(AuthRequest.builder().password("a1A").build())));
        Assert.assertFalse(checkPasswordValidationSuccess(instance.validatePassword(AuthRequest.builder().password("abcdABCD1234abcdABCD1234qw").build())));
        Assert.assertFalse(checkPasswordValidationSuccess(instance.validatePassword(AuthRequest.builder().password("abcdABCD").build())));
        Assert.assertFalse(checkPasswordValidationSuccess(instance.validatePassword(AuthRequest.builder().password("abcd1234").build())));
        Assert.assertTrue(checkPasswordValidationSuccess(instance.validatePassword(AuthRequest.builder().password("abcdABCD1234$AWD232211").build())));
    }

    @Test(expected = ForbiddenException.class)
    public void testPasswordValidityWhenE2proxyEnabledIsTrue() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        Assert.assertFalse(checkPasswordValidationSuccess(instance.validatePassword(AuthRequest.builder().build())));
        Assert.assertFalse(checkPasswordValidationSuccess(instance.validatePassword(AuthRequest.builder().password("a1A").build())));
        Assert.assertFalse(checkPasswordValidationSuccess(instance.validatePassword(AuthRequest.builder().password("abcdABCD1234abcdABCD1234qw").build())));
        Assert.assertFalse(checkPasswordValidationSuccess(instance.validatePassword(AuthRequest.builder().password("abcdABCD").build())));
        Assert.assertFalse(checkPasswordValidationSuccess(instance.validatePassword(AuthRequest.builder().password("abcd1234").build())));
        Assert.assertTrue(checkPasswordValidationSuccess(instance.validatePassword(AuthRequest.builder().password("abcdABCD1234$AWD232211").build())));
    }

    @Test
    public void testPasswordResetValidity() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        SecurityContext securityContext = mock(SecurityContext.class);
        List<PasswordValidation> passwordValidationList;

        // When LoggedIn User is matches the user to be reset
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(1001).networkParticipantId(119).companyId(1000).companyName("Inttra")
                .firstName("Test").surName("User")
                        .loginName("devuser@inttra.com")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .build());

        passwordValidationList =  instance.validatePasswordReset(securityContext, AuthRequest.builder().username("devuser@inttra.com").password("Password-1").build());
        matchPasswordValidationStatus(passwordValidationList, PasswordValidationType.ExistingPassword, false);
    }

    @Test(expected = ForbiddenException.class)
    public void testPasswordResetWithInvalidUser() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        SecurityContext securityContext = mock(SecurityContext.class);
        // When LoggedIn User is does not match the user to be reset
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(1001).networkParticipantId(119).companyId(1000).companyName("Inttra")
                .firstName("Test").surName("User")
                .loginName("devuser2@inttra.com")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .build());

        instance.validatePasswordReset(securityContext, AuthRequest.builder().username("devuser@inttra.com").password("Password-1").build());
    }

    private void matchPasswordValidationStatus(List<PasswordValidation> passwordValidations, PasswordValidationType passwordValidationType, boolean status) {
         if (!passwordValidations.stream()
                .anyMatch(pValidation -> passwordValidationType.name().equalsIgnoreCase(pValidation.getValidationType()) &&
                        status == pValidation.isValidationStatus())) {
            Assert.fail("Password validation failed for " + passwordValidationType.name());
         }
    }

    private boolean checkPasswordValidationSuccess(List<PasswordValidation> passwordValidations){
       return passwordValidations.stream().allMatch(pValidation -> pValidation.isValidationStatus());
    }

}
