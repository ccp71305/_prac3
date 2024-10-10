package com.inttra.mercury.auth.providers.inttra;

import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.model.AuthRequest;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.TokenWrapper;
import com.inttra.mercury.auth.persistence.RolesDao;
import com.inttra.mercury.auth.persistence.mapper.aurora.RolesMapper;
import com.inttra.mercury.auth.persistence.mapper.aurora.UserProfilePreferencesMapper;
import com.inttra.mercury.auth.resources.AuthResource;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.clients.model.ClientRole;
import com.inttra.mercury.clients.persistence.ClientDao;
import com.inttra.mercury.clients.persistence.mapper.aurora.ClientMapper;
import com.inttra.mercury.clients.persistence.mapper.aurora.ClientMapperReadOnly;
import com.inttra.mercury.clients.providers.inttra.ClientService;
import com.inttra.mercury.clients.resources.ClientResource;
import com.inttra.mercury.config.MailConfig;
import com.inttra.mercury.config.PartnerDetail;
import com.inttra.mercury.config.SecurityResources;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.entitlements.model.Entitlement;
import com.inttra.mercury.entitlements.persistence.EntitlementsDao;
import com.inttra.mercury.entitlements.persistence.mapper.aurora.EntitlementsMapper;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.menus.service.I18nService;
import com.inttra.mercury.rps.service.RestrictedPartyScreeningService;
import com.inttra.mercury.security.CryptoLib;
import com.inttra.mercury.sso.saml.services.idp.IdpService;
import com.inttra.mercury.sso.saml.services.sp.SpService;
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
import com.inttra.mercury.users.service.UserProfilePreferencesService;
import com.inttra.mercury.utils.email.EmailClient;
import com.inttra.mercury.utils.email.EmailSender;
import com.inttra.mercury.utils.email.EmailValidator;
import com.inttra.mercury.utils.templateengine.TemplateEngine;
import com.inttra.mercury.xlog.service.XlogService;
import jakarta.ws.rs.client.ClientBuilder;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class TokenServiceTest {

    public static final String ODEX = "odex_1";

    public static final String CLIENT_SECRET = "Secret";

    private static ClientResource clientResource;

    private static Client client;

    private static AuthResource authenticationResource;

    private static TokenService tokenService;

    private static ClientService clientService;

    private static UserService userService;

    private static jakarta.ws.rs.client.Client jerseyClient;

    private static EntitlementsService entitlementsService;
    private static EntitlementsDao entitlementsDao;
    private static RolesDao rolesDao;

    private static PTUIUserService ptuiUserService;

    private static EmailValidator emailValidator;

    private static PasswordValidationService passwordValidator;

    private static UserProfilePreferencesService userProfilePreferencesService;

    private static IdpService idpService;

    private static SpService spService;

    private static UIConfigurationService uiConfigurationService;

    static DomainWhiteListService domainWhiteListService;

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
    public static void before() {
        ClientDao clientDao = databaseRule.getInstance(ClientDao.class);
        UserDao userDao = databaseRule.getInstance(UserDao.class);
        AuthServiceConfig applicationConfiguration = new AuthServiceConfig();
        applicationConfiguration.setMailConfig(MailConfig.builder().senderEmailAddress("raghul.nandagopal@inttra.com").build());
        EmailClient emailClient = new EmailClient(applicationConfiguration);
        clientResource = new ClientResource(clientDao, new CryptoLib(), new EmailValidator(), emailClient, new TemplateEngine(), databaseRule.getInstance(EntitlementsService.class), databaseRule.getInstance(ClientService.class));

        tokenService = databaseRule.getInstance(TokenService.class);
        clientService = databaseRule.getInstance(ClientService.class);
        rolesDao = databaseRule.getInstance(RolesDao.class);

        entitlementsDao = mock(EntitlementsDao.class);
        entitlementsService = new EntitlementsService(entitlementsDao);

        ptuiUserService = databaseRule.getInstance(PTUIUserService.class);
        emailValidator = databaseRule.getInstance(EmailValidator.class);
        passwordValidator = databaseRule.getInstance(PasswordValidationService.class);

        uiConfigurationService = mock(UIConfigurationService.class);

        idpService = mock(IdpService.class);
        spService = mock(SpService.class);
        domainWhiteListService= mock(DomainWhiteListService.class);
        applicationConfiguration = mock(AuthServiceConfig.class);

        when(entitlementsDao.getEntitlements(1))
                .thenReturn(Arrays.asList(Entitlement.builder().networkParticipantId(1).module("OceanSchedule").rootPath("oceanschedules").build()));

        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources("uri", "uri", "uri", "uri", "7", "uri", "7", "", ""));
        when(applicationConfiguration.getPartnerDetails()).thenReturn(Arrays.asList(new PartnerDetail(ODEX, "/redirect/validate", "simple")));
        when(applicationConfiguration.getMailConfig()).thenReturn(MailConfig.builder().senderEmailAddress("raghul.nandagopal@inttra.com").build());
        when(applicationConfiguration.getOfacCheckType()).thenReturn("RPS");
        when(domainWhiteListService.isWhitelistedDomain(any(String.class),any(Integer.class))).thenReturn(true);

        jerseyClient = ClientBuilder.newClient();

        userService = new UserService(applicationConfiguration, userDao, mock(EntitlementsService.class), mock(PTUIUserService.class), mock(PTUIUserMgmtService.class), tokenService,
                mock(AccuityValidationService.class), mock(EmailSender.class), emailValidator, passwordValidator, new CryptoLib(),
                mock(XlogService.class), mock(InttraUserDao.class), mock(RestrictedPartyScreeningService.class),domainWhiteListService);

        userProfilePreferencesService = databaseRule.getInstance(UserProfilePreferencesService.class);

        authenticationResource = new AuthResource(applicationConfiguration, clientService, tokenService, entitlementsService, userService, rolesDao, ptuiUserService, new I18nService(), userProfilePreferencesService, idpService, spService, uiConfigurationService);
        client = Client.builder().clientId("3").clientName(ODEX).clientSecret(CLIENT_SECRET).clientType("Application").companyId(1000)
                .tokenExpiryType("InactivityTimeout").tokenTtl(3600).status("Active").build();
        clientResource.addClient(client);
        clientResource.addClientRole(client.getClientId(), Arrays.asList(ClientRole.builder().clientId(client.getClientId()).role("NETWORK_USER").build()));
/*
        User user = User.builder().firstName("Joe").surName("Coder").networkParticipantId(1).loginName("devtest@inttra.com").companyId(1000)
                .emailAddress("devtest@inttra.com").primaryPhone("+1 (973) 906 3906").companyName("dev org").build();

        Set<String> roles = new HashSet<>();
        roles.add("NETWORK_USER");
        roles.add("OCEANSCHEDULE_USER");

        user.setRoles(roles);
        userService.createInttraUser(user);*/
    }

    @Test
    public void generateToken() throws Exception {
        Token token = authenticationResource.authenticate(AuthRequest.builder().username("devtest@inttra.com").password("Password-1").grantType("password").build(), null);
        Token token1 = tokenService.validateToken(token.getAccessToken());

        assertTrue(token1.isValid());
    }

    @Test
    public void validateToken() throws Exception {
    }

}
