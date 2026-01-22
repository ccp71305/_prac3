package com.inttra.mercury.auth.resources;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("ExternalAuthResource Tests")
class ExternalAuthResourceTest {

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

    private ExternalAuthResource externalAuthResource;
    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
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

    @AfterEach
    void tearDown() throws Exception {
        if (closeable != null) {
            closeable.close();
        }
    }

    @Nested
    @DisplayName("getTokenFromCookie Tests")
    class GetTokenFromCookieTests {

        @Test
        @DisplayName("should return token value when TOKEN cookie exists")
        void shouldReturnTokenValueWhenTokenCookieExists() throws Exception {
            // Given
            HttpServletRequest request = mock(HttpServletRequest.class);
            Cookie tokenCookie = new Cookie("TOKEN", "test-token-value-12345");
            Cookie[] cookies = {tokenCookie};
            
            when(request.getCookies()).thenReturn(cookies);

            // When
            String result = invokeGetTokenFromCookie(request);

            // Then
            assertThat(result).isEqualTo("test-token-value-12345");
        }

        @Test
        @DisplayName("should return token value when TOKEN cookie is among multiple cookies")
        void shouldReturnTokenValueFromMultipleCookies() throws Exception {
            // Given
            HttpServletRequest request = mock(HttpServletRequest.class);
            Cookie cookie1 = new Cookie("SESSION_ID", "session-123");
            Cookie tokenCookie = new Cookie("TOKEN", "auth-token-xyz");
            Cookie cookie3 = new Cookie("LANG_PREF", "en-US");
            Cookie[] cookies = {cookie1, tokenCookie, cookie3};
            
            when(request.getCookies()).thenReturn(cookies);

            // When
            String result = invokeGetTokenFromCookie(request);

            // Then
            assertThat(result).isEqualTo("auth-token-xyz");
        }

        @Test
        @DisplayName("should return null when TOKEN cookie does not exist")
        void shouldReturnNullWhenTokenCookieDoesNotExist() throws Exception {
            // Given
            HttpServletRequest request = mock(HttpServletRequest.class);
            Cookie cookie1 = new Cookie("SESSION_ID", "session-123");
            Cookie cookie2 = new Cookie("LANG_PREF", "en-US");
            Cookie[] cookies = {cookie1, cookie2};
            
            when(request.getCookies()).thenReturn(cookies);

            // When
            String result = invokeGetTokenFromCookie(request);

            // Then
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("should return null when cookies array is null")
        void shouldReturnNullWhenCookiesArrayIsNull() throws Exception {
            // Given
            HttpServletRequest request = mock(HttpServletRequest.class);
            when(request.getCookies()).thenReturn(null);

            // When
            String result = invokeGetTokenFromCookie(request);

            // Then
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("should return null when cookies array is empty")
        void shouldReturnNullWhenCookiesArrayIsEmpty() throws Exception {
            // Given
            HttpServletRequest request = mock(HttpServletRequest.class);
            Cookie[] cookies = {};
            when(request.getCookies()).thenReturn(cookies);

            // When
            String result = invokeGetTokenFromCookie(request);

            // Then
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("should return first TOKEN cookie value when multiple TOKEN cookies exist")
        void shouldReturnFirstTokenCookieWhenMultipleExist() throws Exception {
            // Given
            HttpServletRequest request = mock(HttpServletRequest.class);
            Cookie tokenCookie1 = new Cookie("TOKEN", "first-token");
            Cookie tokenCookie2 = new Cookie("TOKEN", "second-token");
            Cookie[] cookies = {tokenCookie1, tokenCookie2};
            
            when(request.getCookies()).thenReturn(cookies);

            // When
            String result = invokeGetTokenFromCookie(request);

            // Then
            assertThat(result).isEqualTo("first-token");
        }

        @Test
        @DisplayName("should return empty string when TOKEN cookie has empty value")
        void shouldReturnEmptyStringWhenTokenCookieValueIsEmpty() throws Exception {
            // Given
            HttpServletRequest request = mock(HttpServletRequest.class);
            Cookie tokenCookie = new Cookie("TOKEN", "");
            Cookie[] cookies = {tokenCookie};
            
            when(request.getCookies()).thenReturn(cookies);

            // When
            String result = invokeGetTokenFromCookie(request);

            // Then
            assertThat(result).isEqualTo("");
        }

        @Test
        @DisplayName("should handle cookie names case-sensitively")
        void shouldHandleCookieNamesCaseSensitively() throws Exception {
            // Given
            HttpServletRequest request = mock(HttpServletRequest.class);
            Cookie cookie1 = new Cookie("token", "lowercase-token");
            Cookie cookie2 = new Cookie("Token", "mixed-case-token");
            Cookie cookie3 = new Cookie("TOKEN", "uppercase-token");
            Cookie[] cookies = {cookie1, cookie2, cookie3};
            
            when(request.getCookies()).thenReturn(cookies);

            // When
            String result = invokeGetTokenFromCookie(request);

            // Then
            assertThat(result).isEqualTo("uppercase-token");
        }

        private String invokeGetTokenFromCookie(HttpServletRequest request) throws Exception {
            Method method = ExternalAuthResource.class.getDeclaredMethod("getTokenFromCookie", HttpServletRequest.class);
            method.setAccessible(true);
            return (String) method.invoke(externalAuthResource, request);
        }
    }

    @Nested
    @DisplayName("getUserJson Tests")
    class GetUserJsonTests {

        @Test
        @DisplayName("should handle normal user serialization")
        void shouldHandleNormalUserSerialization() throws Exception {
            // Given
            User user = new User();
            user.setUserId(123);
            user.setLoginName("test@example.com");
            user.setFirstName("Test");
            user.setSurName("User");

            // When
            String result = invokeGetUserJson(user);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).contains("\"userId\":123");
            assertThat(result).contains("test@example.com");
        }

        @Test
        @DisplayName("should serialize user with null fields")
        void shouldSerializeUserWithNullFields() throws Exception {
            // Given
            User user = new User();
            user.setUserId(456);

            // When
            String result = invokeGetUserJson(user);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).contains("\"userId\":456");
        }

        @Test
        @DisplayName("should serialize user with all fields populated")
        void shouldSerializeUserWithAllFields() throws Exception {
            // Given
            User user = new User();
            user.setUserId(789);
            user.setLoginName("fulluser@test.com");
            user.setFirstName("John");
            user.setSurName("Doe");
            user.setEmailAddress("john.doe@test.com");
            user.setCompanyId(1000);
            user.setCompanyName("Test Company");

            // When
            String result = invokeGetUserJson(user);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).contains("\"userId\":789");
            assertThat(result).contains("fulluser@test.com");
            assertThat(result).contains("John");
            assertThat(result).contains("Doe");
        }

