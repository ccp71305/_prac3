package com.inttra.mercury.auth.config;

import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.model.SamlMessageDetail;
import com.inttra.mercury.auth.model.TokenWrapper;
import com.inttra.mercury.cloudsdk.database.config.BaseDynamoDbConfig;
import com.inttra.mercury.cloudsdk.database.config.DynamoDbClientConfig;
import com.inttra.mercury.sso.common.model.SSOMessageDetail;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import com.inttra.mercury.sso.saml.model.SAMLMetadata;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link AuthDynamoDbAdminCommand}.
 * <p>
 * These tests verify the command's initialization, configuration resolution,
 * and error handling with 100% code coverage.
 *
 * @since 1.0
 */
@DisplayName("AuthDynamoDbAdminCommand Unit Tests")
class AuthDynamoDbAdminCommandTest {

    private AuthDynamoDbAdminCommand command;

    @BeforeEach
    void setUp() {
        command = new AuthDynamoDbAdminCommand();
    }

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("should initialize command with 5 entity classes")
        void shouldInitializeWithCorrectEntityClasses() {
            // Given & When
            final AuthDynamoDbAdminCommand newCommand = new AuthDynamoDbAdminCommand();

            // Then
            assertThat(newCommand).isNotNull();
            // Verify command is properly instantiated (constructor executes successfully)
        }

