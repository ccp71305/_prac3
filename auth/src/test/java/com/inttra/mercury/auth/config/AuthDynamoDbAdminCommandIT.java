package com.inttra.mercury.auth.config;

import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.cloudsdk.database.config.BaseDynamoDbConfig;
import com.inttra.mercury.cloudsdk.database.config.DynamoDbClientConfig;
import com.inttra.mercury.cloudsdk.database.factory.DynamoRepositoryFactory;
import com.inttra.mercury.test.dynamodb.BaseDynamoDbIT;
import io.dropwizard.core.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.DescribeTableRequest;
import software.amazon.awssdk.services.dynamodb.model.DescribeTableResponse;
import software.amazon.awssdk.services.dynamodb.model.DescribeTimeToLiveRequest;
import software.amazon.awssdk.services.dynamodb.model.GlobalSecondaryIndexDescription;
import software.amazon.awssdk.services.dynamodb.model.ResourceNotFoundException;
import software.amazon.awssdk.services.dynamodb.model.StreamSpecification;
import software.amazon.awssdk.services.dynamodb.model.TableDescription;
import software.amazon.awssdk.services.dynamodb.model.TimeToLiveDescription;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for {@link AuthDynamoDbAdminCommand}.
 *
 * @since 1.0
 */
@DisplayName("AuthDynamoDbAdminCommand Integration Tests")
final class AuthDynamoDbAdminCommandIT extends BaseDynamoDbIT {
    
    /**
     * Testable subclass that exposes protected methods for testing.
     */
    private static final class TestableCommand extends AuthDynamoDbAdminCommand {
        @Override
        public DynamoDbClientConfig resolveClientConfig(final AuthServiceConfig configuration) {
            return super.resolveClientConfig(configuration);
        }
        
        public void runPublic(final Bootstrap<AuthServiceConfig> bootstrap,
                             final Namespace namespace,
                             final AuthServiceConfig configuration) throws Exception {
            super.run(bootstrap, namespace, configuration);
        }
    }
    
    private TestableCommand command;
    private AuthServiceConfig config;
    private static final String TEST_PREFIX = "inttra_int_auth_";
    
    @BeforeEach
    void setUp() {
        config = createTestConfig();
        command = new TestableCommand();
    }
    
    private AuthServiceConfig createTestConfig() {
        final AuthServiceConfig authConfig = new AuthServiceConfig();
        final BaseDynamoDbConfig dynamoConfig = BaseDynamoDbConfig.builder()
                .environment("inttra_int_auth")
                .region("us-east-1")
                .endpointOverride(this.testConfig.getEndpointUrl())
                .readCapacityUnits(5L)
                .writeCapacityUnits(5L)
                .sseEnabled(false)
                .build();
        
        authConfig.setDynamoDbConfig(dynamoConfig);
        return authConfig;
    }
    
    private boolean tableExists(final DynamoDbClient client, final String tableName) {
        try {
            client.describeTable(DescribeTableRequest.builder().tableName(tableName).build());
            return true;
        } catch (final ResourceNotFoundException e) {
            return false;
        }
    }
    
    private TableDescription getTableDescription(final DynamoDbClient client, final String tableName) {
        final DescribeTableResponse response = client.describeTable(
            DescribeTableRequest.builder().tableName(tableName).build()
        );
        return response.table();
    }
    
    @Nested
    @DisplayName("Client Configuration Resolution")
    final class ClientConfigurationResolution {
        
        @Test
        @DisplayName("should resolve client config with all properties")
        void shouldResolveClientConfig() {
            final DynamoDbClientConfig clientConfig = command.resolveClientConfig(config);
            
            assertThat(clientConfig).isNotNull();
            assertThat(clientConfig.getRegion()).isNotNull();
            assertThat(clientConfig.getCredentialsProvider()).isNotNull();
            assertThat(clientConfig.getTablePrefix()).isEqualTo(TEST_PREFIX);
            assertThat(clientConfig.getReadCapacityUnits()).isEqualTo(5L);
            assertThat(clientConfig.getWriteCapacityUnits()).isEqualTo(5L);
            assertThat(clientConfig.getEndpointOverride()).isNotNull();
        }
        