        private String invokeGetUserJson(User user) throws Exception {
            Method method = ExternalAuthResource.class.getDeclaredMethod("getUserJson", User.class);
            method.setAccessible(true);
            return (String) method.invoke(externalAuthResource, user);
        }
    }

    @Nested
    @DisplayName("generateTokenForUser Tests")
    class GenerateTokenForUserTests {

        @Test
        @DisplayName("should generate token for regular user")
        void shouldGenerateTokenForRegularUser() throws Exception {
            // Given
            User user = createMockUser(123, false, false);
            String scope = "read write";
            Token expectedToken = Token.builder()
                    .accessToken("generated-token")
                    .userId(123)
                    .scope(scope)
                    .build();

            when(userService.getScope(user)).thenReturn(scope);
            when(tokenService.generateToken(user, "password", getUserJsonString(user), scope))
                    .thenReturn(expectedToken);

            // When
            Token result = invokeGenerateTokenForUser(user, "password");

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getAccessToken()).isEqualTo("generated-token");
            assertThat(result.getForceSecurityUpgrade()).isNull();
        }

        @Test
        @DisplayName("should set forceSecurityUpgrade for legacy user with companyId 1000")
        void shouldSetForceSecurityUpgradeForLegacyUserWithInttraCompanyId() throws Exception {
            // Given
            User user = createMockUser(123, true, false);
            user.setCompanyId(1000);
            String scope = "read write";
            Token token = Token.builder()
                    .accessToken("generated-token")
                    .userId(123)
                    .scope(scope)
                    .build();

            when(userService.getScope(user)).thenReturn(scope);
            when(tokenService.generateToken(user, "password", getUserJsonString(user), scope))
                    .thenReturn(token);

            // When
            Token result = invokeGenerateTokenForUser(user, "password");

            // Then
            assertThat(result.getForceSecurityUpgrade()).isTrue();
        }

        @Test
        @DisplayName("should set forceSecurityUpgrade for legacy user with forceSecurityUpgrade flag")
        void shouldSetForceSecurityUpgradeForLegacyUserWithFlag() throws Exception {
            // Given
            User user = createMockUser(123, true, true);
            user.setCompanyId(2000);
            String scope = "read write";
            Token token = Token.builder()
                    .accessToken("generated-token")
                    .userId(123)
                    .scope(scope)
                    .build();

            when(userService.getScope(user)).thenReturn(scope);
            when(tokenService.generateToken(user, "password", getUserJsonString(user), scope))
                    .thenReturn(token);

            // When
            Token result = invokeGenerateTokenForUser(user, "password");

            // Then
            assertThat(result.getForceSecurityUpgrade()).isTrue();
        }

        @Test
        @DisplayName("should not set forceSecurityUpgrade for non-legacy user")
        void shouldNotSetForceSecurityUpgradeForNonLegacyUser() throws Exception {
            // Given
            User user = createMockUser(123, false, false);
            user.setCompanyId(1000);
            String scope = "read write";
            Token token = Token.builder()
                    .accessToken("generated-token")
                    .userId(123)
                    .scope(scope)
                    .build();

            when(userService.getScope(user)).thenReturn(scope);
            when(tokenService.generateToken(user, "password", getUserJsonString(user), scope))
                    .thenReturn(token);

            // When
            Token result = invokeGenerateTokenForUser(user, "password");

            // Then
            assertThat(result.getForceSecurityUpgrade()).isNull();
        }

        private Token invokeGenerateTokenForUser(User user, String grantType) throws Exception {
            Method method = ExternalAuthResource.class.getDeclaredMethod("generateTokenForUser", User.class, String.class);
            method.setAccessible(true);
            return (Token) method.invoke(externalAuthResource, user, grantType);
        }
    }

    // Helper methods
    private User createMockUser(int userId, boolean legacyUser, boolean forceSecurityUpgrade) {
        User user = new User();
        user.setUserId(userId);
        user.setLoginName("user" + userId + "@test.com");
        user.setFirstName("Test");
        user.setSurName("User");
        user.setLegacyUser(legacyUser);
        user.setForceSecurityUpgrade(forceSecurityUpgrade);
        user.setCompanyId(2000);
        return user;
    }

    private String getUserJsonString(User user) {
        try {
            return new ObjectMapper().writeValueAsString(user);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }
}
