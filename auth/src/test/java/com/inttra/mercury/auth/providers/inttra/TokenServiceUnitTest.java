package com.inttra.mercury.auth.providers.inttra;

import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.ContextSwitchRequest;
import com.inttra.mercury.auth.model.ContextSwitchType;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.persistence.TokenDao;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TokenService using JUnit 4 and Mockito.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class TokenServiceUnitTest {

    @Mock
    private TokenDao mockTokenDao;

    private TokenService tokenService;

    @Before
    public void setUp() {
        tokenService = new TokenService(mockTokenDao);
    }

    // ========== Constructor Tests ==========

    @Test
    public void testConstructor_WithValidTokenDao_CreatesInstance() {
        TokenService service = new TokenService(mockTokenDao);
        assertNotNull(service);
    }

    // ========== generateToken(Client) Tests ==========

    @Test
    public void testGenerateToken_WithClient_ReturnsValidToken() {
        // Arrange
        Client client = Client.builder()
                .clientId("client123")
                .tokenExpiryType("InactivityTimeout")
                .tokenTtl(3600)
                .build();

        Token savedToken = Token.builder()
                .accessToken("generated-token-123")
                .clientId("client123")
                .tokenExpiryType("InactivityTimeout")
                .tokenTtl(3600)
                .build();

        when(mockTokenDao.addToken(any(Token.class))).thenReturn(savedToken);

        // Act
        Token result = tokenService.generateToken(client, "client_credentials", "{\"user\":\"test\"}", "read write");

        // Assert
        assertNotNull(result);
        assertEquals("generated-token-123", result.getAccessToken());
        assertEquals("Bearer", result.getTokenType());
        assertEquals("client123", result.getClientId());

        ArgumentCaptor<Token> tokenCaptor = ArgumentCaptor.forClass(Token.class);
        verify(mockTokenDao).addToken(tokenCaptor.capture());

        Token capturedToken = tokenCaptor.getValue();
        assertEquals("client123", capturedToken.getClientId());
        assertEquals("client_credentials", capturedToken.getGrantType());
        assertEquals("InactivityTimeout", capturedToken.getTokenExpiryType());
        assertEquals(3600, capturedToken.getTokenTtl());
        assertEquals("Bearer", capturedToken.getTokenType());
        assertEquals("{\"user\":\"test\"}", capturedToken.getPrincipalDetails());
        assertEquals("read write", capturedToken.getScope());
        assertNotNull(capturedToken.getAccessToken());
        assertNotNull(capturedToken.getTokenGeneratedUtc());
        assertNotNull(capturedToken.getTokenLastAccessUtc());
    }

    @Test
    public void testGenerateToken_WithClient_FixedTimeout_GeneratesCorrectToken() {
        // Arrange
        Client client = Client.builder()
                .clientId("client456")
                .tokenExpiryType("FixedTimeout")
                .tokenTtl(7200)
                .build();

        Token savedToken = Token.builder()
                .accessToken("fixed-token-456")
                .clientId("client456")
                .tokenExpiryType("FixedTimeout")
                .tokenTtl(7200)
                .build();

        when(mockTokenDao.addToken(any(Token.class))).thenReturn(savedToken);

        // Act
        Token result = tokenService.generateToken(client, "authorization_code", null, null);

        // Assert
        assertNotNull(result);
        assertEquals("fixed-token-456", result.getAccessToken());
        assertEquals("Bearer", result.getTokenType());

        ArgumentCaptor<Token> tokenCaptor = ArgumentCaptor.forClass(Token.class);
        verify(mockTokenDao).addToken(tokenCaptor.capture());

        Token capturedToken = tokenCaptor.getValue();
        assertEquals("FixedTimeout", capturedToken.getTokenExpiryType());
        assertEquals(7200, capturedToken.getTokenTtl());
        assertNull(capturedToken.getPrincipalDetails());
        assertNull(capturedToken.getScope());
    }

    @Test
    public void testGenerateToken_WithClient_NullScope_HandlesCorrectly() {
        // Arrange
        Client client = Client.builder()
                .clientId("client789")
                .tokenExpiryType("InactivityTimeout")
                .tokenTtl(1800)
                .build();

        Token savedToken = Token.builder()
                .accessToken("token-789")
                .build();

        when(mockTokenDao.addToken(any(Token.class))).thenReturn(savedToken);

        // Act
        Token result = tokenService.generateToken(client, "client_credentials", "{}", null);

        // Assert
        assertNotNull(result);
        verify(mockTokenDao).addToken(any(Token.class));
    }

    @Test
    public void testGenerateToken_WithClient_SpecialCharactersInPrincipalDetails_HandlesCorrectly() {
        // Arrange
        Client client = Client.builder()
                .clientId("client-special")
                .tokenExpiryType("InactivityTimeout")
                .tokenTtl(3600)
                .build();

        String principalWithSpecialChars = "{\"name\":\"Test<>&'\\\"User\",\"email\":\"test@example.com\"}";

        Token savedToken = Token.builder()
                .accessToken("token-special")
                .build();

        when(mockTokenDao.addToken(any(Token.class))).thenReturn(savedToken);

        // Act
        Token result = tokenService.generateToken(client, "password", principalWithSpecialChars, "admin");

        // Assert
        assertNotNull(result);

        ArgumentCaptor<Token> tokenCaptor = ArgumentCaptor.forClass(Token.class);
        verify(mockTokenDao).addToken(tokenCaptor.capture());

        Token capturedToken = tokenCaptor.getValue();
        assertEquals(principalWithSpecialChars, capturedToken.getPrincipalDetails());
    }

    // ========== generateToken(User) Tests ==========

    @Test
    public void testGenerateToken_WithUser_ReturnsValidToken() {
        // Arrange
        User user = User.builder()
                .userId(12345)
                .build();

        Token savedToken = Token.builder()
                .accessToken("user-token-123")
                .userId(12345)
                .tokenExpiryType("InactivityTimeout")
                .tokenTtl(1800)
                .build();

        when(mockTokenDao.addToken(any(Token.class))).thenReturn(savedToken);

        // Act
        Token result = tokenService.generateToken(user, "password", "{\"userId\":12345}", "user");

        // Assert
        assertNotNull(result);
        assertEquals("user-token-123", result.getAccessToken());
        assertEquals("Bearer", result.getTokenType());

        ArgumentCaptor<Token> tokenCaptor = ArgumentCaptor.forClass(Token.class);
        verify(mockTokenDao).addToken(tokenCaptor.capture());

        Token capturedToken = tokenCaptor.getValue();
        assertEquals(12345, capturedToken.getUserId());
        assertEquals("password", capturedToken.getGrantType());
        assertEquals("InactivityTimeout", capturedToken.getTokenExpiryType());
        assertEquals(1800, capturedToken.getTokenTtl());
        assertEquals("Bearer", capturedToken.getTokenType());
        assertEquals("{\"userId\":12345}", capturedToken.getPrincipalDetails());
        assertEquals("user", capturedToken.getScope());
    }

    @Test
    public void testGenerateToken_WithUser_UsesResourceOwnerGrantTTL() {
        // Arrange
        User user = User.builder()
                .userId(99999)
                .build();

        Token savedToken = Token.builder()
                .accessToken("token-ttl")
                .build();

        when(mockTokenDao.addToken(any(Token.class))).thenReturn(savedToken);

        // Act
        tokenService.generateToken(user, "authorization_code", null, null);

        // Assert
        ArgumentCaptor<Token> tokenCaptor = ArgumentCaptor.forClass(Token.class);
        verify(mockTokenDao).addToken(tokenCaptor.capture());

        Token capturedToken = tokenCaptor.getValue();
        assertEquals(1800, capturedToken.getTokenTtl()); // RESOURCE_OWNER_GRANT_TOKEN_TTL
        assertEquals("InactivityTimeout", capturedToken.getTokenExpiryType());
    }

    @Test
    public void testGenerateToken_WithUser_DifferentGrantTypes_HandlesCorrectly() {
        // Arrange
        User user = User.builder().userId(111).build();
        Token savedToken = Token.builder().accessToken("token-grant").build();

        when(mockTokenDao.addToken(any(Token.class))).thenReturn(savedToken);

        // Act
        tokenService.generateToken(user, "refresh_token", "{}", "refresh");

        // Assert
        ArgumentCaptor<Token> tokenCaptor = ArgumentCaptor.forClass(Token.class);
        verify(mockTokenDao).addToken(tokenCaptor.capture());

        Token capturedToken = tokenCaptor.getValue();
        assertEquals("refresh_token", capturedToken.getGrantType());
    }

    // ========== generateOneTimeToken Tests ==========

    @Test
    public void testGenerateOneTimeToken_WithValidUser_ReturnsOneTimeToken() {
        // Arrange
        User user = User.builder()
                .userId(54321)
                .build();

        Token savedToken = Token.builder()
                .accessToken("ott-token-123")
                .userId(54321)
                .tokenExpiryType("OneTimeUse")
                .tokenTtl(600)
                .build();

        when(mockTokenDao.addToken(any(Token.class))).thenReturn(savedToken);

        // Act
        Token result = tokenService.generateOneTimeToken(user, 600);

        // Assert
        assertNotNull(result);
        assertEquals("ott-token-123", result.getAccessToken());
        assertEquals("Bearer", result.getTokenType());

        ArgumentCaptor<Token> tokenCaptor = ArgumentCaptor.forClass(Token.class);
        verify(mockTokenDao).addToken(tokenCaptor.capture());

        Token capturedToken = tokenCaptor.getValue();
        assertEquals(54321, capturedToken.getUserId());
        assertEquals("password", capturedToken.getGrantType());
        assertEquals("OneTimeUse", capturedToken.getTokenExpiryType());
        assertEquals(600, capturedToken.getTokenTtl());
        assertNull(capturedToken.getPrincipalDetails());
    }

    @Test
    public void testGenerateOneTimeToken_WithDifferentTTL_CreatesCorrectToken() {
        // Arrange
        User user = User.builder().userId(999).build();
        Token savedToken = Token.builder().accessToken("ott-300").build();

        when(mockTokenDao.addToken(any(Token.class))).thenReturn(savedToken);

        // Act
        tokenService.generateOneTimeToken(user, 300);

        // Assert
        ArgumentCaptor<Token> tokenCaptor = ArgumentCaptor.forClass(Token.class);
        verify(mockTokenDao).addToken(tokenCaptor.capture());

        Token capturedToken = tokenCaptor.getValue();
        assertEquals(300, capturedToken.getTokenTtl());
        assertEquals("OneTimeUse", capturedToken.getTokenExpiryType());
    }

    @Test
    public void testGenerateOneTimeToken_WithLargeTTL_HandlesCorrectly() {
        // Arrange
        User user = User.builder().userId(777).build();
        Token savedToken = Token.builder().accessToken("ott-large").build();

        when(mockTokenDao.addToken(any(Token.class))).thenReturn(savedToken);

        // Act
        tokenService.generateOneTimeToken(user, 86400); // 24 hours

        // Assert
        ArgumentCaptor<Token> tokenCaptor = ArgumentCaptor.forClass(Token.class);
        verify(mockTokenDao).addToken(tokenCaptor.capture());

        Token capturedToken = tokenCaptor.getValue();
        assertEquals(86400, capturedToken.getTokenTtl());
    }

    // ========== validateToken Tests ==========

    @Test
    public void testValidateToken_WithValidBearerToken_ReturnsValidToken() {
        // Arrange
        String authorization = "Bearer valid-token-123";
        Token validToken = Token.builder()
                .accessToken("valid-token-123")
                .tokenExpiryType("InactivityTimeout")
                .tokenTtl(3600)
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();

        when(mockTokenDao.getToken("valid-token-123")).thenReturn(validToken);
        when(mockTokenDao.updateToken(any(Token.class))).thenReturn(validToken);

        // Act
        Token result = tokenService.validateToken(authorization);

        // Assert
        assertNotNull(result);
        assertTrue(result.isValid());
        assertEquals("Bearer", result.getTokenType());
        verify(mockTokenDao).getToken("valid-token-123");
        verify(mockTokenDao).updateToken(any(Token.class));
    }

    @Test
    public void testValidateToken_WithValidTokenWithoutBearer_ReturnsValidToken() {
        // Arrange
        String authorization = "valid-token-456";
        Token validToken = Token.builder()
                .accessToken("valid-token-456")
                .tokenExpiryType("InactivityTimeout")
                .tokenTtl(3600)
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();

        when(mockTokenDao.getToken("valid-token-456")).thenReturn(validToken);
        when(mockTokenDao.updateToken(any(Token.class))).thenReturn(validToken);

        // Act
        Token result = tokenService.validateToken(authorization);

        // Assert
        assertNotNull(result);
        assertTrue(result.isValid());
        verify(mockTokenDao).getToken("valid-token-456");
    }

    @Test(expected = WebApplicationException.class)
    public void testValidateToken_WithNullAuthorization_ThrowsBadRequest() {
        // Act
        tokenService.validateToken(null);
    }

    @Test(expected = WebApplicationException.class)
    public void testValidateToken_WithEmptyAuthorization_ThrowsBadRequest() {
        // Act
        tokenService.validateToken("");
    }

    @Test(expected = WebApplicationException.class)
    public void testValidateToken_WithNonExistentToken_ThrowsUnauthorized() {
        // Arrange
        when(mockTokenDao.getToken(anyString())).thenReturn(null);

        // Act
        tokenService.validateToken("Bearer non-existent-token");
    }

    @Test(expected = WebApplicationException.class)
    public void testValidateToken_WithInvalidToken_ThrowsUnauthorized() {
        // Arrange
        Token invalidToken = Token.builder()
                .accessToken("invalid-token")
                .tokenExpiryType("FixedTimeout")
                .tokenTtl(1) // 1 second TTL
                .tokenGeneratedUtc(new Date(System.currentTimeMillis() - 10000)) // 10 seconds ago
                .tokenLastAccessUtc(new Date(System.currentTimeMillis() - 10000))
                .build();

        when(mockTokenDao.getToken("invalid-token")).thenReturn(invalidToken);

        // Act
        tokenService.validateToken("Bearer invalid-token");
    }

    @Test
    public void testValidateToken_WithFixedTimeoutToken_DoesNotUpdateToken() {
        // Arrange
        String authorization = "Bearer fixed-token";
        Token fixedToken = Token.builder()
                .accessToken("fixed-token")
                .tokenExpiryType("FixedTimeout")
                .tokenTtl(3600)
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();

        when(mockTokenDao.getToken("fixed-token")).thenReturn(fixedToken);

        // Act
        Token result = tokenService.validateToken(authorization);

        // Assert
        assertNotNull(result);
        verify(mockTokenDao).getToken("fixed-token");
        verify(mockTokenDao, never()).updateToken(any(Token.class));
    }

    @Test
    public void testValidateToken_WithInactivityTimeoutToken_UpdatesLastAccessTime() {
        // Arrange
        String authorization = "Bearer inactivity-token";
        Date oldAccessTime = new Date(System.currentTimeMillis() - 60000);
        Token inactivityToken = Token.builder()
                .accessToken("inactivity-token")
                .tokenExpiryType("InactivityTimeout")
                .tokenTtl(3600)
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(oldAccessTime)
                .build();

        when(mockTokenDao.getToken("inactivity-token")).thenReturn(inactivityToken);
        when(mockTokenDao.updateToken(any(Token.class))).thenReturn(inactivityToken);

        // Act
        Token result = tokenService.validateToken(authorization);

        // Assert
        assertNotNull(result);
        verify(mockTokenDao).updateToken(any(Token.class));

        ArgumentCaptor<Token> tokenCaptor = ArgumentCaptor.forClass(Token.class);
        verify(mockTokenDao).updateToken(tokenCaptor.capture());

        Token updatedToken = tokenCaptor.getValue();
        assertNotNull(updatedToken.getTokenLastAccessUtc());
        assertTrue(updatedToken.getTokenLastAccessUtc().after(oldAccessTime) ||
                updatedToken.getTokenLastAccessUtc().equals(oldAccessTime));
    }

    @Test
    public void testValidateToken_WithOneTimeUseToken_DoesNotUpdateToken() {
        // Arrange
        String authorization = "Bearer ott-token";
        Token ottToken = Token.builder()
                .accessToken("ott-token")
                .tokenExpiryType("OneTimeUse")
                .tokenTtl(600)
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();

        when(mockTokenDao.getToken("ott-token")).thenReturn(ottToken);

        // Act
        Token result = tokenService.validateToken(authorization);

        // Assert
        assertNotNull(result);
        verify(mockTokenDao, never()).updateToken(any(Token.class));
    }

    // ========== setContextSwitch Tests ==========

    @Test
    public void testSetContextSwitch_WithValidRequest_UpdatesToken() {
        // Arrange
        String authorization = "Bearer switch-token";
        ContextSwitchRequest request = ContextSwitchRequest.builder()
                .switchCompanyId(9999)
                .switchLoginName("switched-user")
                .contextSwitchType(ContextSwitchType.AdminUserSwitch)
                .switchUserId(8888)
                .build();

        Token existingToken = Token.builder()
                .accessToken("switch-token")
                .userId(1111)
                .build();

        when(mockTokenDao.getToken("switch-token")).thenReturn(existingToken);
        when(mockTokenDao.updateToken(any(Token.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Token result = tokenService.setContextSwitch(authorization, request);

        // Assert
        assertNotNull(result);
        assertEquals(Integer.valueOf(9999), result.getSwitchCompanyId());
        assertEquals("switched-user", result.getSwitchLoginName());
        assertEquals("AdminUserSwitch", result.getContextSwitchType());
        assertEquals(Integer.valueOf(8888), result.getSwitchUserId());

        ArgumentCaptor<Token> tokenCaptor = ArgumentCaptor.forClass(Token.class);
        verify(mockTokenDao).updateToken(tokenCaptor.capture());

        Token capturedToken = tokenCaptor.getValue();
        assertEquals(Integer.valueOf(9999), capturedToken.getSwitchCompanyId());
        assertEquals("switched-user", capturedToken.getSwitchLoginName());
        assertEquals("AdminUserSwitch", capturedToken.getContextSwitchType());
    }

    @Test
    public void testSetContextSwitch_WithoutBearerPrefix_HandlesCorrectly() {
        // Arrange
        String authorization = "switch-token-no-bearer";
        ContextSwitchRequest request = ContextSwitchRequest.builder()
                .switchCompanyId(7777)
                .switchLoginName("admin")
                .contextSwitchType(ContextSwitchType.UserCompanySwitch)
                .build();

        Token existingToken = Token.builder().accessToken("switch-token-no-bearer").build();
        Token updatedToken = Token.builder()
                .accessToken("switch-token-no-bearer")
                .switchCompanyId(7777)
                .build();

        when(mockTokenDao.getToken("switch-token-no-bearer")).thenReturn(existingToken);
        when(mockTokenDao.updateToken(any(Token.class))).thenReturn(updatedToken);

        // Act
        Token result = tokenService.setContextSwitch(authorization, request);

        // Assert
        assertNotNull(result);
        verify(mockTokenDao).getToken("switch-token-no-bearer");
    }

    @Test
    public void testSetContextSwitch_WithCompanyContextSwitchType_UpdatesCorrectly() {
        // Arrange
        String authorization = "Bearer company-switch-token";
        ContextSwitchRequest request = ContextSwitchRequest.builder()
                .switchCompanyId(5555)
                .switchLoginName("company-admin")
                .contextSwitchType(ContextSwitchType.UserCompanySwitch)
                .build();

        Token existingToken = Token.builder().accessToken("company-switch-token").build();
        Token updatedToken = Token.builder()
                .accessToken("company-switch-token")
                .contextSwitchType("UserCompanySwitch")
                .build();

        when(mockTokenDao.getToken("company-switch-token")).thenReturn(existingToken);
        when(mockTokenDao.updateToken(any(Token.class))).thenReturn(updatedToken);

        // Act
        Token result = tokenService.setContextSwitch(authorization, request);

        // Assert
        assertNotNull(result);
        verify(mockTokenDao).updateToken(any(Token.class));
    }

    // ========== restoreContextSwitch Tests ==========

    @Test
    public void testRestoreContextSwitch_WithValidToken_ClearsContextSwitch() {
        // Arrange
        String authorization = "Bearer restore-token";
        Token existingToken = Token.builder()
                .accessToken("restore-token")
                .userId(2222)
                .switchCompanyId(9999)
                .switchLoginName("switched-user")
                .contextSwitchType("USER")
                .switchUserId(8888)
                .build();

        Token restoredToken = Token.builder()
                .accessToken("restore-token")
                .userId(2222)
                .build();

        when(mockTokenDao.getToken("restore-token")).thenReturn(existingToken);
        when(mockTokenDao.updateToken(any(Token.class))).thenReturn(restoredToken);

        // Act
        Token result = tokenService.restoreContextSwitch(authorization);

        // Assert
        assertNotNull(result);
        assertNull(result.getSwitchCompanyId());
        assertNull(result.getSwitchLoginName());
        assertNull(result.getContextSwitchType());

        ArgumentCaptor<Token> tokenCaptor = ArgumentCaptor.forClass(Token.class);
        verify(mockTokenDao).updateToken(tokenCaptor.capture());

        Token capturedToken = tokenCaptor.getValue();
        assertNull(capturedToken.getSwitchCompanyId());
        assertNull(capturedToken.getSwitchLoginName());
        assertNull(capturedToken.getContextSwitchType());
    }

    @Test
    public void testRestoreContextSwitch_WithoutBearerPrefix_HandlesCorrectly() {
        // Arrange
        String authorization = "restore-token-no-bearer";
        Token existingToken = Token.builder()
                .accessToken("restore-token-no-bearer")
                .switchCompanyId(1234)
                .build();
        Token restoredToken = Token.builder().accessToken("restore-token-no-bearer").build();

        when(mockTokenDao.getToken("restore-token-no-bearer")).thenReturn(existingToken);
        when(mockTokenDao.updateToken(any(Token.class))).thenReturn(restoredToken);

        // Act
        Token result = tokenService.restoreContextSwitch(authorization);

        // Assert
        assertNotNull(result);
        verify(mockTokenDao).getToken("restore-token-no-bearer");
    }

    @Test
    public void testRestoreContextSwitch_WithAlreadyRestoredToken_HandlesCorrectly() {
        // Arrange
        String authorization = "Bearer already-restored-token";
        Token existingToken = Token.builder()
                .accessToken("already-restored-token")
                .userId(3333)
                .build();

        when(mockTokenDao.getToken("already-restored-token")).thenReturn(existingToken);
        when(mockTokenDao.updateToken(any(Token.class))).thenReturn(existingToken);

        // Act
        Token result = tokenService.restoreContextSwitch(authorization);

        // Assert
        assertNotNull(result);
        verify(mockTokenDao).updateToken(any(Token.class));
    }

    // ========== invalidateToken Tests ==========

    @Test
    public void testInvalidateToken_WithValidToken_SetsTTLToZero() {
        // Arrange
        String authorization = "Bearer invalidate-token";
        Token existingToken = Token.builder()
                .accessToken("invalidate-token")
                .tokenTtl(3600)
                .build();

        Token invalidatedToken = Token.builder()
                .accessToken("invalidate-token")
                .tokenTtl(0)
                .build();

        when(mockTokenDao.getToken("invalidate-token")).thenReturn(existingToken);
        when(mockTokenDao.updateToken(any(Token.class))).thenReturn(invalidatedToken);

        // Act
        boolean result = tokenService.invalidateToken(authorization);

        // Assert
        assertTrue(result);

        ArgumentCaptor<Token> tokenCaptor = ArgumentCaptor.forClass(Token.class);
        verify(mockTokenDao).updateToken(tokenCaptor.capture());

        Token capturedToken = tokenCaptor.getValue();
        assertEquals(0, capturedToken.getTokenTtl());
    }

    @Test
    public void testInvalidateToken_WithoutBearerPrefix_HandlesCorrectly() {
        // Arrange
        String authorization = "invalidate-no-bearer";
        Token existingToken = Token.builder()
                .accessToken("invalidate-no-bearer")
                .tokenTtl(1800)
                .build();

        when(mockTokenDao.getToken("invalidate-no-bearer")).thenReturn(existingToken);
        when(mockTokenDao.updateToken(any(Token.class))).thenReturn(existingToken);

        // Act
        boolean result = tokenService.invalidateToken(authorization);

        // Assert
        assertTrue(result);
        verify(mockTokenDao).getToken("invalidate-no-bearer");
    }

    @Test
    public void testInvalidateToken_WithAlreadyInvalidToken_UpdatesCorrectly() {
        // Arrange
        String authorization = "Bearer already-invalid";
        Token existingToken = Token.builder()
                .accessToken("already-invalid")
                .tokenTtl(0)
                .build();

        when(mockTokenDao.getToken("already-invalid")).thenReturn(existingToken);
        when(mockTokenDao.updateToken(any(Token.class))).thenReturn(existingToken);

        // Act
        boolean result = tokenService.invalidateToken(authorization);

        // Assert
        assertTrue(result);
        verify(mockTokenDao).updateToken(any(Token.class));
    }

    // ========== invalidateActiveOTTForUser Tests ==========

    @Test
    public void testInvalidateActiveOTTForUser_WithMultipleTokens_InvalidatesAll() {
        // Arrange
        Integer userId = 12345;

        Token token1 = Token.builder().accessToken("ott-1").tokenTtl(600).build();
        Token token2 = Token.builder().accessToken("ott-2").tokenTtl(300).build();
        Token token3 = Token.builder().accessToken("ott-3").tokenTtl(900).build();

        when(mockTokenDao.getActiveOneTimeTokensForUser("12345"))
                .thenReturn(Arrays.asList(token1, token2, token3));
        when(mockTokenDao.getToken(anyString())).thenReturn(token1, token2, token3);
        when(mockTokenDao.updateToken(any(Token.class))).thenReturn(token1);

        // Act
        boolean result = tokenService.invalidateActiveOTTForUser(userId);

        // Assert
        assertTrue(result);
        verify(mockTokenDao).getActiveOneTimeTokensForUser("12345");
        verify(mockTokenDao, times(3)).getToken(anyString());
        verify(mockTokenDao, times(3)).updateToken(any(Token.class));
    }

    @Test
    public void testInvalidateActiveOTTForUser_WithNoTokens_ReturnsTrue() {
        // Arrange
        Integer userId = 99999;
        when(mockTokenDao.getActiveOneTimeTokensForUser("99999"))
                .thenReturn(Collections.emptyList());

        // Act
        boolean result = tokenService.invalidateActiveOTTForUser(userId);

        // Assert
        assertTrue(result);
        verify(mockTokenDao).getActiveOneTimeTokensForUser("99999");
        verify(mockTokenDao, never()).updateToken(any(Token.class));
    }

    @Test
    public void testInvalidateActiveOTTForUser_WithSingleToken_InvalidatesCorrectly() {
        // Arrange
        Integer userId = 55555;
        Token token = Token.builder().accessToken("single-ott").tokenTtl(600).build();

        when(mockTokenDao.getActiveOneTimeTokensForUser("55555"))
                .thenReturn(Collections.singletonList(token));
        when(mockTokenDao.getToken("single-ott")).thenReturn(token);
        when(mockTokenDao.updateToken(any(Token.class))).thenReturn(token);

        // Act
        boolean result = tokenService.invalidateActiveOTTForUser(userId);

        // Assert
        assertTrue(result);
        verify(mockTokenDao).getActiveOneTimeTokensForUser("55555");
        verify(mockTokenDao).getToken("single-ott");
        verify(mockTokenDao).updateToken(any(Token.class));
    }

    // ========== deleteTokens Tests ==========

    @Test
    public void testDeleteTokens_WithValidClientId_CallsDao() {
        // Arrange
        String clientId = "client-to-delete";

        // Act
        tokenService.deleteTokens(clientId);

        // Assert
        verify(mockTokenDao).delete(clientId);
    }

    @Test
    public void testDeleteTokens_WithDifferentClientId_CallsDao() {
        // Arrange
        String clientId = "another-client-123";

        // Act
        tokenService.deleteTokens(clientId);

        // Assert
        verify(mockTokenDao).delete(clientId);
    }

    @Test
    public void testDeleteTokens_WithSpecialCharactersInClientId_CallsDao() {
        // Arrange
        String clientId = "client-with-special!@#$%";

        // Act
        tokenService.deleteTokens(clientId);

        // Assert
        verify(mockTokenDao).delete(clientId);
    }

    // ========== getActiveOneTimeTokensForUser Tests ==========

    @Test
    public void testGetActiveOneTimeTokensForUser_WithMultipleTokens_ReturnsAllTokens() {
        // Arrange
        Integer userId = 77777;

        Token token1 = Token.builder().accessToken("ott-a").build();
        Token token2 = Token.builder().accessToken("ott-b").build();
        Token token3 = Token.builder().accessToken("ott-c").build();

        when(mockTokenDao.getActiveOneTimeTokensForUser("77777"))
                .thenReturn(Arrays.asList(token1, token2, token3));

        // Act
        List<Token> result = tokenService.getActiveOneTimeTokensForUser(userId);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("ott-a", result.get(0).getAccessToken());
        assertEquals("ott-b", result.get(1).getAccessToken());
        assertEquals("ott-c", result.get(2).getAccessToken());
        verify(mockTokenDao).getActiveOneTimeTokensForUser("77777");
    }

    @Test
    public void testGetActiveOneTimeTokensForUser_WithNoTokens_ReturnsEmptyList() {
        // Arrange
        Integer userId = 88888;
        when(mockTokenDao.getActiveOneTimeTokensForUser("88888"))
                .thenReturn(Collections.emptyList());

        // Act
        List<Token> result = tokenService.getActiveOneTimeTokensForUser(userId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(mockTokenDao).getActiveOneTimeTokensForUser("88888");
    }

    @Test
    public void testGetActiveOneTimeTokensForUser_WithSingleToken_ReturnsSingletonList() {
        // Arrange
        Integer userId = 11111;
        Token token = Token.builder().accessToken("single-ott-user").build();

        when(mockTokenDao.getActiveOneTimeTokensForUser("11111"))
                .thenReturn(Collections.singletonList(token));

        // Act
        List<Token> result = tokenService.getActiveOneTimeTokensForUser(userId);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("single-ott-user", result.get(0).getAccessToken());
    }

    @Test
    public void testGetActiveOneTimeTokensForUser_ConvertsUserIdToString() {
        // Arrange
        Integer userId = 123456789;
        when(mockTokenDao.getActiveOneTimeTokensForUser("123456789"))
                .thenReturn(new ArrayList<>());

        // Act
        tokenService.getActiveOneTimeTokensForUser(userId);

        // Assert
        verify(mockTokenDao).getActiveOneTimeTokensForUser("123456789");
    }

    // ========== getToken Tests ==========

    @Test
    public void testGetToken_WithBearerPrefix_ReturnsToken() {
        // Arrange
        String authorization = "Bearer get-token-123";
        Token expectedToken = Token.builder()
                .accessToken("get-token-123")
                .userId(4444)
                .build();

        when(mockTokenDao.getToken("get-token-123")).thenReturn(expectedToken);

        // Act
        Token result = tokenService.getToken(authorization);

        // Assert
        assertNotNull(result);
        assertEquals("get-token-123", result.getAccessToken());
        assertEquals(4444, result.getUserId());
        verify(mockTokenDao).getToken("get-token-123");
    }

    @Test
    public void testGetToken_WithoutBearerPrefix_ReturnsToken() {
        // Arrange
        String authorization = "get-token-456";
        Token expectedToken = Token.builder()
                .accessToken("get-token-456")
                .clientId("client999")
                .build();

        when(mockTokenDao.getToken("get-token-456")).thenReturn(expectedToken);

        // Act
        Token result = tokenService.getToken(authorization);

        // Assert
        assertNotNull(result);
        assertEquals("get-token-456", result.getAccessToken());
        assertEquals("client999", result.getClientId());
        verify(mockTokenDao).getToken("get-token-456");
    }

    @Test
    public void testGetToken_WithNonExistentToken_ReturnsNull() {
        // Arrange
        String authorization = "Bearer non-existent";
        when(mockTokenDao.getToken("non-existent")).thenReturn(null);

        // Act
        Token result = tokenService.getToken(authorization);

        // Assert
        assertNull(result);
        verify(mockTokenDao).getToken("non-existent");
    }

    @Test
    public void testGetToken_WithSpecialCharactersInToken_HandlesCorrectly() {
        // Arrange
        String authorization = "Bearer token-with-special-chars!@#$%^&*()";
        Token expectedToken = Token.builder()
                .accessToken("token-with-special-chars!@#$%^&*()")
                .build();

        when(mockTokenDao.getToken("token-with-special-chars!@#$%^&*()")).thenReturn(expectedToken);

        // Act
        Token result = tokenService.getToken(authorization);

        // Assert
        assertNotNull(result);
        verify(mockTokenDao).getToken("token-with-special-chars!@#$%^&*()");
    }

    // ========== Edge Case Tests ==========

    @Test
    public void testValidateToken_VerifyBadRequestException_HasCorrectStatus() {
        // Act & Assert
        try {
            tokenService.validateToken(null);
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void testValidateToken_VerifyUnauthorizedException_HasCorrectStatus() {
        // Arrange
        when(mockTokenDao.getToken(anyString())).thenReturn(null);

        // Act & Assert
        try {
            tokenService.validateToken("Bearer test-token");
            fail("Expected WebApplicationException");
        } catch (WebApplicationException e) {
            assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), e.getResponse().getStatus());
        }
    }

    @Test
    public void testGenerateToken_VerifiesUniqueTokenGeneration() {
        // Arrange
        Client client = Client.builder()
                .clientId("unique-client")
                .tokenExpiryType("InactivityTimeout")
                .tokenTtl(3600)
                .build();

        when(mockTokenDao.addToken(any(Token.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Token token1 = tokenService.generateToken(client, "password", null, null);
        Token token2 = tokenService.generateToken(client, "password", null, null);

        // Assert
        assertNotNull(token1.getAccessToken());
        assertNotNull(token2.getAccessToken());
        assertNotEquals(token1.getAccessToken(), token2.getAccessToken());
    }

    @Test
    public void testInvalidateActiveOTTForUser_WithLargeNumberOfTokens_InvalidatesAll() {
        // Arrange
        Integer userId = 99999;
        List<Token> tokens = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            tokens.add(Token.builder().accessToken("ott-" + i).tokenTtl(600).build());
        }

        when(mockTokenDao.getActiveOneTimeTokensForUser("99999")).thenReturn(tokens);
        when(mockTokenDao.getToken(anyString())).thenAnswer(invocation -> {
            String accessToken = invocation.getArgument(0);
            return Token.builder().accessToken(accessToken).tokenTtl(600).build();
        });
        when(mockTokenDao.updateToken(any(Token.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        boolean result = tokenService.invalidateActiveOTTForUser(userId);

        // Assert
        assertTrue(result);
        verify(mockTokenDao, times(50)).getToken(anyString());
        verify(mockTokenDao, times(50)).updateToken(any(Token.class));
    }
}
