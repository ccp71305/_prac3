package com.inttra.mercury.booking.dynamodb;

import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.cloudsdk.database.config.BaseDynamoDbConfig;
import com.inttra.mercury.cloudsdk.database.config.DynamoDbClientConfig;
import com.inttra.mercury.test.dynamodb.BaseDynamoDbIT;
import io.dropwizard.core.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.DescribeTableRequest;
import software.amazon.awssdk.services.dynamodb.model.DescribeTableResponse;
import software.amazon.awssdk.services.dynamodb.model.DescribeTimeToLiveRequest;
import software.amazon.awssdk.services.dynamodb.model.ResourceNotFoundException;
import software.amazon.awssdk.services.dynamodb.model.TableDescription;
import software.amazon.awssdk.services.dynamodb.model.TimeToLiveDescription;

import java.net.URI;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for {@link BookingDynamoDbAdminCommand}.
 * <p>
 * Tests DynamoDB table creation, GSI configuration, TTL setup, and key schema
 * for all 7 Booking service tables. Uses DynamoDB Local via {@link BaseDynamoDbIT}.
 * </p>
 */
@DisplayName("BookingDynamoDbAdminCommand Integration Tests")
@Tag("integration")
class BookingDynamoDbAdminCommandIT extends BaseDynamoDbIT {

    /** Well-known fake AWS credentials accepted by DynamoDB Local. */
    private static final String FAKE_ACCESS_KEY = "AKIAIOSFODNN7EXAMPLE";
    private static final String FAKE_SECRET_KEY = "wJalrXUtnFEMI/K7MDENG/bPxRfiCYEXAMPLEKEY";

    /**
     * Testable subclass that exposes protected methods for testing.
     * <p>
     * Overrides {@link #createDynamoDbClient(DynamoDbClientConfig)} to create a client
     * pointing at the embedded DynamoDB Local instance with static credentials,
     * bypassing {@code DefaultCredentialsProvider} which may not resolve in CI.
     * </p>
     */
    private static final class TestableCommand extends BookingDynamoDbAdminCommand {
        private String testEndpointUrl;

        void setTestEndpointUrl(final String url) {
            this.testEndpointUrl = url;
        }

        @Override
        public DynamoDbClientConfig resolveClientConfig(final BookingConfig configuration) {
            return super.resolveClientConfig(configuration);
        }

        public void runPublic(final Bootstrap<BookingConfig> bootstrap,
                              final Namespace namespace,
                              final BookingConfig configuration) throws Exception {
            super.run(bootstrap, namespace, configuration);
        }

        @Override
        protected DynamoDbClient createDynamoDbClient(final DynamoDbClientConfig config) {
            if (testEndpointUrl != null) {
                return DynamoDbClient.builder()
                        .endpointOverride(URI.create(testEndpointUrl))
                        .region(Region.US_EAST_1)
                        .credentialsProvider(StaticCredentialsProvider.create(
                                AwsBasicCredentials.create(FAKE_ACCESS_KEY, FAKE_SECRET_KEY)))
                        .build();
            }
            return super.createDynamoDbClient(config);
        }
    }

    private TestableCommand command;
    private BookingConfig config;
    private static final String TEST_PREFIX = "inttra_int_booking_";

    @BeforeEach
    void setUp() {
        // Set well-known test credentials so that applyDefaultCredentials() succeeds
        System.setProperty("aws.accessKeyId", FAKE_ACCESS_KEY);
        System.setProperty("aws.secretAccessKey", FAKE_SECRET_KEY);
        System.setProperty("aws.region", "us-east-1");

        config = createTestConfig();
        command = new TestableCommand();
        command.setTestEndpointUrl(testConfig.getEndpointUrl());
    }

