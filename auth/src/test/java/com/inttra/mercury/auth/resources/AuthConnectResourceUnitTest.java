package com.inttra.mercury.auth.resources;

import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.ClientConnectRequest;
import com.inttra.mercury.auth.model.ConnectResponse;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.clients.providers.inttra.ClientService;
import com.inttra.mercury.users.providers.inttra.UserService;
import jakarta.ws.rs.WebApplicationException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AuthConnectResource
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class AuthConnectResourceUnitTest {

    @Mock
    private ClientService clientService;

    @Mock
    private UserService userService;

    @Mock
    private TokenService tokenService;

    private AuthConnectResource authConnectResource;

    @Before
    public void setUp() {
        authConnectResource = new AuthConnectResource(clientService, userService, tokenService);
    }

    // ========== Constructor Tests ==========

    @Test
    public void testConstructor() {
        assertNotNull(authConnectResource);
    }

    // ========== verifyClientRedirect() Tests ==========

    @Test
    public void testVerifyClientRedirect_WithValidCallbackAndOrigin_Succeeds() {
        ClientConnectRequest request = ClientConnectRequest.builder()
                .client_id("client123")
                .callbackUrl("https://example.com/callback")
                .origin("https://example.com")
                .build();

        Client client = Client.builder()
                .clientId("client123")
                .callbackUrl("https://example.com/callback")
                .domain("example.com")
                .build();

        when(clientService.getClient("client123")).thenReturn(client);

        authConnectResource.verifyClientRedirect(request);

        verify(clientService).getClient("client123");
    }

    @Test(expected = WebApplicationException.class)
    public void testVerifyClientRedirect_WithInvalidCallbackUrl_ThrowsForbidden() {
        ClientConnectRequest request = ClientConnectRequest.builder()
                .client_id("client123")
                .callbackUrl("https://malicious.com/callback")
                .origin("https://example.com")
                .build();

        Client client = Client.builder()
                .clientId("client123")
                .callbackUrl("https://example.com/callback")
                .domain("example.com")
                .build();

        when(clientService.getClient("client123")).thenReturn(client);

        authConnectResource.verifyClientRedirect(request);
    }

    @Test(expected = WebApplicationException.class)
    public void testVerifyClientRedirect_WithInvalidOrigin_ThrowsForbidden() {
        ClientConnectRequest request = ClientConnectRequest.builder()
                .client_id("client123")
                .callbackUrl("https://example.com/callback")
                .origin("https://malicious.com")
                .build();

        Client client = Client.builder()
                .clientId("client123")
                .callbackUrl("https://example.com/callback")
                .domain("example.com")
                .build();

        when(clientService.getClient("client123")).thenReturn(client);

        authConnectResource.verifyClientRedirect(request);
    }

    @Test(expected = WebApplicationException.class)
    public void testVerifyClientRedirect_WithBothInvalid_ThrowsForbidden() {
        ClientConnectRequest request = ClientConnectRequest.builder()
                .client_id("client123")
                .callbackUrl("https://malicious.com/callback")
                .origin("https://malicious.com")
                .build();

        Client client = Client.builder()
                .clientId("client123")
                .callbackUrl("https://example.com/callback")
                .domain("example.com")
                .build();

        when(clientService.getClient("client123")).thenReturn(client);

        authConnectResource.verifyClientRedirect(request);
    }

    // ========== connect() Tests ==========

    @Test
    public void testConnect_WithValidToken_ReturnsConnectResponse() {
        String authorization = "Bearer valid-token";
        String clientId = "client123";

        Token validToken = Token.builder()
                .accessToken("valid-token")
                .userId(123)
                .build();

        User testUser = User.builder()
                .userId(456)
                .loginName("testuser")
                .build();

        Token oneTimeToken = Token.builder()
                .accessToken("ott-code-123")
                .userId(123)
                .build();

        Client client = Client.builder()
                .clientId(clientId)
                .clientName("Test Client")
                .callbackUrl("https://example.com/callback")
                .domain("example.com")
                .build();

        when(clientService.getClient(clientId)).thenReturn(client);
        when(tokenService.validateToken(authorization)).thenReturn(validToken);
        when(userService.getUserById(123)).thenReturn(testUser);
        when(tokenService.generateOneTimeToken(eq(testUser), eq(43200))).thenReturn(oneTimeToken);

        ConnectResponse response = authConnectResource.connect(authorization, clientId);

        assertNotNull(response);
        assertEquals("Test Client", response.getClient_name());
        assertEquals(clientId, response.getClient_id());
        assertEquals("https://example.com/callback", response.getCallbackUrl());
        assertEquals("ott-code-123", response.getCode());

        verify(clientService).getClient(clientId);
        verify(tokenService).validateToken(authorization);
        verify(userService).getUserById(123);
        verify(tokenService).generateOneTimeToken(eq(testUser), eq(43200));
    }

    @Test
    public void testConnect_WithDifferentUserId_GeneratesOTT() {
        String authorization = "Bearer valid-token";
        String clientId = "client456";

        Token validToken = Token.builder()
                .accessToken("valid-token")
                .userId(456)
                .build();

        User testUser = User.builder()
                .userId(456)
                .loginName("anotheruser")
                .companyId(2000)
                .build();

        Token oneTimeToken = Token.builder()
                .accessToken("ott-code-456")
                .userId(456)
                .build();

        Client client = Client.builder()
                .clientId(clientId)
                .clientName("Another Client")
                .callbackUrl("https://another.com/callback")
                .domain("another.com")
                .build();

        when(clientService.getClient(clientId)).thenReturn(client);
        when(tokenService.validateToken(authorization)).thenReturn(validToken);
        when(userService.getUserById(456)).thenReturn(testUser);
        when(tokenService.generateOneTimeToken(eq(testUser), eq(43200))).thenReturn(oneTimeToken);

        ConnectResponse response = authConnectResource.connect(authorization, clientId);

        assertNotNull(response);
        assertEquals("Another Client", response.getClient_name());
        assertEquals("ott-code-456", response.getCode());

        verify(tokenService).generateOneTimeToken(eq(testUser), eq(43200));
    }

    @Test(expected = WebApplicationException.class)
    public void testConnect_WithInvalidToken_ThrowsException() {
        String authorization = "Bearer invalid-token";
        String clientId = "client123";

        when(tokenService.validateToken(authorization)).thenThrow(new WebApplicationException(403));

        authConnectResource.connect(authorization, clientId);
    }

    @Test(expected = WebApplicationException.class)
    public void testConnect_WithNonExistentClient_ThrowsException() {
        String authorization = "Bearer valid-token";
        String clientId = "non-existent";

        when(clientService.getClient(clientId)).thenThrow(new WebApplicationException(404));

        authConnectResource.connect(authorization, clientId);
    }

    @Test(expected = WebApplicationException.class)
    public void testConnect_WithNonExistentUser_ThrowsException() {
        String authorization = "Bearer valid-token";
        String clientId = "client123";

        Token validToken = Token.builder()
                .accessToken("valid-token")
                .userId(999)
                .build();

        Client client = Client.builder()
                .clientId(clientId)
                .clientName("Test Client")
                .callbackUrl("https://example.com/callback")
                .build();

        when(clientService.getClient(clientId)).thenReturn(client);
        when(tokenService.validateToken(authorization)).thenReturn(validToken);
        when(userService.getUserById(999)).thenThrow(new WebApplicationException(404));

        authConnectResource.connect(authorization, clientId);
    }

    @Test
    public void testConnect_VerifiesOTTExpirationTime() {
        String authorization = "Bearer valid-token";
        String clientId = "client123";

        Token validToken = Token.builder()
                .accessToken("valid-token")
                .userId(123)
                .build();

        User testUser = User.builder()
                .userId(123)
                .loginName("testuser")
                .build();

        Token oneTimeToken = Token.builder()
                .accessToken("ott-code")
                .build();

        Client client = Client.builder()
                .clientId(clientId)
                .clientName("Test Client")
                .callbackUrl("https://example.com/callback")
                .build();

        when(clientService.getClient(clientId)).thenReturn(client);
        when(tokenService.validateToken(authorization)).thenReturn(validToken);
        when(userService.getUserById(123)).thenReturn(testUser);
        when(tokenService.generateOneTimeToken(any(User.class), eq(43200))).thenReturn(oneTimeToken);

        authConnectResource.connect(authorization, clientId);

        // Verify OTT is generated with 43200 seconds (12 hours) expiration
        verify(tokenService).generateOneTimeToken(any(User.class), eq(43200));
    }
}
