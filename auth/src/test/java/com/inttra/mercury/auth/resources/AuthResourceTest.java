package com.inttra.mercury.auth.resources;

import com.google.inject.AbstractModule;
import com.inttra.mercury.auth.model.*;
import com.inttra.mercury.auth.persistence.RolesDao;
import com.inttra.mercury.auth.persistence.TokenDao;
import com.inttra.mercury.auth.persistence.TokenDynamoDao;
import com.inttra.mercury.auth.persistence.mapper.aurora.RolesMapper;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.providers.okta.OktaUserService;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserMgmtService;
import com.inttra.mercury.users.service.AccuityValidationService;
import com.inttra.mercury.users.service.PasswordValidationService;
import com.inttra.mercury.entitlements.persistence.mapper.aurora.EntitlementsMapper;
import com.inttra.mercury.clients.model.ClientRole;
import com.inttra.mercury.clients.persistence.ClientDao;
import com.inttra.mercury.entitlements.model.Entitlement;
import com.inttra.mercury.entitlements.persistence.EntitlementsDao;
import com.inttra.mercury.clients.persistence.mapper.aurora.ClientMapper;
import com.inttra.mercury.auth.persistence.mapper.aurora.TokenMapper;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapper;
import com.inttra.mercury.clients.providers.inttra.ClientService;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.auth.providers.okta.OktaAuthenticator;
import com.inttra.mercury.auth.providers.ptui.PtuiAuthenticator;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.clients.resources.ClientResource;
import com.inttra.mercury.config.*;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.security.CryptoLib;
import com.inttra.mercury.users.providers.ptui.persistence.mapper.aurora.PTUIUserMapper;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import com.inttra.mercury.utils.email.EmailClient;
import com.inttra.mercury.utils.email.EmailSender;
import com.inttra.mercury.utils.email.EmailValidator;
import com.inttra.mercury.utils.templateengine.TemplateEngine;
import org.assertj.core.util.Strings;
import org.junit.*;
import org.junit.experimental.categories.Category;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.ClientBuilder;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 *
 */
@Category(IntegrationTest.class)
public class AuthResourceTest {

    public static final String ODEX = "odex_1";
    public static final String CLIENT_SECRET = "Secret";
    private static ClientResource clientResource;

    private static Client client;

    private static AuthResource authenticationResource;

    private static TokenService tokenService;

    private static ClientService clientService;

    private static UserService userService;

    private static PtuiAuthenticator ptuiAuthenticator;

    private static OktaAuthenticator oktaAuthenticator;

    private static ApplicationConfiguration applicationConfiguration;

    private static OktaConfig oktaConfig;

    private static javax.ws.rs.client.Client jerseyClient;

    private static EntitlementsService entitlementsService;
    private static EntitlementsDao entitlementsDao;
    private static RolesDao rolesDao;

    private static PTUIUserService ptuiUserService;

    private static EmailValidator emailValidator;