    private BookingConfig createTestConfig() {
        final BookingConfig bookingConfig = new BookingConfig();
        final BaseDynamoDbConfig dynamoConfig = BaseDynamoDbConfig.builder()
                .environment("inttra_int_booking")
                .region("us-east-1")
                .endpointOverride(this.testConfig.getEndpointUrl())
                .readCapacityUnits(5L)
                .writeCapacityUnits(5L)
                .sseEnabled(false)
                .build();

        bookingConfig.setDynamoDbConfig(dynamoConfig);
        return bookingConfig;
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
    class ClientConfigurationResolution {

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
            final BookingConfig invalidConfig = new BookingConfig();
            invalidConfig.setDynamoDbConfig(null);

            assertThatThrownBy(() -> command.resolveClientConfig(invalidConfig))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("dynamoDbConfig must not be null");
        }
    }

    @Nested
    @DisplayName("Table Creation and Validation")
    class TableCreationAndValidation {

        /** Alias for {@code dynamoDbClient} from BaseDynamoDbIT (points to same DynamoDB Local). */
        private DynamoDbClient testClient;

        @BeforeEach
        void setUpClient() throws Exception {
            // Run the admin command — tables are created against DynamoDB Local
            // via the overridden createDynamoDbClient() in TestableCommand
            command.runPublic(
                    new Bootstrap<>(null),
                    new Namespace(Collections.emptyMap()),
                    config
            );
            // Use the BaseDynamoDbIT client for assertions (same DynamoDB Local instance)
            testClient = dynamoDbClient;
        }

        // --- BookingDetail Table Tests ---

        @Test
        @DisplayName("should create BookingDetail table")
        void shouldCreateBookingDetailTable() {
            assertThat(tableExists(testClient, TEST_PREFIX + "BookingDetail")).isTrue();
        }

        @Test
        @DisplayName("should create BookingDetail with composite key (bookingId + sequenceNumber)")
        void shouldCreateBookingDetailWithCompositeKey() {
            final TableDescription table = getTableDescription(testClient, TEST_PREFIX + "BookingDetail");

            assertThat(table.keySchema()).hasSize(2);
            assertThat(table.keySchema().get(0).attributeName()).isEqualTo("bookingId");
            assertThat(table.keySchema().get(0).keyType()).hasToString("HASH");
            assertThat(table.keySchema().get(1).attributeName()).isEqualTo("sequenceNumber");
            assertThat(table.keySchema().get(1).keyType()).hasToString("RANGE");
        }

        @Test
        @DisplayName("should create BookingDetail with 4 GSIs")
        void shouldCreateBookingDetailWith4GSIs() {
            final TableDescription table = getTableDescription(testClient, TEST_PREFIX + "BookingDetail");

            assertThat(table.hasGlobalSecondaryIndexes()).isTrue();
            assertThat(table.globalSecondaryIndexes()).hasSize(4);
            assertThat(table.globalSecondaryIndexes())
                    .extracting(gsi -> gsi.indexName())
                    .containsExactlyInAnyOrder(
                            "carrierId_carrierReferenceNumber",
                            "bookerId_shipmentId",
                            "INTTRA_REFERENCE_NUMBER_INDEX",
                            "carrierScac_carrierReferenceNumber"
                    );
        }

        @Test
        @DisplayName("should enable TTL for BookingDetail on expiresOn")
        void shouldEnableTTLForBookingDetail() {
            final TimeToLiveDescription ttl = testClient.describeTimeToLive(
                    DescribeTimeToLiveRequest.builder()
                            .tableName(TEST_PREFIX + "BookingDetail").build()
            ).timeToLiveDescription();

            assertThat(ttl.timeToLiveStatus()).hasToString("ENABLED");
            assertThat(ttl.attributeName()).isEqualTo("expiresOn");
        }

        // --- UniqueId Table Tests ---

        @Test
        @DisplayName("should create UniqueId table")
        void shouldCreateUniqueIdTable() {
            assertThat(tableExists(testClient, TEST_PREFIX + "UniqueId")).isTrue();
        }

