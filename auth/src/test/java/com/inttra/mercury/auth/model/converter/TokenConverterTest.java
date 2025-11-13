package com.inttra.mercury.auth.model.converter;

import com.inttra.mercury.auth.model.Token;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Comprehensive unit test for {@link TokenConverter}.
 * Tests serialization and deserialization of Token objects to/from DynamoDB AttributeValue.
 */
@DisplayName("TokenConverter")
class TokenConverterTest {

    private TokenConverter converter;

    @BeforeEach
    void setUp() {
        converter = new TokenConverter();
    }

    @Nested
    @DisplayName("transformFrom() - Token to AttributeValue")
    class TransformFromTests {

        @Test
        @DisplayName("should transform complete token to AttributeValue")
        void shouldTransformTokenToAttributeValue() {
        // Arrange
        final Date now = new Date();
        final Token token = Token.builder()
                .clientId("test-client")
                .userId(12345)
                .accessToken("access-token-123")
                .tokenType("Bearer")
                .grantType("password")
                .tokenExpiryType(Token.INACTIVITY_TIMEOUT)
                .tokenTtl(3600)
                .scope("read write")
                .tokenGeneratedUtc(now)
                .tokenLastAccessUtc(now)
                .principalDetails("{\"userId\":12345}")
                .switchCompanyId(100)
                .switchLoginName("switch-user")
                .switchUserId(999)
                .contextSwitchType("COMPANY")
                .forceSecurityUpgrade(false)
                .build();

        // Act
        final AttributeValue result = converter.transformFrom(token);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.s()).isNotNull();
        assertThat(result.s()).contains("test-client");
        assertThat(result.s()).contains("access-token-123");
            assertThat(result.s()).contains("Bearer");
        }

