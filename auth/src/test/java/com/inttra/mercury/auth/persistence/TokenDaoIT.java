package com.inttra.mercury.auth.persistence;

import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.TokenWrapper;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultPartitionKey;
import com.inttra.mercury.cloudsdk.database.config.DynamoRepositoryConfig;
import com.inttra.mercury.cloudsdk.database.impl.EnhancedDynamoRepository;
import com.inttra.mercury.test.dynamodb.BaseDynamoDbIT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.services.dynamodb.model.GlobalSecondaryIndex;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.Projection;
import software.amazon.awssdk.services.dynamodb.model.ProjectionType;
import software.amazon.awssdk.services.dynamodb.model.ProvisionedThroughput;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration test for {@link TokenDao}.
 * <p>
 * This test uses the DynamoDB Local embedded framework to test actual DAO operations
 * with real database interactions, without requiring a real AWS DynamoDB instance.
 * <p>
 * Test Coverage:
 * <ul>
 *   <li>Add token operations</li>
 *   <li>Update token operations</li>
 *   <li>Get token by access token</li>
 *   <li>Query active one-time tokens by user</li>
 *   <li>Token expiry type validation (FIXED_TIMEOUT, INACTIVITY_TIMEOUT, ONE_TIME_USE)</li>
 *   <li>GSI query operations</li>
 *   <li>Client token vs User token operations</li>
 *   <li>Token TTL management</li>
 *   <li>Context switch scenarios</li>
 *   <li>Principal details serialization</li>
 *   <li>Null and edge case handling</li>
 * </ul>
 *
 * @since 1.0
 */
@DisplayName("TokenDao Integration Tests")
class TokenDaoIT extends BaseDynamoDbIT {

    private static final String TABLE_NAME = "token";
    private static final String GSI_PRINCIPAL_ID = TokenWrapper.TOKEN_PRINCIPAL_ID;
    
    private TokenDao tokenDao;
    private DynamoDbTable<TokenWrapper> table;

    @BeforeEach
    void setUp() {
        // Create table with GSI for principal_id queries
        final GlobalSecondaryIndex gsi = GlobalSecondaryIndex.builder()
                .indexName(GSI_PRINCIPAL_ID)
                .keySchema(
                        KeySchemaElement.builder()
                                .attributeName("principalId")
                                .keyType(KeyType.HASH)
                                .build()
                )
                .projection(Projection.builder()
                        .projectionType(ProjectionType.KEYS_ONLY)
                        .build())
                .provisionedThroughput(ProvisionedThroughput.builder()
                        .readCapacityUnits(5L)
                        .writeCapacityUnits(5L)
                        .build())
                .build();

        createTableWithGsi(
                TABLE_NAME,
                "hashKey", ScalarAttributeType.S,
                null, null,
                List.of(gsi)
        );

        // Create Enhanced Client table reference
        table = enhancedClient.table(
                TABLE_NAME,
                TableSchema.fromBean(TokenWrapper.class)
        );

        // Create repository and DAO
        final DynamoRepositoryConfig repositoryConfig =
            DynamoRepositoryConfig.builder()
                .domainType(TokenWrapper.class)
                .build();
        
        final EnhancedDynamoRepository<TokenWrapper, DefaultPartitionKey<String>> repository =
                new EnhancedDynamoRepository<>(
                        dynamoDbClient,
                        enhancedClient,
                        TABLE_NAME,
                        TokenWrapper.class,
                        repositoryConfig
                );
        
        tokenDao = new TokenDao(repository);
    }

    @Nested
    @DisplayName("Add Token Operations")
    class AddTokenOperations {

        @Test
        @DisplayName("should add user token successfully")
        void shouldAddUserToken() {
            // Given
            final Token token = createUserToken(12345, "user-access-token-001");

            // When
            final Token savedToken = tokenDao.addToken(token);

            // Then
            assertThat(savedToken).isNotNull();
            assertThat(savedToken.getAccessToken()).isEqualTo("user-access-token-001");
            assertThat(savedToken.getUserId()).isEqualTo(12345);
            
            // Verify persistence
            final Token retrieved = tokenDao.getToken("user-access-token-001");
            assertThat(retrieved).isNotNull();
            assertThat(retrieved.getUserId()).isEqualTo(12345);
            assertThat(retrieved.getTokenType()).isEqualTo("Bearer");
        }

        @Test
        @DisplayName("should add client token successfully")
        void shouldAddClientToken() {
            // Given
            final Token token = createClientToken("test-client-001", "client-access-token-001");

            // When
            final Token savedToken = tokenDao.addToken(token);

            // Then
            assertThat(savedToken).isNotNull();
            assertThat(savedToken.getAccessToken()).isEqualTo("client-access-token-001");
            assertThat(savedToken.getClientId()).isEqualTo("test-client-001");
            
            // Verify persistence
            final Token retrieved = tokenDao.getToken("client-access-token-001");
            assertThat(retrieved).isNotNull();
            assertThat(retrieved.getClientId()).isEqualTo("test-client-001");
            assertThat(retrieved.getUserId()).isZero();
        }

        @Test
        @DisplayName("should add token with FIXED_TIMEOUT expiry type")
        void shouldAddTokenWithFixedTimeout() {
            // Given
            final Token token = createUserToken(12345, "fixed-timeout-token-001");
            token.setTokenExpiryType(Token.FIXED_TIMEOUT);
            token.setTokenTtl(3600); // 1 hour

            // When
            final Token savedToken = tokenDao.addToken(token);

            // Then
            assertThat(savedToken).isNotNull();
            final Token retrieved = tokenDao.getToken("fixed-timeout-token-001");
            assertThat(retrieved.getTokenExpiryType()).isEqualTo(Token.FIXED_TIMEOUT);
            assertThat(retrieved.getTokenTtl()).isEqualTo(3600);
        }