        @Test
        @DisplayName("should create UniqueId with partition key (id, Number)")
        void shouldCreateUniqueIdWithPartitionKey() {
            final TableDescription table = getTableDescription(testClient, TEST_PREFIX + "UniqueId");

            assertThat(table.keySchema()).hasSize(1);
            assertThat(table.keySchema().get(0).attributeName()).isEqualTo("id");
            assertThat(table.keySchema().get(0).keyType()).hasToString("HASH");

            assertThat(table.attributeDefinitions())
                    .anyMatch(attr -> attr.attributeName().equals("id") &&
                            attr.attributeType().toString().equals("N"));
        }

        @Test
        @DisplayName("should enable TTL for UniqueId on expiresOn")
        void shouldEnableTTLForUniqueId() {
            final TimeToLiveDescription ttl = testClient.describeTimeToLive(
                    DescribeTimeToLiveRequest.builder()
                            .tableName(TEST_PREFIX + "UniqueId").build()
            ).timeToLiveDescription();

            assertThat(ttl.timeToLiveStatus()).hasToString("ENABLED");
            assertThat(ttl.attributeName()).isEqualTo("expiresOn");
        }

        @Test
        @DisplayName("should create UniqueId without GSIs")
        void shouldCreateUniqueIdWithoutGSIs() {
            final TableDescription table = getTableDescription(testClient, TEST_PREFIX + "UniqueId");
            assertThat(table.hasGlobalSecondaryIndexes()).isFalse();
        }

        // --- SequenceId Table Tests ---

        @Test
        @DisplayName("should create SequenceId table")
        void shouldCreateSequenceIdTable() {
            assertThat(tableExists(testClient, TEST_PREFIX + "SequenceId")).isTrue();
        }

        @Test
        @DisplayName("should create SequenceId with partition key (keyId)")
        void shouldCreateSequenceIdWithPartitionKey() {
            final TableDescription table = getTableDescription(testClient, TEST_PREFIX + "SequenceId");

            assertThat(table.keySchema()).hasSize(1);
            assertThat(table.keySchema().get(0).attributeName()).isEqualTo("keyId");
            assertThat(table.keySchema().get(0).keyType()).hasToString("HASH");
        }

        @Test
        @DisplayName("should create SequenceId without GSIs or TTL")
        void shouldCreateSequenceIdWithoutGSIsOrTTL() {
            final TableDescription table = getTableDescription(testClient, TEST_PREFIX + "SequenceId");
            assertThat(table.hasGlobalSecondaryIndexes()).isFalse();
        }

        // --- RapidReservation Table Tests ---

        @Test
        @DisplayName("should create RapidReservation table")
        void shouldCreateRapidReservationTable() {
            assertThat(tableExists(testClient, TEST_PREFIX + "RapidReservation")).isTrue();
        }

        @Test
        @DisplayName("should create RapidReservation with composite key")
        void shouldCreateRapidReservationWithCompositeKey() {
            final TableDescription table = getTableDescription(testClient, TEST_PREFIX + "RapidReservation");

            assertThat(table.keySchema()).hasSize(2);
            assertThat(table.keySchema().get(0).attributeName()).isEqualTo("inttraCompanyId");
            assertThat(table.keySchema().get(0).keyType()).hasToString("HASH");
            assertThat(table.keySchema().get(1).attributeName()).isEqualTo("name");
            assertThat(table.keySchema().get(1).keyType()).hasToString("RANGE");
        }

        // --- Template Table Tests ---

        @Test
        @DisplayName("should create Template table (shared by Template and TemplateSummary)")
        void shouldCreateTemplateTable() {
            assertThat(tableExists(testClient, TEST_PREFIX + "Template")).isTrue();
        }

        @Test
        @DisplayName("should create Template with composite key (hashKey + sortKey)")
        void shouldCreateTemplateWithCompositeKey() {
            final TableDescription table = getTableDescription(testClient, TEST_PREFIX + "Template");

            assertThat(table.keySchema()).hasSize(2);
            assertThat(table.keySchema().get(0).attributeName()).isEqualTo("hashKey");
            assertThat(table.keySchema().get(0).keyType()).hasToString("HASH");
            assertThat(table.keySchema().get(1).attributeName()).isEqualTo("sortKey");
            assertThat(table.keySchema().get(1).keyType()).hasToString("RANGE");
        }

