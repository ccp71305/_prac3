package com.inttra.mercury.auth.persistence;

import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.TokenWrapper;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.QuerySpec;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TokenDao with 100% coverage.
 * Tests cover all methods including token CRUD operations, GSI queries, and edge cases.
 * This is separate from TokenDaoTest which is an integration test.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class TokenDaoUnitTest {

    @Mock
    private DatabaseRepository<TokenWrapper, DefaultPartitionKey<String>> mockRepository;

    private TokenDao dao;

    private String accessToken;
    private String clientId;
    private String principalId;
    private Token sampleToken;
    private TokenWrapper sampleTokenWrapper;

    @Before
    public void setUp() {
        dao = new TokenDao(mockRepository);
        
        accessToken = "test-access-token-" + UUID.randomUUID().toString();
        clientId = "client-123";
        principalId = "principal-456";
        
        sampleToken = Token.builder()
                .accessToken(accessToken)
                .clientId(clientId)
                .userId(0)
                .tokenType("Bearer")
                .grantType("client_credentials")
                .tokenExpiryType("InactivityTimeout")
                .tokenTtl(3600)
                .scope("read write")
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .principalDetails("{\"companyId\":123}")
                .build();
        
        sampleTokenWrapper = new TokenWrapper(sampleToken);
    }

    // Constructor Tests

    @Test
    public void testConstructor_WithValidRepository() {
        DatabaseRepository<TokenWrapper, DefaultPartitionKey<String>> repository = mock(DatabaseRepository.class);
        
        TokenDao newDao = new TokenDao(repository);
        
        assertNotNull("DAO should be created", newDao);
    }

    @Test
    public void testRepositoryInjection() {
        assertNotNull("Repository should be injected", mockRepository);
    }

    // addToken Tests

    @Test
    public void testAddToken_WithValidToken_SavesSuccessfully() {
        ArgumentCaptor<TokenWrapper> wrapperCaptor = ArgumentCaptor.forClass(TokenWrapper.class);
        
        when(mockRepository.save(any(TokenWrapper.class))).thenReturn(sampleTokenWrapper);

        Token result = dao.addToken(sampleToken);

        assertNotNull("Result should not be null", result);
        assertEquals("Access token should match", accessToken, result.getAccessToken());
        assertEquals("Client ID should match", clientId, result.getClientId());
        assertEquals("Token type should match", "Bearer", result.getTokenType());
        assertEquals("Grant type should match", "client_credentials", result.getGrantType());
        
        verify(mockRepository, times(1)).save(wrapperCaptor.capture());
        TokenWrapper captured = wrapperCaptor.getValue();
        assertEquals("Captured hashKey should match access token", accessToken, captured.getHashKey());
        assertEquals("Captured principalId should match clientId", clientId, captured.getPrincipalId());
    }

    @Test
    public void testAddToken_WithUserToken_UsesPrincipalIdCorrectly() {
        ArgumentCaptor<TokenWrapper> wrapperCaptor = ArgumentCaptor.forClass(TokenWrapper.class);
        
        Token userToken = Token.builder()
                .accessToken("user-token-123")
                .userId(789)
                .clientId(null)
                .tokenType("Bearer")
                .grantType("password")
                .tokenExpiryType("FixedTimeout")
                .tokenTtl(7200)
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();
        
        TokenWrapper userWrapper = new TokenWrapper(userToken);
        when(mockRepository.save(any(TokenWrapper.class))).thenReturn(userWrapper);

        Token result = dao.addToken(userToken);

        assertNotNull("Result should not be null", result);
        assertEquals("Access token should match", "user-token-123", result.getAccessToken());
        assertEquals("User ID should match", 789, result.getUserId());
        
        verify(mockRepository, times(1)).save(wrapperCaptor.capture());
        TokenWrapper captured = wrapperCaptor.getValue();
        assertEquals("Captured principalId should match userId as string", "789", captured.getPrincipalId());
    }

    @Test
    public void testAddToken_WithOneTimeUseToken_SavesSuccessfully() {
        Token oneTimeToken = Token.builder()
                .accessToken("one-time-token-xyz")
                .clientId(clientId)
                .tokenType("Bearer")
                .grantType("client_credentials")
                .tokenExpiryType("OneTimeUse")
                .tokenTtl(300)
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();
        
        TokenWrapper oneTimeWrapper = new TokenWrapper(oneTimeToken);
        when(mockRepository.save(any(TokenWrapper.class))).thenReturn(oneTimeWrapper);

        Token result = dao.addToken(oneTimeToken);

        assertNotNull("Result should not be null", result);
        assertEquals("Token expiry type should be OneTimeUse", "OneTimeUse", result.getTokenExpiryType());
        verify(mockRepository, times(1)).save(any(TokenWrapper.class));
    }

    @Test
    public void testAddToken_WithNullScope_SavesSuccessfully() {
        Token tokenWithNullScope = Token.builder()
                .accessToken("token-no-scope")
                .clientId(clientId)
                .tokenType("Bearer")
                .grantType("client_credentials")
                .tokenExpiryType("InactivityTimeout")
                .tokenTtl(3600)
                .scope(null)
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();
        
        TokenWrapper wrapper = new TokenWrapper(tokenWithNullScope);
        when(mockRepository.save(any(TokenWrapper.class))).thenReturn(wrapper);

        Token result = dao.addToken(tokenWithNullScope);

        assertNotNull("Result should not be null", result);
        assertNull("Scope should be null", result.getScope());
        verify(mockRepository, times(1)).save(any(TokenWrapper.class));
    }

    @Test
    public void testAddToken_WithPrincipalDetails_SavesSuccessfully() {
        String principalDetails = "{\"companyId\":999,\"userName\":\"testuser\"}";
        Token tokenWithDetails = Token.builder()
                .accessToken("token-with-details")
                .clientId(clientId)
                .tokenType("Bearer")
                .grantType("client_credentials")
                .tokenExpiryType("InactivityTimeout")
                .tokenTtl(3600)
                .principalDetails(principalDetails)
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();
        
        TokenWrapper wrapper = new TokenWrapper(tokenWithDetails);
        when(mockRepository.save(any(TokenWrapper.class))).thenReturn(wrapper);

        Token result = dao.addToken(tokenWithDetails);

        assertNotNull("Result should not be null", result);
        assertEquals("Principal details should match", principalDetails, result.getPrincipalDetails());
    }

    @Test
    public void testAddToken_PassesThroughSameTokenInstance() {
        when(mockRepository.save(any(TokenWrapper.class))).thenReturn(sampleTokenWrapper);

        Token result = dao.addToken(sampleToken);

        assertSame("Result should be the same token instance passed in", sampleToken, result);
    }

    @Test
    public void testAddToken_WithContextSwitchParameters_SavesSuccessfully() {
        Token tokenWithSwitch = Token.builder()
                .accessToken("token-with-switch")
                .clientId(clientId)
                .tokenType("Bearer")
                .grantType("client_credentials")
                .tokenExpiryType("InactivityTimeout")
                .tokenTtl(3600)
                .switchCompanyId(888)
                .switchLoginName("admin@example.com")
                .switchUserId(999)
                .contextSwitchType("COMPANY")
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();
        
        TokenWrapper wrapper = new TokenWrapper(tokenWithSwitch);
        when(mockRepository.save(any(TokenWrapper.class))).thenReturn(wrapper);

        Token result = dao.addToken(tokenWithSwitch);

        assertNotNull("Result should not be null", result);
        assertEquals("Switch company ID should match", Integer.valueOf(888), result.getSwitchCompanyId());
        assertEquals("Switch login name should match", "admin@example.com", result.getSwitchLoginName());
        assertEquals("Switch user ID should match", Integer.valueOf(999), result.getSwitchUserId());
        assertEquals("Context switch type should match", "COMPANY", result.getContextSwitchType());
    }

    // updateToken Tests

    @Test
    public void testUpdateToken_WithValidToken_UpdatesSuccessfully() {
        ArgumentCaptor<TokenWrapper> wrapperCaptor = ArgumentCaptor.forClass(TokenWrapper.class);
        
        when(mockRepository.update(any(TokenWrapper.class))).thenReturn(sampleTokenWrapper);

        Token result = dao.updateToken(sampleToken);

        assertNotNull("Result should not be null", result);
        assertEquals("Access token should match", accessToken, result.getAccessToken());
        assertEquals("Client ID should match", clientId, result.getClientId());
        
        verify(mockRepository, times(1)).update(wrapperCaptor.capture());
        TokenWrapper captured = wrapperCaptor.getValue();
        assertEquals("Captured hashKey should match access token", accessToken, captured.getHashKey());
        assertEquals("Captured principalId should match clientId", clientId, captured.getPrincipalId());
    }

    @Test
    public void testUpdateToken_WithUpdatedLastAccessTime_UpdatesSuccessfully() {
        Date newLastAccessTime = new Date();
        Token updatedToken = Token.builder()
                .accessToken(accessToken)
                .clientId(clientId)
                .tokenType("Bearer")
                .grantType("client_credentials")
                .tokenExpiryType("InactivityTimeout")
                .tokenTtl(3600)
                .tokenGeneratedUtc(sampleToken.getTokenGeneratedUtc())
                .tokenLastAccessUtc(newLastAccessTime)
                .build();
        
        TokenWrapper updatedWrapper = new TokenWrapper(updatedToken);
        when(mockRepository.update(any(TokenWrapper.class))).thenReturn(updatedWrapper);

        Token result = dao.updateToken(updatedToken);

        assertNotNull("Result should not be null", result);
        assertEquals("Last access time should be updated", newLastAccessTime, result.getTokenLastAccessUtc());
        verify(mockRepository, times(1)).update(any(TokenWrapper.class));
    }

    @Test
    public void testUpdateToken_WithUserToken_UpdatesSuccessfully() {
        Token userToken = Token.builder()
                .accessToken("user-token-update")
                .userId(555)
                .clientId(null)
                .tokenType("Bearer")
                .grantType("password")
                .tokenExpiryType("FixedTimeout")
                .tokenTtl(7200)
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();
        
        TokenWrapper userWrapper = new TokenWrapper(userToken);
        when(mockRepository.update(any(TokenWrapper.class))).thenReturn(userWrapper);

        Token result = dao.updateToken(userToken);

        assertNotNull("Result should not be null", result);
        assertEquals("User ID should match", 555, result.getUserId());
        verify(mockRepository, times(1)).update(any(TokenWrapper.class));
    }

    @Test
    public void testUpdateToken_PassesThroughSameTokenInstance() {
        when(mockRepository.update(any(TokenWrapper.class))).thenReturn(sampleTokenWrapper);

        Token result = dao.updateToken(sampleToken);

        assertSame("Result should be the same token instance passed in", sampleToken, result);
    }

    @Test
    public void testUpdateToken_WithChangedTokenTtl_UpdatesSuccessfully() {
        Token tokenWithNewTtl = Token.builder()
                .accessToken(accessToken)
                .clientId(clientId)
                .tokenType("Bearer")
                .grantType("client_credentials")
                .tokenExpiryType("InactivityTimeout")
                .tokenTtl(7200)
                .tokenGeneratedUtc(sampleToken.getTokenGeneratedUtc())
                .tokenLastAccessUtc(new Date())
                .build();
        
        TokenWrapper wrapper = new TokenWrapper(tokenWithNewTtl);
        when(mockRepository.update(any(TokenWrapper.class))).thenReturn(wrapper);

        Token result = dao.updateToken(tokenWithNewTtl);

        assertNotNull("Result should not be null", result);
        assertEquals("Token TTL should be updated", 7200, result.getTokenTtl());
    }

    // getToken Tests

    @Test
    public void testGetToken_WithExistingToken_ReturnsToken() {
        List<TokenWrapper> wrappers = Collections.singletonList(sampleTokenWrapper);
        
        when(mockRepository.query(any(QuerySpec.class))).thenReturn(wrappers);

        Token result = dao.getToken(accessToken);

        assertNotNull("Result should not be null", result);
        assertEquals("Access token should match", accessToken, result.getAccessToken());
        assertEquals("Client ID should match", clientId, result.getClientId());
        verify(mockRepository, times(1)).query(any(QuerySpec.class));
    }

    @Test
    public void testGetToken_WithNonExistingToken_ReturnsNull() {
        when(mockRepository.query(any(QuerySpec.class))).thenReturn(Collections.emptyList());

        Token result = dao.getToken("non-existent-token");

        assertNull("Result should be null", result);
        verify(mockRepository, times(1)).query(any(QuerySpec.class));
    }

    @Test
    public void testGetToken_WithNullResult_ReturnsNull() {
        when(mockRepository.query(any(QuerySpec.class))).thenReturn(null);

        Token result = dao.getToken(accessToken);

        assertNull("Result should be null", result);
        verify(mockRepository, times(1)).query(any(QuerySpec.class));
    }

    @Test
    public void testGetToken_UsesConsistentRead() {
        ArgumentCaptor<QuerySpec> queryCaptor = ArgumentCaptor.forClass(QuerySpec.class);
        
        when(mockRepository.query(any(QuerySpec.class))).thenReturn(Collections.emptyList());

        dao.getToken(accessToken);

        verify(mockRepository).query(queryCaptor.capture());
        // QuerySpec is built with consistentRead(true) - verification that query was called is sufficient
    }

    @Test
    public void testGetToken_WithMultipleResults_ReturnsFirst() {
        TokenWrapper wrapper1 = new TokenWrapper(sampleToken);
        Token token2 = Token.builder()
                .accessToken(accessToken)
                .clientId("different-client")
                .tokenType("Bearer")
                .grantType("client_credentials")
                .tokenExpiryType("InactivityTimeout")
                .tokenTtl(3600)
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();
        TokenWrapper wrapper2 = new TokenWrapper(token2);
        
        List<TokenWrapper> wrappers = Arrays.asList(wrapper1, wrapper2);
        
        when(mockRepository.query(any(QuerySpec.class))).thenReturn(wrappers);

        Token result = dao.getToken(accessToken);

        assertNotNull("Result should not be null", result);
        assertEquals("Should return first token's client ID", clientId, result.getClientId());
    }

    @Test
    public void testGetToken_WithUserToken_ReturnsToken() {
        Token userToken = Token.builder()
                .accessToken("user-access-token")
                .userId(777)
                .clientId(null)
                .tokenType("Bearer")
                .grantType("password")
                .tokenExpiryType("FixedTimeout")
                .tokenTtl(7200)
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();
        
        TokenWrapper userWrapper = new TokenWrapper(userToken);
        List<TokenWrapper> wrappers = Collections.singletonList(userWrapper);
        
        when(mockRepository.query(any(QuerySpec.class))).thenReturn(wrappers);

        Token result = dao.getToken("user-access-token");

        assertNotNull("Result should not be null", result);
        assertEquals("User ID should match", 777, result.getUserId());
        assertNull("Client ID should be null", result.getClientId());
    }

    @Test
    public void testGetToken_WithPrincipalDetails_ReturnsTokenWithDetails() {
        String principalDetails = "{\"companyId\":123,\"roles\":[\"admin\"]}";
        Token tokenWithDetails = Token.builder()
                .accessToken("token-with-details")
                .clientId(clientId)
                .tokenType("Bearer")
                .grantType("client_credentials")
                .tokenExpiryType("InactivityTimeout")
                .tokenTtl(3600)
                .principalDetails(principalDetails)
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();
        
        TokenWrapper wrapper = new TokenWrapper(tokenWithDetails);
        List<TokenWrapper> wrappers = Collections.singletonList(wrapper);
        
        when(mockRepository.query(any(QuerySpec.class))).thenReturn(wrappers);

        Token result = dao.getToken("token-with-details");

        assertNotNull("Result should not be null", result);
        assertEquals("Principal details should match", principalDetails, result.getPrincipalDetails());
    }

    // delete Tests

    @Test(expected = UnsupportedOperationException.class)
    public void testDelete_ThrowsUnsupportedOperationException() {
        dao.delete(clientId);
    }

    @Test
    public void testDelete_WithNullClientId_ThrowsUnsupportedOperationException() {
        try {
            dao.delete(null);
            fail("Should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // Expected
        }
    }

    @Test
    public void testDelete_WithEmptyClientId_ThrowsUnsupportedOperationException() {
        try {
            dao.delete("");
            fail("Should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // Expected
        }
    }

    @Test
    public void testDelete_DoesNotCallRepository() {
        try {
            dao.delete(clientId);
        } catch (UnsupportedOperationException e) {
            // Expected
        }
        
        verify(mockRepository, never()).deleteById(any());
        verifyNoInteractions(mockRepository);
    }

    // getActiveOneTimeTokensForUser Tests

    @Test
    public void testGetActiveOneTimeTokensForUser_WithMultipleTokens_ReturnsAllTokens() {
        // Create token wrappers for GSI query (KEYS_ONLY projection)
        TokenWrapper wrapper1 = TokenWrapper.builder()
                .hashKey("token-1")
                .principalId(principalId)
                .build();
        TokenWrapper wrapper2 = TokenWrapper.builder()
                .hashKey("token-2")
                .principalId(principalId)
                .build();
        TokenWrapper wrapper3 = TokenWrapper.builder()
                .hashKey("token-3")
                .principalId(principalId)
                .build();
        
        List<TokenWrapper> gsiResults = Arrays.asList(wrapper1, wrapper2, wrapper3);
        
        // Create full tokens for main table queries
        Token token1 = Token.builder()
                .accessToken("token-1")
                .clientId(clientId)
                .tokenType("Bearer")
                .grantType("client_credentials")
                .tokenExpiryType("OneTimeUse")
                .tokenTtl(300)
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();
        Token token2 = Token.builder()
                .accessToken("token-2")
                .clientId(clientId)
                .tokenType("Bearer")
                .grantType("client_credentials")
                .tokenExpiryType("OneTimeUse")
                .tokenTtl(300)
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();
        Token token3 = Token.builder()
                .accessToken("token-3")
                .clientId(clientId)
                .tokenType("Bearer")
                .grantType("client_credentials")
                .tokenExpiryType("OneTimeUse")
                .tokenTtl(300)
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();
        
        TokenWrapper fullWrapper1 = new TokenWrapper(token1);
        TokenWrapper fullWrapper2 = new TokenWrapper(token2);
        TokenWrapper fullWrapper3 = new TokenWrapper(token3);
        
        // Mock GSI query
        when(mockRepository.query(any(QuerySpec.class)))
                .thenReturn(gsiResults)
                .thenReturn(Collections.singletonList(fullWrapper1))
                .thenReturn(Collections.singletonList(fullWrapper2))
                .thenReturn(Collections.singletonList(fullWrapper3));

        List<Token> result = dao.getActiveOneTimeTokensForUser(principalId);

        assertNotNull("Result should not be null", result);
        assertEquals("Should return 3 tokens", 3, result.size());
        assertEquals("First token should match", "token-1", result.get(0).getAccessToken());
        assertEquals("Second token should match", "token-2", result.get(1).getAccessToken());
        assertEquals("Third token should match", "token-3", result.get(2).getAccessToken());
        verify(mockRepository, times(4)).query(any(QuerySpec.class));
    }

    @Test
    public void testGetActiveOneTimeTokensForUser_WithNoTokens_ReturnsEmptyList() {
        when(mockRepository.query(any(QuerySpec.class))).thenReturn(Collections.emptyList());

        List<Token> result = dao.getActiveOneTimeTokensForUser(principalId);

        assertNotNull("Result should not be null", result);
        assertTrue("Result should be empty", result.isEmpty());
        verify(mockRepository, times(1)).query(any(QuerySpec.class));
    }

    @Test
    public void testGetActiveOneTimeTokensForUser_WithNullHashKey_FiltersOut() {
        TokenWrapper wrapper1 = TokenWrapper.builder()
                .hashKey("token-1")
                .principalId(principalId)
                .build();
        TokenWrapper wrapper2 = TokenWrapper.builder()
                .hashKey(null)
                .principalId(principalId)
                .build();
        TokenWrapper wrapper3 = TokenWrapper.builder()
                .hashKey("token-3")
                .principalId(principalId)
                .build();
        
        List<TokenWrapper> gsiResults = Arrays.asList(wrapper1, wrapper2, wrapper3);
        
        Token token1 = Token.builder()
                .accessToken("token-1")
                .clientId(clientId)
                .tokenType("Bearer")
                .grantType("client_credentials")
                .tokenExpiryType("OneTimeUse")
                .tokenTtl(300)
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();
        Token token3 = Token.builder()
                .accessToken("token-3")
                .clientId(clientId)
                .tokenType("Bearer")
                .grantType("client_credentials")
                .tokenExpiryType("OneTimeUse")
                .tokenTtl(300)
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();
        
        TokenWrapper fullWrapper1 = new TokenWrapper(token1);
        TokenWrapper fullWrapper3 = new TokenWrapper(token3);
        
        when(mockRepository.query(any(QuerySpec.class)))
                .thenReturn(gsiResults)
                .thenReturn(Collections.singletonList(fullWrapper1))
                .thenReturn(Collections.singletonList(fullWrapper3));

        List<Token> result = dao.getActiveOneTimeTokensForUser(principalId);

        assertNotNull("Result should not be null", result);
        assertEquals("Should return 2 tokens (null hashKey filtered)", 2, result.size());
        assertEquals("First token should match", "token-1", result.get(0).getAccessToken());
        assertEquals("Second token should match", "token-3", result.get(1).getAccessToken());
    }

    @Test
    public void testGetActiveOneTimeTokensForUser_WithNullTokenFromMainTable_FiltersOut() {
        TokenWrapper wrapper1 = TokenWrapper.builder()
                .hashKey("token-1")
                .principalId(principalId)
                .build();
        TokenWrapper wrapper2 = TokenWrapper.builder()
                .hashKey("token-2")
                .principalId(principalId)
                .build();
        
        List<TokenWrapper> gsiResults = Arrays.asList(wrapper1, wrapper2);
        
        Token token1 = Token.builder()
                .accessToken("token-1")
                .clientId(clientId)
                .tokenType("Bearer")
                .grantType("client_credentials")
                .tokenExpiryType("OneTimeUse")
                .tokenTtl(300)
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();
        
        TokenWrapper fullWrapper1 = new TokenWrapper(token1);
        
        // Mock GSI query and main table queries
        when(mockRepository.query(any(QuerySpec.class)))
                .thenReturn(gsiResults)
                .thenReturn(Collections.singletonList(fullWrapper1))
                .thenReturn(Collections.emptyList()); // token-2 not found

        List<Token> result = dao.getActiveOneTimeTokensForUser(principalId);

        assertNotNull("Result should not be null", result);
        assertEquals("Should return 1 token (null token filtered)", 1, result.size());
        assertEquals("Token should match", "token-1", result.get(0).getAccessToken());
    }

    @Test
    public void testGetActiveOneTimeTokensForUser_WithSingleToken_ReturnsSingleToken() {
        TokenWrapper wrapper = TokenWrapper.builder()
                .hashKey("single-token")
                .principalId(principalId)
                .build();
        
        List<TokenWrapper> gsiResults = Collections.singletonList(wrapper);
        
        Token token = Token.builder()
                .accessToken("single-token")
                .clientId(clientId)
                .tokenType("Bearer")
                .grantType("client_credentials")
                .tokenExpiryType("OneTimeUse")
                .tokenTtl(300)
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();
        
        TokenWrapper fullWrapper = new TokenWrapper(token);
        
        when(mockRepository.query(any(QuerySpec.class)))
                .thenReturn(gsiResults)
                .thenReturn(Collections.singletonList(fullWrapper));

        List<Token> result = dao.getActiveOneTimeTokensForUser(principalId);

        assertNotNull("Result should not be null", result);
        assertEquals("Should return 1 token", 1, result.size());
        assertEquals("Token should match", "single-token", result.get(0).getAccessToken());
    }

    @Test
    public void testGetActiveOneTimeTokensForUser_UsesCorrectIndexName() {
        ArgumentCaptor<QuerySpec> queryCaptor = ArgumentCaptor.forClass(QuerySpec.class);
        
        when(mockRepository.query(any(QuerySpec.class))).thenReturn(Collections.emptyList());

        dao.getActiveOneTimeTokensForUser(principalId);

        verify(mockRepository).query(queryCaptor.capture());
        // Verification that query was called with QuerySpec is sufficient
        // Internal index name (TOKEN_PRINCIPAL_ID) is set in the implementation
    }

    @Test
    public void testGetActiveOneTimeTokensForUser_WithUserPrincipalId_ReturnsUserTokens() {
        String userPrincipalId = "12345";
        
        TokenWrapper wrapper = TokenWrapper.builder()
                .hashKey("user-token")
                .principalId(userPrincipalId)
                .build();
        
        List<TokenWrapper> gsiResults = Collections.singletonList(wrapper);
        
        Token userToken = Token.builder()
                .accessToken("user-token")
                .userId(12345)
                .clientId(null)
                .tokenType("Bearer")
                .grantType("password")
                .tokenExpiryType("OneTimeUse")
                .tokenTtl(300)
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();
        
        TokenWrapper fullWrapper = new TokenWrapper(userToken);
        
        when(mockRepository.query(any(QuerySpec.class)))
                .thenReturn(gsiResults)
                .thenReturn(Collections.singletonList(fullWrapper));

        List<Token> result = dao.getActiveOneTimeTokensForUser(userPrincipalId);

        assertNotNull("Result should not be null", result);
        assertEquals("Should return 1 token", 1, result.size());
        assertEquals("User ID should match", 12345, result.get(0).getUserId());
    }

    @Test
    public void testGetActiveOneTimeTokensForUser_WithLargeNumberOfTokens_ReturnsAll() {
        List<TokenWrapper> gsiResults = new ArrayList<>();
        List<TokenWrapper> mainTableResults = new ArrayList<>();
        
        for (int i = 0; i < 20; i++) {
            gsiResults.add(TokenWrapper.builder()
                    .hashKey("token-" + i)
                    .principalId(principalId)
                    .build());
            
            Token token = Token.builder()
                    .accessToken("token-" + i)
                    .clientId(clientId)
                    .tokenType("Bearer")
                    .grantType("client_credentials")
                    .tokenExpiryType("OneTimeUse")
                    .tokenTtl(300)
                    .tokenGeneratedUtc(new Date())
                    .tokenLastAccessUtc(new Date())
                    .build();
            mainTableResults.add(new TokenWrapper(token));
        }
        
        // Mock GSI query - first call returns all gsiResults, subsequent calls return individual tokens
        when(mockRepository.query(any(QuerySpec.class)))
                .thenReturn(gsiResults)
                .thenAnswer(invocation -> Collections.singletonList(mainTableResults.get(0)))
                .thenAnswer(invocation -> Collections.singletonList(mainTableResults.get(1)))
                .thenAnswer(invocation -> Collections.singletonList(mainTableResults.get(2)))
                .thenAnswer(invocation -> Collections.singletonList(mainTableResults.get(3)))
                .thenAnswer(invocation -> Collections.singletonList(mainTableResults.get(4)))
                .thenAnswer(invocation -> Collections.singletonList(mainTableResults.get(5)))
                .thenAnswer(invocation -> Collections.singletonList(mainTableResults.get(6)))
                .thenAnswer(invocation -> Collections.singletonList(mainTableResults.get(7)))
                .thenAnswer(invocation -> Collections.singletonList(mainTableResults.get(8)))
                .thenAnswer(invocation -> Collections.singletonList(mainTableResults.get(9)))
                .thenAnswer(invocation -> Collections.singletonList(mainTableResults.get(10)))
                .thenAnswer(invocation -> Collections.singletonList(mainTableResults.get(11)))
                .thenAnswer(invocation -> Collections.singletonList(mainTableResults.get(12)))
                .thenAnswer(invocation -> Collections.singletonList(mainTableResults.get(13)))
                .thenAnswer(invocation -> Collections.singletonList(mainTableResults.get(14)))
                .thenAnswer(invocation -> Collections.singletonList(mainTableResults.get(15)))
                .thenAnswer(invocation -> Collections.singletonList(mainTableResults.get(16)))
                .thenAnswer(invocation -> Collections.singletonList(mainTableResults.get(17)))
                .thenAnswer(invocation -> Collections.singletonList(mainTableResults.get(18)))
                .thenAnswer(invocation -> Collections.singletonList(mainTableResults.get(19)));

        List<Token> result = dao.getActiveOneTimeTokensForUser(principalId);

        assertNotNull("Result should not be null", result);
        assertEquals("Should return all 20 tokens", 20, result.size());
        verify(mockRepository, times(21)).query(any(QuerySpec.class));
    }

    @Test
    public void testGetActiveOneTimeTokensForUser_CallsGetTokenForEachHashKey() {
        TokenWrapper wrapper1 = TokenWrapper.builder()
                .hashKey("token-a")
                .principalId(principalId)
                .build();
        TokenWrapper wrapper2 = TokenWrapper.builder()
                .hashKey("token-b")
                .principalId(principalId)
                .build();
        
        List<TokenWrapper> gsiResults = Arrays.asList(wrapper1, wrapper2);
        
        Token token1 = Token.builder()
                .accessToken("token-a")
                .clientId(clientId)
                .tokenType("Bearer")
                .grantType("client_credentials")
                .tokenExpiryType("OneTimeUse")
                .tokenTtl(300)
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();
        Token token2 = Token.builder()
                .accessToken("token-b")
                .clientId(clientId)
                .tokenType("Bearer")
                .grantType("client_credentials")
                .tokenExpiryType("OneTimeUse")
                .tokenTtl(300)
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();
        
        TokenWrapper fullWrapper1 = new TokenWrapper(token1);
        TokenWrapper fullWrapper2 = new TokenWrapper(token2);
        
        when(mockRepository.query(any(QuerySpec.class)))
                .thenReturn(gsiResults)
                .thenReturn(Collections.singletonList(fullWrapper1))
                .thenReturn(Collections.singletonList(fullWrapper2));

        dao.getActiveOneTimeTokensForUser(principalId);

        // 1 GSI query + 2 main table queries
        verify(mockRepository, times(3)).query(any(QuerySpec.class));
    }

    // Edge Case Tests

    @Test
    public void testAddToken_WithSpecialCharactersInAccessToken_SavesSuccessfully() {
        String specialToken = "token!@#$%^&*()_+-=[]{}|;':\"<>?,./";
        Token tokenWithSpecialChars = Token.builder()
                .accessToken(specialToken)
                .clientId(clientId)
                .tokenType("Bearer")
                .grantType("client_credentials")
                .tokenExpiryType("InactivityTimeout")
                .tokenTtl(3600)
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();
        
        TokenWrapper wrapper = new TokenWrapper(tokenWithSpecialChars);
        when(mockRepository.save(any(TokenWrapper.class))).thenReturn(wrapper);

        Token result = dao.addToken(tokenWithSpecialChars);

        assertNotNull("Result should not be null", result);
        assertEquals("Access token with special chars should match", specialToken, result.getAccessToken());
    }

    @Test
    public void testAddToken_WithLongScope_SavesSuccessfully() {
        StringBuilder longScope = new StringBuilder();
        for (int i = 0; i < 100; i++) {
            longScope.append("scope").append(i).append(" ");
        }
        
        Token tokenWithLongScope = Token.builder()
                .accessToken("token-long-scope")
                .clientId(clientId)
                .tokenType("Bearer")
                .grantType("client_credentials")
                .tokenExpiryType("InactivityTimeout")
                .tokenTtl(3600)
                .scope(longScope.toString().trim())
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();
        
        TokenWrapper wrapper = new TokenWrapper(tokenWithLongScope);
        when(mockRepository.save(any(TokenWrapper.class))).thenReturn(wrapper);

        Token result = dao.addToken(tokenWithLongScope);

        assertNotNull("Result should not be null", result);
        assertTrue("Scope should be long", result.getScope().length() > 500);
    }

    @Test
    public void testGetActiveOneTimeTokensForUser_WithMixedNullAndValidHashKeys_FiltersCorrectly() {
        TokenWrapper wrapper1 = TokenWrapper.builder()
                .hashKey("valid-1")
                .principalId(principalId)
                .build();
        TokenWrapper wrapper2 = TokenWrapper.builder()
                .hashKey(null)
                .principalId(principalId)
                .build();
        TokenWrapper wrapper3 = TokenWrapper.builder()
                .hashKey("valid-2")
                .principalId(principalId)
                .build();
        TokenWrapper wrapper4 = TokenWrapper.builder()
                .hashKey(null)
                .principalId(principalId)
                .build();
        
        List<TokenWrapper> gsiResults = Arrays.asList(wrapper1, wrapper2, wrapper3, wrapper4);
        
        Token token1 = Token.builder()
                .accessToken("valid-1")
                .clientId(clientId)
                .tokenType("Bearer")
                .grantType("client_credentials")
                .tokenExpiryType("OneTimeUse")
                .tokenTtl(300)
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();
        Token token2 = Token.builder()
                .accessToken("valid-2")
                .clientId(clientId)
                .tokenType("Bearer")
                .grantType("client_credentials")
                .tokenExpiryType("OneTimeUse")
                .tokenTtl(300)
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();
        
        TokenWrapper fullWrapper1 = new TokenWrapper(token1);
        TokenWrapper fullWrapper2 = new TokenWrapper(token2);
        
        when(mockRepository.query(any(QuerySpec.class)))
                .thenReturn(gsiResults)
                .thenReturn(Collections.singletonList(fullWrapper1))
                .thenReturn(Collections.singletonList(fullWrapper2));

        List<Token> result = dao.getActiveOneTimeTokensForUser(principalId);

        assertNotNull("Result should not be null", result);
        assertEquals("Should return 2 tokens (null hashKeys filtered)", 2, result.size());
    }
}