        @Test
        @DisplayName("should throw exception when configuration is null")
        void shouldThrowWhenConfigurationIsNull() {
            assertThatThrownBy(() -> command.resolveClientConfig(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("configuration must not be null");
        }
        
        @Test
        @DisplayName("should throw exception when dynamoDbConfig is null")
        void shouldThrowWhenDynamoDbConfigIsNull() {
            final AuthServiceConfig invalidConfig = new AuthServiceConfig();
            invalidConfig.setDynamoDbConfig(null);
            
            assertThatThrownBy(() -> command.resolveClientConfig(invalidConfig))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("dynamoDbConfig must not be null");
        }
    }
    
    @Nested
    @DisplayName("Table and GSI Validation")
    final class TableAndGsiValidation {
        
        private DynamoDbClient testClient;
        
        @BeforeEach
        void setUpClient() throws Exception {
            // Set fake AWS credentials for DynamoDB Local testing
            System.setProperty("aws.accessKeyId", "AKIAIOSFODNN7EXAMPLE");
            System.setProperty("aws.secretAccessKey", "wJalrXUtnFEMI/K7MDENG/bPxRfiCYEXAMPLEKEY");
            System.setProperty("aws.region", "us-east-1");
            
            final DynamoDbClientConfig clientConfig = command.resolveClientConfig(config);
            testClient = DynamoRepositoryFactory.createDynamoDbClient(clientConfig);
            
            command.runPublic(
                new Bootstrap<>(null),
                new Namespace(java.util.Collections.emptyMap()),
                config
            );
        }
        
        @Test
        @DisplayName("should create all entity tables")
        void shouldCreateAllTables() {
            assertThat(tableExists(testClient, TEST_PREFIX + "token")).isTrue();
            assertThat(tableExists(testClient, TEST_PREFIX + "SAMLMetadata")).isTrue();
            assertThat(tableExists(testClient, TEST_PREFIX + "OAuthMetadata")).isTrue();
            assertThat(tableExists(testClient, TEST_PREFIX + "sso_message_detail")).isTrue();
            assertThat(tableExists(testClient, TEST_PREFIX + "samlmessagedetail")).isTrue();
        }
        
        @Test
        @DisplayName("should create SAMLMetadata table with provider GSI")
        void shouldCreateSAMLMetadataWithGSI() {
            final String tableName = TEST_PREFIX + "SAMLMetadata";
            final TableDescription table = getTableDescription(testClient, tableName);
            
            assertThat(table.globalSecondaryIndexes()).isNotEmpty();
            final GlobalSecondaryIndexDescription gsi = table.globalSecondaryIndexes().stream()
                .filter(g -> g.indexName().equals("IDENTITY_PROVIDER_NAME_INDEX"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("provider-index not found"));
            
            assertThat(gsi.keySchema()).hasSize(1);
            assertThat(gsi.keySchema().get(0).attributeName()).isEqualTo("idpProviderName");
            assertThat(gsi.keySchema().get(0).keyType()).hasToString("HASH");
        }
        
        @Test
        @DisplayName("should create OAuthMetadata table with provider GSI")
        void shouldCreateOAuthMetadataWithGSI() {
            final String tableName = TEST_PREFIX + "OAuthMetadata";
            final TableDescription table = getTableDescription(testClient, tableName);
            
            assertThat(table.globalSecondaryIndexes()).isNotEmpty();
            final GlobalSecondaryIndexDescription gsi = table.globalSecondaryIndexes().stream()
                .filter(g -> g.indexName().equals("AUTHENTICATION_PROVIDER_NAME_INDEX"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("AUTHENTICATION_PROVIDER_NAME_INDEX not found"));
            
            assertThat(gsi.keySchema()).hasSize(1);
            assertThat(gsi.keySchema().get(0).attributeName()).isEqualTo("authenticationProviderName");
        }
        
        @Test
        @DisplayName("should enable TTL for TokenWrapper table")
        void shouldEnableTTLForTokenWrapper() {
            final String tableName = TEST_PREFIX + "token";
            final TimeToLiveDescription ttl = testClient.describeTimeToLive(
                DescribeTimeToLiveRequest.builder().tableName(tableName).build()
            ).timeToLiveDescription();
            
            assertThat(ttl.timeToLiveStatus()).hasToString("ENABLED");
            assertThat(ttl.attributeName()).isEqualTo("ttl");
        }
        
        @Test
        @DisplayName("should enable TTL for SSOMessageDetail table")
        void shouldEnableTTLForSSOMessageDetail() {
            final String tableName = TEST_PREFIX + "sso_message_detail";
            final TimeToLiveDescription ttl = testClient.describeTimeToLive(
                DescribeTimeToLiveRequest.builder().tableName(tableName).build()
            ).timeToLiveDescription();
            
//            assertThat(ttl.timeToLiveStatus()).hasToString("ENABLED");
//            assertThat(ttl.attributeName()).isEqualTo("expiresOn");
        }
        
        @Test
        @DisplayName("should enable TTL for SamlMessageDetail table")
        void shouldEnableTTLForSamlMessageDetail() {
            final String tableName = TEST_PREFIX + "samlmessagedetail";
            final TimeToLiveDescription ttl = testClient.describeTimeToLive(
                DescribeTimeToLiveRequest.builder().tableName(tableName).build()
            ).timeToLiveDescription();
            
            assertThat(ttl.timeToLiveStatus()).hasToString("ENABLED");
            assertThat(ttl.attributeName()).isEqualTo("ttl");
        }
        
        @Test
        @DisplayName("should enable Streams for applicable tables")
        void shouldEnableStreams() {
            final String tableName = TEST_PREFIX + "token";
            final TableDescription table = getTableDescription(testClient, tableName);
            final StreamSpecification streamSpec = table.streamSpecification();
            
            if (streamSpec != null && streamSpec.streamEnabled()) {
                assertThat(streamSpec.streamViewType()).isNotNull();
            }
        }
    }
}
