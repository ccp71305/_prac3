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
import jakarta.ws.rs.core.SecurityContext;
import org.junit.BeforeClass;
import org.junit.ClassRule;

import java.util.*;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class UserOfacResourceTest {

    protected static UserResource userResource;

    protected static User expectedUserResult;

    protected static Set<String> userRoles = new HashSet<>();

    protected static List<Integer> userIds;

    protected static UserDao userDao;

    protected static UserService userService;

    protected static EmailValidator emailValidator;

    protected static TokenService tokenService;

    protected static User user;

    protected static AuthServiceConfig applicationConfiguration;

    protected  static PTUIUserService ptuiUserService;

    protected static PasswordValidationService passwordValidator;

    protected static SecurityContext securityContext;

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
        userDao = databaseRule.getInstance(UserDao.class);
        emailValidator = new EmailValidator();
        tokenService = databaseRule.getInstance(TokenService.class);
        ptuiUserService = databaseRule.getInstance(PTUIUserService.class);
        passwordValidator = databaseRule.getInstance(PasswordValidationService.class);
        uiConfigurationService = mock(UIConfigurationService.class);
        domainWhiteListService= mock(DomainWhiteListService.class);
        applicationConfiguration = mock(AuthServiceConfig.class);
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources( "uri", "uri", "uri", "uri", "7", "uri", "7", "", ""));
        when(applicationConfiguration.getMailConfig()).thenReturn(MailConfig.builder().senderEmailAddress("raghul.nandagopal@inttra.com").build());

        EmailSender templateEmailSender = mock(EmailSender.class);

        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().companyId(1000).companyName("Inttra").firstName("Test").surName("User").entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking"))).build());

        PTUIUserMgmtService ptuiUserMgmtService = mock(PTUIUserMgmtService.class);
        when(ptuiUserMgmtService.createUser(any(User.class))).thenReturn(User.builder().legacyUserId(123456).build());
        when(domainWhiteListService.isWhitelistedDomain(any(String.class),any(Integer.class))).thenReturn(true);
        userService = new UserService(applicationConfiguration, userDao, mock(EntitlementsService.class), mock(PTUIUserService.class), ptuiUserMgmtService, tokenService,
                mock(AccuityValidationService.class), templateEmailSender, emailValidator, passwordValidator, new CryptoLib(),
                databaseRule.getInstance(XlogService.class), mock(InttraUserDao.class), mock(RestrictedPartyScreeningService.class),domainWhiteListService);

        userResource = new UserResource(userDao, userService,
                databaseRule.getInstance(EntitlementsService.class), databaseRule.getInstance(TokenService.class), ptuiUserService, uiConfigurationService,applicationConfiguration,templateEmailSender);

        user = User.builder().userId(1).firstName("Joe").surName("Coder").companyId(1000).loginName("joecoder@dev.org")
                .emailAddress("joe.coder@dev.org").primaryPhone("+1 (973) 906 3906").companyName("dev org").lastLogin(new Date()).userStatus("ACTIVE").build();
        userRoles.add("NETWORK_USER");
        userRoles.add("OCEANSCHEDULE_USER");
        user.setRoles(userRoles);
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        expectedUserResult = userResource.addUser(securityContext, user);
        userIds = Arrays.asList(expectedUserResult.getUserId());

        assertTrue(expectedUserResult.getRoles().size() == 2);
        assertTrue(expectedUserResult.getNetworkParticipantId() == 119);

    }

}
