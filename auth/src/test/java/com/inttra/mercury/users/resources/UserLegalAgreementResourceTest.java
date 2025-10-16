package com.inttra.mercury.users.resources;

import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.model.TokenWrapper;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.config.MailConfig;
import com.inttra.mercury.config.SecurityResources;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.entitlements.persistence.mapper.aurora.EntitlementsMapper;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.legalagreement.persistence.LegalAgreementDao;
import com.inttra.mercury.legalagreement.persistence.mapper.aurora.LegalAgreementMapper;
import com.inttra.mercury.rps.service.RestrictedPartyScreeningService;
import com.inttra.mercury.security.CryptoLib;
import com.inttra.mercury.storedconfiguration.service.UIConfigurationService;
import com.inttra.mercury.users.model.UserLegalAgreement;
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
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class UserLegalAgreementResourceTest {

    protected static UserResource userResource;

    protected static UserLegalAgreementResource userLegalAgreementResource;

    protected static User expectedUserResult;

    protected static Set<String> userRoles = new HashSet<>();

    protected static List<Integer> userIds;

    protected static UserDao userDao;

    protected static UserService userService;

    protected static EmailValidator emailValidator;

    protected static TokenService tokenService;

    protected static User user;

    protected static AuthServiceConfig applicationConfiguration;

    protected static LegalAgreementDao legalAgreementDao;

    protected  static PTUIUserService ptuiUserService;

    protected static PasswordValidationService passwordValidator;

    protected static SecurityContext securityContext;

    protected static InttraUserDao inttraUserDao;

    protected static UIConfigurationService uiConfigurationService;

   static DomainWhiteListService domainWhiteListService;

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
        domainWhiteListService= mock(DomainWhiteListService.class);
        uiConfigurationService = mock(UIConfigurationService.class);
        userDao = databaseRule.getInstance(UserDao.class);
        emailValidator = new EmailValidator();
        tokenService = databaseRule.getInstance(TokenService.class);
        legalAgreementDao = databaseRule.getInstance(LegalAgreementDao.class);
        ptuiUserService = databaseRule.getInstance(PTUIUserService.class);
        passwordValidator = databaseRule.getInstance(PasswordValidationService.class);

        applicationConfiguration = mock(AuthServiceConfig.class);
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources( "uri", "uri", "uri", "uri", "7", "uri", "7", "", ""));
        when(applicationConfiguration.getMailConfig()).thenReturn(MailConfig.builder().senderEmailAddress("raghul.nandagopal@inttra.com").build());
        when(applicationConfiguration.getOfacCheckType()).thenReturn("ACCUITY");
        when(domainWhiteListService.isWhitelistedDomain(any(String.class),any(Integer.class))).thenReturn(true);
        EmailSender templateEmailSender = mock(EmailSender.class);

        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().companyId(1000).companyName("Inttra").firstName("Test").surName("User").entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking"))).build());

        PTUIUserMgmtService ptuiUserMgmtService = mock(PTUIUserMgmtService.class);
        when(ptuiUserMgmtService.createUser(any(User.class))).thenReturn(User.builder().legacyUserId(123456).build());

        userService = new UserService(applicationConfiguration, userDao, databaseRule.getInstance(EntitlementsService.class), mock(PTUIUserService.class), ptuiUserMgmtService, tokenService,
                mock(AccuityValidationService.class), templateEmailSender, emailValidator, passwordValidator, new CryptoLib(),
                databaseRule.getInstance(XlogService.class), inttraUserDao, mock(RestrictedPartyScreeningService.class),domainWhiteListService);

        userResource = new UserResource(userDao, userService,
                databaseRule.getInstance(EntitlementsService.class), databaseRule.getInstance(TokenService.class), ptuiUserService, uiConfigurationService,applicationConfiguration,templateEmailSender);

        userLegalAgreementResource = new UserLegalAgreementResource(userDao, legalAgreementDao, ptuiUserService, uiConfigurationService);

        Set<String> legacyRoles= new HashSet<>();
        legacyRoles.add("3000");

        user = User.builder().userId(1).firstName("Joe").surName("Coder").companyId(1000).loginName("joecoder@dev.org")
                .emailAddress("joe.coder@dev.org").primaryPhone("+1 (973) 906 3906").companyName("dev org").lastLogin(new Date()).userStatus("ACTIVE").legacyRoles(legacyRoles).build();
        userRoles.add("NETWORK_USER");
        userRoles.add("OCEANSCHEDULE_USER");
        user.setRoles(userRoles);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        expectedUserResult = userResource.addUser(securityContext, user);
        userIds = Arrays.asList(expectedUserResult.getUserId());

        assertTrue(expectedUserResult.getRoles().size() == 2);
        assertTrue(expectedUserResult.getNetworkParticipantId() == 119);

    }

    @Test
    public void addUserLegalAgreement() {
        userLegalAgreementResource.addUserLegalAgreement(expectedUserResult.getUserId(), UserLegalAgreement.builder().lastLegalAgreementId(1).build());
        UserLegalAgreement userLegalAgreement = userLegalAgreementResource.getUserLegalAgreement(expectedUserResult.getUserId());
        Assert.assertTrue(userLegalAgreement.getLastLegalAgreementId() == 1);
//        Assert.assertTrue(userLegalAgreement.getLastLegalAgreementDate().before(new Date()));

        userLegalAgreementResource.addUserLegalAgreement(123456, UserLegalAgreement.builder().lastLegalAgreementId(1).build());
        UserLegalAgreement userLegalAgreement1 = userLegalAgreementResource.getUserLegalAgreement(123456);
        Assert.assertTrue(userLegalAgreement1.getLastLegalAgreementId() == 1);
//        Assert.assertTrue(userLegalAgreement1.getLastLegalAgreementDate().before(new Date()));
    }

    @Test(expected = ForbiddenException.class)
    public void addUserLegalAgreementWhenE2proxyEnabledIsTrue() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        userLegalAgreementResource.addUserLegalAgreement(expectedUserResult.getUserId(), UserLegalAgreement.builder().lastLegalAgreementId(1).build());
        UserLegalAgreement userLegalAgreement = userLegalAgreementResource.getUserLegalAgreement(expectedUserResult.getUserId());
        Assert.assertTrue(userLegalAgreement.getLastLegalAgreementId() == 1);
//        Assert.assertTrue(userLegalAgreement.getLastLegalAgreementDate().before(new Date()));

        userLegalAgreementResource.addUserLegalAgreement(123456, UserLegalAgreement.builder().lastLegalAgreementId(1).build());
        UserLegalAgreement userLegalAgreement1 = userLegalAgreementResource.getUserLegalAgreement(123456);
        Assert.assertTrue(userLegalAgreement1.getLastLegalAgreementId() == 1);
//        Assert.assertTrue(userLegalAgreement1.getLastLegalAgreementDate().before(new Date()));
    }

    @Test
    public void validateLatestUserLegalAgreement() {
        userLegalAgreementResource.addUserLegalAgreement(expectedUserResult.getUserId(), UserLegalAgreement.builder().lastLegalAgreementId(7).build());
        Assert.assertTrue(userLegalAgreementResource.validateLatestUserLegalAgreement(expectedUserResult.getUserId()).getLastLegalAgreementId() == 7);

        userLegalAgreementResource.addUserLegalAgreement(expectedUserResult.getUserId(), UserLegalAgreement.builder().lastLegalAgreementId(6).build());
        try {
            userLegalAgreementResource.validateLatestUserLegalAgreement(expectedUserResult.getUserId());
            Assert.assertTrue(false);
        } catch (WebApplicationException we) {
            Assert.assertTrue(true);
        }

    }
}