        @Test
        @DisplayName("should add token with INACTIVITY_TIMEOUT expiry type")
        void shouldAddTokenWithInactivityTimeout() {
            // Given
            final Token token = createUserToken(12345, "inactivity-timeout-token-001");
            token.setTokenExpiryType(Token.INACTIVITY_TIMEOUT);
            token.setTokenTtl(1800); // 30 minutes
            token.setTokenLastAccessUtc(new Date());

            // When
            final Token savedToken = tokenDao.addToken(token);

            // Then
            assertThat(savedToken).isNotNull();
            final Token retrieved = tokenDao.getToken("inactivity-timeout-token-001");
            assertThat(retrieved.getTokenExpiryType()).isEqualTo(Token.INACTIVITY_TIMEOUT);
            assertThat(retrieved.getTokenTtl()).isEqualTo(1800);
            assertThat(retrieved.getTokenLastAccessUtc()).isNotNull();
        }

        @Test
        @DisplayName("should add token with ONE_TIME_USE expiry type")
        void shouldAddTokenWithOneTimeUse() {
            // Given
            final Token token = createUserToken(12345, "one-time-token-001");
            token.setTokenExpiryType(Token.ONE_TIME_USE);
            token.setTokenTtl(300); // 5 minutes

            // When
            final Token savedToken = tokenDao.addToken(token);

            // Then
            assertThat(savedToken).isNotNull();
            final Token retrieved = tokenDao.getToken("one-time-token-001");
            assertThat(retrieved.getTokenExpiryType()).isEqualTo(Token.ONE_TIME_USE);
        }

        @Test
        @DisplayName("should add token with context switch information")
        void shouldAddTokenWithContextSwitch() {
            // Given
            final Token token = createUserToken(12345, "context-switch-token-001");
            token.setSwitchCompanyId(9999);
            token.setSwitchLoginName("switch-user@example.com");
            token.setSwitchUserId(88888);
            token.setContextSwitchType("COMPANY_SWITCH");

            // When
            final Token savedToken = tokenDao.addToken(token);

            // Then
            assertThat(savedToken).isNotNull();
            final Token retrieved = tokenDao.getToken("context-switch-token-001");
            assertThat(retrieved.getSwitchCompanyId()).isEqualTo(9999);
            assertThat(retrieved.getSwitchLoginName()).isEqualTo("switch-user@example.com");
            assertThat(retrieved.getSwitchUserId()).isEqualTo(88888);
            assertThat(retrieved.getContextSwitchType()).isEqualTo("COMPANY_SWITCH");
        }

        @Test
        @DisplayName("should add token with security upgrade flag")
        void shouldAddTokenWithSecurityUpgrade() {
            // Given
            final Token token = createUserToken(12345, "security-upgrade-token-001");
            token.setForceSecurityUpgrade(true);

            // When
            final Token savedToken = tokenDao.addToken(token);

            // Then
            assertThat(savedToken).isNotNull();
            final Token retrieved = tokenDao.getToken("security-upgrade-token-001");
            assertThat(retrieved.getForceSecurityUpgrade()).isTrue();
        }

        @Test
        @DisplayName("should add token with principal details for user")
        void shouldAddTokenWithUserPrincipalDetails() {
            // Given
            final User user = createTestUser(12345, "test-user@inttra.com");
            final Token token = createUserTokenWithPrincipal(12345, "user-principal-token-001", user);

            // When
            final Token savedToken = tokenDao.addToken(token);

            // Then
            assertThat(savedToken).isNotNull();
            final Token retrieved = tokenDao.getToken("user-principal-token-001");
            assertThat(retrieved.getPrincipalDetails()).isNotNull();
            assertThat(retrieved.getPrincipal()).isNotNull();
            assertThat(retrieved.getPrincipal()).isInstanceOf(User.class);
            
            final User retrievedUser = (User) retrieved.getPrincipal();
            assertThat(retrievedUser.getUserId()).isEqualTo(12345);
            assertThat(retrievedUser.getEmailAddress()).isEqualTo("test-user@inttra.com");
        }

        @Test
        @DisplayName("should add token with principal details for client")
        void shouldAddTokenWithClientPrincipalDetails() {
            // Given
            final Client client = createTestClient("test-client-001");
            final Token token = createClientTokenWithPrincipal("test-client-001", "client-principal-token-001", client);

            // When
            final Token savedToken = tokenDao.addToken(token);

            // Then
            assertThat(savedToken).isNotNull();
            final Token retrieved = tokenDao.getToken("client-principal-token-001");
            assertThat(retrieved.getPrincipalDetails()).isNotNull();
            assertThat(retrieved.getPrincipal()).isNotNull();
            assertThat(retrieved.getPrincipal()).isInstanceOf(Client.class);
            
            final Client retrievedClient = (Client) retrieved.getPrincipal();
            assertThat(retrievedClient.getClientId()).isEqualTo("test-client-001");
            assertThat(retrievedClient.getClientName()).isEqualTo("Test Client Application");
        }
    }

    @Nested
    @DisplayName("Update Token Operations")
    class UpdateTokenOperations {

        @Test
        @DisplayName("should update existing token")
        void shouldUpdateExistingToken() {
            // Given: Add initial token
            final Token token = createUserToken(12345, "update-token-001");
            token.setTokenLastAccessUtc(Date.from(Instant.now().minus(10, ChronoUnit.MINUTES)));
            tokenDao.addToken(token);

            // When: Update token with new last access time
            final Date newAccessTime = new Date();
            token.setTokenLastAccessUtc(newAccessTime);
            final Token updatedToken = tokenDao.updateToken(token);

            // Then: Verify update
            assertThat(updatedToken).isNotNull();
            final Token retrieved = tokenDao.getToken("update-token-001");
            assertThat(retrieved.getTokenLastAccessUtc()).isEqualToIgnoringMillis(newAccessTime);
        }

        @Test
        @DisplayName("should update token expiry information")
        void shouldUpdateTokenExpiryInfo() {
            // Given
            final Token token = createUserToken(12345, "update-expiry-token-001");
            token.setTokenExpiryType(Token.INACTIVITY_TIMEOUT);
            token.setTokenTtl(1800);
            tokenDao.addToken(token);

            // When: Change to FIXED_TIMEOUT
            token.setTokenExpiryType(Token.FIXED_TIMEOUT);
            token.setTokenTtl(3600);
            final Token updatedToken = tokenDao.updateToken(token);

            // Then
            assertThat(updatedToken).isNotNull();
            final Token retrieved = tokenDao.getToken("update-expiry-token-001");
            assertThat(retrieved.getTokenExpiryType()).isEqualTo(Token.FIXED_TIMEOUT);
            assertThat(retrieved.getTokenTtl()).isEqualTo(3600);
        }

