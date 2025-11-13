package com.inttra.mercury.auth.resources;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.config.EnvironmentConfig;
import com.inttra.mercury.auth.model.AuthRequest;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.ContextSwitchRequest;
import com.inttra.mercury.auth.model.ContextSwitchType;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.TokenWrapper;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.persistence.RolesDao;
import com.inttra.mercury.auth.persistence.mapper.aurora.RolesMapper;
import com.inttra.mercury.auth.persistence.mapper.aurora.UserProfilePreferencesMapper;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.auth.persistence.TokenDao;
import com.inttra.mercury.base.BaseMyBatisDynamoIT;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.clients.model.ClientRole;
import com.inttra.mercury.clients.persistence.ClientDao;
import com.inttra.mercury.clients.persistence.mapper.aurora.ClientMapper;
import com.inttra.mercury.clients.persistence.mapper.aurora.ClientMapperReadOnly;
import com.inttra.mercury.clients.providers.inttra.ClientService;
import com.inttra.mercury.clients.resources.ClientResource;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.cloudsdk.email.api.EmailService;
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
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.utils.email.EmailClient;
import com.inttra.mercury.utils.email.EmailSender;
import com.inttra.mercury.utils.email.EmailValidator;
import com.inttra.mercury.utils.templateengine.TemplateEngine;
import com.inttra.mercury.xlog.service.XlogService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Integration test for AuthResource using AWS SDK 2.x DynamoDb
 * combined with MyBatis/MySQL infrastructure.
 */
@Category(IntegrationTest.class)
public class AuthResourceTest extends BaseMyBatisDynamoIT {

    public static final String ODEX = "odex_1";
    public static final String CLIENT_SECRET = "Secret";
    private static ClientResource clientResource;

    private static Client client;

    private static AuthResource authenticationResource;

    private static TokenService tokenService;

    private static ClientService clientService;

    private static UserService userService;

    private static AuthServiceConfig applicationConfiguration;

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

    private static final ObjectMapper objectMapper = new ObjectMapper();

    protected static SecurityContext securityContext;

    protected static Client newClientCreated;

    private static UIConfigurationService uiConfigurationService;

    static DomainWhiteListService domainWhiteListService;

    private static TokenDao tokenDao;
    private static DatabaseRepository<TokenWrapper, DefaultPartitionKey<String>> tokenRepository;

    @BeforeClass
    public static void before() {
        // Start DynamoDB Local first
        startDynamoDb();
        
        // Setup MyBatis, MySQL, and Guice infrastructure
        setupMyBatisAndGuice(
                Arrays.asList(ClientMapper.class, ClientMapperReadOnly.class, UserMapper.class, UserMapperReadOnly.class,
                        EntitlementsMapper.class, RolesMapper.class, PTUIUserMapper.class, PTUIUserMapperReadOnly.class,
                        UserProfilePreferencesMapper.class),
            List.of(),
                ServiceName.NETWORK_PARTICIPANT, ServiceName.AUTH
        );
        
        // Setup mocks and services that don't require DynamoDB
        domainWhiteListService= mock(DomainWhiteListService.class);
        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(123).companyId(1000).companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")))
                .build());

        ClientDao clientDao = getInstance(ClientDao.class);
        AuthServiceConfig appConfig = new AuthServiceConfig();
        appConfig.setMailConfig(MailConfig.builder().senderEmailAddress("raghul.nandagopal@inttra.com").build());
        EmailService mockEmailService = mock(EmailService.class);
        EmailClient emailClient = new EmailClient(appConfig, mockEmailService);
        clientResource = new ClientResource(clientDao, new CryptoLib(), new EmailValidator(), emailClient, new TemplateEngine(), getInstance(EntitlementsService.class), getInstance(ClientService.class));

        clientService = getInstance(ClientService.class);
        rolesDao = getInstance(RolesDao.class);

        entitlementsDao = mock(EntitlementsDao.class);
        when(entitlementsDao.getAllEntitlements())
                .thenReturn(Collections.singletonList(Entitlement.builder().networkParticipantId(1).module("OceanSchedule").rootPath("oceanschedules").build()));
        when(entitlementsDao.getEntitlements(1))
                .thenReturn(Collections.singletonList(Entitlement.builder().networkParticipantId(1).module("OceanSchedule").rootPath("oceanschedules").build()));