    private static PasswordValidationService passwordValidator;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            true,
            Arrays.asList(TokenWrapper.class),
            Arrays.asList(ClientMapper.class, TokenMapper.class, UserMapper.class, EntitlementsMapper.class, RolesMapper.class, PTUIUserMapper.class),
            Arrays.asList(new AbstractModule() {
                @Override
                protected void configure() {
                    bind(TokenDao.class).to(TokenDynamoDao.class);
                }
            }),
            ServiceName.NETWORK_PARTICIPANT, ServiceName.AUTH
    );

    @BeforeClass
    public static void before() {
        ClientDao clientDao = databaseRule.getInstance(ClientDao.class);
        UserDao userDao = databaseRule.getInstance(UserDao.class);
        ApplicationConfiguration applicationConfiguration = new ApplicationConfiguration();
        applicationConfiguration.setMailConfig(MailConfig.builder().senderEmailAddress("raghul.nandagopal@inttra.com").build());
        EmailClient emailClient = new EmailClient(applicationConfiguration);
        clientResource = new ClientResource(clientDao, new CryptoLib(), new EmailValidator(), emailClient, new TemplateEngine(), databaseRule.getInstance(EntitlementsService.class));

        tokenService = databaseRule.getInstance(TokenService.class);
        clientService = databaseRule.getInstance(ClientService.class);
        OktaUserService oktaUserService = mock(OktaUserService.class);
        when(oktaUserService.getUser("devtest@inttra.com")).thenReturn(User.builder().loginName("devtest@inttra.com").lastLogin(new Date()).userStatus("ACTIVE").build());

        rolesDao = databaseRule.getInstance(RolesDao.class);
        entitlementsDao = mock(EntitlementsDao.class);
        entitlementsService = new EntitlementsService(entitlementsDao);

        ptuiUserService = databaseRule.getInstance(PTUIUserService.class);
        emailValidator = databaseRule.getInstance(EmailValidator.class);
        passwordValidator = databaseRule.getInstance(PasswordValidationService.class);

        ptuiAuthenticator = mock(PtuiAuthenticator.class);
        applicationConfiguration = mock(ApplicationConfiguration.class);

        when(entitlementsDao.getEntitlements(1))
              .thenReturn(Arrays.asList(Entitlement.builder().networkParticipantId(1).module("OceanSchedule").rootPath("oceanschedules").build()));

        oktaConfig = new OktaConfig("https://dev-369520.oktapreview.com", "00Q2hdY0WX2eeF4IPjZJc6TSBAx1mgyX5PrQr2CdoV", "/api/v1/users/loginName/lifecycle/reset_password?sendEmail=true", "/api/v1/authn/recovery/unlock", "/api/v1/users/loginName/credentials/change_password", "/api/v1/users/loginName", "/api/v1/users/loginName/lifecycle/suspend", "/api/v1/users/loginName/lifecycle/unsuspend", "/api/v1/users/loginName/lifecycle/activate?sendEmail=false");
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources("uri", "uri", "uri", "uri", "uri", "7", "uri", "7", "", "", ""));
        when(applicationConfiguration.getPartnerDetails()).thenReturn(Arrays.asList(new PartnerDetail(ODEX, "/redirect/validate", "simple")));
        when(applicationConfiguration.getOktaConfig()).thenReturn(oktaConfig);
        when(applicationConfiguration.getMailConfig()).thenReturn(MailConfig.builder().senderEmailAddress("raghul.nandagopal@inttra.com").build());

        jerseyClient = ClientBuilder.newClient();
        oktaAuthenticator = new OktaAuthenticator(applicationConfiguration, jerseyClient);

        userService = new UserService(applicationConfiguration, userDao, mock(EntitlementsService.class), oktaUserService, mock(PTUIUserService.class), mock(PTUIUserMgmtService.class), tokenService,
                mock(AccuityValidationService.class), mock(EmailSender.class), emailValidator, passwordValidator);

        authenticationResource = new AuthResource(applicationConfiguration, clientService, tokenService, ptuiAuthenticator, oktaAuthenticator, entitlementsService, userService, rolesDao, ptuiUserService);
        client = Client.builder().clientId("3").clientName(ODEX).clientSecret(CLIENT_SECRET).clientType("Application").companyId(1000)
              .tokenExpiryType("InactivityTimeout").tokenTtl(3600).status("Active").build();
        clientResource.addClient(client);
        clientResource.addClientRole(client.getClientId(), Arrays.asList(ClientRole.builder().clientId(client.getClientId()).role("NETWORK_USER").build(), ClientRole.builder().clientId(client.getClientId()).role("SUDO_ADMIN").build()));

