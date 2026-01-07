package com.inttra.mercury.auth.resources;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.config.EnvironmentConfig;
import com.inttra.mercury.auth.model.AuthRequest;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.ContextSwitchRequest;
import com.inttra.mercury.auth.model.ContextSwitchType;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.persistence.RolesDao;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.clients.providers.inttra.ClientService;
import com.inttra.mercury.config.PartnerDetail;
import com.inttra.mercury.entitlements.model.Entitlement;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.menus.service.I18nService;
import com.inttra.mercury.sso.saml.services.idp.IdpService;
import com.inttra.mercury.sso.saml.services.sp.SpService;
import com.inttra.mercury.storedconfiguration.service.UIConfigurationService;
import com.inttra.mercury.users.model.UserCompany;
import com.inttra.mercury.users.model.UserProfilePreference;
import com.inttra.mercury.users.model.UserRole;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.users.providers.ptui.model.PTUIUserDetails;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import com.inttra.mercury.users.service.UserProfilePreferencesService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit test for AuthResource using JUnit 4 and Mockito.
 * This complements the existing AuthResourceTest integration test.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class AuthResourceUnitTest {

    @Mock
    private AuthServiceConfig authServiceConfig;

    @Mock
    private ClientService clientService;

    @Mock
    private TokenService tokenService;

    @Mock
    private EntitlementsService entitlementsService;

    @Mock
    private UserService userService;

    @Mock
    private RolesDao rolesDao;

    @Mock
    private PTUIUserService ptuiUserService;

    @Mock
    private I18nService i18nService;

    @Mock
    private UserProfilePreferencesService userProfilePreferencesService;

    @Mock
    private IdpService idpService;

    @Mock
    private SpService spService;

    @Mock
    private UIConfigurationService uiConfigurationService;

    @Mock
    private HttpServletRequest httpRequest;

    @Mock
    private HttpServletResponse httpResponse;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private EnvironmentConfig environmentConfig;

    private AuthResource authResource;

    private List<PartnerDetail> partnerDetails;
    private Token testToken;
    private User testUser;
    private Client testClient;

    @Before
    public void setUp() {
        // Setup partner details
        partnerDetails = new ArrayList<>();
        PartnerDetail partnerDetail = new PartnerDetail();
        partnerDetail.setPartnerName("test-partner");
        partnerDetail.setPartnerURL("https://partner.test.com");
        partnerDetail.setResponseType("simple");
        partnerDetails.add(partnerDetail);

        when(authServiceConfig.getPartnerDetails()).thenReturn(partnerDetails);
        when(authServiceConfig.getEnvironmentConfig()).thenReturn(environmentConfig);
        when(environmentConfig.getShipmentPortalURL()).thenReturn("https://shipment.inttra.com");
        when(environmentConfig.getLoginPortalUrl()).thenReturn("https://login.inttra.com");

        authResource = new AuthResource(
                authServiceConfig,
                clientService,
                tokenService,
                entitlementsService,
                userService,
                rolesDao,
                ptuiUserService,
                i18nService,
                userProfilePreferencesService,
                idpService,
                spService,
                uiConfigurationService
        );

        // Setup common test objects
        testUser = User.builder()
                .userId(123)
                .loginName("testuser")
                .firstName("Test")
                .surName("User")
                .emailAddress("test@inttra.com")
                .companyId(1001)
                .companyName("Test Company")
                .networkParticipantId(5001)
                .preferredLanguage("English")
                .userStatus("ACTIVE")
                .legacyUserId(456)
                .entitlements(new HashSet<>(Arrays.asList("Network", "Booking")))
                .roles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")))
                .legacyUser(false)
                .build();

        testToken = Token.builder()
                .accessToken("test-access-token")
                .grantType("password")
                .userId(123)
                .scope("NETWORK_ADMIN Network Booking")
                .tokenTtl(3600)
                .tokenExpiryType("TimeBased")
                .build();

        testClient = Client.builder()
                .clientId("test-client")
                .clientName("Test Client")
                .clientSecret("secret")
                .domain("inttra.com")
                .callbackUrl("https://callback.inttra.com")
                .status("Active")
                .entitlements(new HashSet<>(Arrays.asList("Network")))
                .roles(new HashSet<>(Arrays.asList("NETWORK_ADMIN")))
                .build();
    }

    // ==================== Constructor Tests ====================

    @Test
    public void testConstructor_WithAllDependencies_CreatesInstance() {
        assertNotNull(authResource);
    }

    // ==================== login() Tests ====================

    @Test
    public void testLogin_WithValidToken_RedirectsToSecondDomain() throws IOException, URISyntaxException {
        String accessToken = "test-token";
        when(tokenService.validateToken(accessToken)).thenReturn(testToken);
        when(httpRequest.getRequestURL()).thenReturn(new StringBuffer("https://shipment.inttra.com/login"));
        when(httpRequest.getServerName()).thenReturn("shipment.inttra.com");
        when(uiConfigurationService.getDomainSwitchFlag()).thenReturn(true);
        when(i18nService.toLanguageCode(anyString())).thenReturn("en");
        testToken.setPrincipalDetails("{\"userId\":123}");

        Response response = authResource.login(accessToken, null, null, httpRequest, httpResponse);

        assertEquals(Response.Status.FOUND.getStatusCode(), response.getStatus());
        verify(tokenService).validateToken(accessToken);
        verify(httpResponse, atLeastOnce()).addCookie(any(Cookie.class));
    }

    @Test
    public void testLogin_WithSyncDomainFalse_RedirectsToExternalUrl() throws IOException, URISyntaxException {
        String accessToken = "test-token";
        String redirectUrl = "https://app.inttra.com/dashboard";
        when(tokenService.validateToken(accessToken)).thenReturn(testToken);
        when(httpRequest.getRequestURL()).thenReturn(new StringBuffer("https://shipment.inttra.com/login"));
        when(httpRequest.getServerName()).thenReturn("shipment.inttra.com");
        when(uiConfigurationService.getDomainSwitchFlag()).thenReturn(true);
        testToken.setPrincipalDetails("{\"userId\":123}");
        when(i18nService.toLanguageCode(anyString())).thenReturn("en");

        Response response = authResource.login(accessToken, false, redirectUrl, httpRequest, httpResponse);

        assertEquals(Response.Status.FOUND.getStatusCode(), response.getStatus());
        URI location = (URI) response.getLocation();
        assertNotNull(location);
    }

    @Test
    public void testLogin_WithNoRedirectUrl_RedirectsToDefault() throws IOException, URISyntaxException {
        String accessToken = "test-token";
        when(tokenService.validateToken(accessToken)).thenReturn(testToken);
        when(httpRequest.getRequestURL()).thenReturn(new StringBuffer("https://shipment.inttra.com/login"));
        when(httpRequest.getServerName()).thenReturn("shipment.inttra.com");
        when(uiConfigurationService.getDomainSwitchFlag()).thenReturn(true);
        testToken.setPrincipalDetails("{\"userId\":123}");
        when(i18nService.toLanguageCode(anyString())).thenReturn("en");

        Response response = authResource.login(accessToken, false, null, httpRequest, httpResponse);

        assertEquals(Response.Status.FOUND.getStatusCode(), response.getStatus());
    }

    // ==================== authenticate() GET Tests ====================

    @Test
    public void testAuthenticateGet_ClientCredentials_ReturnsToken() {
        String clientId = "test-client";
        String clientSecret = "secret";
        String grantType = "client_credentials";
        Token expectedToken = Token.builder().accessToken("client-token").build();

        when(clientService.validateCredentials(clientId, clientSecret, grantType)).thenReturn(testClient);
        when(tokenService.generateToken(eq(testClient), eq(grantType), anyString(), anyString())).thenReturn(expectedToken);

        Token result = authResource.authenticate(clientId, clientSecret, grantType);

        assertNotNull(result);
        assertEquals("client-token", result.getAccessToken());
        verify(clientService).validateCredentials(clientId, clientSecret, grantType);
    }

    @Test(expected = WebApplicationException.class)
    public void testAuthenticateGet_SessionKey_ThrowsNotImplemented() {
        authResource.authenticate("client", "secret", "session_key");
    }

    @Test(expected = WebApplicationException.class)
    public void testAuthenticateGet_InvalidGrantType_ThrowsBadRequest() {
        authResource.authenticate("client", "secret", "invalid_grant");
    }

    @Test(expected = WebApplicationException.class)
    public void testAuthenticateGet_NullClientId_ThrowsBadRequest() {
        authResource.authenticate(null, "secret", "client_credentials");
    }

    @Test(expected = WebApplicationException.class)
    public void testAuthenticateGet_EmptyClientSecret_ThrowsBadRequest() {
        authResource.authenticate("client", "", "client_credentials");
    }

    // ==================== authenticate() POST Tests ====================

    @Test
    public void testAuthenticatePost_ClientCredentials_ReturnsToken() {
        AuthRequest authRequest = new AuthRequest();
        authRequest.setGrantType("client_credentials");
        authRequest.setClientId("test-client");
        authRequest.setClientSecret("secret");

        Token expectedToken = Token.builder().accessToken("client-token").build();
        when(clientService.validateCredentials(anyString(), anyString(), anyString())).thenReturn(testClient);
        when(tokenService.generateToken(eq(testClient), anyString(), anyString(), anyString())).thenReturn(expectedToken);

        Token result = authResource.authenticate(authRequest, null);

        assertNotNull(result);
        assertEquals("client-token", result.getAccessToken());
    }

    @Test
    public void testAuthenticatePost_Password_ReturnsToken() {
        AuthRequest authRequest = new AuthRequest();
        authRequest.setGrantType("password");
        authRequest.setUsername("testuser");
        authRequest.setPassword("password123");

        when(ptuiUserService.validateLogin(anyString(), anyString())).thenReturn(testUser);
        when(userService.getRolesForMigratedUser(anyInt(), anyBoolean())).thenReturn(new HashSet<>(Arrays.asList("NETWORK_ADMIN")));
        when(userService.getLegacyRoleObjects(any(User.class))).thenReturn(Collections.emptyList());
        when(userService.getScope(any(User.class))).thenReturn("NETWORK_ADMIN Network Booking");
        when(tokenService.generateToken(any(User.class), anyString(), anyString(), anyString())).thenReturn(testToken);

        Token result = authResource.authenticate(authRequest, null);

        assertNotNull(result);
        assertEquals("test-access-token", result.getAccessToken());
        verify(ptuiUserService).validateLogin("testuser", "password123");
    }

    @Test
    public void testAuthenticatePost_PasswordWithPreferredLanguage_UpdatesLanguage() {
        AuthRequest authRequest = new AuthRequest();
        authRequest.setGrantType("password");
        authRequest.setUsername("testuser");
        authRequest.setPassword("password123");

        when(ptuiUserService.validateLogin(anyString(), anyString())).thenReturn(testUser);
        when(userService.getRolesForMigratedUser(anyInt(), anyBoolean())).thenReturn(new HashSet<>(Arrays.asList("NETWORK_ADMIN")));
        when(userService.getLegacyRoleObjects(any(User.class))).thenReturn(Collections.emptyList());
        when(i18nService.toStandardLang("es")).thenReturn("Spanish");
        when(userService.getScope(any(User.class))).thenReturn("NETWORK_ADMIN Network Booking");
        when(tokenService.generateToken(any(User.class), anyString(), anyString(), anyString())).thenReturn(testToken);

        Token result = authResource.authenticate(authRequest, "es");

        assertNotNull(result);
        verify(i18nService).toStandardLang("es");
        verify(userService).setPreferredLanguage(any(User.class));
    }

    @Test
    public void testAuthenticatePost_PasswordFallbackToUserService_ReturnsToken() {
        AuthRequest authRequest = new AuthRequest();
        authRequest.setGrantType("password");
        authRequest.setUsername("testuser");
        authRequest.setPassword("password123");

        when(ptuiUserService.validateLogin(anyString(), anyString())).thenThrow(new NotFoundException());
        when(userService.validateUserLogin(anyString(), anyString())).thenReturn(testUser);
        when(userService.getScope(any(User.class))).thenReturn("NETWORK_ADMIN Network Booking");
        when(tokenService.generateToken(any(User.class), anyString(), anyString(), anyString())).thenReturn(testToken);

        Token result = authResource.authenticate(authRequest, null);

        assertNotNull(result);
        verify(userService).validateUserLogin("testuser", "password123");
    }

    @Test
    public void testAuthenticatePost_AuthorizationCode_ReturnsToken() {
        AuthRequest authRequest = new AuthRequest();
        authRequest.setGrantType("authorization_code");
        authRequest.setClientId("test-client");
        authRequest.setClientSecret("secret");
        authRequest.setCode("auth-code");

        Token ottToken = Token.builder().accessToken("ott").userId(123).build();
        when(clientService.validateCredentials(anyString(), anyString(), anyString())).thenReturn(testClient);
        when(tokenService.validateToken("auth-code")).thenReturn(ottToken);
        when(userService.getUserById(123)).thenReturn(testUser);
        when(userService.getScope(any(User.class))).thenReturn("NETWORK_ADMIN Network Booking");
        when(tokenService.generateToken(any(User.class), anyString(), anyString(), anyString())).thenReturn(testToken);

        Token result = authResource.authenticate(authRequest, null);

        assertNotNull(result);
        verify(tokenService).validateToken("auth-code");
        verify(userService).getUserById(123);
    }

    @Test(expected = WebApplicationException.class)
    public void testAuthenticatePost_EmptyGrantType_ThrowsBadRequest() {
        AuthRequest authRequest = new AuthRequest();
        authRequest.setGrantType("");
        
        authResource.authenticate(authRequest, null);
    }

    @Test(expected = WebApplicationException.class)
    public void testAuthenticatePost_NullGrantType_ThrowsBadRequest() {
        AuthRequest authRequest = new AuthRequest();
        authRequest.setGrantType(null);
        
        authResource.authenticate(authRequest, null);
    }

    @Test(expected = WebApplicationException.class)
    public void testAuthenticatePost_PasswordWithEmptyUsername_ThrowsUnauthorized() {
        AuthRequest authRequest = new AuthRequest();
        authRequest.setGrantType("password");
        authRequest.setUsername("");
        authRequest.setPassword("password123");

        authResource.authenticate(authRequest, null);
    }

    @Test(expected = WebApplicationException.class)
    public void testAuthenticatePost_PasswordWithNullPassword_ThrowsUnauthorized() {
        AuthRequest authRequest = new AuthRequest();
        authRequest.setGrantType("password");
        authRequest.setUsername("testuser");
        authRequest.setPassword(null);

        authResource.authenticate(authRequest, null);
    }

    @Test(expected = WebApplicationException.class)
    public void testAuthenticatePost_InvalidGrantType_ThrowsUnauthorized() {
        AuthRequest authRequest = new AuthRequest();
        authRequest.setGrantType("invalid_grant");

        authResource.authenticate(authRequest, null);
    }

    // ==================== getPrincipal() Tests ====================

    @Test
    public void testGetPrincipal_WithValidToken_ReturnsPrincipal() {
        String accessToken = "Bearer test-token";
        testToken.setGrantType("password");
        
        when(tokenService.validateToken(accessToken)).thenReturn(testToken);
        when(userService.getUserById(123)).thenReturn(testUser);
        when(httpRequest.getServerName()).thenReturn("shipment.inttra.com");
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);

        InttraPrincipal result = authResource.getPrincipal(accessToken, null, null, null, null, null, httpRequest);

        assertNotNull(result);
        verify(tokenService).validateToken(accessToken);
    }

    @Test
    public void testGetPrincipal_WithRootPathValidation_ValidatesRootPath() {
        String accessToken = "Bearer test-token";
        String rootPath = "network";
        testToken.setGrantType("password");
        testToken.setUserId(123);
        testToken.setPrincipalDetails("{\"userId\":123}");

        when(tokenService.validateToken(accessToken)).thenReturn(testToken);
        when(userService.getUserById(123)).thenReturn(testUser);
        when(httpRequest.getServerName()).thenReturn("shipment.inttra.com");
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);
        doNothing().when(entitlementsService).checkEntitlements(nullable(Set.class), eq(rootPath));

        InttraPrincipal result = authResource.getPrincipal(accessToken, null, null, rootPath, null, null, httpRequest);

        assertNotNull(result);
        verify(entitlementsService).checkEntitlements(nullable(Set.class), eq(rootPath));
    }

    @Test
    public void testGetPrincipal_WithE2ProxyEnabled_ValidatesE2ProxyHeaders() {
        String accessToken = "Bearer test-token";
        String e2ProxyLogin = "testuser";
        testToken.setGrantType("password");
        testToken.setUserId(123);
        testUser.setLoginName("testuser");

        when(tokenService.validateToken(accessToken)).thenReturn(testToken);
        when(userService.getUserById(123)).thenReturn(testUser);
        when(httpRequest.getRequestURL()).thenReturn(new StringBuffer("https://shipment.inttra.e2open.com/principal"));
        when(httpRequest.getServerName()).thenReturn("shipment.inttra.e2open.com");
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);

        InttraPrincipal result = authResource.getPrincipal(accessToken, null, null, null, e2ProxyLogin, null, httpRequest);

        assertNotNull(result);
        verify(userService, atLeast(1)).getUserById(123);
    }

    @Test(expected = WebApplicationException.class)
    public void testGetPrincipal_WithE2ProxyEnabledButNoLogin_ThrowsUnauthorized() {
        String accessToken = "Bearer test-token";
        testToken.setGrantType("password");
        testToken.setUserId(123);

        when(tokenService.validateToken(accessToken)).thenReturn(testToken);
        when(httpRequest.getRequestURL()).thenReturn(new StringBuffer("https://shipment.inttra.e2open.com/principal"));
        when(httpRequest.getServerName()).thenReturn("shipment.inttra.e2open.com");
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);

        authResource.getPrincipal(accessToken, null, null, null, null, null, httpRequest);
    }

    @Test(expected = WebApplicationException.class)
    public void testGetPrincipal_WithE2ProxyUserMismatch_ThrowsUnauthorized() {
        String accessToken = "Bearer test-token";
        String e2ProxyLogin = "differentuser";
        testToken.setGrantType("password");
        testToken.setUserId(123);
        testUser.setLoginName("testuser");

        when(tokenService.validateToken(accessToken)).thenReturn(testToken);
        when(userService.getUserById(123)).thenReturn(testUser);
        when(httpRequest.getRequestURL()).thenReturn(new StringBuffer("https://shipment.inttra.e2open.com/principal"));
        when(httpRequest.getServerName()).thenReturn("shipment.inttra.e2open.com");
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);

        authResource.getPrincipal(accessToken, null, null, null, e2ProxyLogin, null, httpRequest);
    }

    @Test(expected = WebApplicationException.class)
    public void testGetPrincipal_WithNullToken_ThrowsUnauthorized() {
        authResource.getPrincipal(null, null, null, null, null, null, httpRequest);
    }

    @Test(expected = WebApplicationException.class)
    public void testGetPrincipal_WithEmptyToken_ThrowsUnauthorized() {
        authResource.getPrincipal("", null, null, null, null, null, httpRequest);
    }

    @Test
    public void testGetPrincipal_WithClientCredentials_ReturnsClientPrincipal() {
        String accessToken = "Bearer test-token";
        testToken.setGrantType("client_credentials");
        testToken.setClientId("test-client");
        testToken.setPrincipalDetails("{\"clientId\":\"test-client\"}");

        when(tokenService.validateToken(accessToken)).thenReturn(testToken);
        when(clientService.getInttraPrincipalForClient(any(Client.class), isNull(), isNull())).thenReturn(testClient);
        when(httpRequest.getServerName()).thenReturn("shipment.inttra.com");
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);

        InttraPrincipal result = authResource.getPrincipal(accessToken, null, null, null, null, null, httpRequest);

        assertNotNull(result);
        verify(clientService).getInttraPrincipalForClient(any(Client.class), isNull(), isNull());
    }

    @Test
    public void testGetPrincipal_WithSudoCompanyId_SetsSudoCompany() {
        String accessToken = "Bearer test-token";
        String sudoCompanyId = "2000";
        testToken.setGrantType("password");
        testUser.getRoles().add("SUDO_ADMIN");

        List<Entitlement> entitlements = Arrays.asList(
                Entitlement.builder().networkParticipantId(1).module("Network").build()
        );

        when(tokenService.validateToken(accessToken)).thenReturn(testToken);
        when(userService.getUserById(123)).thenReturn(testUser);
        when(entitlementsService.getEntitlements(sudoCompanyId)).thenReturn(entitlements);
        when(httpRequest.getServerName()).thenReturn("shipment.inttra.com");
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);

        InttraPrincipal result = authResource.getPrincipal(accessToken, sudoCompanyId, null, null, null, null, httpRequest);

        assertNotNull(result);
        verify(entitlementsService).getEntitlements(sudoCompanyId);
    }

    // ==================== validateToken() Tests ====================

    @Test
    public void testValidateToken_WithValidToken_ReturnsToken() {
        String accessToken = "Bearer test-token";
        testToken.setPrincipalDetails("{\"userId\":123}");
        when(tokenService.validateToken(accessToken)).thenReturn(testToken);

        Token result = authResource.validateToken(accessToken, null);

        assertNotNull(result);
        assertEquals("test-access-token", result.getAccessToken());
        verify(tokenService).validateToken(accessToken);
    }

    @Test
    public void testValidateToken_WithRootPath_ValidatesRootPath() {
        String accessToken = "Bearer test-token";
        String rootPath = "network";
        testToken.setGrantType("password");
        testToken.setUserId(123);
        testToken.setPrincipalDetails("{\"userId\":123}");

        when(tokenService.validateToken(accessToken)).thenReturn(testToken);
        doNothing().when(entitlementsService).checkEntitlements(nullable(Set.class), eq(rootPath));

        Token result = authResource.validateToken(accessToken, rootPath);

        assertNotNull(result);
        verify(entitlementsService).checkEntitlements(nullable(Set.class), eq(rootPath));
    }

    // ==================== sso() Tests ====================

    @Test
    public void testSso_WithValidPartner_ReturnsRedirectUrl() {
        String authorization = "Bearer test-token";
        String partner = "test-partner";
        String origin = "https://inttra.com";

        testToken.setPrincipalDetails(null);
        when(tokenService.validateToken(authorization)).thenReturn(testToken);
        when(clientService.validateCredentials(partner, null, "")).thenReturn(testClient);
        when(userService.getUserById(123)).thenReturn(testUser);
        
        Token ottToken = Token.builder().accessToken("one-time-token").build();
        when(tokenService.generateToken(eq(testClient), eq("session_key"), anyString(), isNull())).thenReturn(ottToken);

        String result = authResource.sso(origin, authorization, partner);

        assertNotNull(result);
        assertTrue(result.contains("partnerUrl"));
        assertTrue(result.contains("one-time-token"));
        verify(tokenService).generateToken(eq(testClient), eq("session_key"), anyString(), isNull());
    }

    @Test
    public void testSso_WithExistingPrincipalDetails_UsesExistingDetails() {
        String authorization = "Bearer test-token";
        String partner = "test-partner";
        String origin = "https://inttra.com";

        testToken.setPrincipalDetails("{\"userId\":123}");
        when(tokenService.validateToken(authorization)).thenReturn(testToken);
        when(clientService.validateCredentials(partner, null, "")).thenReturn(testClient);
        
        Token ottToken = Token.builder().accessToken("one-time-token").build();
        when(tokenService.generateToken(eq(testClient), eq("session_key"), anyString(), isNull())).thenReturn(ottToken);

        String result = authResource.sso(origin, authorization, partner);

        assertNotNull(result);
        verify(userService, never()).getUserById(anyInt());
    }

    @Test(expected = WebApplicationException.class)
    public void testSso_WithNullPartner_ThrowsBadRequest() {
        authResource.sso("https://inttra.com", "Bearer token", null);
    }

    @Test(expected = WebApplicationException.class)
    public void testSso_WithEmptyAuthorization_ThrowsBadRequest() {
        authResource.sso("https://inttra.com", "", "partner");
    }

    @Test(expected = WebApplicationException.class)
    public void testSso_WithInactiveClient_ThrowsUnauthorized() {
        String authorization = "Bearer test-token";
        String partner = "test-partner";

        testClient.setStatus("Inactive");
        when(tokenService.validateToken(authorization)).thenReturn(testToken);
        when(clientService.validateCredentials(partner, null, "")).thenReturn(testClient);

        authResource.sso("https://inttra.com", authorization, partner);
    }

    @Test(expected = WebApplicationException.class)
    public void testSso_WithNullClient_ThrowsUnauthorized() {
        String authorization = "Bearer test-token";
        String partner = "test-partner";

        when(tokenService.validateToken(authorization)).thenReturn(testToken);
        when(clientService.validateCredentials(partner, null, "")).thenReturn(null);

        authResource.sso("https://inttra.com", authorization, partner);
    }

    // ==================== validateUser() Tests ====================

    @Test
    public void testValidateUser_WithValidToken_ReturnsUser() {
        String authorization = "Bearer test-token";
        testToken.setGrantType("password");
        testToken.setTokenExpiryType("TimeBased");

        when(tokenService.validateToken(authorization)).thenReturn(testToken);
        when(userService.getUserById(123)).thenReturn(testUser);

        User result = authResource.validateUser(authorization);

        assertNotNull(result);
        assertEquals(Integer.valueOf(123), result.getUserId());
        verify(tokenService).validateToken(authorization);
        verify(tokenService, never()).invalidateToken(anyString());
    }

    @Test
    public void testValidateUser_WithOneTimeToken_InvalidatesToken() {
        String authorization = "Bearer test-token";
        testToken.setGrantType("password");
        testToken.setTokenExpiryType("OneTimeUse");

        when(tokenService.validateToken(authorization)).thenReturn(testToken);
        when(userService.getUserById(123)).thenReturn(testUser);

        User result = authResource.validateUser(authorization);

        assertNotNull(result);
        verify(tokenService).invalidateToken(authorization);
    }

    @Test
    public void testValidateUser_WithPartnerClientId_ReturnsSimpleResponse() {
        String authorization = "Bearer test-token";
        testToken.setGrantType("password");
        testToken.setTokenExpiryType("TimeBased");
        testToken.setClientId("test-partner");

        when(tokenService.validateToken(authorization)).thenReturn(testToken);
        when(userService.getUserById(123)).thenReturn(testUser);

        User result = authResource.validateUser(authorization);

        assertNotNull(result);
        assertEquals(testUser.getCompanyId(), result.getCompanyId());
        assertEquals(testUser.getFirstName(), result.getFirstName());
    }

    @Test
    public void testValidateUser_WithAuthorizationCodeAndUserInfoPreference_ReturnsUserInfo() {
        String authorization = "Bearer test-token";
        testToken.setGrantType("authorization_code");
        testToken.setTokenExpiryType("TimeBased");

        UserProfilePreference userProfilePreference = new UserProfilePreference();
        userProfilePreference.setUserInfoPreference(true);
        userProfilePreference.setCompanyInfoPreference(false);
        userProfilePreference.setInttraEntitlementPreference(false);

        when(tokenService.validateToken(authorization)).thenReturn(testToken);
        when(userService.getUserById(123)).thenReturn(testUser);
        when(userProfilePreferencesService.getUserProfilePreference(123)).thenReturn(userProfilePreference);

        User result = authResource.validateUser(authorization);

        assertNotNull(result);
        assertEquals("Test", result.getFirstName());
        assertEquals("User", result.getSurName());
        assertNull(result.getCompanyName()); // Company info not included
    }

    @Test
    public void testValidateUser_WithAuthorizationCodeAndCompanyInfoPreference_ReturnsCompanyInfo() {
        String authorization = "Bearer test-token";
        testToken.setGrantType("authorization_code");
        testToken.setTokenExpiryType("TimeBased");

        UserProfilePreference userProfilePreference = new UserProfilePreference();
        userProfilePreference.setUserInfoPreference(false);
        userProfilePreference.setCompanyInfoPreference(true);
        userProfilePreference.setInttraEntitlementPreference(false);

        when(tokenService.validateToken(authorization)).thenReturn(testToken);
        when(userService.getUserById(123)).thenReturn(testUser);
        when(userProfilePreferencesService.getUserProfilePreference(123)).thenReturn(userProfilePreference);

        User result = authResource.validateUser(authorization);

        assertNotNull(result);
        assertEquals("Test Company", result.getCompanyName());
        assertNull(result.getFirstName()); // User info not included
    }

    @Test
    public void testValidateUser_WithAuthorizationCodeAndEntitlementPreference_ReturnsEntitlements() {
        String authorization = "Bearer test-token";
        testToken.setGrantType("authorization_code");
        testToken.setTokenExpiryType("TimeBased");

        UserProfilePreference userProfilePreference = new UserProfilePreference();
        userProfilePreference.setUserInfoPreference(false);
        userProfilePreference.setCompanyInfoPreference(false);
        userProfilePreference.setInttraEntitlementPreference(true);

        when(tokenService.validateToken(authorization)).thenReturn(testToken);
        when(userService.getUserById(123)).thenReturn(testUser);
        when(userProfilePreferencesService.getUserProfilePreference(123)).thenReturn(userProfilePreference);

        User result = authResource.validateUser(authorization);

        assertNotNull(result);
        assertNotNull(result.getEntitlements());
        assertNull(result.getFirstName()); // User info not included
    }

    @Test(expected = WebApplicationException.class)
    public void testValidateUser_WithNullAuthorization_ThrowsUnauthorized() {
        authResource.validateUser(null);
    }

    @Test(expected = WebApplicationException.class)
    public void testValidateUser_WithEmptyAuthorization_ThrowsUnauthorized() {
        authResource.validateUser("");
    }

    // ==================== invalidateToken() Tests ====================

    @Test
    public void testInvalidateToken_WithPasswordGrantNoRedirect_InvalidatesToken() throws IOException {
        String authorization = "Bearer test-token";
        testToken.setGrantType("password");
        testToken.setPrincipalDetails("{\"userId\":123}");

        when(tokenService.getToken(authorization)).thenReturn(testToken);
        when(idpService.requiresSamlLogout(authorization)).thenReturn(false);
        when(spService.requiresSamlLogout(any(User.class))).thenReturn(false);
        when(userService.getUserById(123)).thenReturn(testUser);
        when(tokenService.invalidateToken(authorization)).thenReturn(true);

        authResource.invalidateToken(authorization, httpRequest, httpResponse, false);

        verify(tokenService).invalidateToken(authorization);
        verify(httpResponse, never()).sendRedirect(anyString());
    }

    @Test
    public void testInvalidateToken_WithRedirectFlag_RedirectsToLoginPortal() throws IOException {
        String authorization = "Bearer test-token";
        testToken.setGrantType("password");
        testToken.setPrincipalDetails("{\"userId\":123}");

        when(tokenService.getToken(authorization)).thenReturn(testToken);
        when(idpService.requiresSamlLogout(authorization)).thenReturn(false);
        when(spService.requiresSamlLogout(any(User.class))).thenReturn(false);
        when(userService.getUserById(123)).thenReturn(testUser);
        when(tokenService.invalidateToken(authorization)).thenReturn(true);

        authResource.invalidateToken(authorization, httpRequest, httpResponse, true);

        verify(tokenService).invalidateToken(authorization);
        verify(httpResponse).sendRedirect("https://login.inttra.com");
    }

    @Test
    public void testInvalidateToken_WithIdpSamlLogout_InitiatesSamlLogout() throws Exception {
        String authorization = "Bearer test-token";
        testToken.setGrantType("password");

        when(tokenService.getToken(authorization)).thenReturn(testToken);
        when(idpService.requiresSamlLogout(authorization)).thenReturn(true);
        when(userService.getUserById(123)).thenReturn(testUser);
        doNothing().when(idpService).initiateSingleLogout(httpRequest, httpResponse);
        when(tokenService.invalidateToken(authorization)).thenReturn(true);

        authResource.invalidateToken(authorization, httpRequest, httpResponse, false);

        verify(idpService).initiateSingleLogout(httpRequest, httpResponse);
        verify(tokenService).invalidateToken(authorization);
    }

    @Test
    public void testInvalidateToken_WithSpSamlLogout_InitiatesSamlLogout() throws Exception {
        String authorization = "Bearer test-token";
        testToken.setGrantType("password");
        testToken.setPrincipalDetails("{\"userId\":123}");

        when(tokenService.getToken(authorization)).thenReturn(testToken);
        when(idpService.requiresSamlLogout(authorization)).thenReturn(false);
        when(spService.requiresSamlLogout(any(User.class))).thenReturn(true);
        when(userService.getUserById(123)).thenReturn(testUser);
        doNothing().when(spService).initiateSingleLogout(httpRequest, httpResponse);
        when(tokenService.invalidateToken(authorization)).thenReturn(true);

        authResource.invalidateToken(authorization, httpRequest, httpResponse, false);

        verify(spService).initiateSingleLogout(httpRequest, httpResponse);
        verify(tokenService).invalidateToken(authorization);
    }

    @Test
    public void testInvalidateToken_WithNonPasswordGrant_SkipsSamlLogout() throws IOException {
        String authorization = "Bearer test-token";
        testToken.setGrantType("client_credentials");

        when(tokenService.getToken(authorization)).thenReturn(testToken);
        when(tokenService.invalidateToken(authorization)).thenReturn(true);

        authResource.invalidateToken(authorization, httpRequest, httpResponse, false);

        verify(idpService, never()).requiresSamlLogout(anyString());
        verify(spService, never()).requiresSamlLogout(any(User.class));
        verify(tokenService).invalidateToken(authorization);
    }

    // ==================== switchContext() Tests ====================

    @Test
    public void testSwitchContext_AdminSudo_ReturnsToken() {
        String authorization = "Bearer test-token";
        ContextSwitchRequest request = new ContextSwitchRequest();
        request.setContextSwitchType(ContextSwitchType.AdminSudo);
        request.setSwitchCompanyId(2000);

        testUser.setCompanyId(1000);
        testUser.setRoles(new HashSet<>(Arrays.asList("SUDO_ADMIN")));
        testUser.setLegacyUserId(456);

        Set<String> entitlements = new HashSet<>(Arrays.asList("Network", "Booking"));
        Set<String> roles = new HashSet<>(Arrays.asList("NETWORK_ADMIN", "BOOKING_ADMIN"));

        when(tokenService.validateToken(authorization)).thenReturn(testToken);
        when(userService.getUserById(123)).thenReturn(testUser);
        when(entitlementsService.getEntitlements("2000")).thenReturn(Arrays.asList(
                Entitlement.builder().module("Network").build(),
                Entitlement.builder().module("Booking").build()
        ));
        when(rolesDao.getRolesForModuleList(entitlements)).thenReturn(roles);
        when(tokenService.setContextSwitch(eq(authorization), any(ContextSwitchRequest.class))).thenReturn(testToken);
        when(userService.isGLVEnabledForCompanyId(2000)).thenReturn(false);

        Token result = authResource.switchContext(securityContext, authorization, request);

        assertNotNull(result);
        verify(rolesDao).getRolesForModuleList(entitlements);
        verify(tokenService).setContextSwitch(eq(authorization), any(ContextSwitchRequest.class));
    }

    @Test
    public void testSwitchContext_AdminReadOnly_ReturnsToken() {
        String authorization = "Bearer test-token";
        ContextSwitchRequest request = new ContextSwitchRequest();
        request.setContextSwitchType(ContextSwitchType.AdminReadOnly);
        request.setSwitchCompanyId(2000);

        testUser.setCompanyId(1000);
        testUser.setRoles(new HashSet<>(Arrays.asList("SUDO_ADMIN")));
        testUser.setLegacyUserId(456);

        Set<String> entitlements = new HashSet<>(Arrays.asList("Network"));
        Set<String> readOnlyRoles = new HashSet<>(Arrays.asList("NETWORK_READ_ONLY"));

        when(tokenService.validateToken(authorization)).thenReturn(testToken);
        when(userService.getUserById(123)).thenReturn(testUser);
        when(entitlementsService.getEntitlements("2000")).thenReturn(Arrays.asList(
                Entitlement.builder().module("Network").build()
        ));
        when(rolesDao.getReadOnlyRolesForModuleList(entitlements)).thenReturn(readOnlyRoles);
        when(tokenService.setContextSwitch(eq(authorization), any(ContextSwitchRequest.class))).thenReturn(testToken);
        when(userService.isGLVEnabledForCompanyId(2000)).thenReturn(false);

        Token result = authResource.switchContext(securityContext, authorization, request);

        assertNotNull(result);
        verify(rolesDao).getReadOnlyRolesForModuleList(entitlements);
    }

    @Test
    public void testSwitchContext_AdminUserSwitch_ReturnsToken() {
        String authorization = "Bearer test-token";
        ContextSwitchRequest request = new ContextSwitchRequest();
        request.setContextSwitchType(ContextSwitchType.AdminUserSwitch);
        request.setSwitchCompanyId(2000);
        request.setSwitchLoginName("targetuser");

        testUser.setCompanyId(1000);
        testUser.setRoles(new HashSet<>(Arrays.asList("SUDO_ADMIN")));
        testUser.setLegacyUserId(456);

        User switchUser = User.builder()
                .userId(789)
                .loginName("targetuser")
                .legacyUserId(999)
                .userStatus("ACTIVE")
                .roles(new HashSet<>(Arrays.asList("BOOKING_ADMIN")))
                .build();

        Set<String> entitlements = new HashSet<>(Arrays.asList("Booking"));

        when(tokenService.validateToken(authorization)).thenReturn(testToken);
        when(userService.getUserById(123)).thenReturn(testUser);
        when(userService.getUserByLogin("targetuser")).thenReturn(switchUser);
        when(entitlementsService.getEntitlements("2000")).thenReturn(Arrays.asList(
                Entitlement.builder().module("Booking").build()
        ));
        when(tokenService.setContextSwitch(eq(authorization), any(ContextSwitchRequest.class))).thenReturn(testToken);
        when(userService.isGLVEnabledForCompanyId(2000)).thenReturn(false);

        Token result = authResource.switchContext(securityContext, authorization, request);

        assertNotNull(result);
        verify(userService).getUserByLogin("targetuser");
    }

    @Test(expected = WebApplicationException.class)
    public void testSwitchContext_AdminUserSwitchInactiveUser_ThrowsForbidden() {
        String authorization = "Bearer test-token";
        ContextSwitchRequest request = new ContextSwitchRequest();
        request.setContextSwitchType(ContextSwitchType.AdminUserSwitch);
        request.setSwitchCompanyId(2000);
        request.setSwitchLoginName("targetuser");

        testUser.setCompanyId(1000);
        testUser.setRoles(new HashSet<>(Arrays.asList("SUDO_ADMIN")));

        User switchUser = User.builder()
                .userId(789)
                .loginName("targetuser")
                .userStatus("INACTIVE")
                .build();

        when(tokenService.validateToken(authorization)).thenReturn(testToken);
        when(userService.getUserById(123)).thenReturn(testUser);
        when(userService.getUserByLogin("targetuser")).thenReturn(switchUser);
        when(entitlementsService.getEntitlements("2000")).thenReturn(Arrays.asList(
                Entitlement.builder().module("Booking").build()
        ));

        authResource.switchContext(securityContext, authorization, request);
    }

    @Test
    public void testSwitchContext_UserCompanySwitchAsSudoAdmin_ReturnsToken() {
        String authorization = "Bearer test-token";
        ContextSwitchRequest request = new ContextSwitchRequest();
        request.setContextSwitchType(ContextSwitchType.UserCompanySwitch);
        request.setSwitchCompanyId(2000);
        request.setSwitchLoginName("targetuser");

        testUser.setCompanyId(1000);
        testUser.setRoles(new HashSet<>(Arrays.asList("SUDO_ADMIN")));
        testUser.setLegacyUserId(456);

        User targetUser = User.builder()
                .userId(789)
                .loginName("targetuser")
                .roles(new HashSet<>(Arrays.asList("BOOKING_ADMIN")))
                .build();

        PTUIUserDetails legacyUser = new PTUIUserDetails();
        legacyUser.setUserId(999);

        when(tokenService.validateToken(authorization)).thenReturn(testToken);
        when(userService.getUserById(123)).thenReturn(testUser);
        when(userService.getUserByLogin("targetuser")).thenReturn(targetUser);
        when(ptuiUserService.getLegacyUser(789, 2000)).thenReturn(legacyUser);
        when(entitlementsService.getEntitlements("2000")).thenReturn(Arrays.asList(
                Entitlement.builder().module("Booking").build()
        ));
        when(tokenService.setContextSwitch(eq(authorization), any(ContextSwitchRequest.class))).thenReturn(testToken);
        when(userService.isGLVEnabledForCompanyId(2000)).thenReturn(false);

        Token result = authResource.switchContext(securityContext, authorization, request);

        assertNotNull(result);
        verify(ptuiUserService).getLegacyUser(789, 2000);
    }

    @Test
    public void testSwitchContext_UserCompanySwitchAsRegularUser_ReturnsToken() {
        String authorization = "Bearer test-token";
        ContextSwitchRequest request = new ContextSwitchRequest();
        request.setContextSwitchType(ContextSwitchType.UserCompanySwitch);
        request.setSwitchCompanyId(2000);

        testUser.setCompanyId(1001);
        testUser.setRoles(new HashSet<>(Arrays.asList("BOOKING_ADMIN")));

        PTUIUserDetails legacyUser = new PTUIUserDetails();
        legacyUser.setUserId(999);

        when(tokenService.validateToken(authorization)).thenReturn(testToken);
        when(userService.getUserById(123)).thenReturn(testUser);
        when(userService.validateCompanyForUser(123, 2000)).thenReturn(true);
        when(ptuiUserService.getLegacyUser(123, 2000)).thenReturn(legacyUser);
        when(entitlementsService.getEntitlements("2000")).thenReturn(Arrays.asList(
                Entitlement.builder().module("Booking").build()
        ));
        when(tokenService.setContextSwitch(eq(authorization), any(ContextSwitchRequest.class))).thenReturn(testToken);
        when(userService.isGLVEnabledForCompanyId(2000)).thenReturn(false);

        Token result = authResource.switchContext(securityContext, authorization, request);

        assertNotNull(result);
        verify(userService).validateCompanyForUser(123, 2000);
    }

    @Test(expected = WebApplicationException.class)
    public void testSwitchContext_UserCompanySwitchInvalidCompany_ThrowsForbidden() {
        String authorization = "Bearer test-token";
        ContextSwitchRequest request = new ContextSwitchRequest();
        request.setContextSwitchType(ContextSwitchType.UserCompanySwitch);
        request.setSwitchCompanyId(2000);

        testUser.setCompanyId(1001);

        when(tokenService.validateToken(authorization)).thenReturn(testToken);
        when(userService.getUserById(123)).thenReturn(testUser);
        when(userService.validateCompanyForUser(123, 2000)).thenReturn(false);

        authResource.switchContext(securityContext, authorization, request);
    }

    @Test(expected = WebApplicationException.class)
    public void testSwitchContext_RegularUserTriesAdminSudo_ThrowsForbidden() {
        String authorization = "Bearer test-token";
        ContextSwitchRequest request = new ContextSwitchRequest();
        request.setContextSwitchType(ContextSwitchType.AdminSudo);
        request.setSwitchCompanyId(2000);

        testUser.setCompanyId(1001); // Not INTTRA company
        testUser.setRoles(new HashSet<>(Arrays.asList("BOOKING_ADMIN")));

        when(tokenService.validateToken(authorization)).thenReturn(testToken);
        when(userService.getUserById(123)).thenReturn(testUser);

        authResource.switchContext(securityContext, authorization, request);
    }

    @Test(expected = WebApplicationException.class)
    public void testSwitchContext_NullContextSwitchType_ThrowsBadRequest() {
        String authorization = "Bearer test-token";
        ContextSwitchRequest request = new ContextSwitchRequest();
        request.setContextSwitchType(null);
        request.setSwitchCompanyId(2000);

        when(tokenService.validateToken(authorization)).thenReturn(testToken);
        when(userService.getUserById(123)).thenReturn(testUser);

        authResource.switchContext(securityContext, authorization, request);
    }

    @Test(expected = WebApplicationException.class)
    public void testSwitchContext_NullSwitchCompanyId_ThrowsBadRequest() {
        String authorization = "Bearer test-token";
        ContextSwitchRequest request = new ContextSwitchRequest();
        request.setContextSwitchType(ContextSwitchType.AdminSudo);
        request.setSwitchCompanyId(null);

        when(tokenService.validateToken(authorization)).thenReturn(testToken);
        when(userService.getUserById(123)).thenReturn(testUser);

        authResource.switchContext(securityContext, authorization, request);
    }

    @Test(expected = WebApplicationException.class)
    public void testSwitchContext_ZeroSwitchCompanyId_ThrowsBadRequest() {
        String authorization = "Bearer test-token";
        ContextSwitchRequest request = new ContextSwitchRequest();
        request.setContextSwitchType(ContextSwitchType.AdminSudo);
        request.setSwitchCompanyId(0);

        when(tokenService.validateToken(authorization)).thenReturn(testToken);
        when(userService.getUserById(123)).thenReturn(testUser);

        authResource.switchContext(securityContext, authorization, request);
    }

    @Test(expected = WebApplicationException.class)
    public void testSwitchContext_LegacyUser_ThrowsNotImplemented() {
        String authorization = "Bearer test-token";
        ContextSwitchRequest request = new ContextSwitchRequest();
        request.setContextSwitchType(ContextSwitchType.AdminSudo);
        request.setSwitchCompanyId(2000);

        testUser.setLegacyUser(true);

        when(tokenService.validateToken(authorization)).thenReturn(testToken);
        when(userService.getUserById(123)).thenReturn(testUser);

        authResource.switchContext(securityContext, authorization, request);
    }

    @Test(expected = WebApplicationException.class)
    public void testSwitchContext_NonSuperAdminSwitchingToSuperAdmin_ThrowsForbidden() {
        String authorization = "Bearer test-token";
        ContextSwitchRequest request = new ContextSwitchRequest();
        request.setContextSwitchType(ContextSwitchType.AdminUserSwitch);
        request.setSwitchCompanyId(2000);
        request.setSwitchUserId(789);

        testUser.setCompanyId(1000);
        testUser.setRoles(new HashSet<>(Arrays.asList("NETWORK_ADMIN"))); // Not SUDO_ADMIN

        User switchUser = User.builder().userId(789).build();

        when(tokenService.validateToken(authorization)).thenReturn(testToken);
        when(userService.getUserById(123)).thenReturn(testUser);
        when(userService.getUserById(789)).thenReturn(switchUser);
        when(userService.isUserSuperAdmin(testUser)).thenReturn(false);
        when(userService.isUserSuperAdmin(switchUser)).thenReturn(true);

        authResource.switchContext(securityContext, authorization, request);
    }

    @Test
    public void testSwitchContext_WithGLVEnabled_AddsGLVToScope() {
        String authorization = "Bearer test-token";
        ContextSwitchRequest request = new ContextSwitchRequest();
        request.setContextSwitchType(ContextSwitchType.AdminSudo);
        request.setSwitchCompanyId(2000);

        testUser.setCompanyId(1000);
        testUser.setRoles(new HashSet<>(Arrays.asList("SUDO_ADMIN")));
        testUser.setLegacyUserId(456);

        Set<String> entitlements = new HashSet<>(Arrays.asList("Network"));
        Set<String> roles = new HashSet<>(Arrays.asList("NETWORK_ADMIN"));

        Token switchedToken = spy(Token.builder().accessToken("switched-token").build());

        when(tokenService.validateToken(authorization)).thenReturn(testToken);
        when(userService.getUserById(123)).thenReturn(testUser);
        when(entitlementsService.getEntitlements("2000")).thenReturn(Arrays.asList(
                Entitlement.builder().module("Network").build()
        ));
        when(rolesDao.getRolesForModuleList(entitlements)).thenReturn(roles);
        when(tokenService.setContextSwitch(eq(authorization), any(ContextSwitchRequest.class))).thenReturn(switchedToken);
        when(userService.isGLVEnabledForCompanyId(2000)).thenReturn(true);

        Token result = authResource.switchContext(securityContext, authorization, request);

        assertNotNull(result);
        verify(userService).isGLVEnabledForCompanyId(2000);
        ArgumentCaptor<String> scopeCaptor = ArgumentCaptor.forClass(String.class);
        verify(switchedToken).setScope(scopeCaptor.capture());
        assertTrue("Scope should contain GLV", scopeCaptor.getValue().contains("GLV"));
    }

    // ==================== restoreContext() Tests ====================

    @Test
    public void testRestoreContext_WithValidToken_RestoresOriginalContext() {
        String authorization = "Bearer test-token";
        Token restoredToken = Token.builder()
                .accessToken("restored-token")
                .userId(123)
                .build();

        when(tokenService.validateToken(authorization)).thenReturn(testToken);
        when(userService.getUserById(123)).thenReturn(testUser);
        when(tokenService.restoreContextSwitch(authorization)).thenReturn(restoredToken);
        when(userService.getScope(testUser)).thenReturn("NETWORK_ADMIN Network");

        Token result = authResource.restoreContext(securityContext, authorization);

        assertNotNull(result);
        assertEquals("restored-token", result.getAccessToken());
        verify(tokenService).restoreContextSwitch(authorization);
        verify(userService).getScope(testUser);
    }

    // ==================== generateOneTimeTokenForUser() Tests ====================

    @Test
    public void testGenerateOneTimeTokenForUser_WithValidUser_ReturnsToken() {
        Integer userId = 456;
        User targetUser = User.builder()
                .userId(456)
                .companyId(1001)
                .build();

        testUser.setCompanyId(1001);

        Token ottToken = Token.builder()
                .accessToken("one-time-token")
                .tokenExpiryType("OneTimeUse")
                .build();

        when(securityContext.getUserPrincipal()).thenReturn(testUser);
        when(userService.getUserById(456)).thenReturn(targetUser);
        doNothing().when(userService).verifyUserCompany(testUser, targetUser);
        when(userService.getResetTokenTTLSeconds()).thenReturn(300);
        when(tokenService.generateOneTimeToken(targetUser, 300)).thenReturn(ottToken);

        Token result = authResource.generateOneTimeTokenForUser(securityContext, userId);

        assertNotNull(result);
        assertEquals("one-time-token", result.getAccessToken());
        verify(userService).verifyUserCompany(testUser, targetUser);
        verify(tokenService).generateOneTimeToken(targetUser, 300);
    }

    @Test(expected = WebApplicationException.class)
    public void testGenerateOneTimeTokenForUser_WithDifferentCompany_ThrowsForbidden() {
        Integer userId = 456;
        User targetUser = User.builder()
                .userId(456)
                .companyId(2000)
                .build();

        testUser.setCompanyId(1001);

        when(securityContext.getUserPrincipal()).thenReturn(testUser);
        when(userService.getUserById(456)).thenReturn(targetUser);
        doThrow(new WebApplicationException(Response.Status.FORBIDDEN))
                .when(userService).verifyUserCompany(testUser, targetUser);

        authResource.generateOneTimeTokenForUser(securityContext, userId);
    }
}