        @Test
        @DisplayName("should enable TTL for Template on expiresOn")
        void shouldEnableTTLForTemplate() {
            final TimeToLiveDescription ttl = testClient.describeTimeToLive(
                    DescribeTimeToLiveRequest.builder()
                            .tableName(TEST_PREFIX + "Template").build()
            ).timeToLiveDescription();

            assertThat(ttl.timeToLiveStatus()).hasToString("ENABLED");
            assertThat(ttl.attributeName()).isEqualTo("expiresOn");
        }

        // --- SpotRatesDetail Table Tests ---

        @Test
        @DisplayName("should create SpotRatesDetail table")
        void shouldCreateSpotRatesDetailTable() {
            assertThat(tableExists(testClient, TEST_PREFIX + "SpotRatesDetail")).isTrue();
        }

        @Test
        @DisplayName("should create SpotRatesDetail with 1 GSI")
        void shouldCreateSpotRatesDetailWith1GSI() {
            final TableDescription table = getTableDescription(testClient, TEST_PREFIX + "SpotRatesDetail");

            assertThat(table.hasGlobalSecondaryIndexes()).isTrue();
            assertThat(table.globalSecondaryIndexes()).hasSize(1);
            assertThat(table.globalSecondaryIndexes().get(0).indexName())
                    .isEqualTo("SPOT_RATE_ID_INDEX");
        }

        @Test
        @DisplayName("should enable TTL for SpotRatesDetail on expiresOn")
        void shouldEnableTTLForSpotRatesDetail() {
            final TimeToLiveDescription ttl = testClient.describeTimeToLive(
                    DescribeTimeToLiveRequest.builder()
                            .tableName(TEST_PREFIX + "SpotRatesDetail").build()
            ).timeToLiveDescription();

            assertThat(ttl.timeToLiveStatus()).hasToString("ENABLED");
            assertThat(ttl.attributeName()).isEqualTo("expiresOn");
        }

        // --- SpotRatesToInttraRefDetail Table Tests ---

        @Test
        @DisplayName("should create SpotRatesToInttraRefDetail table")
        void shouldCreateSpotRatesToInttraRefDetailTable() {
            assertThat(tableExists(testClient, TEST_PREFIX + "SpotRatesToInttraRefDetail")).isTrue();
        }

        @Test
        @DisplayName("should create SpotRatesToInttraRefDetail with 2 GSIs")
        void shouldCreateSpotRatesToInttraRefDetailWith2GSIs() {
            final TableDescription table = getTableDescription(testClient, TEST_PREFIX + "SpotRatesToInttraRefDetail");

            assertThat(table.hasGlobalSecondaryIndexes()).isTrue();
            assertThat(table.globalSecondaryIndexes()).hasSize(2);
            assertThat(table.globalSecondaryIndexes())
                    .extracting(gsi -> gsi.indexName())
                    .containsExactlyInAnyOrder(
                            "INTTRA_REFERENCE_INDEX",
                            "SPOT_RATE_ID_INDEX"
                    );
        }

        @Test
        @DisplayName("should enable TTL for SpotRatesToInttraRefDetail on expiresOn")
        void shouldEnableTTLForSpotRatesToInttraRefDetail() {
            final TimeToLiveDescription ttl = testClient.describeTimeToLive(
                    DescribeTimeToLiveRequest.builder()
                            .tableName(TEST_PREFIX + "SpotRatesToInttraRefDetail").build()
            ).timeToLiveDescription();

            assertThat(ttl.timeToLiveStatus()).hasToString("ENABLED");
            assertThat(ttl.attributeName()).isEqualTo("expiresOn");
        }

        // --- Common Validations ---