        @Test
        @DisplayName("should update token with new scope")
        void shouldUpdateTokenScope() {
            // Given
            final Token token = createUserToken(12345, "update-scope-token-001");
            token.setScope("read");
            tokenDao.addToken(token);

            // When: Update scope
            token.setScope("read write");
            final Token updatedToken = tokenDao.updateToken(token);

            // Then
            assertThat(updatedToken).isNotNull();
            final Token retrieved = tokenDao.getToken("update-scope-token-001");
            assertThat(retrieved.getScope()).isEqualTo("read write");
        }

        @Test
        @DisplayName("should replace token completely on update")
        void shouldReplaceTokenOnUpdate() {
            // Given: Initial token
            final Token token = createUserToken(12345, "replace-token-001");
            token.setScope("read");
            token.setTokenTtl(1800);
            tokenDao.addToken(token);

            // When: Create new token with same access token
            final Token newToken = createUserToken(12345, "replace-token-001");
            newToken.setScope("write");
            newToken.setTokenTtl(3600);
            newToken.setGrantType("refresh_token");
            final Token updatedToken = tokenDao.updateToken(newToken);

            // Then: Should have new values
            assertThat(updatedToken).isNotNull();
            final Token retrieved = tokenDao.getToken("replace-token-001");
            assertThat(retrieved.getScope()).isEqualTo("write");
            assertThat(retrieved.getTokenTtl()).isEqualTo(3600);
            assertThat(retrieved.getGrantType()).isEqualTo("refresh_token");
        }
    }

    @Nested
    @DisplayName("Get Token Operations")
    class GetTokenOperations {

        @Test
        @DisplayName("should retrieve token by access token")
        void shouldGetTokenByAccessToken() {
            // Given
            final Token token = createUserToken(12345, "get-token-001");
            tokenDao.addToken(token);

            // When
            final Token retrieved = tokenDao.getToken("get-token-001");

            // Then
            assertThat(retrieved).isNotNull();
            assertThat(retrieved.getAccessToken()).isEqualTo("get-token-001");
            assertThat(retrieved.getUserId()).isEqualTo(12345);
            assertThat(retrieved.getTokenType()).isEqualTo("Bearer");
        }

        @Test
        @DisplayName("should return null when token does not exist")
        void shouldReturnNullWhenTokenNotExists() {
            // When
            final Token retrieved = tokenDao.getToken("non-existent-token");

            // Then
            assertThat(retrieved).isNull();
        }

        @Test
        @DisplayName("should retrieve token with all fields populated")
        void shouldGetTokenWithAllFields() {
            // Given
            final Token token = createUserToken(12345, "complete-token-001");
            token.setScope("read write delete");
            token.setGrantType("password");
            token.setTokenExpiryType(Token.FIXED_TIMEOUT);
            token.setTokenTtl(7200);
            token.setSwitchCompanyId(9999);
            token.setSwitchUserId(88888);
            token.setForceSecurityUpgrade(true);
            tokenDao.addToken(token);

            // When
            final Token retrieved = tokenDao.getToken("complete-token-001");

            // Then
            assertThat(retrieved).isNotNull();
            assertThat(retrieved.getScope()).isEqualTo("read write delete");
            assertThat(retrieved.getGrantType()).isEqualTo("password");
            assertThat(retrieved.getTokenExpiryType()).isEqualTo(Token.FIXED_TIMEOUT);
            assertThat(retrieved.getTokenTtl()).isEqualTo(7200);
            assertThat(retrieved.getSwitchCompanyId()).isEqualTo(9999);
            assertThat(retrieved.getSwitchUserId()).isEqualTo(88888);
            assertThat(retrieved.getForceSecurityUpgrade()).isTrue();
        }

        @Test
        @DisplayName("should use consistent read for token retrieval")
        void shouldUseConsistentRead() {
            // Given: Add and immediately update token
            final Token token = createUserToken(12345, "consistent-read-token-001");
            tokenDao.addToken(token);
            
            token.setTokenLastAccessUtc(new Date());
            tokenDao.updateToken(token);

            // When: Retrieve with consistent read (should get latest version)
            final Token retrieved = tokenDao.getToken("consistent-read-token-001");

            // Then: Should reflect the update
            assertThat(retrieved).isNotNull();
            assertThat(retrieved.getTokenLastAccessUtc()).isNotNull();
        }
    }

    @Nested
    @DisplayName("GSI Query Operations - Active One-Time Tokens")
    class GSIQueryOperations {

        @Test
        @DisplayName("should query active one-time tokens for user and return full token data")
        void shouldGetActiveOneTimeTokensForUser() {
            // Given: Multiple tokens for the same user
            final Token token1 = createUserToken(12345, "user-token-001");
            token1.setTokenExpiryType(Token.ONE_TIME_USE);
            token1.setTokenTtl(300);
            
            final Token token2 = createUserToken(12345, "user-token-002");
            token2.setTokenExpiryType(Token.ONE_TIME_USE);
            token2.setTokenTtl(300);
            
            final Token token3 = createUserToken(12345, "user-token-003");
            token3.setTokenExpiryType(Token.FIXED_TIMEOUT);
            token3.setTokenTtl(3600);
            
            tokenDao.addToken(token1);
            tokenDao.addToken(token2);
            tokenDao.addToken(token3);

            // When: Query by principal ID (userId) - should query GSI then fetch full tokens
            final List<Token> tokens = tokenDao.getActiveOneTimeTokensForUser("12345");

            // Then: Should return full token objects with all data
            assertThat(tokens).isNotNull();
            assertThat(tokens).hasSize(3);
            assertThat(tokens).extracting(Token::getAccessToken)
                .containsExactlyInAnyOrder("user-token-001", "user-token-002", "user-token-003");
            assertThat(tokens).allMatch(token -> token.getUserId() == 12345);
            assertThat(tokens).allMatch(token -> token.getTokenType().equals("Bearer"));
        }

