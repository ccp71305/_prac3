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
import com.inttra.mercury.entitlements.model.Entitlement;
import com.inttra.mercury.entitlements.persistence.mapper.aurora.EntitlementsMapper;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.rps.service.RestrictedPartyScreeningService;
import com.inttra.mercury.security.CryptoLib;
import com.inttra.mercury.storedconfiguration.service.UIConfigurationService;
import com.inttra.mercury.users.model.InttraCurrentUser;
import com.inttra.mercury.users.model.MigrateUserRequest;
import com.inttra.mercury.users.model.UserCompany;
import com.inttra.mercury.users.model.UserRole;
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
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.inttra.mercury.users.resources.UserResource.COMPANY_USER_ADMIN;
import static com.inttra.mercury.users.resources.UserResource.EBL_PROVIDER_ROLES;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Integration test for UserResource using AWS SDK 2.x and BaseMyBatisDynamoIT.
 */
@Category(IntegrationTest.class)
public class UserResourceTest extends BaseMyBatisDynamoIT {

    public static final String USER_ALREADY_EXISTS_ERROR_MESSAGE = "User Already Exists";
    public static final String MISSING_COMPANY_ID_ERROR_MESSAGE = "Missing Company Id";
    public static final String EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE = "Email Address should be valid";
    public static final String SECONDARY_EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE = "Secondary Email should be valid";
    public static final String USER_CREATION_FAILED_ERROR_MESSAGE = "User Creation Failed";

    protected static UserResource userResource;

    protected static User expectedUserResult;

    protected static Set<String> userRoles = new HashSet<>();

    protected static List<Integer> userIds;

    protected static UserDao userDao;

    protected static UserService userService;

    protected static EmailValidator emailValidator;

    protected static TokenService tokenService;

    protected static User user;

    protected static User user2; // external IDP user

    protected static User userCompanyA; // non-inttra user
    
    protected static User userCompanyA2;

    protected static User userCompanyB; // non-inttra user

    protected static AuthServiceConfig applicationConfiguration;

    protected  static PTUIUserService ptuiUserService;

    protected static PasswordValidationService passwordValidator;

    protected static SecurityContext securityContext;

    protected static SecurityContext securityContext1;

    protected static XlogService xlogService;

    protected static InttraUserDao inttraUserDao;

    protected static ValidatorFactory validatorFactory;

    protected static Validator validator;

    static DomainWhiteListService domainWhiteListService;

    protected static UIConfigurationService uiConfigurationService;
    
    private static TokenDao tokenDao;

    @BeforeClass
    public static void setUpClass() throws Exception {
        startDynamoDb();
        setupMyBatisAndGuice(
                Arrays.asList(UserMapper.class, UserMapperReadOnly.class, EntitlementsMapper.class,
                        PTUIUserMapper.class, PTUIUserMapperReadOnly.class),
                Arrays.asList(),
                ServiceName.NETWORK_PARTICIPANT, ServiceName.AUTH);

        // Initialize services and resources once for all tests
        userDao = getInstance(UserDao.class);
        emailValidator = new EmailValidator();
        ptuiUserService = getInstance(PTUIUserService.class);
        passwordValidator = getInstance(PasswordValidationService.class);
        xlogService = getInstance(XlogService.class);
        uiConfigurationService = mock(UIConfigurationService.class);
        inttraUserDao = mock(InttraUserDao.class);
        domainWhiteListService = mock(DomainWhiteListService.class);
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();

        applicationConfiguration = mock(AuthServiceConfig.class);
        when(applicationConfiguration.getSecurityResources()).thenReturn(new SecurityResources("uri", "uri", "uri", "uri", "7", "uri", "7", "", ""));
        when(applicationConfiguration.getMailConfig()).thenReturn(MailConfig.builder().senderEmailAddress("raghul.nandagopal@inttra.com").build());
        when(applicationConfiguration.getOfacCheckType()).thenReturn("ACCUITY");
        when(domainWhiteListService.isWhitelistedDomain(any(String.class), any(Integer.class))).thenReturn(true);

        securityContext = getSecurityContext(123, 1000, new HashSet<>(Arrays.asList("NETWORK_ADMIN")));
        securityContext1 = getSecurityContext(1234, 1000, new HashSet<>(Arrays.asList("USER_MGMT_ADMIN")));

        userRoles.add("NETWORK_USER");
        userRoles.add("OCEANSCHEDULE_USER");
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
    }

