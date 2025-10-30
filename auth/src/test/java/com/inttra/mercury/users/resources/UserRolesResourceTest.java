package com.inttra.mercury.users.resources;

import com.inttra.mercury.AuthServiceConfig;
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
import com.inttra.mercury.rps.service.RestrictedPartyScreeningService;
import com.inttra.mercury.security.CryptoLib;
import com.inttra.mercury.storedconfiguration.service.UIConfigurationService;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.persistence.InttraUserDao;
import com.inttra.mercury.users.persistence.UserDao;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapper;
import com.inttra.mercury.users.persistence.mapper.aurora.UserMapperReadOnly;
import com.inttra.mercury.users.persistence.mapper.oracle.InttraUserMapper;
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
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Integration test for UserRolesResource using AWS SDK 2.x and BaseMyBatisDynamoIT.
 */
@Category(IntegrationTest.class)
public class UserRolesResourceTest extends BaseMyBatisDynamoIT {

    protected static UserResource userResource;

    protected static UserRolesResource userRolesResource;

    protected static User expectedUserResult;

    protected static User expectedCustomerUserResult;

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

    protected static XlogService xlogService;

    protected static UIConfigurationService uiConfigurationService;

    static DomainWhiteListService domainWhiteListService;

    private static TokenDao tokenDao;
    private static DatabaseRepository<TokenWrapper, DefaultPartitionKey<String>> tokenRepository;

    @BeforeClass
    public static void setUp() throws Exception {
        // Start DynamoDB Local first
        startDynamoDb();
        
        // Setup MyBatis, MySQL, and Guice infrastructure
        setupMyBatisAndGuice(
                Arrays.asList(UserMapper.class, UserMapperReadOnly.class, EntitlementsMapper.class, 
                        PTUIUserMapper.class, PTUIUserMapperReadOnly.class, InttraUserMapper.class),
                List.of(),
                ServiceName.NETWORK_PARTICIPANT, ServiceName.AUTH
        );
        
        // Get DAOs and services from Guice
        userDao = getInstance(UserDao.class);
        emailValidator = new EmailValidator();
        ptuiUserService = getInstance(PTUIUserService.class);
        passwordValidator = getInstance(PasswordValidationService.class);
        xlogService = getInstance(XlogService.class);
        
        // Setup mocks
        domainWhiteListService = mock(DomainWhiteListService.class);
        uiConfigurationService = mock(UIConfigurationService.class);
        applicationConfiguration = mock(AuthServiceConfig.class);
        
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources("uri", "uri", "uri", "uri", "7", "uri", "7", "", ""));
        when(applicationConfiguration.getMailConfig()).thenReturn(MailConfig.builder().senderEmailAddress("raghul.nandagopal@inttra.com").build());
        when(applicationConfiguration.getOfacCheckType()).thenReturn("ACCUITY");
        when(domainWhiteListService.isWhitelistedDomain(any(String.class), any(Integer.class))).thenReturn(true);

        EmailSender templateEmailSender = mock(EmailSender.class);

        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(getINTTRAAdmin());

        PTUIUserMgmtService ptuiUserMgmtService = mock(PTUIUserMgmtService.class);
        final Random random = new Random(1000);
        when(ptuiUserMgmtService.createUser(any(User.class))).thenAnswer(new Answer<User>() {
            @Override
            public User answer(final InvocationOnMock invocation) throws Throwable {
                return User.builder().legacyUserId(random.nextInt(10000)).build();
            }
        });
        