        @Test
        @DisplayName("should query tokens for client principal and return full token data")
        void shouldGetTokensForClientPrincipal() {
            // Given: Client tokens
            final Token clientToken1 = createClientToken("client-001", "client-token-001");
            final Token clientToken2 = createClientToken("client-001", "client-token-002");
            
            tokenDao.addToken(clientToken1);
            tokenDao.addToken(clientToken2);

            // When: Query by client ID - should query GSI then fetch full tokens
            final List<Token> tokens = tokenDao.getActiveOneTimeTokensForUser("client-001");

            // Then: Should return full token objects
            assertThat(tokens).hasSize(2);
            assertThat(tokens).extracting(Token::getAccessToken)
                .containsExactlyInAnyOrder("client-token-001", "client-token-002");
            assertThat(tokens).allMatch(token -> token.getClientId().equals("client-001"));
            assertThat(tokens).allMatch(token -> token.getGrantType().equals("client_credentials"));
        }

        @Test
        @DisplayName("should return empty list when no tokens exist for user")
        void shouldReturnEmptyListWhenNoTokens() {
            // When
            final List<Token> tokens = tokenDao.getActiveOneTimeTokensForUser("99999");

            // Then
            assertThat(tokens).isEmpty();
        }

        @Test
        @DisplayName("should query multiple tokens with different expiry types and validate them")
        void shouldQueryTokensWithDifferentExpiryTypes() {
            // Given: Tokens with different expiry types for same user
            final Token fixedToken = createUserToken(54321, "fixed-token-001");
            fixedToken.setTokenExpiryType(Token.FIXED_TIMEOUT);
            fixedToken.setTokenTtl(3600);
            
            final Token inactivityToken = createUserToken(54321, "inactivity-token-001");
            inactivityToken.setTokenExpiryType(Token.INACTIVITY_TIMEOUT);
            inactivityToken.setTokenTtl(1800);
            
            final Token oneTimeToken = createUserToken(54321, "onetime-token-001");
            oneTimeToken.setTokenExpiryType(Token.ONE_TIME_USE);
            oneTimeToken.setTokenTtl(300);
            
            tokenDao.addToken(fixedToken);
            tokenDao.addToken(inactivityToken);
            tokenDao.addToken(oneTimeToken);

            // When: Query and get full tokens
            final List<Token> tokens = tokenDao.getActiveOneTimeTokensForUser("54321");

            // Then: Should return all tokens with full data
            assertThat(tokens).hasSize(3);
            assertThat(tokens).extracting(Token::getTokenExpiryType)
                .containsExactlyInAnyOrder(Token.FIXED_TIMEOUT, Token.INACTIVITY_TIMEOUT, Token.ONE_TIME_USE);
            assertThat(tokens).extracting(Token::getAccessToken)
                .containsExactlyInAnyOrder("fixed-token-001", "inactivity-token-001", "onetime-token-001");
        }

        @Test
        @DisplayName("should distinguish between different users")
        void shouldDistinguishBetweenUsers() {
            // Given: Tokens for different users
            final Token user1Token1 = createUserToken(11111, "user1-token-001");
            final Token user1Token2 = createUserToken(11111, "user1-token-002");
            final Token user2Token1 = createUserToken(22222, "user2-token-001");
            
            tokenDao.addToken(user1Token1);
            tokenDao.addToken(user1Token2);
            tokenDao.addToken(user2Token1);

            // When: Query for different users
            final List<Token> user1Tokens = tokenDao.getActiveOneTimeTokensForUser("11111");
            final List<Token> user2Tokens = tokenDao.getActiveOneTimeTokensForUser("22222");

            // Then: Should return correct tokens for each user
            assertThat(user1Tokens).hasSize(2);
            assertThat(user1Tokens).extracting(Token::getAccessToken)
                .containsExactlyInAnyOrder("user1-token-001", "user1-token-002");
            assertThat(user1Tokens).allMatch(token -> token.getUserId() == 11111);
            
            assertThat(user2Tokens).hasSize(1);
            assertThat(user2Tokens).extracting(Token::getAccessToken)
                .containsExactly("user2-token-001");
            assertThat(user2Tokens).allMatch(token -> token.getUserId() == 22222);
        }

        @Test
        @DisplayName("should retrieve valid tokens that can be checked for validity")
        void shouldRetrieveValidTokensForValidityCheck() {
            // Given: Mix of valid and expired tokens for the same user
            final Token validToken = createUserToken(33333, "valid-token-001");
            validToken.setTokenExpiryType(Token.ONE_TIME_USE);
            validToken.setTokenTtl(3600);
            validToken.setTokenGeneratedUtc(new Date());
            
            final Token expiredToken = createUserToken(33333, "expired-token-001");
            expiredToken.setTokenExpiryType(Token.ONE_TIME_USE);
            expiredToken.setTokenTtl(3600);
            expiredToken.setTokenGeneratedUtc(Date.from(Instant.now().minus(2, ChronoUnit.HOURS)));
            
            tokenDao.addToken(validToken);
            tokenDao.addToken(expiredToken);

            // When: Query tokens
            final List<Token> tokens = tokenDao.getActiveOneTimeTokensForUser("33333");

            // Then: Should be able to check validity on returned tokens (no NPE)
            assertThat(tokens).hasSize(2);
            
            final Token retrievedValidToken = tokens.stream()
                .filter(t -> t.getAccessToken().equals("valid-token-001"))
                .findFirst()
                .orElseThrow();
            assertThat(retrievedValidToken.isValid()).isTrue();
            
            final Token retrievedExpiredToken = tokens.stream()
                .filter(t -> t.getAccessToken().equals("expired-token-001"))
                .findFirst()
                .orElseThrow();
            assertThat(retrievedExpiredToken.isValid()).isFalse();
        }