    @Before
    public void setUpTest() throws Exception {
        // Initialize DynamoDB for each test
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

        // Update userService and userResource with the new tokenService
        final EmailSender templateEmailSender = mock(EmailSender.class);
        final EntitlementsService entitlementsService = mock(EntitlementsService.class);
        final PTUIUserMgmtService ptuiUserMgmtService = mock(PTUIUserMgmtService.class);
        
        // Re-setup mocks for entitlements
        final Entitlement entitlement = Entitlement.builder().module("Network").build();
        final List<Entitlement> entitlements = Arrays.asList(entitlement);
        when(entitlementsService.getEntitlements(1000)).thenReturn(entitlements);
        when(entitlementsService.getEntitlements("1000")).thenReturn(entitlements);
        when(entitlementsService.getEntitlements("800000")).thenReturn(entitlements);
        when(entitlementsService.getEntitlements("800002")).thenReturn(entitlements);
        when(entitlementsService.getEntitlements("879888")).thenReturn(entitlements);
        when(entitlementsService.getEntitlements("834286")).thenReturn(entitlements);
        when(entitlementsService.getEntitlements("806707")).thenReturn(entitlements);
        when(entitlementsService.getEntitlements("809056")).thenReturn(entitlements);
        when(entitlementsService.isCompanyEBillOfLadingProvider(879888)).thenReturn(true);
        
        when(ptuiUserMgmtService.createUser(any(User.class))).thenAnswer(new Answer<User>() {
            private final Random random = new Random();
            @Override
            public User answer(final InvocationOnMock invocation) throws Throwable {
                return User.builder().legacyUserId(random.nextInt(50000)).build();
            }
        });

        userService = new UserService(applicationConfiguration, userDao, entitlementsService, ptuiUserService, ptuiUserMgmtService, tokenService,
                mock(AccuityValidationService.class), templateEmailSender, emailValidator, passwordValidator, new CryptoLib(), xlogService, inttraUserDao, mock(RestrictedPartyScreeningService.class), domainWhiteListService);

        userResource = new UserResource(userDao, userService, entitlementsService, tokenService, ptuiUserService, uiConfigurationService, applicationConfiguration, templateEmailSender);
        
        // Create users with real TokenService after DynamoDB is initialized
        if (user == null) {
            createUser();
            user2 = createUser(1000, "joe.coder@e2open.com", "joecoder", "E2OPEN");
            userCompanyA = createUser(800000, "bill.coder@dhl.com", "bill.coder@dhl.com", "INTTRA");
            userCompanyA2 = createUser(800000, "cassy.coder@dhl.com", "cassy.coder@dhl.com", "INTTRA");
            userCompanyB = createUser(800002, "max.coder@flexport.com", "max.coder@flexport.com", "INTTRA");
        }
    }

    @After
    public void tearDown() {
        teardownDynamoDb();
    }

    @AfterClass
    public static void tearDownClass() {
        teardownMyBatis();
    }