/*        User user = User.builder().firstName("Joe").surName("Coder").networkParticipantId(1).loginName("devtest@inttra.com").companyId(1000)
                .emailAddress("devtest@inttra.com").primaryPhone("+1 (973) 906 3906").companyName("dev org").build();

        Set<String> roles = new HashSet<>();
        roles.add("NETWORK_USER");
        roles.add("OCEANSCHEDULE_USER");

        user.setRoles(roles);
        userService.createInttraUser(user);*/
    }

    @Test
    public void authenticateResourceOwnerGrantAndSessionKeyGrant() throws Exception {
        Token token = authenticationResource.authenticate(AuthRequest.builder().username("devtest@inttra.com").password("Password-1").grantType("password").build());
        assertTrue(token != null);

        if (token != null) {
            assertTrue(!Strings.isNullOrEmpty(token.getAccessToken()));
            System.out.println(token.getAccessToken());
        }

        Token token1 = authenticationResource.authenticate(AuthRequest.builder().username("CU200000").password("password").grantType("password").build());
        assertTrue(token != null);

        if (token != null) {
            assertTrue(!Strings.isNullOrEmpty(token1.getAccessToken()));
            System.out.println(token1.getAccessToken());
        }

        when(ptuiAuthenticator.authenticate("12345")).thenReturn(User.builder().companyId(1).companyName("Test")
              .emailAddress("a@b.com").firstName("John").surName("Doe").loginName("Tester")
              .primaryPhone("1234567890").userId(1).roles(new HashSet<>(Collections.singleton("ROLE_TEST"))).entitlements(new HashSet<>(Collections.singleton("Entitlement"))).build());

        Token token2 = authenticationResource.authenticate(client.getClientId(), null, null, null, "session_key", "12345");
        assertTrue(token2 != null);
    }

    @Test
    public void validateTokenPassEntitlements() throws Exception {
        when(entitlementsDao.getEntitlements(119))
              .thenReturn(Arrays.asList(Entitlement.builder().networkParticipantId(1).module("OceanSchedule").rootPath("oceanschedules").build()));
        Token token = authenticationResource.authenticate(client.getClientId(), CLIENT_SECRET, null, null, "client_credentials", "");
        authenticationResource.validateToken(token.getAccessToken(), "oceanschedules");
        assertTrue(true);
    }

    @Test
    public void validateClientCredentialsGrantAndGetPrincipal() throws Exception {
        Token token = authenticationResource.authenticate(client.getClientId(), CLIENT_SECRET, null, null, "client_credentials", "");
        assertTrue(token != null);
        InttraPrincipal inttraPrincipal = authenticationResource.getPrincipal(token.getAccessToken(), null, null);
        assertEquals(new Integer(119), inttraPrincipal.getNetworkParticipantId());
    }

    @Test
    public void getUserInfoForSessionKeyGrant() throws Exception {
        when(ptuiAuthenticator.authenticate("12345")).thenReturn(User.builder().companyId(1).companyName("Test")
              .emailAddress("a@b.com").firstName("John").surName("Doe").loginName("Tester")
              .primaryPhone("1234567890").userId(1).roles(new HashSet<>(Collections.singleton("ROLE_TEST"))).entitlements(new HashSet<>(Collections.singleton("Entitlement"))).build());

        Token token2 = authenticationResource.authenticate(client.getClientId(), null, null, null, "session_key", "12345");
        assertTrue(token2 != null);

        System.out.println(token2.getTokenType() + " " + token2.getAccessToken());

        User user = authenticationResource.validateUser(token2.getTokenType() + " " + token2.getAccessToken());
        assertTrue(user != null);
        assertEquals("Test", user.getCompanyName());
    }

    @Test
    public void invalidateToken() throws Exception {Token token = authenticationResource.authenticate(client.getClientId(), client.getClientSecret(), null, null, "client_credentials", "");
        Token token1 = authenticationResource.validateToken(token.getAccessToken(), "oceanschedules");
        try {
            authenticationResource.invalidateToken(token1.getAccessToken());
            assertTrue(true);
        } catch (WebApplicationException wae) {
            assertTrue(false);
        }

        /*try {
            Token token2 = authenticationResource.validateToken(token.getAccessToken(), "oceanschedules");
            assertTrue(false);
        } catch (WebApplicationException wae) {
            assertTrue(true);
            assertEquals(401, wae.getResponse().getStatus());
        }*/

    }

    @Test
    public void testOBO() throws Exception {
        when(entitlementsDao.getEntitlements("834286"))
                .thenReturn(Arrays.asList(Entitlement.builder().networkParticipantId(190).module("Network").rootPath("network").build()));

        Token token = authenticationResource.authenticate(client.getClientId(), client.getClientSecret(), null, null, "client_credentials", "");

        InttraPrincipal inttraPrincipal = authenticationResource.getPrincipal(token.getAccessToken(), null, null);
        assertEquals(new Integer(1000), inttraPrincipal.getCompanyId());

        InttraPrincipal inttraPrincipalSudo = authenticationResource.getPrincipal(token.getAccessToken(), "834286", "Network");
        assertEquals(new Integer(834286), inttraPrincipalSudo.getCompanyId());
        assertEquals(new Integer(190), inttraPrincipalSudo.getNetworkParticipantId());
        assertEquals(4, inttraPrincipalSudo.getRoles().size());
    }

    @AfterClass
    public static void after() {
        clientResource.deleteClient(client.getClientId());
        tokenService.deleteTokens(client.getClientId());
    }

}