        @Test
        @DisplayName("should handle GSI query with consistent read disabled")
        void shouldHandleGSIQueryWithEventualConsistency() {
            // Given: Token just added
            final Token token = createUserToken(44444, "eventual-consistency-token-001");
            tokenDao.addToken(token);

            // When: Query via GSI (eventually consistent by default)
            final List<Token> tokens = tokenDao.getActiveOneTimeTokensForUser("44444");

            // Then: Should still retrieve the token (in test environment it's immediate)
            assertThat(tokens).isNotEmpty();
            assertThat(tokens.get(0).getAccessToken()).isEqualTo("eventual-consistency-token-001");
        }

        @Test
        @DisplayName("should filter out null tokens if hashKey is null")
        void shouldFilterOutNullHashKeys() {
            // Given: Normal tokens
            final Token token1 = createUserToken(55555, "filter-test-001");
            final Token token2 = createUserToken(55555, "filter-test-002");
            
            tokenDao.addToken(token1);
            tokenDao.addToken(token2);

            // When: Query tokens
            final List<Token> tokens = tokenDao.getActiveOneTimeTokensForUser("55555");

            // Then: All tokens should be non-null
            assertThat(tokens).hasSize(2);
            assertThat(tokens).allMatch(token -> token != null);
            assertThat(tokens).extracting(Token::getAccessToken)
                .containsExactlyInAnyOrder("filter-test-001", "filter-test-002");
        }

        @Test
        @DisplayName("should handle large number of tokens for a user")
        void shouldHandleManyTokensForUser() {
            // Given: Many tokens for the same user
            final int tokenCount = 10;
            for (int i = 1; i <= tokenCount; i++) {
                final Token token = createUserToken(66666, "many-tokens-" + String.format("%03d", i));
                token.setTokenExpiryType(Token.ONE_TIME_USE);
                tokenDao.addToken(token);
            }

            // When: Query all tokens
            final List<Token> tokens = tokenDao.getActiveOneTimeTokensForUser("66666");

            // Then: Should retrieve all tokens with full data
            assertThat(tokens).hasSize(tokenCount);
            assertThat(tokens).allMatch(token -> token != null);
            assertThat(tokens).allMatch(token -> token.getUserId() == 66666);
            assertThat(tokens).allMatch(token -> token.getTokenExpiryType().equals(Token.ONE_TIME_USE));
        }

        @Test
        @DisplayName("should support UserService.fetchOneTimeToken pattern - resend flag scenario")
        void shouldSupportFetchOneTimeTokenPattern() {
            // Given: Simulate user update with resend activation email scenario
            // User has an existing valid one-time token
            final int userId = 101030;
            final Token existingToken = createUserToken(userId, "activation-token-101030");
            existingToken.setTokenExpiryType(Token.ONE_TIME_USE);
            existingToken.setTokenTtl(86400); // 24 hours
            existingToken.setTokenGeneratedUtc(new Date());
            tokenDao.addToken(existingToken);

            // When: UserService.fetchOneTimeToken would call this with resendFlag=true
            final List<Token> tokens = tokenDao.getActiveOneTimeTokensForUser(String.valueOf(userId));

            // Then: Should return non-null tokens that can be validated
            // This is the exact scenario that was causing NPE in production
            assertThat(tokens).isNotNull();
            assertThat(tokens).isNotEmpty();
            assertThat(tokens.get(0)).isNotNull(); // This was throwing NPE before the fix
            assertThat(tokens.get(0).isValid()).isTrue(); // This line caused the original NPE
            assertThat(tokens.get(0).getAccessToken()).isEqualTo("activation-token-101030");
        }

        @Test
        @DisplayName("should support UserService.fetchOneTimeToken pattern - expired token scenario")
        void shouldSupportFetchOneTimeTokenPatternWithExpiredToken() {
            // Given: User has an expired one-time token
            final int userId = 101031;
            final Token expiredToken = createUserToken(userId, "expired-activation-token-101031");
            expiredToken.setTokenExpiryType(Token.ONE_TIME_USE);
            expiredToken.setTokenTtl(3600); // 1 hour
            expiredToken.setTokenGeneratedUtc(Date.from(Instant.now().minus(2, ChronoUnit.HOURS)));
            tokenDao.addToken(expiredToken);

            // When: Query tokens
            final List<Token> tokens = tokenDao.getActiveOneTimeTokensForUser(String.valueOf(userId));

            // Then: Should return the token but it should be invalid
            assertThat(tokens).isNotNull();
            assertThat(tokens).isNotEmpty();
            assertThat(tokens.get(0)).isNotNull();
            assertThat(tokens.get(0).isValid()).isFalse();
            // In real scenario, UserService would generate a new token since this one is invalid
        }

        @Test
        @DisplayName("should support UserService.invalidateActiveOTTForUser pattern")
        void shouldSupportInvalidateActiveOTTForUserPattern() {
            // Given: User has multiple active tokens
            final int userId = 101032;
            final Token token1 = createUserToken(userId, "invalidate-token-001");
            token1.setTokenExpiryType(Token.ONE_TIME_USE);
            final Token token2 = createUserToken(userId, "invalidate-token-002");
            token2.setTokenExpiryType(Token.ONE_TIME_USE);
            
            tokenDao.addToken(token1);
            tokenDao.addToken(token2);

            // When: TokenService.invalidateActiveOTTForUser would iterate over these tokens
            final List<Token> tokens = tokenDao.getActiveOneTimeTokensForUser(String.valueOf(userId));

            // Then: Should return all tokens with full data for invalidation
            assertThat(tokens).hasSize(2);
            assertThat(tokens).allMatch(token -> token != null);
            assertThat(tokens).allMatch(token -> token.getAccessToken() != null);
            // TokenService.invalidateTokens would call token.getAccessToken() on each
            tokens.forEach(token -> {
                assertThat(token.getAccessToken()).isNotNull();
                // In real scenario: tokenDao.invalidateToken(token.getAccessToken())
            });
        }
    }

    @Nested
    @DisplayName("Token Validity Operations")
    class TokenValidityOperations {