        entitlementsService = new EntitlementsService(entitlementsDao);

        ptuiUserService = getInstance(PTUIUserService.class);
        emailValidator = getInstance(EmailValidator.class);
        passwordValidator = getInstance(PasswordValidationService.class);
        idpService = mock(IdpService.class);
        spService = mock(SpService.class);

        uiConfigurationService = mock(UIConfigurationService.class);
        when(uiConfigurationService.getDomainSwitchFlag()).thenReturn(false);

        applicationConfiguration = mock(AuthServiceConfig.class);

        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources("uri", "uri", "uri", "uri", "7", "uri", "7", "", ""));
        when(applicationConfiguration.getPartnerDetails()).thenReturn(Arrays.asList(new PartnerDetail(ODEX, "/redirect/validate", "simple")));
        when(applicationConfiguration.getMailConfig()).thenReturn(MailConfig.builder().senderEmailAddress("raghul.nandagopal@inttra.com").build());
        when(applicationConfiguration.getOfacCheckType()).thenReturn("ACCUITY");
        when(applicationConfiguration.getEnvironmentConfig()).thenReturn(EnvironmentConfig.builder().loginPortalUrl("https://login.inttra.com").build());
        when(domainWhiteListService.isWhitelistedDomain(any(String.class),any(Integer.class))).thenReturn(true);

        jerseyClient = ClientBuilder.newClient();
    }

    @Before
    public void setupDynamoTables() {
        // Initialize instance DynamoDB clients from static clients
        initializeDynamoDbClients();
        
        // Create DynamoDB table and repository for TokenWrapper before each test
        createTable("token", TokenWrapper.class);
        
        final DynamoRepositoryConfig repositoryConfig = DynamoRepositoryConfig.builder()
                .domainType(TokenWrapper.class)
                .isFindAllUnpaginatedScanEnabled(true)
                .build();
        
        tokenRepository = new EnhancedDynamoRepository<>(
                dynamoDbClient,
                enhancedClient,
                "token",
                TokenWrapper.class,
                repositoryConfig
        );
        
        tokenDao = new TokenDao(tokenRepository);
        
        // Now create TokenService and dependent services
        if (tokenService == null) {
            tokenService = new TokenService(tokenDao);
        }
        
        // Create userService
        if (userService == null) {
            UserDao userDao = getInstance(UserDao.class);
            userService = new UserService(applicationConfiguration, userDao, mock(EntitlementsService.class), ptuiUserService, mock(PTUIUserMgmtService.class), tokenService,
                    mock(AccuityValidationService.class), mock(EmailSender.class), emailValidator, passwordValidator, new CryptoLib(),
                    mock(XlogService.class), mock(InttraUserDao.class), mock(RestrictedPartyScreeningService.class),domainWhiteListService);
        }
        
        // Create authenticationResource
        if (authenticationResource == null) {
            userProfilePreferencesService = getInstance(UserProfilePreferencesService.class);
            authenticationResource = new AuthResource(applicationConfiguration, clientService, tokenService, entitlementsService, userService, rolesDao, ptuiUserService, new I18nService(), userProfilePreferencesService, idpService, spService, uiConfigurationService);
        }
        
        // Create test client data once
        if (client == null) {
            client = Client.builder().clientId("3").clientName(ODEX).clientSecret(CLIENT_SECRET).clientType("Application").companyId(1000)
                  .tokenExpiryType("InactivityTimeout").tokenTtl(3600).status("Active").build();
            clientResource.addClient(client);
            clientResource.addClientRole(client.getClientId(), Arrays.asList(ClientRole.builder().clientId(client.getClientId()).role("NETWORK_USER").build(), ClientRole.builder().clientId(client.getClientId()).role("SUDO_ADMIN").build()));
            
            // register client
            Client newClient = Client.builder()
                    .clientName("TestClient")
                    .companyId(1000)
                    .emailAddress("test@inttra.com")
                    .roles(Arrays.asList("NETWORK_USER").stream().collect(Collectors.toSet()))
                    .build();
            newClientCreated = clientResource.registerClient(securityContext, newClient);
        }
    }
    
    @After
    public void cleanupDynamoTables() {
        // Cleanup DynamoDB tables after each test
        teardownDynamoDb();
    }

    @Test
    public void authenticateResourceOwnerGrantAndSessionKeyGrant() throws Exception {
        //First class User
        Token token = authenticationResource.authenticate(AuthRequest.builder().username("devtest@inttra.com").password("Password-1").grantType("password").build(), null);
        assertTrue(token != null);

        if (token != null) {
            assertTrue(!Strings.isNullOrEmpty(token.getAccessToken()));
        }

        //Legacy User
        Token token1 = authenticationResource.authenticate(AuthRequest.builder().username("CU200001").password("password").grantType("password").build(), null);
        assertTrue(token1 != null);

        if (token1 != null) {
            assertTrue(!Strings.isNullOrEmpty(token1.getAccessToken()));
        }
    }

    /**
     * Test that legacy users are not forced to migrate when booking is migrated. 
     * @throws Exception
     */
    @Test
    public void authenticate_NoForcedMigration() throws Exception {
        //Legacy User
        //Relies on users link to INTTRA CompanyID 119 & Booking Migration Flag.
        Token token1 = authenticationResource.authenticate(AuthRequest.builder().username("CU2000MIG").password("password").grantType("password").build(), null);
        assertTrue(token1 != null);
        
        if (token1.getForceSecurityUpgrade() != null) {
            assertFalse(token1.getForceSecurityUpgrade());
        }
        System.out.println("SCOPE: " + token1.getScope());
        
    }

    @Test
    public void validateTokenPassEntitlements() throws Exception {
        when(entitlementsDao.getEntitlements(119))
              .thenReturn(Arrays.asList(Entitlement.builder().networkParticipantId(1).module("OceanSchedule").rootPath("oceanschedules").build()));
        Token token = authenticationResource.authenticate(client.getClientId(), CLIENT_SECRET, "client_credentials");
        authenticationResource.validateToken(token.getAccessToken(), "oceanschedules");
        assertTrue(true);
    }

    @Test
    public void validateClientCredentialsGrantAndGetPrincipal() throws Exception {
        Token token = authenticationResource.authenticate(client.getClientId(), CLIENT_SECRET, "client_credentials");
        assertTrue(token != null);
        InttraPrincipal inttraPrincipal = authenticationResource.getPrincipal(token.getAccessToken(), null,null, null,null,null, mock(HttpServletRequest.class));
        assertEquals(new Integer(119), inttraPrincipal.getNetworkParticipantId());
    }

    @Test
    public void invalidateToken() throws Exception {
        Token token = authenticationResource.authenticate(client.getClientId(), client.getClientSecret(), "client_credentials");
        Token token1 = authenticationResource.validateToken(token.getAccessToken(), "oceanschedules");
        try {
            authenticationResource.invalidateToken(token1.getAccessToken(), mock(HttpServletRequest.class), mock(HttpServletResponse.class), false);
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
    public void invalidateTokenRedirect() throws Exception {
        Token token = authenticationResource.authenticate(client.getClientId(), client.getClientSecret(), "client_credentials");
        Token token1 = authenticationResource.validateToken(token.getAccessToken(), "oceanschedules");
        HttpServletResponse servletResponse = mock(HttpServletResponse.class);
        try {
            authenticationResource.invalidateToken(token1.getAccessToken(), mock(HttpServletRequest.class), servletResponse, true);
            assertTrue(true);
            verify(servletResponse, times(1)).sendRedirect(anyString());

        } catch (WebApplicationException wae) {
            assertTrue(false);
        }
    }

    @Test
    public void testOBO() throws Exception {
        when(entitlementsDao.getEntitlements("834286"))
                .thenReturn(Arrays.asList(Entitlement.builder().networkParticipantId(190).module("Network").rootPath("network").build()));

        Token token = authenticationResource.authenticate(client.getClientId(), client.getClientSecret(), "client_credentials");

        InttraPrincipal inttraPrincipal = authenticationResource.getPrincipal(token.getAccessToken(), null, null, null,null,null,mock(HttpServletRequest.class));
        assertEquals(new Integer(1000), inttraPrincipal.getCompanyId());

        InttraPrincipal inttraPrincipalSudo = authenticationResource.getPrincipal(token.getAccessToken(), "834286", "Network", null,null,null,mock(HttpServletRequest.class));
        assertEquals(new Integer(834286), inttraPrincipalSudo.getCompanyId());
        assertEquals(new Integer(190), inttraPrincipalSudo.getNetworkParticipantId());
        assertEquals(7, inttraPrincipalSudo.getRoles().size());
    }

    @Test
    public void validateUser() throws JsonProcessingException {
        Token token = authenticationResource.authenticate(AuthRequest.builder().username("devtest@inttra.com").password("Password-1").grantType("password").build(), null);
        assertNotNull(token);
        assertTrue(token.isValid());

        User user = authenticationResource.validateUser(token.getAccessToken());
        assertNotNull(user);
        assertEquals("dev", user.getFirstName());
        assertEquals(Integer.valueOf(100000), user.getUserId());
        assertEquals("test", user.getSurName());
        assertEquals("INTTRA", user.getCompanyName());
        assertEquals(Integer.valueOf(1000), user.getCompanyId());

    }

    @Test
    public void validateUser_AuthcodeToken() {
        User tempUser = userService.getUserById(100000);
        Token generatedAuthCodeToken = userService.generateToken(tempUser, "authorization_code");
        User user = authenticationResource.validateUser(generatedAuthCodeToken.getAccessToken());
        assertNotNull(user);
        assertEquals(Integer.valueOf(100000), user.getUserId());
        assertEquals(Integer.valueOf(1234567), user.getLegacyUserId());
        assertEquals("devtest@inttra.com", user.getLoginName());
        assertTrue(Strings.isNullOrEmpty(user.getFirstName()));
        assertTrue(Strings.isNullOrEmpty(user.getEmailAddress()));
        assertTrue(Strings.isNullOrEmpty(user.getCompanyName()));
        assertNull(user.getCompanyId());
        assertNull(user.getRoles());
        assertNull(user.getLegacyRoles());
    }

    @Test
    public void getAuthTokenPost_ForClient() {
        AuthRequest clientAuthRequest = AuthRequest.builder().clientId(newClientCreated.getClientId())
                .clientSecret(newClientCreated.getClientSecret()).grantType("client_credentials").build();
        Token token = authenticationResource.authenticate(clientAuthRequest, "en");
        assertNotNull(token);
        assertTrue(token.isValid());
        Client tokenClient = JsonSupport.fromJson(token.getPrincipalDetails(), Client.class);
        assertEquals(newClientCreated.getClientName(), tokenClient.getClientName());
        assertEquals(newClientCreated.getClientId(), tokenClient.getClientId());
        assertEquals(newClientCreated.getEmailAddress(), tokenClient.getEmailAddress());
    }

    @Test
    public void generateOneTimeToken() {
        Token token = authenticationResource.generateOneTimeTokenForUser(securityContext, 100000);
        Assert.assertNotNull(token);
        Assert.assertTrue(token.isValid());
        Assert.assertEquals(100000, token.getUserId());
    }

    @Test(expected = WebApplicationException.class)
    public void generateOneTimeTokenEx() {
        Token token = authenticationResource.generateOneTimeTokenForUser(securityContext, 101);
    }

    @Test
    public void testTokenGeneration() {
        Token token = authenticationResource.authenticate(AuthRequest.builder().username("devtest@inttra.com").password("Password-1").grantType("password").build(), null);
        Assert.assertNotNull(token);
        Assert.assertTrue(!Strings.isNullOrEmpty(token.getAccessToken()));
        Assert.assertTrue(!Strings.isNullOrEmpty(token.getScope()));
        Assert.assertTrue(token.getScope().contains("3004")); // legacy Role
        Assert.assertTrue(token.getScope().contains("3020")); // legacy Role
        Assert.assertTrue(token.getScope().contains("NETWORK_USER")); // Cloud Role

        // Legacy User
        Token tokenLegacyUser = authenticationResource.authenticate(AuthRequest.builder().username("CU200001").password("password").grantType("password").build(), null);
        Assert.assertNotNull(tokenLegacyUser);
        Assert.assertTrue(!Strings.isNullOrEmpty(tokenLegacyUser.getAccessToken()));
        Assert.assertTrue(!Strings.isNullOrEmpty(tokenLegacyUser.getScope()));
        Assert.assertTrue(tokenLegacyUser.getScope().contains("3004")); // legacy Role
        Assert.assertTrue(tokenLegacyUser.getScope().contains("3020")); // legacy Role
        Assert.assertTrue(tokenLegacyUser.getScope().contains("NETWORK_USER")); // Cloud Role
    }

    @Test(expected = WebApplicationException.class)
    public void testSwitchContext1() {
        /*
            Scenario
            1. LoggedIn User -> devtest@inttra.com with Network_user.
            2. Switch User -> devuser@inttra.com with 'Network_User' role.

            Expected result : SwitchContext is not allowed
            Throws WebApplication Exception with 403 (forbidden) error.
         */
        Token token = authenticationResource.authenticate(AuthRequest.builder().username("devtest@inttra.com").password("Password-1").grantType("password").build(), null);
        ContextSwitchRequest contextSwitchRequest = ContextSwitchRequest.builder()
                .contextSwitchType(ContextSwitchType.AdminUserSwitch)
                .switchCompanyId(1000)
                .switchLoginName("devuser@inttra.com")
                .build();

        Token switchContextToken = authenticationResource.switchContext(mock(SecurityContext.class), token.getAccessToken(), contextSwitchRequest);
    }

    @Test
    public void testSwitchContext2() {
        /*
            Scenario
            1. LoggedIn User -> devsudoadmin@inttra.com with 'SUDO_ADMIN'
            2. Switch User -> devtest@inttra.com with 'Network_User' role.

            Expected result : SwitchContext is allowed
         */
        Token token = authenticationResource.authenticate(AuthRequest.builder().username("devsudoadmin@inttra.com").password("Password-1").grantType("password").build(), null);
        ContextSwitchRequest contextSwitchRequest = ContextSwitchRequest.builder()
                .contextSwitchType(ContextSwitchType.AdminUserSwitch)
                .switchCompanyId(1000)
                .switchLoginName("devtest@inttra.com")
                .build();

        Token switchContextToken = authenticationResource.switchContext(mock(SecurityContext.class), token.getAccessToken(), contextSwitchRequest);
        Assert.assertNotNull(switchContextToken);
        Assert.assertFalse(Strings.isNullOrEmpty(switchContextToken.getAccessToken()));
        Assert.assertEquals(1000, switchContextToken.getSwitchCompanyId().intValue());
        Assert.assertEquals(1234567, switchContextToken.getSwitchUserId().intValue());
        Assert.assertEquals("devtest@inttra.com", switchContextToken.getSwitchLoginName());
        Assert.assertEquals("AdminUserSwitch", switchContextToken.getContextSwitchType());
    }

    @Test
    public void testSwitchContext3() {
        /*
            Scenario
            1. LoggedIn User -> devsuperadmin@inttra.com with 'SUDO_ADMIN' & 'SUPER_ADMIN'
            2. Switch User -> devtest@inttra.com with 'Network_User' role.

            Expected result : SwitchContext is allowed
         */
        Token token = authenticationResource.authenticate(AuthRequest.builder().username("devsuperadmin@inttra.com").password("Password-1").grantType("password").build(), null);
        ContextSwitchRequest contextSwitchRequest = ContextSwitchRequest.builder()
                .contextSwitchType(ContextSwitchType.AdminUserSwitch)
                .switchCompanyId(1000)
                .switchLoginName("devtest@inttra.com")
                .build();

        Token switchContextToken = authenticationResource.switchContext(mock(SecurityContext.class), token.getAccessToken(), contextSwitchRequest);
        Assert.assertNotNull(switchContextToken);
        Assert.assertFalse(Strings.isNullOrEmpty(switchContextToken.getAccessToken()));
        Assert.assertEquals(1000, switchContextToken.getSwitchCompanyId().intValue());
        Assert.assertEquals(1234567, switchContextToken.getSwitchUserId().intValue());
        Assert.assertEquals("devtest@inttra.com", switchContextToken.getSwitchLoginName());
        Assert.assertEquals("AdminUserSwitch", switchContextToken.getContextSwitchType());
    }

    @Test(expected = WebApplicationException.class)
    public void testSwitchContext4() {
        /*
            Scenario
            1. LoggedIn User -> devsudoadmin@inttra.com with 'SUDO_ADMIN'
            2. Switch User -> devsuperadmin@inttra.com with 'SUPER_ADMIN' role.

            Expected result : SwitchContext is not allowed
            Throws WebApplication Exception with 403 (forbidden) error.
         */

        User superAdminUser = userService.getUserByLogin("devsuperadmin@inttra.com");
        Token token = authenticationResource.authenticate(AuthRequest.builder().username("devsudoadmin@inttra.com").password("Password-1").grantType("password").build(), null);
        ContextSwitchRequest contextSwitchRequest = ContextSwitchRequest.builder()
                .contextSwitchType(ContextSwitchType.AdminUserSwitch)
                .switchCompanyId(1000)
                .switchLoginName(superAdminUser.getLoginName())
                .switchUserId(superAdminUser.getUserId())
                .build();

        Token switchContextToken = authenticationResource.switchContext(mock(SecurityContext.class), token.getAccessToken(), contextSwitchRequest);
    }

    @Test
    public void testSwitchContext5() {
        /*
            Scenario
            1. LoggedIn User -> devsuperadmin@inttra.com with 'SUPER_ADMIN' &  'SUDO_ADMIN'
            2. Switch User -> devsudoadmin@inttra.com with 'SUDO_ADMIN' role.

            Expected result : SwitchContext is allowed
         */
        Token token = authenticationResource.authenticate(AuthRequest.builder().username("devsuperadmin@inttra.com").password("Password-1").grantType("password").build(), null);
        ContextSwitchRequest contextSwitchRequest = ContextSwitchRequest.builder()
                .contextSwitchType(ContextSwitchType.AdminUserSwitch)
                .switchCompanyId(1000)
                .switchLoginName("devsudoadmin@inttra.com")
                .build();

        Token switchContextToken = authenticationResource.switchContext(mock(SecurityContext.class), token.getAccessToken(), contextSwitchRequest);
        Assert.assertNotNull(switchContextToken);
        Assert.assertFalse(Strings.isNullOrEmpty(switchContextToken.getAccessToken()));
        Assert.assertEquals(1000, switchContextToken.getSwitchCompanyId().intValue());
        Assert.assertEquals("devsudoadmin@inttra.com", switchContextToken.getSwitchLoginName());
        Assert.assertEquals("AdminUserSwitch", switchContextToken.getContextSwitchType());
    }

    @Test
    public void testSwitchContext6() {
        /*
            Scenario
            1. LoggedIn User -> devsuperadmin@inttra.com with 'SUPER_ADMIN' &  'SUDO_ADMIN'
            2. Switch User -> devsuperadmin2@inttra.com with 'SUPER_ADMIN' &  'SUDO_ADMIN'

            Expected result : SwitchContext is allowed
         */
        Token token = authenticationResource.authenticate(AuthRequest.builder().username("devsuperadmin@inttra.com").password("Password-1").grantType("password").build(), null);
        ContextSwitchRequest contextSwitchRequest = ContextSwitchRequest.builder()
                .contextSwitchType(ContextSwitchType.AdminUserSwitch)
                .switchCompanyId(1000)
                .switchLoginName("devsuperadmin2@inttra.com")
                .build();

        Token switchContextToken = authenticationResource.switchContext(mock(SecurityContext.class), token.getAccessToken(), contextSwitchRequest);
        Assert.assertNotNull(switchContextToken);
        Assert.assertFalse(Strings.isNullOrEmpty(switchContextToken.getAccessToken()));
        Assert.assertEquals(1000, switchContextToken.getSwitchCompanyId().intValue());
        Assert.assertEquals("devsuperadmin2@inttra.com", switchContextToken.getSwitchLoginName());
        Assert.assertEquals("AdminUserSwitch", switchContextToken.getContextSwitchType());
    }

    @Test(expected = WebApplicationException.class)
    public void testLoginEx1() throws IOException, URISyntaxException {
        String authToken = UUID.randomUUID().toString();
        authenticationResource.login(authToken, null, null, null, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testLoginEx2() throws IOException, URISyntaxException {
        Token authToken = getValidToken();
        HttpServletRequest httpServletRequest =  mock(HttpServletRequest.class);
        when(httpServletRequest.getRequestURL()).thenReturn(new StringBuffer("https://api.inttra.com/auth/login"));

        HttpServletResponse httpServletResponse = mock(HttpServletResponse.class);
        authenticationResource.login(authToken.getAccessToken(), false, new String(Base64.getUrlEncoder().encode("https://www.google.com".getBytes())), httpServletRequest, httpServletResponse);
    }

    @Test
    public void testLoginInttraToE2open() throws IOException, URISyntaxException {
        Token authToken = getValidToken();
        HttpServletRequest httpServletRequest =  mock(HttpServletRequest.class);
        when(httpServletRequest.getRequestURL()).thenReturn(new StringBuffer("https://api.inttra.com/auth/login"));

        HttpServletResponse httpServletResponse = mock(HttpServletResponse.class);
        Response response = authenticationResource.login(authToken.getAccessToken(), null, null, httpServletRequest, httpServletResponse);
        verify(httpServletResponse, times(3)).addCookie(any(Cookie.class));
        Assert.assertNotNull(response);
        Assert.assertNotNull(response.getLocation());
        String expectedURL = String.format("https://api.inttra.e2open.com/auth/login?syncdomain=false&authorization=%s&redirectUrl=%s", authToken.getAccessToken(), "");
        Assert.assertEquals(expectedURL, response.getLocation().toString());
    }

    @Test
    public void testLoginInttraToE2open_protocolUpdate() throws IOException, URISyntaxException {
        Token authToken = getValidToken();
        HttpServletRequest httpServletRequest =  mock(HttpServletRequest.class);
        when(httpServletRequest.getRequestURL()).thenReturn(new StringBuffer("http://api.inttra.com/auth/login"));

        HttpServletResponse httpServletResponse = mock(HttpServletResponse.class);
        Response response = authenticationResource.login(authToken.getAccessToken(), null, null, httpServletRequest, httpServletResponse);
        verify(httpServletResponse, times(3)).addCookie(any(Cookie.class));
        Assert.assertNotNull(response);
        Assert.assertNotNull(response.getLocation());
        String expectedURL = String.format("https://api.inttra.e2open.com/auth/login?syncdomain=false&authorization=%s&redirectUrl=%s", authToken.getAccessToken(), "");
        Assert.assertEquals(expectedURL, response.getLocation().toString());
    }

    @Test
    public void testLoginE2openToInttra() throws IOException, URISyntaxException {
        Token authToken = getValidToken();
        HttpServletRequest httpServletRequest =  mock(HttpServletRequest.class);
        when(httpServletRequest.getRequestURL()).thenReturn(new StringBuffer("https://api.inttra.e2open.com/auth/login"));

        HttpServletResponse httpServletResponse = mock(HttpServletResponse.class);
        Response response = authenticationResource.login(authToken.getAccessToken(), null, null, httpServletRequest, httpServletResponse);
        verify(httpServletResponse, times(3)).addCookie(any(Cookie.class));
        Assert.assertNotNull(response);
        Assert.assertNotNull(response.getLocation());
        String expectedURL = String.format("https://api.inttra.com/auth/login?syncdomain=false&authorization=%s&redirectUrl=%s", authToken.getAccessToken(), "");
        Assert.assertEquals(expectedURL, response.getLocation().toString());
    }

    @Test
    public void testLoginToApp() throws IOException, URISyntaxException {
        Token authToken = getValidToken();
        HttpServletRequest httpServletRequest =  mock(HttpServletRequest.class);
        when(httpServletRequest.getRequestURL()).thenReturn(new StringBuffer("https://api.inttra.e2open.com/auth/login"));

        HttpServletResponse httpServletResponse = mock(HttpServletResponse.class);
        Response response = authenticationResource.login(authToken.getAccessToken(), false, new String(Base64.getUrlEncoder().encode("https://ship.inttra.com".getBytes())), httpServletRequest, httpServletResponse);
        verify(httpServletResponse, times(3)).addCookie(any(Cookie.class));
        Assert.assertNotNull(response);
        Assert.assertNotNull(response.getLocation());
        Assert.assertTrue(response.getLocation().toString().contains("https://ship.inttra.com"));
    }

    private Token getValidToken() {
        return authenticationResource.authenticate(AuthRequest.builder().username("devtest@inttra.com").password("Password-1").grantType("password").build(), null);
    }


    @AfterClass
    public static void after() {
        clientResource.deleteClient(client.getClientId());
    }

}