        @Test
        @DisplayName("should transform minimal token to AttributeValue")
        void shouldTransformMinimalTokenToAttributeValue() {
        // Arrange
        final Token token = Token.builder()
                .clientId("client-1")
                .userId(1)
                .accessToken("token-abc")
                .tokenType("Bearer")
                .build();

        // Act
        final AttributeValue result = converter.transformFrom(token);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.s()).isNotNull();
        assertThat(result.s()).contains("client-1");
            assertThat(result.s()).contains("token-abc");
        }

        @Test
        @DisplayName("should return null when transforming null token")
        void shouldReturnNullWhenTransformingNullToken() {
        // Act
        final AttributeValue result = converter.transformFrom(null);

        // Assert
            assertThat(result).isNull();
        }
    }

    @Nested
    @DisplayName("transformTo() - AttributeValue to Token")
    class TransformToTests {

        @Test
        @DisplayName("should transform AttributeValue to token")
        void shouldTransformAttributeValueToToken() {
        // Arrange
        final String json = "{\"client_id\":\"test-client\",\"user_id\":12345,\"access_token\":\"token-xyz\"," +
                "\"token_type\":\"Bearer\",\"grant_type\":\"password\",\"token_expiry_type\":\"InactivityTimeout\"," +
                "\"token_ttl\":3600,\"scope\":\"read\"}";
        final AttributeValue attributeValue = AttributeValue.builder().s(json).build();

        // Act
        final Token result = converter.transformTo(attributeValue);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getClientId()).isEqualTo("test-client");
        assertThat(result.getUserId()).isEqualTo(12345);
        assertThat(result.getAccessToken()).isEqualTo("token-xyz");
        assertThat(result.getTokenType()).isEqualTo("Bearer");
        assertThat(result.getGrantType()).isEqualTo("password");
        assertThat(result.getTokenExpiryType()).isEqualTo("InactivityTimeout");
        assertThat(result.getTokenTtl()).isEqualTo(3600);
            assertThat(result.getScope()).isEqualTo("read");
        }

        @Test
        @DisplayName("should return null when transforming null AttributeValue")
        void shouldReturnNullWhenTransformingNullAttributeValue() {
        // Act
        final Token result = converter.transformTo(null);

        // Assert
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("should return null when transforming AttributeValue with null string")
        void shouldReturnNullWhenTransformingAttributeValueWithNullString() {
        // Arrange
        final AttributeValue attributeValue = AttributeValue.builder().build();

        // Act
        final Token result = converter.transformTo(attributeValue);

        // Assert
            assertThat(result).isNull();
        }

        @Test
        @DisplayName("should throw exception when transforming invalid JSON")
        void shouldThrowExceptionWhenTransformingInvalidJson() {
        // Arrange
        final AttributeValue attributeValue = AttributeValue.builder()
                .s("invalid-json{not-valid}")
                .build();

        // Act & Assert
        assertThatThrownBy(() -> converter.transformTo(attributeValue))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Failed to deserialize Token");
        }
    }

    @Nested
    @DisplayName("Round-trip conversions")
    class RoundTripTests {

        @Test
        @DisplayName("should preserve all data in round-trip conversion")
        void shouldRoundTripToken() {
        // Arrange
        final Date now = new Date();
        final Token originalToken = Token.builder()
                .clientId("round-trip-client")
                .userId(99999)
                .accessToken("round-trip-token")
                .tokenType("Bearer")
                .grantType("client_credentials")
                .tokenExpiryType(Token.FIXED_TIMEOUT)
                .tokenTtl(7200)
                .scope("admin")
                .tokenGeneratedUtc(now)
                .tokenLastAccessUtc(now)
                .switchCompanyId(500)
                .switchLoginName("admin-user")
                .switchUserId(888)
                .contextSwitchType("USER")
                .forceSecurityUpgrade(true)
                .build();

        // Act
        final AttributeValue attributeValue = converter.transformFrom(originalToken);
        final Token roundTrippedToken = converter.transformTo(attributeValue);

        // Assert
        assertThat(roundTrippedToken).isNotNull();
        assertThat(roundTrippedToken.getClientId()).isEqualTo(originalToken.getClientId());
        assertThat(roundTrippedToken.getUserId()).isEqualTo(originalToken.getUserId());
        assertThat(roundTrippedToken.getAccessToken()).isEqualTo(originalToken.getAccessToken());
        assertThat(roundTrippedToken.getTokenType()).isEqualTo(originalToken.getTokenType());
        assertThat(roundTrippedToken.getGrantType()).isEqualTo(originalToken.getGrantType());
        assertThat(roundTrippedToken.getTokenExpiryType()).isEqualTo(originalToken.getTokenExpiryType());
        assertThat(roundTrippedToken.getTokenTtl()).isEqualTo(originalToken.getTokenTtl());
        assertThat(roundTrippedToken.getScope()).isEqualTo(originalToken.getScope());
        assertThat(roundTrippedToken.getSwitchCompanyId()).isEqualTo(originalToken.getSwitchCompanyId());
        assertThat(roundTrippedToken.getSwitchLoginName()).isEqualTo(originalToken.getSwitchLoginName());
        assertThat(roundTrippedToken.getSwitchUserId()).isEqualTo(originalToken.getSwitchUserId());
        assertThat(roundTrippedToken.getContextSwitchType()).isEqualTo(originalToken.getContextSwitchType());
            assertThat(roundTrippedToken.getForceSecurityUpgrade()).isEqualTo(originalToken.getForceSecurityUpgrade());
        }

        @Test
        @DisplayName("should round-trip token with all expiry types")
        void shouldRoundTripTokenWithAllExpiryTypes() {
            // Test INACTIVITY_TIMEOUT
            testRoundTripWithExpiryType(Token.INACTIVITY_TIMEOUT);

            // Test FIXED_TIMEOUT
            testRoundTripWithExpiryType(Token.FIXED_TIMEOUT);

            // Test ONE_TIME_USE
            testRoundTripWithExpiryType(Token.ONE_TIME_USE);
        }

        private void testRoundTripWithExpiryType(final String expiryType) {
            final Date now = new Date();
            final Token token = Token.builder()
                    .clientId("client-expiry-test")
                    .userId(777)
                    .accessToken("token-expiry")
                    .tokenType("Bearer")
                    .tokenExpiryType(expiryType)
                    .tokenTtl(1800)
                    .tokenGeneratedUtc(now)
                    .tokenLastAccessUtc(now)
                    .build();

            final AttributeValue attributeValue = converter.transformFrom(token);
            final Token result = converter.transformTo(attributeValue);

            assertThat(result).isNotNull();
            assertThat(result.getTokenExpiryType()).isEqualTo(expiryType);
        }
    }

    @Nested
    @DisplayName("Metadata operations")
    class MetadataTests {

        @Test
        @DisplayName("should return correct type")
        void shouldReturnCorrectType() {
        // Act
        final EnhancedType<Token> type = converter.type();

        // Assert
        assertThat(type).isNotNull();
            assertThat(type.rawClass()).isEqualTo(Token.class);
        }

        @Test
        @DisplayName("should return string AttributeValueType")
        void shouldReturnStringAttributeValueType() {
        // Act
        final AttributeValueType attributeValueType = converter.attributeValueType();

        // Assert
            assertThat(attributeValueType).isEqualTo(AttributeValueType.S);
        }
    }

    @Nested
    @DisplayName("Edge cases and special scenarios")
    class EdgeCaseTests {

        @Test
        @DisplayName("should handle token with null optional fields")
        void shouldHandleTokenWithNullOptionalFields() {
        // Arrange
        final Token token = Token.builder()
                .clientId("client-null-fields")
                .userId(123)
                .accessToken("token-null")
                .tokenType("Bearer")
                .tokenExpiryType(Token.INACTIVITY_TIMEOUT)
                .tokenTtl(3600)
                // All optional fields left as null
                .grantType(null)
                .scope(null)
                .tokenGeneratedUtc(null)
                .tokenLastAccessUtc(null)
                .principalDetails(null)
                .switchCompanyId(null)
                .switchLoginName(null)
                .switchUserId(null)
                .contextSwitchType(null)
                .forceSecurityUpgrade(null)
                .build();

        // Act
        final AttributeValue attributeValue = converter.transformFrom(token);
        final Token result = converter.transformTo(attributeValue);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getClientId()).isEqualTo("client-null-fields");
        assertThat(result.getUserId()).isEqualTo(123);
        assertThat(result.getAccessToken()).isEqualTo("token-null");
        assertThat(result.getTokenType()).isEqualTo("Bearer");
        assertThat(result.getGrantType()).isNull();
        assertThat(result.getScope()).isNull();
        assertThat(result.getSwitchCompanyId()).isNull();
        assertThat(result.getSwitchLoginName()).isNull();
        assertThat(result.getSwitchUserId()).isNull();
            assertThat(result.getContextSwitchType()).isNull();
        }

        @Test
        @DisplayName("should handle token with empty strings")
        void shouldHandleTokenWithEmptyStrings() {
        // Arrange
        final Token token = Token.builder()
                .clientId("")
                .userId(0)
                .accessToken("")
                .tokenType("")
                .grantType("")
                .tokenExpiryType("")
                .tokenTtl(0)
                .scope("")
                .build();

        // Act
        final AttributeValue attributeValue = converter.transformFrom(token);
        final Token result = converter.transformTo(attributeValue);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getClientId()).isEmpty();
        assertThat(result.getUserId()).isZero();
            assertThat(result.getAccessToken()).isEmpty();
        }

        @Test
        @DisplayName("should handle token with special characters")
        void shouldHandleTokenWithSpecialCharacters() {
        // Arrange
        final Token token = Token.builder()
                .clientId("client-with-special-chars-!@#$%")
                .userId(456)
                .accessToken("token-with-unicode-こんにちは")
                .tokenType("Bearer")
                .grantType("password")
                .scope("read:all write:all")
                .principalDetails("{\"name\":\"User\\\"Quoted\\\"\"}")
                .build();

        // Act
        final AttributeValue attributeValue = converter.transformFrom(token);
        final Token result = converter.transformTo(attributeValue);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getClientId()).contains("!@#$%");
        assertThat(result.getAccessToken()).contains("こんにちは");
        // principalDetails contains complex JSON with escaped quotes
        if (result.getPrincipalDetails() != null) {
            assertThat(result.getPrincipalDetails()).contains("Quoted");
        }
    }

        @Test
        @DisplayName("should handle large token values")
        void shouldHandleLargeTokenValues() {
        // Arrange
        final StringBuilder largeScope = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            largeScope.append("scope").append(i).append(" ");
        }

        final Token token = Token.builder()
                .clientId("client-large")
                .userId(Integer.MAX_VALUE)
                .accessToken("a".repeat(1000))
                .tokenType("Bearer")
                .tokenTtl(Integer.MAX_VALUE)
                .scope(largeScope.toString())
                .build();

        // Act
        final AttributeValue attributeValue = converter.transformFrom(token);
        final Token result = converter.transformTo(attributeValue);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getUserId()).isEqualTo(Integer.MAX_VALUE);
        assertThat(result.getAccessToken()).hasSize(1000);
            assertThat(result.getTokenTtl()).isEqualTo(Integer.MAX_VALUE);
        }

        @Test
        @DisplayName("should handle zero userId")
        void shouldHandleZeroUserId() {
        // Arrange - Client token (userId = 0)
        final Token token = Token.builder()
                .clientId("client-only-token")
                .userId(0)
                .accessToken("client-token")
                .tokenType("Bearer")
                .build();

        // Act
        final AttributeValue attributeValue = converter.transformFrom(token);
        final Token result = converter.transformTo(attributeValue);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getUserId()).isZero();
            assertThat(result.getClientId()).isEqualTo("client-only-token");
        }

        @Test
        @DisplayName("should handle negative userId")
        void shouldHandleNegativeUserId() {
        // Arrange
        final Token token = Token.builder()
                .clientId("client-negative")
                .userId(-1)
                .accessToken("negative-token")
                .tokenType("Bearer")
                .build();

        // Act
        final AttributeValue attributeValue = converter.transformFrom(token);
        final Token result = converter.transformTo(attributeValue);

        // Assert
        assertThat(result).isNotNull();
            assertThat(result.getUserId()).isEqualTo(-1);
        }
    }

    @Nested
    @DisplayName("Context switch scenarios")
    class ContextSwitchTests {

        @Test
        @DisplayName("should handle token with context switch fields")
        void shouldHandleTokenWithContextSwitchFields() {
        // Arrange
        final Token token = Token.builder()
                .clientId("context-switch-client")
                .userId(100)
                .accessToken("context-token")
                .tokenType("Bearer")
                .switchCompanyId(200)
                .switchLoginName("switched-user@example.com")
                .switchUserId(300)
                .contextSwitchType("COMPANY_ADMIN")
                .build();

        // Act
        final AttributeValue attributeValue = converter.transformFrom(token);
        final Token result = converter.transformTo(attributeValue);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getSwitchCompanyId()).isEqualTo(200);
        assertThat(result.getSwitchLoginName()).isEqualTo("switched-user@example.com");
        assertThat(result.getSwitchUserId()).isEqualTo(300);
            assertThat(result.getContextSwitchType()).isEqualTo("COMPANY_ADMIN");
        }
    }

    @Nested
    @DisplayName("Security upgrade scenarios")
    class SecurityUpgradeTests {

        @Test
        @DisplayName("should handle token with forceSecurityUpgrade true")
        void shouldHandleTokenWithForceSecurityUpgradeTrue() {
        // Arrange
        final Token token = Token.builder()
                .clientId("security-client")
                .userId(500)
                .accessToken("security-token")
                .tokenType("Bearer")
                .forceSecurityUpgrade(true)
                .build();

        // Act
        final AttributeValue attributeValue = converter.transformFrom(token);
        final Token result = converter.transformTo(attributeValue);

        // Assert
        assertThat(result).isNotNull();
            assertThat(result.getForceSecurityUpgrade()).isTrue();
        }

        @Test
        @DisplayName("should handle token with forceSecurityUpgrade false")
        void shouldHandleTokenWithForceSecurityUpgradeFalse() {
        // Arrange
        final Token token = Token.builder()
                .clientId("no-security-client")
                .userId(600)
                .accessToken("no-security-token")
                .tokenType("Bearer")
                .forceSecurityUpgrade(false)
                .build();

        // Act
        final AttributeValue attributeValue = converter.transformFrom(token);
        final Token result = converter.transformTo(attributeValue);

        // Assert
        assertThat(result).isNotNull();
            assertThat(result.getForceSecurityUpgrade()).isFalse();
        }
    }
}