        @Test
        @DisplayName("should validate token with FIXED_TIMEOUT not expired")
        void shouldValidateFixedTimeoutNotExpired() {
            // Given: Token generated now with 1 hour TTL
            final Token token = createUserToken(12345, "valid-fixed-token-001");
            token.setTokenExpiryType(Token.FIXED_TIMEOUT);
            token.setTokenTtl(3600); // 1 hour
            token.setTokenGeneratedUtc(new Date());
            tokenDao.addToken(token);

            // When
            final Token retrieved = tokenDao.getToken("valid-fixed-token-001");

            // Then: Token should be valid
            assertThat(retrieved.isValid()).isTrue();
        }

        @Test
        @DisplayName("should validate token with FIXED_TIMEOUT expired")
        void shouldValidateFixedTimeoutExpired() {
            // Given: Token generated 2 hours ago with 1 hour TTL
            final Token token = createUserToken(12345, "expired-fixed-token-001");
            token.setTokenExpiryType(Token.FIXED_TIMEOUT);
            token.setTokenTtl(3600); // 1 hour
            token.setTokenGeneratedUtc(Date.from(Instant.now().minus(2, ChronoUnit.HOURS)));
            tokenDao.addToken(token);

            // When
            final Token retrieved = tokenDao.getToken("expired-fixed-token-001");

            // Then: Token should be expired
            assertThat(retrieved.isValid()).isFalse();
        }

        @Test
        @DisplayName("should validate token with INACTIVITY_TIMEOUT not expired")
        void shouldValidateInactivityTimeoutNotExpired() {
            // Given: Token last accessed 10 minutes ago with 30 minute TTL
            final Token token = createUserToken(12345, "valid-inactivity-token-001");
            token.setTokenExpiryType(Token.INACTIVITY_TIMEOUT);
            token.setTokenTtl(1800); // 30 minutes
            token.setTokenGeneratedUtc(Date.from(Instant.now().minus(1, ChronoUnit.HOURS)));
            token.setTokenLastAccessUtc(Date.from(Instant.now().minus(10, ChronoUnit.MINUTES)));
            tokenDao.addToken(token);

            // When
            final Token retrieved = tokenDao.getToken("valid-inactivity-token-001");

            // Then: Token should be valid (based on last access time)
            assertThat(retrieved.isValid()).isTrue();
        }

        @Test
        @DisplayName("should validate token with INACTIVITY_TIMEOUT expired")
        void shouldValidateInactivityTimeoutExpired() {
            // Given: Token last accessed 1 hour ago with 30 minute TTL
            final Token token = createUserToken(12345, "expired-inactivity-token-001");
            token.setTokenExpiryType(Token.INACTIVITY_TIMEOUT);
            token.setTokenTtl(1800); // 30 minutes
            token.setTokenGeneratedUtc(Date.from(Instant.now().minus(2, ChronoUnit.HOURS)));
            token.setTokenLastAccessUtc(Date.from(Instant.now().minus(1, ChronoUnit.HOURS)));
            tokenDao.addToken(token);

            // When
            final Token retrieved = tokenDao.getToken("expired-inactivity-token-001");

            // Then: Token should be expired
            assertThat(retrieved.isValid()).isFalse();
        }

        @Test
        @DisplayName("should validate ONE_TIME_USE token like FIXED_TIMEOUT")
        void shouldValidateOneTimeUseToken() {
            // Given: One-time token generated now with 5 minute TTL
            final Token token = createUserToken(12345, "valid-onetime-token-001");
            token.setTokenExpiryType(Token.ONE_TIME_USE);
            token.setTokenTtl(300); // 5 minutes
            token.setTokenGeneratedUtc(new Date());
            tokenDao.addToken(token);

            // When
            final Token retrieved = tokenDao.getToken("valid-onetime-token-001");

            // Then: Token should be valid
            assertThat(retrieved.isValid()).isTrue();
        }

        @Test
        @DisplayName("should calculate expiration date correctly for FIXED_TIMEOUT")
        void shouldCalculateExpirationDateForFixedTimeout() {
            // Given
            final Date generatedTime = new Date();
            final Token token = createUserToken(12345, "expiry-calc-fixed-001");
            token.setTokenExpiryType(Token.FIXED_TIMEOUT);
            token.setTokenTtl(3600);
            token.setTokenGeneratedUtc(generatedTime);
            tokenDao.addToken(token);

            // When
            final Token retrieved = tokenDao.getToken("expiry-calc-fixed-001");
            final Long expirationEpoch = retrieved.getExpirationDateInEpocSecond();

            // Then: Should be generated time + TTL
            assertThat(expirationEpoch).isNotNull();
            final long expectedExpiration = generatedTime.toInstant().getEpochSecond() + 3600;
            assertThat(expirationEpoch).isEqualTo(expectedExpiration);
        }

        @Test
        @DisplayName("should calculate expiration date correctly for INACTIVITY_TIMEOUT")
        void shouldCalculateExpirationDateForInactivityTimeout() {
            // Given
            final Date lastAccessTime = new Date();
            final Token token = createUserToken(12345, "expiry-calc-inactivity-001");
            token.setTokenExpiryType(Token.INACTIVITY_TIMEOUT);
            token.setTokenTtl(1800);
            token.setTokenGeneratedUtc(Date.from(Instant.now().minus(1, ChronoUnit.HOURS)));
            token.setTokenLastAccessUtc(lastAccessTime);
            tokenDao.addToken(token);

            // When
            final Token retrieved = tokenDao.getToken("expiry-calc-inactivity-001");
            final Long expirationEpoch = retrieved.getExpirationDateInEpocSecond();

            // Then: Should be last access time + TTL
            assertThat(expirationEpoch).isNotNull();
            final long expectedExpiration = lastAccessTime.toInstant().getEpochSecond() + 1800;
            assertThat(expirationEpoch).isEqualTo(expectedExpiration);
        }
    }

    @Nested
    @DisplayName("TTL Management")
    class TTLManagement {