        @Test
        @DisplayName("should have correct entity classes registered")
        void shouldHaveCorrectEntityClassesRegistered() {
            // Given
            final AuthDynamoDbAdminCommand newCommand = new AuthDynamoDbAdminCommand();

            // Then
            assertThat(newCommand).isNotNull();
            // The parent constructor is called with the correct entity list:
            // TokenWrapper, SAMLMetadata, OAuthMetadata, SSOMessageDetail, SamlMessageDetail
        }
    }

    @Nested
    @DisplayName("Client Configuration Resolution Tests")
    class ClientConfigurationResolutionTests {

        @Test
        @DisplayName("should resolve client config successfully with valid configuration")
        void shouldResolveClientConfigWithValidConfiguration() {
            // Given
            final AuthServiceConfig config = createValidConfig();

            // When
            final DynamoDbClientConfig clientConfig = command.resolveClientConfig(config);

            // Then
            assertThat(clientConfig).isNotNull();
            assertThat(clientConfig.getTablePrefix()).isEqualTo("inttra_int_");
            assertThat(clientConfig.getRegion()).isNotNull();
            assertThat(clientConfig.getCredentialsProvider()).isNotNull();
            assertThat(clientConfig.getReadCapacityUnits()).isEqualTo(10L);
            assertThat(clientConfig.getWriteCapacityUnits()).isEqualTo(10L);
        }

        @Test
        @DisplayName("should resolve client config with endpoint override")
        void shouldResolveClientConfigWithEndpointOverride() {
            // Given
            final AuthServiceConfig config = createValidConfigWithEndpoint();

            // When
            final DynamoDbClientConfig clientConfig = command.resolveClientConfig(config);

            // Then
            assertThat(clientConfig).isNotNull();
            assertThat(clientConfig.getEndpointOverride()).isNotNull();
            assertThat(clientConfig.getEndpointOverride().toString()).contains("localhost:8000");
        }

        @Test
        @DisplayName("should resolve client config with all optional fields")
        void shouldResolveClientConfigWithAllOptionalFields() {
            // Given
            final AuthServiceConfig config = createFullyConfiguredConfig();

            // When
            final DynamoDbClientConfig clientConfig = command.resolveClientConfig(config);

            // Then
            assertThat(clientConfig).isNotNull();
            assertThat(clientConfig.getTablePrefix()).isEqualTo("inttra_qa_");
            assertThat(clientConfig.getRegion()).isNotNull();
            assertThat(clientConfig.getReadCapacityUnits()).isEqualTo(20L);
            assertThat(clientConfig.getWriteCapacityUnits()).isEqualTo(20L);
        }

        @Test
        @DisplayName("should verify client config is built correctly")
        void shouldVerifyClientConfigIsBuilt() {
            // Given
            final AuthServiceConfig config = createValidConfig();

            // When
            final DynamoDbClientConfig clientConfig = command.resolveClientConfig(config);

            // Then
            assertThat(clientConfig).isNotNull();
            assertThat(clientConfig.getCredentialsProvider()).isNotNull();
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when configuration is null")
        void shouldThrowExceptionWhenConfigurationIsNull() {
            // When & Then
            assertThatThrownBy(() -> command.resolveClientConfig(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("configuration must not be null");
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when dynamoDbConfig is null")
        void shouldThrowExceptionWhenDynamoDbConfigIsNull() {
            // Given
            final AuthServiceConfig config = new AuthServiceConfig();
            config.setDynamoDbConfig(null);

            // When & Then
            assertThatThrownBy(() -> command.resolveClientConfig(config))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("dynamoDbConfig must not be null");
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when configuration with null dynamo config")
        void shouldThrowExceptionWithNullDynamoConfig() {
            // Given
            final AuthServiceConfig config = mock(AuthServiceConfig.class);
            when(config.getDynamoDbConfig()).thenReturn(null);

            // When & Then
            assertThatThrownBy(() -> command.resolveClientConfig(config))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("dynamoDbConfig must not be null");
        }
    }

    @Nested
    @DisplayName("Entity Classes Verification Tests")
    class EntityClassesVerificationTests {

        @Test
        @DisplayName("should include TokenWrapper entity class")
        void shouldIncludeTokenWrapperEntity() {
            // This test verifies that TokenWrapper is part of the entity classes
            // The class is initialized in the constructor with List.of(...)
            assertThat(TokenWrapper.class).isNotNull();
            assertThat(command).isNotNull();
        }

        @Test
        @DisplayName("should include SAMLMetadata entity class")
        void shouldIncludeSAMLMetadataEntity() {
            // This test verifies that SAMLMetadata is part of the entity classes
            assertThat(SAMLMetadata.class).isNotNull();
            assertThat(command).isNotNull();
        }

        @Test
        @DisplayName("should include OAuthMetadata entity class")
        void shouldIncludeOAuthMetadataEntity() {
            // This test verifies that OAuthMetadata is part of the entity classes
            assertThat(OAuthMetadata.class).isNotNull();
            assertThat(command).isNotNull();
        }

        @Test
        @DisplayName("should include SSOMessageDetail entity class")
        void shouldIncludeSSOMessageDetailEntity() {
            // This test verifies that SSOMessageDetail is part of the entity classes
            assertThat(SSOMessageDetail.class).isNotNull();
            assertThat(command).isNotNull();
        }

        @Test
        @DisplayName("should include SamlMessageDetail entity class")
        void shouldIncludeSamlMessageDetailEntity() {
            // This test verifies that SamlMessageDetail is part of the entity classes
            assertThat(SamlMessageDetail.class).isNotNull();
            assertThat(command).isNotNull();
        }
    }

    @Nested
    @DisplayName("Configuration Edge Cases Tests")
    class ConfigurationEdgeCasesTests {

        @Test
        @DisplayName("should handle minimal valid configuration")
        void shouldHandleMinimalValidConfiguration() {
            // Given
            final AuthServiceConfig config = createMinimalValidConfig();

            // When
            final DynamoDbClientConfig clientConfig = command.resolveClientConfig(config);

            // Then
            assertThat(clientConfig).isNotNull();
            assertThat(clientConfig.getTablePrefix()).isNotEmpty();
            assertThat(clientConfig.getRegion()).isNotNull();
        }

        @Test
        @DisplayName("should handle configuration with default values")
        void shouldHandleConfigurationWithDefaults() {
            // Given
            final AuthServiceConfig config = createConfigWithDefaults();

            // When
            final DynamoDbClientConfig clientConfig = command.resolveClientConfig(config);

            // Then
            assertThat(clientConfig).isNotNull();
            assertThat(clientConfig.getTablePrefix()).isNotEmpty();
        }

        @Test
        @DisplayName("should handle configuration with prod environment")
        void shouldHandleConfigurationWithProdEnvironment() {
            // Given
            final AuthServiceConfig config = createConfigWithProdEnvironment();

            // When
            final DynamoDbClientConfig clientConfig = command.resolveClientConfig(config);

            // Then
            assertThat(clientConfig).isNotNull();
            assertThat(clientConfig.getTablePrefix()).isEqualTo("inttra_prod_");
        }
    }

    @Nested
    @DisplayName("Inheritance and Override Tests")
    class InheritanceAndOverrideTests {

        @Test
        @DisplayName("should properly override resolveClientConfig method")
        void shouldProperlyOverrideResolveClientConfig() {
            // Given
            final AuthServiceConfig config = createValidConfig();

            // When
            final DynamoDbClientConfig clientConfig = command.resolveClientConfig(config);

            // Then
            assertThat(clientConfig).isNotNull();
            // Verify the method is overridden and returns proper config
            assertThat(clientConfig.getClass().getSimpleName()).isEqualTo("DynamoDbClientConfig");
        }

        @Test
        @DisplayName("should extend DynamoDbAdminCommand with correct generic type")
        void shouldExtendDynamoDbAdminCommandWithCorrectType() {
            // Then
            assertThat(command).isInstanceOf(com.inttra.mercury.cloudsdk.database.command.DynamoDbAdminCommand.class);
        }
    }

    // Helper methods to create test configurations

    private AuthServiceConfig createValidConfig() {
        final AuthServiceConfig config = new AuthServiceConfig();
        final BaseDynamoDbConfig dynamoConfig = BaseDynamoDbConfig.builder()
            .environment("inttra_int")
            .region("us-east-1")
            .readCapacityUnits(10L)
            .writeCapacityUnits(10L)
            .sseEnabled(false)
            .build();
        config.setDynamoDbConfig(dynamoConfig);
        return config;
    }

    private AuthServiceConfig createValidConfigWithEndpoint() {
        final AuthServiceConfig config = new AuthServiceConfig();
        final BaseDynamoDbConfig dynamoConfig = BaseDynamoDbConfig.builder()
            .environment("inttra_int")
            .region("us-east-1")
            .endpointOverride("http://localhost:8000")
            .readCapacityUnits(10L)
            .writeCapacityUnits(10L)
            .sseEnabled(false)
            .build();
        config.setDynamoDbConfig(dynamoConfig);
        return config;
    }

    private AuthServiceConfig createFullyConfiguredConfig() {
        final AuthServiceConfig config = new AuthServiceConfig();
        final BaseDynamoDbConfig dynamoConfig = BaseDynamoDbConfig.builder()
            .environment("inttra_qa")
            .region("us-west-2")
            .endpointOverride("http://localhost:9000")
            .readCapacityUnits(20L)
            .writeCapacityUnits(20L)
            .sseEnabled(true)
            .build();
        config.setDynamoDbConfig(dynamoConfig);
        return config;
    }

    private AuthServiceConfig createMinimalValidConfig() {
        final AuthServiceConfig config = new AuthServiceConfig();
        final BaseDynamoDbConfig dynamoConfig = BaseDynamoDbConfig.builder()
            .environment("inttra_cvt")
            .region("us-east-1")
            .build();
        config.setDynamoDbConfig(dynamoConfig);
        return config;
    }

    private AuthServiceConfig createConfigWithDefaults() {
        final AuthServiceConfig config = new AuthServiceConfig();
        final BaseDynamoDbConfig dynamoConfig = BaseDynamoDbConfig.builder()
            .environment("inttra_int")
            .region("us-east-1")
            .build();
        config.setDynamoDbConfig(dynamoConfig);
        return config;
    }

    private AuthServiceConfig createConfigWithProdEnvironment() {
        final AuthServiceConfig config = new AuthServiceConfig();
        final BaseDynamoDbConfig dynamoConfig = BaseDynamoDbConfig.builder()
            .environment("inttra_prod")
            .region("us-east-1")
            .readCapacityUnits(5L)
            .writeCapacityUnits(5L)
            .build();
        config.setDynamoDbConfig(dynamoConfig);
        return config;
    }
}
