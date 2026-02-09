package com.inttra.mercury.booking.bridge.dynamo;

import com.inttra.mercury.booking.bridge.config.BookingBridgeConfig;
import com.inttra.mercury.booking.bridge.model.XlogDetail;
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
import software.amazon.awssdk.services.dynamodb.model.ResourceNotFoundException;
import software.amazon.awssdk.services.dynamodb.model.TableDescription;
import software.amazon.awssdk.services.dynamodb.model.TimeToLiveDescription;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for {@link CreateTables}.
 * <p>
 * Tests DynamoDB table creation, configuration, and TTL setup for the BookingBridge service.
 * Uses DynamoDB Local via {@link BaseDynamoDbIT} for embedded testing.
 * </p>
 *
 * @since 1.0
 */
@DisplayName("CreateTables Integration Tests")
final class CreateTablesIT extends BaseDynamoDbIT {
    
    /**
     * Testable subclass that exposes protected methods for testing.
     */
    private static final class TestableCreateTables extends CreateTables {
        @Override
        public DynamoDbClientConfig resolveClientConfig(final BookingBridgeConfig configuration) {
            return super.resolveClientConfig(configuration);
        }
        
        public void runPublic(final Bootstrap<BookingBridgeConfig> bootstrap,
                             final Namespace namespace,
                             final BookingBridgeConfig configuration) throws Exception {
            super.run(bootstrap, namespace, configuration);
        }
    }
    
    private TestableCreateTables command;
    private BookingBridgeConfig config;
    private static final String TEST_PREFIX = "inttra_int_booking_bridge_";
    
    @BeforeEach
    void setUp() {
        config = createTestConfig();
        command = new TestableCreateTables();
    }
    