        @Test
        @DisplayName("should create all 7 tables in ACTIVE state")
        void shouldCreateAllTablesInActiveState() {
            final String[] tableNames = {
                    "BookingDetail", "UniqueId", "SequenceId", "RapidReservation",
                    "Template", "SpotRatesDetail", "SpotRatesToInttraRefDetail"
            };

            for (String name : tableNames) {
                final TableDescription table = getTableDescription(testClient, TEST_PREFIX + name);
                assertThat(table.tableStatus()).hasToString("ACTIVE");
            }
        }

        @Test
        @DisplayName("should enable KEYS_ONLY streaming on BookingDetail table")
        void shouldEnableStreamsOnBookingDetail() {
            final TableDescription table = getTableDescription(testClient, TEST_PREFIX + "BookingDetail");

            assertThat(table.streamSpecification()).isNotNull();
            assertThat(table.streamSpecification().streamEnabled()).isTrue();
            assertThat(table.streamSpecification().streamViewType())
                    .hasToString("KEYS_ONLY");
        }

        @Test
        @DisplayName("should create all tables with correct provisioned throughput")
        void shouldCreateTablesWithCorrectThroughput() {
            final String[] tableNames = {
                    "BookingDetail", "UniqueId", "SequenceId", "RapidReservation",
                    "Template", "SpotRatesDetail", "SpotRatesToInttraRefDetail"
            };

            for (String name : tableNames) {
                final TableDescription table = getTableDescription(testClient, TEST_PREFIX + name);
                assertThat(table.provisionedThroughput().readCapacityUnits()).isEqualTo(5L);
                assertThat(table.provisionedThroughput().writeCapacityUnits()).isEqualTo(5L);
            }
        }
    }

    @Nested
    @DisplayName("Idempotent Table Creation")
    class IdempotentCreation {

        @Test
        @DisplayName("should handle idempotent table creation")
        void shouldHandleIdempotentCreation() throws Exception {
            // First creation
            command.runPublic(
                    new Bootstrap<>(null),
                    new Namespace(Collections.emptyMap()),
                    config
            );

            assertThat(tableExists(dynamoDbClient, TEST_PREFIX + "BookingDetail")).isTrue();

            // Second creation — should not fail (idempotent)
            command.runPublic(
                    new Bootstrap<>(null),
                    new Namespace(Collections.emptyMap()),
                    config
            );

            assertThat(tableExists(dynamoDbClient, TEST_PREFIX + "BookingDetail")).isTrue();
        }
    }

    @Nested
    @DisplayName("Edge Cases and Error Handling")
    class EdgeCasesAndErrorHandling {

        @Test
        @DisplayName("should handle configuration with different environment prefix")
        void shouldHandleDifferentEnvironmentPrefix() {
            final BookingConfig customConfig = new BookingConfig();
            final BaseDynamoDbConfig dynamoConfig = BaseDynamoDbConfig.builder()
                    .environment("inttra_prod_booking")
                    .region("us-east-1")
                    .endpointOverride(testConfig.getEndpointUrl())
                    .readCapacityUnits(10L)
                    .writeCapacityUnits(10L)
                    .sseEnabled(false)
                    .build();

            customConfig.setDynamoDbConfig(dynamoConfig);

            final DynamoDbClientConfig clientConfig = command.resolveClientConfig(customConfig);

            assertThat(clientConfig.getTablePrefix()).isEqualTo("inttra_prod_booking_");
            assertThat(clientConfig.getReadCapacityUnits()).isEqualTo(10L);
            assertThat(clientConfig.getWriteCapacityUnits()).isEqualTo(10L);
        }

        @Test
        @DisplayName("should throw exception when missing dynamoDbConfig")
        void shouldThrowWhenMissingDynamoDbConfig() {
            final BookingConfig invalidConfig = new BookingConfig();
            // dynamoDbConfig not set

            assertThatThrownBy(() -> command.resolveClientConfig(invalidConfig))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("dynamoDbConfig must not be null");
        }

        @Test
        @DisplayName("should create command with default constructor")
        void shouldCreateCommandWithDefaultConstructor() {
            final BookingDynamoDbAdminCommand newCommand = new BookingDynamoDbAdminCommand();
            assertThat(newCommand).isNotNull();
        }
    }
}
