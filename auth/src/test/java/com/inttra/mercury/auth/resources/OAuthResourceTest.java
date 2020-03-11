package com.inttra.mercury.auth.resources;

import com.inttra.mercury.auth.model.AuthRequest;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.TokenWrapper;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.persistence.RolesDao;
import com.inttra.mercury.auth.persistence.mapper.aurora.RolesMapper;
import com.inttra.mercury.auth.persistence.mapper.aurora.UserProfilePreferencesMapper;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.clients.persistence.ClientDao;
import com.inttra.mercury.clients.persistence.mapper.aurora.ClientMapper;
import com.inttra.mercury.clients.persistence.mapper.aurora.ClientMapperReadOnly;
import com.inttra.mercury.clients.providers.inttra.ClientService;
import com.inttra.mercury.clients.resources.ClientResource;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.MailConfig;
import com.inttra.mercury.config.PartnerDetail;
import com.inttra.mercury.config.SecurityResources;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.entitlements.model.Entitlement;
import com.inttra.mercury.entitlements.persistence.EntitlementsDao;
import com.inttra.mercury.entitlements.persistence.mapper.aurora.EntitlementsMapper;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.menus.service.I18nService;
import com.inttra.mercury.security.CryptoLib;
import com.inttra.mercury.sso.saml.services.idp.IdpService;
import com.inttra.mercury.sso.saml.services.sp.SpService;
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
import com.inttra.mercury.users.service.UserProfilePreferencesService;
import com.inttra.mercury.utils.email.EmailClient;
import com.inttra.mercury.utils.email.EmailSender;
import com.inttra.mercury.utils.email.EmailValidator;
import com.inttra.mercury.utils.templateengine.TemplateEngine;
import com.inttra.mercury.xlog.service.XlogService;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.assertj.core.util.Strings;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.ClientBuilder;
import java.io.IOException;
import java.util.Arrays;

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

    private static AuthResource authenticationResource;

    private static ApplicationConfiguration applicationConfiguration;

    private static javax.ws.rs.client.Client jerseyClient;

    private static EntitlementsService entitlementsService;

    private static UserService userService;

    private static RolesDao rolesDao;

    private static PTUIUserService ptuiUserService;

    private static EmailValidator emailValidator;

    private static PasswordValidationService passwordValidator;

    private static UserProfilePreferencesService userProfilePreferencesService;

    private static IdpService idpService;

    private static SpService spService;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            true,
            Arrays.asList(TokenWrapper.class),
            Arrays.asList(ClientMapper.class, ClientMapperReadOnly.class, UserMapper.class, UserMapperReadOnly.class,
                    EntitlementsMapper.class, RolesMapper.class, PTUIUserMapper.class, PTUIUserMapperReadOnly.class,
                    UserProfilePreferencesMapper.class),
            Arrays.asList(),
            ServiceName.NETWORK_PARTICIPANT, ServiceName.AUTH
    );
    @BeforeClass
    public static void OAuthResourceTest() {
        ClientDao clientDao = databaseRule.getInstance(ClientDao.class);
        UserDao userDao = databaseRule.getInstance(UserDao.class);
        EntitlementsService entitlementsService = databaseRule.getInstance(EntitlementsService.class);
        applicationConfiguration = mock(ApplicationConfiguration.class);
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources( "uri", "uri", "uri", "uri", "7", "uri", "7", "", "", ""));
        when(applicationConfiguration.getPartnerDetails()).thenReturn(Arrays.asList(new PartnerDetail(ODEX, "/redirect/validate", "simple")));
        when(applicationConfiguration.getMailConfig()).thenReturn(MailConfig.builder().senderEmailAddress("raghul.nandagopal@inttra.com").build());

        EmailClient emailClient = new EmailClient(applicationConfiguration);
        clientResource = new ClientResource(clientDao, new CryptoLib(), new EmailValidator(), emailClient, new TemplateEngine(), databaseRule.getInstance(EntitlementsService.class), databaseRule.getInstance(ClientService.class));
        tokenService = databaseRule.getInstance(TokenService.class);
        clientService = databaseRule.getInstance(ClientService.class);
        UserService userService = new UserService(applicationConfiguration, userDao, mock(EntitlementsService.class), mock(PTUIUserService.class), mock(PTUIUserMgmtService.class), tokenService,
                mock(AccuityValidationService.class), mock(EmailSender.class), mock(EmailValidator.class), mock(PasswordValidationService.class), new CryptoLib(),
                mock(XlogService.class));
        rolesDao = databaseRule.getInstance(RolesDao.class);
        ptuiUserService = databaseRule.getInstance(PTUIUserService.class);
        emailValidator = databaseRule.getInstance(EmailValidator.class);
        passwordValidator = databaseRule.getInstance(PasswordValidationService.class);
        idpService = mock(IdpService.class);
        spService = mock(SpService.class);

        EntitlementsDao entitlementsDao = mock(EntitlementsDao.class);
        when(entitlementsDao.getEntitlements(119)).thenReturn(Arrays.asList(Entitlement.builder().networkParticipantId(119).module("OceanSchedule").rootPath("oceanschedules").build()));

        entitlementsService = new EntitlementsService(entitlementsDao);

        jerseyClient = ClientBuilder.newClient();
        userProfilePreferencesService = databaseRule.getInstance(UserProfilePreferencesService.class);
        authenticationResource = new AuthResource(applicationConfiguration, clientService, tokenService, entitlementsService, userService, rolesDao, ptuiUserService, new I18nService(), userProfilePreferencesService, idpService, spService);

        client = Client.builder().clientId(ODEX).clientName("Test").clientSecret("Secret").clientType("Application").companyId(1000)
              .tokenExpiryType("InactivityTimeout").tokenTtl(3600).status("Active").build();

        clientResource.addClient(client);
    }

    @Rule
    public ResourceTestRule resources = ResourceTestRule.builder()
          .addResource(new AuthResource(applicationConfiguration, clientService, tokenService, entitlementsService, userService, rolesDao, ptuiUserService, new I18nService(), userProfilePreferencesService, idpService, spService))
          .addResource(new TestRedirectResource())
          .build();

    @Test
    public void OAuthResource() throws IOException {
        Token token = authenticationResource.authenticate(AuthRequest.builder().username("devtest@inttra.com").password("Password-1").grantType("password").build(), null);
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

                assertTrue("dev".equals(validateUserResponse.getFirstName()));
                assertTrue("test".equals(validateUserResponse.getSurName()));
                assertTrue(validateUserResponse.getCompanyId().equals(1000));
                assertTrue("devtest@inttra.com".equals(validateUserResponse.getEmailAddress()));
                assertTrue("+1 (123) 456 7890".equals(validateUserResponse.getPrimaryPhone()));
            } catch (WebApplicationException wae) {
                wae.printStackTrace();
                assertTrue(false);
            }
        }
    }
}
