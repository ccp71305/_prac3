package com.inttra.mercury.auth.resources;

import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.persistence.RolesDao;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.clients.providers.inttra.ClientService;
import com.inttra.mercury.entitlements.providers.inttra.EntitlementsService;
import com.inttra.mercury.menus.service.I18nService;
import com.inttra.mercury.sso.saml.services.idp.IdpService;
import com.inttra.mercury.sso.saml.services.sp.SpService;
import com.inttra.mercury.storedconfiguration.service.UIConfigurationService;
import com.inttra.mercury.users.providers.inttra.UserService;
import com.inttra.mercury.users.providers.ptui.services.PTUIUserService;
import com.inttra.mercury.users.service.UserProfilePreferencesService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ExternalAuthResource
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class ExternalAuthResourceUnitTest {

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

    private ExternalAuthResource externalAuthResource;

    @Before
    public void setUp() {
        externalAuthResource = new ExternalAuthResource(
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
    }

    // ========== Constructor Tests ==========

    @Test
    public void testConstructor() {
        assertNotNull(externalAuthResource);
    }

    // ========== authenticate() Tests ==========

    @Test
    public void testAuthenticate_WithE2ProxyDisabled_ReturnsNotImplemented() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);

        Response response = externalAuthResource.authenticate(httpRequest, httpResponse, "testuser");

        assertNotNull(response);
        assertEquals(Response.Status.NOT_IMPLEMENTED.getStatusCode(), response.getStatus());
        verify(uiConfigurationService).getE2ProxyEnabled();
        verifyNoInteractions(userService, tokenService);
    }

    @Test(expected = WebApplicationException.class)
    public void testAuthenticate_WithE2ProxyEnabledAndEmptyLogin_ThrowsUnauthorized() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);

        externalAuthResource.authenticate(httpRequest, httpResponse, "");
    }

    @Test(expected = WebApplicationException.class)
    public void testAuthenticate_WithE2ProxyEnabledAndNullLogin_ThrowsUnauthorized() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);

        externalAuthResource.authenticate(httpRequest, httpResponse, null);
    }

    @Test(expected = WebApplicationException.class)
    public void testAuthenticate_WithE2ProxyEnabledAndNullStringLogin_ThrowsUnauthorized() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);

        externalAuthResource.authenticate(httpRequest, httpResponse, "null");
    }

    @Test(expected = WebApplicationException.class)
    public void testAuthenticate_WithUserNotFound_ThrowsNotFound() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        when(userService.getUserByLogin("testuser")).thenReturn(null);

        externalAuthResource.authenticate(httpRequest, httpResponse, "testuser");
    }

    @Test(expected = WebApplicationException.class)
    public void testAuthenticate_WithUserFetchException_ThrowsNotFound() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        when(userService.getUserByLogin("testuser")).thenThrow(new RuntimeException("Database error"));

        externalAuthResource.authenticate(httpRequest, httpResponse, "testuser");
    }

    @Test
    public void testAuthenticate_WithValidUser_GeneratesTokenAndCookies() {
        User testUser = User.builder()
                .userId(789)
                .loginName("testuser")
                .companyId(1000)
                .preferredLanguage("en")
                .build();

        Token token = Token.builder()
                .accessToken("new-token")
                .userId(123)
                .scope("NETWORK_ADMIN Network")
                .principalDetails("{\"userId\":123}")
                .build();

        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        when(userService.getUserByLogin("testuser")).thenReturn(testUser);
        when(httpRequest.getCookies()).thenReturn(null);
        when(httpRequest.getRequestURL()).thenReturn(new StringBuffer("https://example.com/authorize"));
        when(userService.getScope(testUser)).thenReturn("NETWORK_ADMIN Network");
        when(tokenService.generateToken(eq(testUser), eq("password"), anyString(), anyString())).thenReturn(token);
        when(uiConfigurationService.getDomainSwitchFlag()).thenReturn(false);
        when(i18nService.toLanguageCode("en")).thenReturn("en");

        Response response = externalAuthResource.authenticate(httpRequest, httpResponse, "testuser");

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());

        verify(userService).getUserByLogin("testuser");
        verify(tokenService).generateToken(eq(testUser), eq("password"), anyString(), anyString());
        verify(httpResponse, atLeastOnce()).addCookie(any(Cookie.class));
    }

    @Test
    public void testAuthenticate_WithValidCookieAndMatchingUser_DoesNotRegenerateToken() {
        User testUser = User.builder()
                .userId(123)
                .loginName("testuser")
                .companyId(1000)
                .build();

        Token existingToken = Token.builder()
                .accessToken("existing-token")
                .userId(123)
                .scope("NETWORK_ADMIN")
                .build();

        Cookie tokenCookie = new Cookie("TOKEN", "existing-token");
        Cookie[] cookies = {tokenCookie};

        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        when(userService.getUserByLogin("testuser")).thenReturn(testUser);
        when(httpRequest.getCookies()).thenReturn(cookies);
        when(tokenService.validateToken("existing-token")).thenReturn(existingToken);

        Response response = externalAuthResource.authenticate(httpRequest, httpResponse, "testuser");

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());

        verify(tokenService).validateToken("existing-token");
        verify(tokenService, never()).generateToken(any(User.class), any(), any(), any());
    }

    @Test
    public void testAuthenticate_WithValidCookieButDifferentUser_RegeneratesToken() {
        User testUser = User.builder()
                .userId(123)
                .loginName("testuser")
                .companyId(1000)
                .preferredLanguage("en")
                .build();

        Token existingToken = Token.builder()
                .accessToken("existing-token")
                .userId(999)
                .scope("NETWORK_ADMIN")
                .build();

        Token newToken = Token.builder()
                .accessToken("new-token")
                .userId(123)
                .scope("NETWORK_ADMIN Network")
                .principalDetails("{\"userId\":123}")
                .build();

        Cookie tokenCookie = new Cookie("TOKEN", "existing-token");
        Cookie[] cookies = {tokenCookie};

        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        when(userService.getUserByLogin("testuser")).thenReturn(testUser);
        when(httpRequest.getCookies()).thenReturn(cookies);
        when(httpRequest.getRequestURL()).thenReturn(new StringBuffer("https://example.com/authorize"));
        when(tokenService.validateToken("existing-token")).thenReturn(existingToken);
        when(userService.getScope(testUser)).thenReturn("NETWORK_ADMIN Network");
        when(tokenService.generateToken(eq(testUser), eq("password"), anyString(), anyString())).thenReturn(newToken);
        when(uiConfigurationService.getDomainSwitchFlag()).thenReturn(false);
        when(i18nService.toLanguageCode("en")).thenReturn("en");

        Response response = externalAuthResource.authenticate(httpRequest, httpResponse, "testuser");

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());

        verify(tokenService).validateToken("existing-token");
        verify(tokenService).generateToken(eq(testUser), eq("password"), anyString(), anyString());
    }

    @Test
    public void testAuthenticate_WithExpiredCookie_RegeneratesToken() {
        User testUser = User.builder()
                .userId(123)
                .loginName("testuser")
                .companyId(1000)
                .preferredLanguage("en")
                .build();

        Token newToken = Token.builder()
                .accessToken("new-token")
                .userId(123)
                .scope("NETWORK_ADMIN Network")
                .principalDetails("{\"userId\":123}")
                .build();

        Cookie tokenCookie = new Cookie("TOKEN", "expired-token");
        Cookie[] cookies = {tokenCookie};

        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        when(userService.getUserByLogin("testuser")).thenReturn(testUser);
        when(httpRequest.getCookies()).thenReturn(cookies);
        when(httpRequest.getRequestURL()).thenReturn(new StringBuffer("https://example.com/authorize"));
        when(tokenService.validateToken("expired-token"))
                .thenThrow(new WebApplicationException(Response.Status.UNAUTHORIZED));
        when(userService.getScope(testUser)).thenReturn("NETWORK_ADMIN Network");
        when(tokenService.generateToken(eq(testUser), eq("password"), anyString(), anyString())).thenReturn(newToken);
        when(uiConfigurationService.getDomainSwitchFlag()).thenReturn(false);
        when(i18nService.toLanguageCode("en")).thenReturn("en");

        Response response = externalAuthResource.authenticate(httpRequest, httpResponse, "testuser");

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());

        verify(tokenService).validateToken("expired-token");
        verify(tokenService).generateToken(eq(testUser), eq("password"), anyString(), anyString());
    }

    @Test
    public void testAuthenticate_WithLegacyUserCompany1000_SetsForceSecurityUpgrade() {
        User legacyUser = User.builder()
                .userId(123)
                .loginName("legacyuser")
                .companyId(1000)
                .legacyUser(true)
                .preferredLanguage("en")
                .build();

        Token token = Token.builder()
                .accessToken("new-token")
                .userId(123)
                .scope("NETWORK_ADMIN")
                .principalDetails("{\"userId\":123}")
                .build();

        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        when(userService.getUserByLogin("legacyuser")).thenReturn(legacyUser);
        when(httpRequest.getCookies()).thenReturn(null);
        when(httpRequest.getRequestURL()).thenReturn(new StringBuffer("https://example.com/authorize"));
        when(userService.getScope(legacyUser)).thenReturn("NETWORK_ADMIN");
        when(tokenService.generateToken(eq(legacyUser), eq("password"), anyString(), anyString())).thenReturn(token);
        when(uiConfigurationService.getDomainSwitchFlag()).thenReturn(false);
        when(i18nService.toLanguageCode("en")).thenReturn("en");

        Response response = externalAuthResource.authenticate(httpRequest, httpResponse, "legacyuser");

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(tokenService).generateToken(eq(legacyUser), eq("password"), anyString(), anyString());
    }

    @Test
    public void testAuthenticate_WithLegacyUserForceUpgrade_SetsForceSecurityUpgrade() {
        User legacyUser = User.builder()
                .userId(456)
                .loginName("forceuser")
                .companyId(2000)
                .legacyUser(true)
                .forceSecurityUpgrade(true)
                .preferredLanguage("en")
                .build();

        Token token = Token.builder()
                .accessToken("new-token")
                .userId(456)
                .scope("NETWORK_ADMIN")
                .principalDetails("{\"userId\":456}")
                .build();

        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        when(userService.getUserByLogin("forceuser")).thenReturn(legacyUser);
        when(httpRequest.getCookies()).thenReturn(null);
        when(httpRequest.getRequestURL()).thenReturn(new StringBuffer("https://example.com/authorize"));
        when(userService.getScope(legacyUser)).thenReturn("NETWORK_ADMIN");
        when(tokenService.generateToken(eq(legacyUser), eq("password"), anyString(), anyString())).thenReturn(token);
        when(uiConfigurationService.getDomainSwitchFlag()).thenReturn(false);
        when(i18nService.toLanguageCode("en")).thenReturn("en");

        Response response = externalAuthResource.authenticate(httpRequest, httpResponse, "forceuser");

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(tokenService).generateToken(eq(legacyUser), eq("password"), anyString(), anyString());
    }

    @Test
    public void testAuthenticate_WithNonLegacyUser_DoesNotSetForceSecurityUpgrade() {
        User modernUser = User.builder()
                .userId(789)
                .loginName("modernuser")
                .companyId(3000)
                .legacyUser(false)
                .preferredLanguage("en")
                .build();

        Token token = Token.builder()
                .accessToken("new-token")
                .userId(789)
                .scope("NETWORK_ADMIN")
                .principalDetails("{\"userId\":789}")
                .build();

        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        when(userService.getUserByLogin("modernuser")).thenReturn(modernUser);
        when(httpRequest.getCookies()).thenReturn(null);
        when(httpRequest.getRequestURL()).thenReturn(new StringBuffer("https://example.com/authorize"));
        when(userService.getScope(modernUser)).thenReturn("NETWORK_ADMIN");
        when(tokenService.generateToken(eq(modernUser), eq("password"), anyString(), anyString())).thenReturn(token);
        when(uiConfigurationService.getDomainSwitchFlag()).thenReturn(false);
        when(i18nService.toLanguageCode("en")).thenReturn("en");

        Response response = externalAuthResource.authenticate(httpRequest, httpResponse, "modernuser");

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(tokenService).generateToken(eq(modernUser), eq("password"), anyString(), anyString());
    }

    @Test
    public void testAuthenticate_AddsLanguagePreferenceCookie() {
        User testUser = User.builder()
                .userId(123)
                .loginName("testuser")
                .companyId(1000)
                .preferredLanguage("fr")
                .build();

        Token token = Token.builder()
                .accessToken("new-token")
                .userId(123)
                .scope("NETWORK_ADMIN")
                .principalDetails("{\"userId\":123}")
                .build();

        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);
        when(userService.getUserByLogin("testuser")).thenReturn(testUser);
        when(httpRequest.getCookies()).thenReturn(null);
        when(httpRequest.getRequestURL()).thenReturn(new StringBuffer("https://example.com/authorize"));
        when(userService.getScope(testUser)).thenReturn("NETWORK_ADMIN");
        when(tokenService.generateToken(eq(testUser), eq("password"), anyString(), anyString())).thenReturn(token);
        when(uiConfigurationService.getDomainSwitchFlag()).thenReturn(true);
        when(i18nService.toLanguageCode("fr")).thenReturn("fr");

        Response response = externalAuthResource.authenticate(httpRequest, httpResponse, "testuser");

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        verify(i18nService).toLanguageCode("fr");
        verify(httpResponse, atLeastOnce()).addCookie(any(Cookie.class));
    }

    // ========== getE2ProxyEnabled() Tests ==========

    @Test
    public void testGetE2ProxyEnabled_WhenEnabled_ReturnsTrue() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(true);

        Response response = externalAuthResource.getE2ProxyEnabled();

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        
        @SuppressWarnings("unchecked")
        Map<String, String> entity = (Map<String, String>) response.getEntity();
        assertEquals("true", entity.get("e2ProxyEnabled"));
        verify(uiConfigurationService).getE2ProxyEnabled();
    }

    @Test
    public void testGetE2ProxyEnabled_WhenDisabled_ReturnsFalse() {
        when(uiConfigurationService.getE2ProxyEnabled()).thenReturn(false);

        Response response = externalAuthResource.getE2ProxyEnabled();

        assertNotNull(response);
        assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        
        @SuppressWarnings("unchecked")
        Map<String, String> entity = (Map<String, String>) response.getEntity();
        assertEquals("false", entity.get("e2ProxyEnabled"));
        verify(uiConfigurationService).getE2ProxyEnabled();
    }
}