    private static SecurityContext getSecurityContext(int userId, int companyId, Set<String> roles) {
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(userId).companyId(companyId).companyName("Inttra")
                .firstName("Test").surName("User")
                .entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking")))
                .roles(roles)
                .legacyUserId(userId)
                .build());
        return securityContext;
    }

    private static void createUser() {
        user = User.builder().userId(1).firstName("Joe").surName("Coder").companyId(1000).loginName("joecoder@dev.org")
                .emailAddress("joe.coder@dev.org").primaryPhone("+1 (973) 906 3906").companyName("dev org").lastLogin(new Date()).userStatus("ACTIVE").build();
        user.setRoles(userRoles);
        user.setLegacyRoles(Collections.singleton("3000"));
        expectedUserResult = userResource.addUser(securityContext, user);
        user.setLoginName(expectedUserResult.getLoginName());
        userIds = Arrays.asList(expectedUserResult.getUserId());

        assertTrue(expectedUserResult.getRoles().size() == 2);
        assertTrue(expectedUserResult.getLegacyRoles().size() == 1);
        assertTrue(expectedUserResult.getNetworkParticipantId() == 119);
    }

    private static User createUser(int companyId, String email, String loginName, String idp) {
        System.out.println("UserResource" + userResource);
        User user = User.builder().firstName("Joe").surName("Coder").companyId(companyId).loginName(loginName)
                .emailAddress(email).primaryPhone("+1 (973) 906 3906").companyName("dev org").lastLogin(new Date()).userStatus("ACTIVE").idpProvider(idp).build();
        user.setRoles(userRoles);
        user.setLegacyRoles(Collections.singleton("3000"));
        return userResource.addUser(securityContext, user);
    }

    @Test
    public void updateUser() throws Exception {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        user.setFirstName("");
        user.setSurName("");

        try {
            userResource.updateUser(securityContext1, user, user.getUserId());
            assertTrue(false);
        } catch (WebApplicationException wae) {
            assertTrue(400 == wae.getResponse().getStatus());
        }

        user.setFirstName("Joe");
        user.setSurName("Co");

        user.setEmailAddress("sdbsd");

        try {
            userResource.updateUser(securityContext1, user, user.getUserId());
            assertTrue(false);
        } catch (WebApplicationException wae) {
            assertTrue(400 == wae.getResponse().getStatus());
        }

        user.setEmailAddress("sdbsd@asd.com");
        user.setSecondaryEmailAddress("asdf");

        try {
            userResource.updateUser(securityContext1, user, user.getUserId());
            assertTrue(false);
        } catch (WebApplicationException wae) {
            assertTrue(400 == wae.getResponse().getStatus());
        }

        user.setSecondaryEmailAddress("a@b.com");

        User updatedUser = userResource.updateUser(securityContext1, user, user.getUserId());
        assertTrue(updatedUser.getFirstName().equals("Joe"));
        assertTrue(updatedUser.getSurName().equals("Co"));

        // LoginName and EmailAddress is not updated.
        user2.setLoginName("joecoder4");
        user2.setEmailAddress("testemail@email.com");
        updatedUser = userResource.updateUser(securityContext1, user2, user2.getUserId());
        assertEquals("joecoder", updatedUser.getLoginName());
        assertEquals("joe.coder@e2open.com", updatedUser.getEmailAddress());

        user.setIdpProvider("E2OPEN"); // New IDP Provider
        try {
            userResource.updateUser(securityContext1, user, user.getUserId());
            assertTrue(true);
        } catch (WebApplicationException wae) {
            assertTrue(403 == wae.getResponse().getStatus());
        }

        securityContext1 = getSecurityContext(1234,1000, new HashSet<>(Arrays.asList("USER_MGMT_ADMIN")));
        expectedUserResult = userResource.updateUser(securityContext1, user, user.getUserId());

    }

    @Test
    public void validateBeforeCreate() throws Exception {
        userRoles.add("NETWORK_USER");
        userRoles.add("OCEANSCHEDULE_USER");
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        User user = User.builder().firstName("test").surName("me").secondaryEmailAddress("test").companyId(802441)
                .primaryPhone("+1 (973) 906 3906").companyName("dev org").roles(userRoles).legacyRoles(Collections.singleton("3000")).build();
        try {
            userResource.addUser(securityContext, user);
        } catch (WebApplicationException wae) {
            assertTrue(400 == wae.getResponse().getStatus());
        }

        user.setLoginName("sdbsd");

        try {
            userResource.addUser(securityContext, user);
        } catch (WebApplicationException wae) {
            assertTrue(400 == wae.getResponse().getStatus());
            //assertTrue(wae.getMessage().equals(MISSING_COMPANY_ID_ERROR_MESSAGE));
        }

        user.setCompanyId(1000);
        user.setLoginName("joecoder@dev.org");
        user.setRoles(Collections.singleton("USER_MGMT_ADMIN"));

        try {
            userResource.addUser(securityContext, user);
        } catch (WebApplicationException wae) {
            assertTrue(400 == wae.getResponse().getStatus());
            assertTrue(wae.getMessage().equals(USER_ALREADY_EXISTS_ERROR_MESSAGE));
        }

        user.setLoginName("a@b.com");
        user.setEmailAddress("abc");

        try {
            userResource.addUser(securityContext, user);
        } catch (WebApplicationException wae) {
            assertTrue(400 == wae.getResponse().getStatus());
            assertTrue(wae.getMessage().equals(EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE));
        }

        user.setEmailAddress("sa@ba.com");
        user.setSecondaryEmailAddress("bhah");

        try {
            userResource.addUser(securityContext, user);
        } catch (WebApplicationException wae) {
            assertTrue(400 == wae.getResponse().getStatus());
            assertTrue(wae.getMessage().equals(SECONDARY_EMAIL_SHOULD_BE_A_VALID_EMAIL_ADDRESS_ERROR_MESSAGE));
        }

        user.setSecondaryEmailAddress("a@b.com");

        user.setRoles(userRoles);

        try {
            userResource.addUser(securityContext, user);
        } catch (WebApplicationException wae) {
            try {
                userService.getUserByLogin(user.getLoginName());
                assertTrue(false);
            } catch (WebApplicationException ex) {
                assertTrue(true);
            }
            assertTrue(500 == wae.getResponse().getStatus());
            assertTrue(wae.getMessage().equals(USER_CREATION_FAILED_ERROR_MESSAGE));
        }

    }

    @Test
    public void getUser_Self() {
        //INTTRA User
        User user = userResource.getUser(securityContext, expectedUserResult.getUserId());
        assertEquals(expectedUserResult.getLoginName(), user.getLoginName());

        //Non INTTRA User
        SecurityContext userAContext = getSecurityContext(userCompanyA.getUserId(),userCompanyA.getCompanyId(), new HashSet<>(Arrays.asList("BOOKING_USER")));
        user = userResource.getUser(userAContext, userCompanyA.getUserId());
        assertEquals(userCompanyA.getLoginName(), user.getLoginName());
    }
    
    @Test
    public void getUser_INTTRA() {
        //INTTRA User
        User user = userResource.getUser(securityContext, userCompanyA.getUserId());
        assertEquals(userCompanyA.getLoginName(), user.getLoginName());
        
        //INTTRA user with Network Admin can see all users.
        user = userResource.getUser(securityContext, userCompanyB.getUserId());
        assertEquals(userCompanyB.getLoginName(), user.getLoginName());

    }
    
    @Test 
    public void getUser_NonINTTRA_CompanyAdmin() {
        SecurityContext userAContext = getSecurityContext(userCompanyA.getUserId(), userCompanyA.getCompanyId(), new HashSet<>(Arrays.asList(COMPANY_USER_ADMIN)));

        user = userResource.getUser(userAContext, userCompanyA2.getUserId());
        assertEquals(userCompanyA2.getLoginName(), user.getLoginName());


        userAContext = getSecurityContext(userCompanyA.getUserId(), userCompanyA.getCompanyId(), new HashSet<>(Arrays.asList("BOOKING_USER")));
        try {
            user = userResource.getUser(userAContext, userCompanyA2.getUserId());
            fail();
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.FORBIDDEN.getStatusCode(), e.getResponse().getStatus());
        }

        try {
            User user = userResource.getUser(userAContext, userCompanyB.getUserId());
            fail();
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.FORBIDDEN.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void listUsers() {
        // 6 legacy users, 1 new user setup via DB Migration (Tests folder) + 2 user created in the before class. + 4 users for OBO testing
        Assert.assertEquals(14, userResource.listUsersForACompany(securityContext, 1000, false,null,null, null, null, null, null, null,null,false,null).size());
    }

    @Test
    public void listCompanyChildCompanyUsers() {
        // 6 legacy users, 1 new user setup via DB Migration (Tests folder) + 2 user created in the before class. + 4 users for OBO testing
        Assert.assertEquals(14, userResource.listUsersForACompany(securityContext, 1000, true,null,null, null, null, null, null, null,null,false,null).size());
    }
    
//    @Test
//    public void listUserRoles() {
//        List<String> adminRoles = Arrays.asList("NETWORK_ADMIN", "BOOKING_ADMIN");
//        AtomicBoolean inttraResult = new AtomicBoolean(true);
//        List<UserRole> inttraRoles = userResource.listUserRoles(securityContext, 1000);
//        inttraRoles.forEach(userRole -> {
//            if (userRole.getType().equals("legacy")) {
//                if (!userRole.getCategory().equals("INTTRA")) {
//                    inttraResult.set(false);
//                }
//            }});

//        Assert.assertTrue(inttraResult.get());

//        AtomicBoolean companyResult = new AtomicBoolean(true);
//        List<UserRole> companyRoles = userResource.listUserRoles(securityContext, 834286);

//        companyRoles.forEach(userRole -> {
//            if (userRole.getType().equals("legacy")) {
//                if (!userRole.getCategory().equals("CUSTOMER")) {
//                    System.out.println("Company role with unexpected category: " + userRole.getRole() + " - Category: " + userRole.getCategory());
//                    companyResult.set(false);
//                }
//            }});

//        Assert.assertTrue("Company roles contain legacy roles with category other than CUSTOMER", companyResult.get());
// //        Assert.assertFalse(companyRoles.stream().anyMatch(userRole -> adminRoles.contains(userRole.getRole())));
//        // Company does not have EBL PROVIDER roles
//        Assert.assertFalse(companyRoles.stream().anyMatch(userRole -> EBL_PROVIDER_ROLES.contains(userRole.getRole())));

//        AtomicBoolean carrierResult = new AtomicBoolean(true);
//        List<UserRole> carrierRoles = userResource.listUserRoles(securityContext, 802725);

//        carrierRoles.forEach(userRole -> {
//            if (userRole.getType().equals("legacy")) {
//                if (!userRole.getCategory().equals("CARRIER")) {
//                    carrierResult.set(false);
//                }
//            } else {
//                System.out.println(userRole);
//            }
//        });

//        Assert.assertTrue(carrierResult.get());
//        Assert.assertFalse(carrierRoles.stream().anyMatch(userRole -> adminRoles.contains(userRole.getRole())));
//        // Carrier does not have EBL PROVIDER roles
//        Assert.assertFalse(carrierRoles.stream().anyMatch(userRole -> EBL_PROVIDER_ROLES.contains(userRole.getRole())));

//        List<UserRole> eBLProviderRoles = userResource.listUserRoles(securityContext, 879888);
//        Assert.assertTrue(eBLProviderRoles != null && !eBLProviderRoles.isEmpty());
//        Assert.assertTrue(eBLProviderRoles.stream().anyMatch(role -> EBL_PROVIDER_ROLES.contains(role.getName())));

//    }


    @Test
    public void migrateUser() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        userResource.migrateUser(securityContext, MigrateUserRequest.builder().loginName("CU200000").newLoginName("migrated@inttra.com").newPassword("e*a77$yZpzzKHS12").build(),false);
        Assert.assertEquals(123456, userService.getUserByLogin("migrated@inttra.com").getLegacyUserId().intValue());
    }

    @Test(expected = ForbiddenException.class)
    public void migrateUserWhenE2proxyEnabledIsTrue() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        userResource.migrateUser(securityContext, MigrateUserRequest.builder().loginName("CU200000").newLoginName("migrated@inttra.com").newPassword("e*a77$yZpzzKHS12").build(),false);
        Assert.assertEquals(123456, userService.getUserByLogin("migrated@inttra.com").getLegacyUserId().intValue());
    }

    @Test
    public void suspendUnsuspendUser() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        userResource.unlockUser(securityContext, user);
        userResource.suspendUser(securityContext, user);
        Assert.assertEquals("SUSPENDED", userResource.getUser(securityContext, user.getUserId()).getUserStatus());
        userResource.unsuspendUser(securityContext, user);
        Assert.assertEquals("ACTIVE", userResource.getUser(securityContext, user.getUserId()).getUserStatus());

        // Test cases for external admin trying internal only admin features
        SecurityContext eaSecurityContext = mock(SecurityContext.class);
        when(eaSecurityContext.getUserPrincipal()).thenReturn(User.builder().companyId(2000).companyName("Inttra").firstName("Test").surName("User").entitlements(new HashSet<>(Arrays.asList("ContainerAllocationManagement", "Network", "Booking"))).build());

        try {
            userResource.unlockUser(eaSecurityContext, user);
            assertTrue(false);
        } catch (WebApplicationException wae) {
            assertTrue(true);
        }
        try{
            userResource.suspendUser(eaSecurityContext, user);
            assertTrue(false);
        } catch (WebApplicationException wae) {
            assertTrue(true);
        }
        try {
            userResource.unsuspendUser(eaSecurityContext, user);
        } catch (WebApplicationException wae) {
            assertTrue(true);
        }
    }

    @Test
    public void testCreateInttraUser() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        String sessionKey = "NluebXAAxJTSFRgcBXMNbccWGZCqXyjCD";
        when(inttraUserDao.getCurrentUserSequenceFromDB()).thenReturn(new BigDecimal(12345));
        when(inttraUserDao.createUser(any())).thenReturn(InttraCurrentUser.builder()
                .currentUserId(new BigDecimal(12345))
                .userId(Integer.valueOf(123))
                .companyId(1000)
                .server("server")
                .behalfUserId(new BigDecimal(854375))
                .behalfCompanyId(new BigDecimal(1000))
                .sessionKey("NluebXAAxJTSFRgcBXMNbccWGZCqXyjCC")
                .build());

        InttraCurrentUser resultInttraCurrentUser = userResource.loginInttraworksUser(securityContext, sessionKey);

        assertNotNull(resultInttraCurrentUser);

    }

    @Test
    public void listLegacyUsersWithOffset() {
        // 6 legacy users, 1 new user setup via DB Migration (Tests folder) + 2 user created in the before class. + 4 users for OBO testing
        Assert.assertEquals(2, userResource.listUsersForACompany(securityContext, 1000, false, null,null, null, null, null, null, null,null,true,5).size());
    }

    @Test
    public void listCloudUsersWithOffset() {
        // 6 legacy users, 1 new user setup via DB Migration (Tests folder) + 2 user created in the before class. + 4 users for OBO testing
        Assert.assertEquals(7, userResource.listUsersForACompany(securityContext, 1000, false,null,null, null, null, null, null, null,null,false,0).size());
    }

    @Test
    public void listUsersWithGlobalId() {
        // 6 legacy users, 1 new user setup via DB Migration (Tests folder) + 2 user created in the before class. + 4 users for OBO testing
        Assert.assertEquals(1, userResource.listUsersForACompany(securityContext, 834286, false,50828,null, null, null, null, null, null,null,false,null).size());
    }

    @Test
    public void listUsersWithoutLegacyflag() {
        // 6 legacy users, 1 new user setup via DB Migration (Tests folder) + 2 user created in the before class. + 4 users for OBO testing
        Assert.assertEquals(14, userResource.listUsersForACompany(securityContext, 1000, false,null,null, null, null, null, null, null,null,null,0).size());
    }

    @Test
    public void listUsersWithNonExport() {
        // 6 legacy users, 1 new user setup via DB Migration (Tests folder) + 2 user created in the before class. + 4 users for OBO testing
        Assert.assertEquals(1, userResource.listUsersForACompany(securityContext, 834286, false,50828,null, null, null, null, null, null,null,null,null).size());
    }

    @Test(expected = WebApplicationException.class)
    public void negativeOffset() {
        userResource.listUsersForACompany(securityContext, 834286, false,50828,null, null, null, null, null, null,null,null,-2);
    }

    @Test
    public void newCreateUserWithLinkedCompanies() throws InterruptedException {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        User reqUser = User.builder().userId(1).firstName("Joe").surName("Coder").companyId(806707).loginName("joecoder@dev1.org")
                .emailAddress("joe.coder@dev1.org").primaryPhone("+1 (973) 906 3906").companyName("dev org").lastLogin(new Date()).userStatus("ACTIVE")
                .linkedCompanies(Set.of(834286, 806707)).build();

        reqUser.setRoles(userRoles);
        reqUser.setLegacyRoles(Collections.singleton("3000"));
        User newUser = userResource.addUser(securityContext, reqUser);

        assertTrue(newUser.getRoles().size() == 2);
        assertTrue(newUser.getLegacyRoles().size() == 1);
        assertTrue(newUser.getNetworkParticipantId() == 191);
        Thread.sleep(5000);
        List<UserCompany> userCompanies =  userResource.getUserCompanies(newUser.getUserId());
        assertEquals(2, userCompanies.size());
        assertTrue(userCompanies.stream().anyMatch(userCompany -> userCompany.getInttraCompanyId() == 834286));
        assertTrue(userCompanies.stream().anyMatch(userCompany -> userCompany.getInttraCompanyId() == 806707));
    }


    @Test(expected = ForbiddenException.class)
    public void newCreateUserWithLinkedCompaniesEx() throws InterruptedException {
        User reqUser = User.builder().userId(1).firstName("Joe").surName("Coder").companyId(806707).loginName("joecoder@dev2.org")
                .emailAddress("joe.coder@dev2.org").primaryPhone("+1 (973) 906 3906").companyName("dev org").lastLogin(new Date()).userStatus("ACTIVE")
                .linkedCompanies(Set.of(925596)).build();

        reqUser.setRoles(userRoles);
        reqUser.setLegacyRoles(Collections.singleton("3000"));
        userResource.addUser(securityContext, reqUser);
    }
}
