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
import io.dropwizard.testing.junit.ResourceTestRule;
import org.assertj.core.util.Strings;
import org.junit.*;
import org.junit.experimental.categories.Category;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.ClientBuilder;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@Category(IntegrationTest.class)
public class OAuthResourceTest {

    private static final String ODEX = "odex_1";

    private static ClientResource clientResource;

    private static Client client;

    private static TokenService tokenService;

    private static ClientService clientService;

    private static PtuiAuthenticator ptuiAuthenticator;

    private static OktaAuthenticator oktaAuthenticator;

    private static AuthResource authenticationResource;

    private static ApplicationConfiguration applicationConfiguration;

    private static OktaConfig oktaConfig;

    private static javax.ws.rs.client.Client jerseyClient;

    private static EntitlementsService entitlementsService;

    private static UserService userService;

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
    public static void OAuthResourceTest() {
        oktaConfig = new OktaConfig("https://dev-145175-admin.oktapreview.com", "00vL49JFpqlj1ey6uyId2QBEKWVciHDif0eivd7bsH", "/api/v1/users/loginName/lifecycle/reset_password?sendEmail=true", "/api/v1/authn/recovery/unlock", "/api/v1/users/loginName/credentials/change_password", "/api/v1/users/loginName", "/api/v1/users/loginName/lifecycle/suspend", "/api/v1/users/loginName/lifecycle/unsuspend", "/api/v1/users/loginName/lifecycle/activate?sendEmail=false");

        ClientDao clientDao = databaseRule.getInstance(ClientDao.class);
        UserDao userDao = databaseRule.getInstance(UserDao.class);
        EntitlementsService entitlementsService = databaseRule.getInstance(EntitlementsService.class);
        applicationConfiguration = mock(ApplicationConfiguration.class);
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources( "uri", "uri", "uri", "uri", "uri", "7", "uri", "7", "", "", ""));
        when(applicationConfiguration.getPartnerDetails()).thenReturn(Arrays.asList(new PartnerDetail(ODEX, "/redirect/validate", "simple")));
        when(applicationConfiguration.getOktaConfig()).thenReturn(oktaConfig);
        when(applicationConfiguration.getMailConfig()).thenReturn(MailConfig.builder().senderEmailAddress("raghul.nandagopal@inttra.com").build());

        EmailClient emailClient = new EmailClient(applicationConfiguration);
        clientResource = new ClientResource(clientDao, new CryptoLib(), new EmailValidator(), emailClient, new TemplateEngine(), databaseRule.getInstance(EntitlementsService.class));
        tokenService = databaseRule.getInstance(TokenService.class);
        clientService = databaseRule.getInstance(ClientService.class);
        OktaUserService oktaUserService = mock(OktaUserService.class);
        when(oktaUserService.getUser("devtest@inttra.com")).thenReturn(User.builder().loginName("devtest@inttra.com").lastLogin(new Date()).userStatus("ACTIVE").build());
        UserService userService = new UserService(applicationConfiguration, userDao, mock(EntitlementsService.class), mock(PTUIUserService.class), mock(PTUIUserMgmtService.class), tokenService,
                mock(AccuityValidationService.class), mock(EmailSender.class), mock(EmailValidator.class), mock(PasswordValidationService.class), new CryptoLib());
        rolesDao = databaseRule.getInstance(RolesDao.class);
        ptuiUserService = databaseRule.getInstance(PTUIUserService.class);
        emailValidator = databaseRule.getInstance(EmailValidator.class);
        passwordValidator = databaseRule.getInstance(PasswordValidationService.class);

        EntitlementsDao entitlementsDao = mock(EntitlementsDao.class);
        when(entitlementsDao.getEntitlements(119)).thenReturn(Arrays.asList(Entitlement.builder().networkParticipantId(119).module("OceanSchedule").rootPath("oceanschedules").build()));

        entitlementsService = new EntitlementsService(entitlementsDao);

        ptuiAuthenticator = mock(PtuiAuthenticator.class);

        jerseyClient = ClientBuilder.newClient();

        when(ptuiAuthenticator.authenticate("12345")).thenReturn(User.builder().companyId(1000).companyName("Test")
              .emailAddress("a@b.com").firstName("John").surName("Doe").loginName("Tester")
              .primaryPhone("1234567890").userId(1).roles(new HashSet<String>(Collections.singleton("ROLE_TEST"))).entitlements(new HashSet<>(Collections.singleton("Entitlement"))).build());

        oktaAuthenticator = new OktaAuthenticator(applicationConfiguration, jerseyClient);
        authenticationResource = new AuthResource(applicationConfiguration, clientService, tokenService, ptuiAuthenticator, oktaAuthenticator, entitlementsService, userService, rolesDao, ptuiUserService);

        client = Client.builder().clientId(ODEX).clientName("Test").clientSecret("Secret").clientType("Application").companyId(1000)
              .tokenExpiryType("InactivityTimeout").tokenTtl(3600).status("Active").build();

        clientResource.addClient(client);
    }

    @Rule
    public ResourceTestRule resources = ResourceTestRule.builder()
          .addResource(new AuthResource(applicationConfiguration, clientService, tokenService, ptuiAuthenticator, oktaAuthenticator, entitlementsService, userService, rolesDao, ptuiUserService))
          .addResource(new TestRedirectResource())
          .build();

    @Test
    public void OAuthResource() throws IOException {
        Token token = authenticationResource.authenticate(client.getClientId(), client.getClientSecret(), null, null, "session_key", "12345");
        assertTrue(token != null);

        if (token != null) {
            assertTrue(!Strings.isNullOrEmpty(token.getAccessToken()));
            String authorizationToken = token.getTokenType() + " " + token.getAccessToken();

            try {
                String response = resources.client().target("/sso")
                  .queryParam("partner", ODEX)
                      .request().header("Authorization", authorizationToken).get(String.class);

                System.out.println(response);
                String authKey = response.substring(response.indexOf("authcode=") + 9, response.indexOf("\"}"));
                authKey = "Bearer " + authKey;

                User validateUserResponse = resources.client().target("/validate-user")
                      .request().header("Authorization", authKey).get(User.class);

                assertTrue("John".equals(validateUserResponse.getFirstName()));
            } catch (WebApplicationException wae) {
                wae.printStackTrace();
                assertTrue(false);
            }
        }
    }
}