        // Note: TokenService and UserService will be created in @Before after DynamoDB is set up
    }

    @Before
    public void setup() throws Exception {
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
        tokenService = new TokenService(tokenDao);
        
        // Create services that depend on TokenService (only once per test class)
        if (userService == null) {
            final PTUIUserMgmtService ptuiUserMgmtService = mock(PTUIUserMgmtService.class);
            final Random random = new Random(1000);
            when(ptuiUserMgmtService.createUser(any(User.class))).thenAnswer(new Answer<User>() {
                @Override
                public User answer(final InvocationOnMock invocation) throws Throwable {
                    return User.builder().legacyUserId(random.nextInt(10000)).build();
                }
            });
            
            final EmailSender templateEmailSender = mock(EmailSender.class);
            
            userService = new UserService(applicationConfiguration, userDao, getInstance(EntitlementsService.class), 
                    ptuiUserService, ptuiUserMgmtService, tokenService,
                    mock(AccuityValidationService.class), templateEmailSender, emailValidator, passwordValidator,
                    new CryptoLib(), xlogService, getInstance(InttraUserDao.class), 
                    mock(RestrictedPartyScreeningService.class), domainWhiteListService);

            userResource = new UserResource(userDao, userService,
                    getInstance(EntitlementsService.class), tokenService, ptuiUserService, 
                    uiConfigurationService, applicationConfiguration, templateEmailSender);

            user = User.builder().userId(1).firstName("Joe").surName("Coder").companyId(800002).loginName("joecoder@dev.org").legacyUserId(100)
                    .emailAddress("joe.coder@dev.org").primaryPhone("+1 (973) 906 3906").companyName("dev org")
                    .legacyRoles(Collections.singleton("3000"))
                    .lastLogin(new Date()).userStatus("ACTIVE").build();
            userRoles.add("NETWORK_USER");
            userRoles.add("OCEANSCHEDULE_USER");
            user.setRoles(userRoles);
            when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
            expectedUserResult = userResource.addUser(securityContext, user);

            final User tempUser = User.builder().firstName("John").surName("Smith").companyId(802444).loginName("john.smith@dev.org").userId(1212)
                    .emailAddress("john.smith@dev.org").primaryPhone("+1 (973) 906 3906").companyName("dev org").legacyUserId(120)
                    .legacyRoles(Collections.singleton("3000"))
                    .roles(Collections.singleton("COMPANY_USER_ADMIN"))
                    .lastLogin(new Date()).userStatus("ACTIVE").build();
            expectedCustomerUserResult = userResource.addUser(securityContext, tempUser);

            userIds = Arrays.asList(expectedUserResult.getUserId());

            assertTrue(expectedUserResult.getRoles().size() == 2);
            assertTrue(expectedUserResult.getNetworkParticipantId() == 121);
            userRolesResource = new UserRolesResource(applicationConfiguration, userDao, userService, ptuiUserMgmtService, ptuiUserService, uiConfigurationService);
        }
    }
    
    @After
    public void cleanup() {
        // Cleanup DynamoDB tables after each test
        teardownDynamoDb();
    }


    @Test
    public void getUserRoles() throws Exception {
        List<UserRole> userRolesResult = userRolesResource.getUserRoles(expectedUserResult.getUserId());
        assertTrue(userRolesResult.stream().anyMatch(role -> role.getRole().equalsIgnoreCase("NETWORK_USER")));
        assertTrue(userRolesResult.stream().anyMatch(role -> role.getRole().equalsIgnoreCase("OCEANSCHEDULE_USER")));
    }

    @Test
    public void addRoles() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        List<UserRole> rolesToAdd = Arrays.asList(UserRole.builder().role("800151").type("legacy").build(), UserRole.builder().role("800153").type("legacy").build());
        userRolesResource.addUserRole(securityContext, expectedUserResult.getLegacyUserId(), rolesToAdd);

        List<UserRole> userRolesResult = userRolesResource.getUserRoles(expectedUserResult.getUserId());
        assertEquals(5, userRolesResult.size());
        assertTrue(userRolesResult.stream().anyMatch(role -> role.getRole().equalsIgnoreCase("800151")));

        List<UserRole> rolesToRemove = Arrays.asList(UserRole.builder().role("800153").type("legacy").build());
        userRolesResource.addUserRole(securityContext, expectedUserResult.getLegacyUserId(), rolesToRemove);
        userRolesResult = userRolesResource.getUserRoles(expectedUserResult.getUserId());
        assertEquals(4, userRolesResult.size());
        assertFalse(userRolesResult.stream().anyMatch(role -> role.getRole().equalsIgnoreCase("800151")));
    }

    @Test
    public void addRolesAsInttraAdmin()  {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        List<UserRole> rolesToAdd = Arrays.asList(
                UserRole.builder().role("COMPANY_USER_ADMIN").type("new").build(),
                UserRole.builder().role("OCEANSCHEDULE_USER").type("new").build(),
                UserRole.builder().role("NETWORK_USER").type("new").build());
        when(securityContext.getUserPrincipal()).thenReturn(getINTTRAAdmin());
        userRolesResource.addUserRole(securityContext, expectedUserResult.getUserId(), rolesToAdd);
        List<UserRole> userRolesResult = userRolesResource.getUserRoles(expectedUserResult.getUserId());
        assertTrue(userRolesResult.stream().anyMatch(role -> role.getRole().equalsIgnoreCase("COMPANY_USER_ADMIN")));
    }

    @Test(expected = ForbiddenException.class)
    public void addRolesAsInttraAdminWhenE2proxyEnabledIsTrue()  {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        List<UserRole> rolesToAdd = Arrays.asList(
                UserRole.builder().role("COMPANY_USER_ADMIN").type("new").build(),
                UserRole.builder().role("OCEANSCHEDULE_USER").type("new").build(),
                UserRole.builder().role("NETWORK_USER").type("new").build());
        when(securityContext.getUserPrincipal()).thenReturn(getINTTRAAdmin());
        userRolesResource.addUserRole(securityContext, expectedUserResult.getUserId(), rolesToAdd);
    }

    @Test
    public void addRolesAsCustomerAdminFromSameCompany()  {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        List<UserRole> rolesToAdd = Arrays.asList(
                UserRole.builder().role("COMPANY_USER_ADMIN").type("new").build());
        when(securityContext.getUserPrincipal()).thenReturn(getCompanyAdmin(expectedCustomerUserResult.getCompanyId(), Integer.valueOf(expectedCustomerUserResult.getNetworkParticipantId())));
        userRolesResource.addUserRole(securityContext, expectedCustomerUserResult.getUserId(), rolesToAdd);
        List<UserRole> userRolesResult = userRolesResource.getUserRoles(expectedCustomerUserResult.getUserId());
        assertTrue(userRolesResult.stream().anyMatch(role -> role.getRole().equalsIgnoreCase("COMPANY_USER_ADMIN")));
    }

    @Test(expected = ForbiddenException.class)
    public void addRolesAsCustomerAdminFromSameCompanyWithUnAuthorizedRole()  {
        List<UserRole> rolesToAdd = Arrays.asList(
                UserRole.builder().role("COMPANY_USER_ADMIN").type("new").build(),
                UserRole.builder().role("NETWORK_ADMIN").type("new").build(),
                UserRole.builder().role("NETWORK_USER").type("new").build());
        when(securityContext.getUserPrincipal()).thenReturn(getCompanyAdmin(expectedUserResult.getCompanyId(), expectedUserResult.getNetworkParticipantId()));
        userRolesResource.addUserRole(securityContext, expectedUserResult.getUserId(), rolesToAdd);
    }

    @Test(expected = ForbiddenException.class)
    public void addRolesAsCustomerAdminFromDifferenceCompany()  {
        List<UserRole> rolesToAdd = Arrays.asList(
                UserRole.builder().role("COMPANY_USER_ADMIN").type("new").build(),
                UserRole.builder().role("NETWORK_ADMIN").type("new").build(),
                UserRole.builder().role("NETWORK_USER").type("new").build());
        when(securityContext.getUserPrincipal()).thenReturn(getCompanyAdmin(800000, 120));
        userRolesResource.addUserRole(securityContext, expectedUserResult.getUserId(), rolesToAdd);
    }

    @AfterClass
    public static void after() throws Exception {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        when(securityContext.getUserPrincipal()).thenReturn(getINTTRAAdmin());
        userRolesResource.deleteUserRoles(securityContext, expectedUserResult.getUserId());
        
        // Cleanup resources - stop DynamoDB and MySQL
        teardownMyBatis();
    }

    private static User getINTTRAAdmin() {
        return User.builder()
                .companyId(1000)
                .companyName("Inttra")
                .firstName("Test")
                .surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(Collections.singleton("NETWORK_ADMIN"))
                .build();
    }

    private User getCompanyAdmin(final int inttraCompanyId, final Integer networkParticipantId) {
        return User.builder()
                .companyId(inttraCompanyId)
                .companyName("Other company")
                .firstName("Test")
                .surName("User")
                .networkParticipantId(networkParticipantId)
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(Collections.singleton("COMPANY_USER_ADMIN"))
                .build();
    }
}