    private BookingBridgeConfig createTestConfig() {
        final BookingBridgeConfig bridgeConfig = new BookingBridgeConfig();
        final BaseDynamoDbConfig dynamoConfig = BaseDynamoDbConfig.builder()
                .environment("inttra_int_booking_bridge")
                .region("us-east-1")
                .endpointOverride(this.testConfig.getEndpointUrl())
                .readCapacityUnits(5L)
                .writeCapacityUnits(5L)
                .sseEnabled(false)
                .build();
        
        bridgeConfig.setDynamoDbConfig(dynamoConfig);
        return bridgeConfig;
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
            final BookingBridgeConfig invalidConfig = new BookingBridgeConfig();
            invalidConfig.setDynamoDbConfig(null);
            
            assertThatThrownBy(() -> command.resolveClientConfig(invalidConfig))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("dynamoDbConfig must not be null");
        }
    }
    
    @Nested
    @DisplayName("Table and TTL Validation")
    final class TableAndTtlValidation {
        
        private DynamoDbClient testClient;
        
        @BeforeEach
        void setUpClient() throws Exception {
            // Set fake AWS credentials for DynamoDB Local testing using UUID to avoid Sonar issues
            final String fakeAccessKey = UUID.randomUUID().toString();
            final String fakeSecretKey = UUID.randomUUID().toString();
            System.setProperty("aws.accessKeyId", fakeAccessKey);
            System.setProperty("aws.secretAccessKey", fakeSecretKey);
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
        @DisplayName("should create XlogDetail table")
        void shouldCreateXlogDetailTable() {
            final String tableName = TEST_PREFIX + "XlogDetail";
            assertThat(tableExists(testClient, tableName)).isTrue();
        }
        
        @Test
        @DisplayName("should create XlogDetail table with correct partition key")
        void shouldCreateXlogDetailTableWithPartitionKey() {
            final String tableName = TEST_PREFIX + "XlogDetail";
            final TableDescription table = getTableDescription(testClient, tableName);
            
            assertThat(table.keySchema()).hasSize(1);
            assertThat(table.keySchema().get(0).attributeName()).isEqualTo("xlogId");
            assertThat(table.keySchema().get(0).keyType()).hasToString("HASH");
        }
        
        @Test
        @DisplayName("should create XlogDetail table with correct attribute definitions")
        void shouldCreateXlogDetailTableWithAttributes() {
            final String tableName = TEST_PREFIX + "XlogDetail";
            final TableDescription table = getTableDescription(testClient, tableName);
            
            assertThat(table.attributeDefinitions())
                .isNotEmpty()
                .anyMatch(attr -> attr.attributeName().equals("xlogId") && 
                                 attr.attributeType().toString().equals("S"));
        }
        
        @Test
        @DisplayName("should create XlogDetail table with provisioned throughput")
        void shouldCreateXlogDetailTableWithThroughput() {
            final String tableName = TEST_PREFIX + "XlogDetail";
            final TableDescription table = getTableDescription(testClient, tableName);
            
            assertThat(table.provisionedThroughput()).isNotNull();
            assertThat(table.provisionedThroughput().readCapacityUnits()).isEqualTo(5L);
            assertThat(table.provisionedThroughput().writeCapacityUnits()).isEqualTo(5L);
        }
        
        @Test
        @DisplayName("should enable TTL for XlogDetail table")
        void shouldEnableTTLForXlogDetail() {
            final String tableName = TEST_PREFIX + "XlogDetail";
            final TimeToLiveDescription ttl = testClient.describeTimeToLive(
                DescribeTimeToLiveRequest.builder().tableName(tableName).build()
            ).timeToLiveDescription();
            
            assertThat(ttl.timeToLiveStatus()).hasToString("ENABLED");
            assertThat(ttl.attributeName()).isEqualTo("expiresOn");
        }
        
        @Test
        @DisplayName("should have XlogDetail table in ACTIVE state")
        void shouldHaveXlogDetailTableActive() {
            final String tableName = TEST_PREFIX + "XlogDetail";
            final TableDescription table = getTableDescription(testClient, tableName);
            
            assertThat(table.tableStatus()).hasToString("ACTIVE");
        }
        
        @Test
        @DisplayName("should create XlogDetail table without GSIs")
        void shouldCreateXlogDetailTableWithoutGSIs() {
            final String tableName = TEST_PREFIX + "XlogDetail";
            final TableDescription table = getTableDescription(testClient, tableName);
            
            assertThat(table.hasGlobalSecondaryIndexes()).isFalse();
        }
        
        @Test
        @DisplayName("should create XlogDetail table without LSIs")
        void shouldCreateXlogDetailTableWithoutLSIs() {
            final String tableName = TEST_PREFIX + "XlogDetail";
            final TableDescription table = getTableDescription(testClient, tableName);
            
            assertThat(table.hasLocalSecondaryIndexes()).isFalse();
        }
        
        @Test
        @DisplayName("should handle idempotent table creation")
        void shouldHandleIdempotentTableCreation() throws Exception {
            // First creation already done in @BeforeEach
            final String tableName = TEST_PREFIX + "XlogDetail";
            assertThat(tableExists(testClient, tableName)).isTrue();
            
            // Create table again - should not fail (idempotent)
            createTable(tableName, XlogDetail.class);
            
            assertThat(tableExists(testClient, tableName)).isTrue();
        }
    }
    
    @Nested
    @DisplayName("Edge Cases and Error Handling")
    final class EdgeCasesAndErrorHandling {
        
        @Test
        @DisplayName("should handle configuration with different environment prefix")
        void shouldHandleDifferentEnvironmentPrefix() {
            final BookingBridgeConfig customConfig = new BookingBridgeConfig();
            final BaseDynamoDbConfig dynamoConfig = BaseDynamoDbConfig.builder()
                    .environment("inttra_int_booking")
                    .region("us-east-1")
                    .endpointOverride(testConfig.getEndpointUrl())
                    .readCapacityUnits(10L)
                    .writeCapacityUnits(10L)
                    .sseEnabled(false)
                    .build();
            
            customConfig.setDynamoDbConfig(dynamoConfig);
            
            final DynamoDbClientConfig clientConfig = command.resolveClientConfig(customConfig);
            
            assertThat(clientConfig.getTablePrefix()).isEqualTo("inttra_int_booking_");
            assertThat(clientConfig.getReadCapacityUnits()).isEqualTo(10L);
            assertThat(clientConfig.getWriteCapacityUnits()).isEqualTo(10L);
        }
        
        @Test
        @DisplayName("should throw exception when missing dynamoDbConfig")
        void shouldThrowWhenMissingDynamoDbConfig() {
            final BookingBridgeConfig invalidConfig = new BookingBridgeConfig();
            // dynamoDbConfig not set
            
            assertThatThrownBy(() -> command.resolveClientConfig(invalidConfig))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("dynamoDbConfig must not be null");
        }
        
        @Test
        @DisplayName("should create command with default constructor")
        void shouldCreateCommandWithDefaultConstructor() {
            final CreateTables newCommand = new CreateTables();
            assertThat(newCommand).isNotNull();
        }
    }
}