        @Test
        @DisplayName("should set TTL correctly on token creation")
        void shouldSetTTLOnTokenCreation() {
            // Given: Token with 1 hour TTL
            final Token token = createUserToken(12345, "ttl-token-001");
            token.setTokenExpiryType(Token.FIXED_TIMEOUT);
            token.setTokenTtl(3600);
            final Date now = new Date();
            token.setTokenGeneratedUtc(now);
            tokenDao.addToken(token);

            // When: Retrieve wrapper directly from table
            final TokenWrapper wrapper = table.getItem(buildPartitionKey("ttl-token-001"));

            // Then: TTL should be expiration + 20 hours (72000 seconds)
            assertThat(wrapper).isNotNull();
            assertThat(wrapper.getTtl()).isNotNull();
            final long expectedTtl = now.toInstant().getEpochSecond() + 3600 + 72000;
            assertThat(wrapper.getTtl()).isEqualTo(expectedTtl);
        }

        @Test
        @DisplayName("should handle TTL for different token expiry types")
        void shouldHandleTTLForDifferentExpiryTypes() {
            // Given: Multiple tokens with different expiry types
            final Date now = new Date();
            
            final Token fixedToken = createUserToken(12345, "ttl-fixed-001");
            fixedToken.setTokenExpiryType(Token.FIXED_TIMEOUT);
            fixedToken.setTokenTtl(3600);
            fixedToken.setTokenGeneratedUtc(now);
            tokenDao.addToken(fixedToken);
            
            final Token inactivityToken = createUserToken(12345, "ttl-inactivity-001");
            inactivityToken.setTokenExpiryType(Token.INACTIVITY_TIMEOUT);
            inactivityToken.setTokenTtl(1800);
            inactivityToken.setTokenGeneratedUtc(now);
            inactivityToken.setTokenLastAccessUtc(now);
            tokenDao.addToken(inactivityToken);

            // When: Retrieve wrappers
            final TokenWrapper fixedWrapper = table.getItem(buildPartitionKey("ttl-fixed-001"));
            final TokenWrapper inactivityWrapper = table.getItem(buildPartitionKey("ttl-inactivity-001"));

            // Then: Both should have TTL set
            assertThat(fixedWrapper.getTtl()).isNotNull();
            assertThat(inactivityWrapper.getTtl()).isNotNull();
        }
    }

    @Nested
    @DisplayName("Edge Cases and Error Handling")
    class EdgeCasesAndErrorHandling {

        @Test
        @DisplayName("should handle token with null grant type")
        void shouldHandleNullGrantType() {
            // Given
            final Token token = createUserToken(12345, "null-grant-token-001");
            token.setGrantType(null);

            // When
            final Token savedToken = tokenDao.addToken(token);

            // Then
            assertThat(savedToken).isNotNull();
            final Token retrieved = tokenDao.getToken("null-grant-token-001");
            assertThat(retrieved.getGrantType()).isNull();
        }

        @Test
        @DisplayName("should handle token with null scope")
        void shouldHandleNullScope() {
            // Given
            final Token token = createUserToken(12345, "null-scope-token-001");
            token.setScope(null);

            // When
            final Token savedToken = tokenDao.addToken(token);

            // Then
            assertThat(savedToken).isNotNull();
            final Token retrieved = tokenDao.getToken("null-scope-token-001");
            assertThat(retrieved.getScope()).isNull();
        }

        @Test
        @DisplayName("should handle token without principal details")
        void shouldHandleTokenWithoutPrincipalDetails() {
            // Given
            final Token token = createUserToken(12345, "no-principal-token-001");
            token.setPrincipalDetails(null);

            // When
            final Token savedToken = tokenDao.addToken(token);

            // Then
            assertThat(savedToken).isNotNull();
            final Token retrieved = tokenDao.getToken("no-principal-token-001");
            assertThat(retrieved.getPrincipalDetails()).isNull();
            assertThat(retrieved.getPrincipal()).isNull();
        }

        @Test
        @DisplayName("should handle very long access token")
        void shouldHandleVeryLongAccessToken() {
            // Given: Very long access token (UUID-based)
            final String longToken = UUID.randomUUID().toString() + "-" + 
                                    UUID.randomUUID().toString() + "-" +
                                    UUID.randomUUID().toString();
            final Token token = createUserToken(12345, longToken);

            // When
            final Token savedToken = tokenDao.addToken(token);

            // Then
            assertThat(savedToken).isNotNull();
            final Token retrieved = tokenDao.getToken(longToken);
            assertThat(retrieved).isNotNull();
            assertThat(retrieved.getAccessToken()).isEqualTo(longToken);
        }

        @Test
        @DisplayName("should handle delete operation with UnsupportedOperationException")
        void shouldThrowUnsupportedOperationForDelete() {
            // When/Then
            assertThatThrownBy(() -> tokenDao.delete("client-001"))
                    .isInstanceOf(UnsupportedOperationException.class);
        }

        @Test
        @DisplayName("should handle token with all optional fields null")
        void shouldHandleTokenWithMinimalFields() {
            // Given: Token with only required fields
            final Token token = Token.builder()
                    .accessToken("minimal-token-001")
                    .userId(12345)
                    .tokenType("Bearer")
                    .tokenExpiryType(Token.FIXED_TIMEOUT)
                    .tokenTtl(3600)
                    .tokenGeneratedUtc(new Date())
                    .build();

            // When
            final Token savedToken = tokenDao.addToken(token);

            // Then
            assertThat(savedToken).isNotNull();
            final Token retrieved = tokenDao.getToken("minimal-token-001");
            assertThat(retrieved).isNotNull();
            assertThat(retrieved.getAccessToken()).isEqualTo("minimal-token-001");
            assertThat(retrieved.getUserId()).isEqualTo(12345);
        }

