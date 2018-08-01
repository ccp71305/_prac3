package com.inttra.mercury.users.resources;

import com.google.inject.AbstractModule;
import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.model.TokenWrapper;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.persistence.TokenDao;
import com.inttra.mercury.auth.persistence.TokenDynamoDao;
import com.inttra.mercury.auth.persistence.mapper.aurora.TokenMapper;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.config.MailConfig;
import com.inttra.mercury.config.SecurityResources;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.entitlements.persistence.mapper.aurora.EntitlementsMapper;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.legalagreement.persistence.LegalAgreementDao;
import com.inttra.mercury.legalagreement.persistence.mapper.aurora.LegalAgreementMapper;
import com.inttra.mercury.security.CryptoLib;
import com.inttra.mercury.users.model.UserLegalAgreement;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapper;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora.PTUIUserMapper;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserMgmtService;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import com.inttra.mercury.users.service.AccuityValidationService;
import com.inttra.mercury.users.service.PasswordValidationService;
import com.inttra.mercury.utils.email.EmailSender;
import com.inttra.mercury.utils.email.EmailValidator;
import org.junit.*;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.SecurityContext;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class UserRolesResourceTest {

    protected static UserResource userResource;

    protected static UserRolesResource userRolesResource;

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

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            true,
            Arrays.asList(TokenWrapper.class),
            Arrays.asList(UserMapper.class, EntitlementsMapper.class, TokenMapper.class, PTUIUserMapper.class),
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
        emailValidator = new EmailValidator();
        tokenService = databaseRule.getInstance(TokenService.class);
        ptuiUserService = databaseRule.getInstance(PTUIUserService.class);
        passwordValidator = databaseRule.getInstance(PasswordValidationService.class);

        applicationConfiguration = mock(AuthServiceConfig.class);
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources( "uri", "uri", "uri", "uri", "uri", "7", "uri", "7", "", "", ""));
        when(applicationConfiguration.getMailConfig()).thenReturn(MailConfig.builder().senderEmailAddress("raghul.nandagopal@inttra.com").build());

        EmailSender templateEmailSender = mock(EmailSender.class);

        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().companyId(1000).companyName("Inttra").firstName("Test").surName("User").entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking"))).build());

        PTUIUserMgmtService ptuiUserMgmtService = mock(PTUIUserMgmtService.class);
        when(ptuiUserMgmtService.createUser(any(User.class))).thenReturn(User.builder().legacyUserId(123456).build());

        userService = new UserService(applicationConfiguration, userDao, mock(EntitlementsService.class), mock(PTUIUserService.class), ptuiUserMgmtService, tokenService,
                mock(AccuityValidationService.class), templateEmailSender, emailValidator, passwordValidator, new CryptoLib());

        userResource = new UserResource(userDao, userService,
                databaseRule.getInstance(EntitlementsService.class), databaseRule.getInstance(TokenService.class), ptuiUserService);

        user = User.builder().userId(1).firstName("Joe").surName("Coder").companyId(1000).loginName("joecoder@dev.org")
                .emailAddress("joe.coder@dev.org").primaryPhone("+1 (973) 906 3906").companyName("dev org").lastLogin(new Date()).userStatus("ACTIVE").build();
        userRoles.add("NETWORK_USER");
        userRoles.add("OCEANSCHEDULE_USER");
        user.setRoles(userRoles);
        expectedUserResult = userResource.addUser(securityContext, user);
        userIds = Arrays.asList(expectedUserResult.getUserId());

        assertTrue(expectedUserResult.getRoles().size() == 2);
        assertTrue(expectedUserResult.getNetworkParticipantId() == 119);

        when(ptuiUserMgmtService.getUserRoles(expectedUserResult.getUserId(), expectedUserResult.getUserId(), expectedUserResult.getCompanyId())).thenReturn(Arrays.asList(UserRole.builder().role("800150").build(), UserRole.builder().role("3009").build()));
        userRolesResource = new UserRolesResource(applicationConfiguration, userDao, userService, ptuiUserMgmtService);
    }


    @Test
    public void getUserRoles() throws Exception {
        List<UserRole> userRolesResult = userRolesResource.getUserRoles(expectedUserResult.getUserId());
        assertEquals(userRoles.size(), userRolesResult.size());
        for (UserRole role : userRolesResult) {
            assertTrue(userRoles.contains(role.getRole()));
        }
    }

    @AfterClass
    public static void after() throws Exception {
        userRolesResource.deleteUserRoles(expectedUserResult.getUserId());
    }
}