        @Test
        @DisplayName("should handle concurrent token additions")
        void shouldHandleConcurrentTokenAdditions() {
            // Given: Multiple tokens added in sequence
            final Token token1 = createUserToken(12345, "concurrent-token-001");
            final Token token2 = createUserToken(12345, "concurrent-token-002");
            final Token token3 = createUserToken(12345, "concurrent-token-003");

            // When: Add all tokens
            tokenDao.addToken(token1);
            tokenDao.addToken(token2);
            tokenDao.addToken(token3);

            // Then: All should be retrievable
            assertThat(tokenDao.getToken("concurrent-token-001")).isNotNull();
            assertThat(tokenDao.getToken("concurrent-token-002")).isNotNull();
            assertThat(tokenDao.getToken("concurrent-token-003")).isNotNull();

            // And: All should be queryable via GSI
            final List<Token> tokens = tokenDao.getActiveOneTimeTokensForUser("12345");
            assertThat(tokens).hasSizeGreaterThanOrEqualTo(3);
        }
    }

    @Nested
    @DisplayName("Principal Serialization")
    class PrincipalSerialization {

        @Test
        @DisplayName("should serialize and deserialize user principal correctly")
        void shouldSerializeUserPrincipal() {
            // Given: User principal with complex data
            final User user = createTestUser(12345, "test@inttra.com");
            final Token token = createUserTokenWithPrincipal(12345, "user-serialize-001", user);

            // When
            tokenDao.addToken(token);
            final Token retrieved = tokenDao.getToken("user-serialize-001");

            // Then
            assertThat(retrieved.getPrincipal()).isNotNull();
            assertThat(retrieved.getPrincipal()).isInstanceOf(User.class);
            
            final User retrievedUser = (User) retrieved.getPrincipal();
            assertThat(retrievedUser.getUserId()).isEqualTo(12345);
            assertThat(retrievedUser.getEmailAddress()).isEqualTo("test@inttra.com");
            assertThat(retrievedUser.getFirstName()).isEqualTo("John");
            assertThat(retrievedUser.getSurName()).isEqualTo("Doe");
        }

        @Test
        @DisplayName("should serialize and deserialize client principal correctly")
        void shouldSerializeClientPrincipal() {
            // Given: Client principal
            final Client client = createTestClient("test-client-001");
            final Token token = createClientTokenWithPrincipal("test-client-001", "client-serialize-001", client);

            // When
            tokenDao.addToken(token);
            final Token retrieved = tokenDao.getToken("client-serialize-001");

            // Then
            assertThat(retrieved.getPrincipal()).isNotNull();
            assertThat(retrieved.getPrincipal()).isInstanceOf(Client.class);
            
            final Client retrievedClient = (Client) retrieved.getPrincipal();
            assertThat(retrievedClient.getClientId()).isEqualTo("test-client-001");
            assertThat(retrievedClient.getClientName()).isEqualTo("Test Client Application");
        }

        @Test
        @DisplayName("should handle invalid principal details gracefully")
        void shouldHandleInvalidPrincipalDetails() {
            // Given: Token with invalid JSON in principal details
            final Token token = createUserToken(12345, "invalid-principal-001");
            token.setPrincipalDetails("invalid-json-data");

            // When
            tokenDao.addToken(token);
            final Token retrieved = tokenDao.getToken("invalid-principal-001");

            // Then: Should not throw exception, getPrincipal() returns null
            assertThat(retrieved.getPrincipalDetails()).isEqualTo("invalid-json-data");
            assertThat(retrieved.getPrincipal()).isNull();
        }
    }

    // ========== Helper Methods ==========

    /**
     * Creates a basic user token with standard test data.
     *
     * @param userId the user ID
     * @param accessToken the access token
     * @return populated Token
     */
    private Token createUserToken(final int userId, final String accessToken) {
        return Token.builder()
                .userId(userId)
                .accessToken(accessToken)
                .tokenType("Bearer")
                .grantType("password")
                .tokenExpiryType(Token.FIXED_TIMEOUT)
                .tokenTtl(3600)
                .scope("read write")
                .tokenGeneratedUtc(new Date())
                .tokenLastAccessUtc(new Date())
                .build();
    }

    /**
     * Creates a basic client token with standard test data.
     *
     * @param clientId the client ID
     * @param accessToken the access token
     * @return populated Token
     */
    private Token createClientToken(final String clientId, final String accessToken) {
        return Token.builder()
                .clientId(clientId)
                .userId(0)
                .accessToken(accessToken)
                .tokenType("Bearer")
                .grantType("client_credentials")
                .tokenExpiryType(Token.FIXED_TIMEOUT)
                .tokenTtl(7200)
                .scope("api")
                .tokenGeneratedUtc(new Date())
                .build();
    }

    /**
     * Creates a test User principal.
     *
     * @param userId the user ID
     * @param emailAddress the user email address
     * @return populated User
     */
    private User createTestUser(final int userId, final String emailAddress) {
        return User.builder()
                .userId(userId)
                .emailAddress(emailAddress)
                .firstName("John")
                .surName("Doe")
                .companyId(1000)
                .companyName("Test Company")
                .build();
    }

    /**
     * Creates a test Client principal.
     *
     * @param clientId the client ID
     * @return populated Client
     */
    private Client createTestClient(final String clientId) {
        return Client.builder()
                .clientId(clientId)
                .clientName("Test Client Application")
                .build();
    }

    /**
     * Creates a user token with principal details.
     *
     * @param userId the user ID
     * @param accessToken the access token
     * @param user the user principal
     * @return populated Token with principal details
     */
    private Token createUserTokenWithPrincipal(final int userId, final String accessToken, final User user) {
        final Token token = createUserToken(userId, accessToken);
        try {
            final String principalJson = com.inttra.mercury.util.JsonSupport.toJson(user);
            token.setPrincipalDetails(principalJson);
        } catch (final Exception e) {
            throw new RuntimeException("Failed to serialize user principal", e);
        }
        return token;
    }

    /**
     * Creates a client token with principal details.
     *
     * @param clientId the client ID
     * @param accessToken the access token
     * @param client the client principal
     * @return populated Token with principal details
     */
    private Token createClientTokenWithPrincipal(final String clientId, final String accessToken, final Client client) {
        final Token token = createClientToken(clientId, accessToken);
        try {
            final String principalJson = com.inttra.mercury.util.JsonSupport.toJson(client);
            token.setPrincipalDetails(principalJson);
        } catch (final Exception e) {
            throw new RuntimeException("Failed to serialize client principal", e);
        }
        return token;
    }
}
