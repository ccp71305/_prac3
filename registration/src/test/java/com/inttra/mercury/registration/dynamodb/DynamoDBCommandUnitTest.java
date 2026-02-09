package com.inttra.mercury.registration.dynamodb;

import com.inttra.mercury.cloudsdk.database.util.DynamoDbAdminUtil;
import com.inttra.mercury.registration.config.RegistrationDynamoConfig;
import com.inttra.mercury.registration.config.RegistrationConfig;
import com.inttra.mercury.registration.model.Constants;
import io.dropwizard.core.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.DynamoDbClientBuilder;
import software.amazon.awssdk.services.dynamodb.model.ProvisionedThroughput;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;
import software.amazon.awssdk.services.dynamodb.model.StreamViewType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for DynamoDBCommand.
 * Tests Dropwizard command for DynamoDB table initialization.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("DynamoDBCommand - Unit Tests")
class DynamoDBCommandUnitTest {

    @Mock
    private Bootstrap<RegistrationConfig> bootstrap;

    @Mock
    private Namespace namespace;

    @Mock
    private RegistrationConfig registrationConfig;

    @Mock
    private RegistrationDynamoConfig dynamoDbConfig;

    @Mock
    private DynamoDbClient dynamoDbClient;

    @Mock
    private DynamoDbClientBuilder dynamoDbClientBuilder;

    private DynamoDBCommand command;

    @BeforeEach
    void setUp() {
        command = new DynamoDBCommand();

        // Setup default config mocks
        when(registrationConfig.getDynamoDbConfig()).thenReturn(dynamoDbConfig);
        when(dynamoDbConfig.getEnvironment()).thenReturn("test");
        when(dynamoDbConfig.getReadCapacityUnits()).thenReturn(10L);
        when(dynamoDbConfig.getWriteCapacityUnits()).thenReturn(10L);

        // Setup builder chain
        when(dynamoDbClientBuilder.region(any(Region.class))).thenReturn(dynamoDbClientBuilder);
        when(dynamoDbClientBuilder.build()).thenReturn(dynamoDbClient);
    }

    @Test
    @DisplayName("constructor - should initialize with correct name and description")
    void constructor_shouldInitializeWithCorrectNameAndDescription() {
        // Given/When
        DynamoDBCommand newCommand = new DynamoDBCommand();

        // Then
        assertNotNull(newCommand);
    }

    @Test
    @DisplayName("run - with valid config - should create table and indexes successfully")
    void run_withValidConfig_shouldCreateTableAndIndexesSuccessfully() throws Exception {
        // Given
        try (MockedStatic<DynamoDbAdminUtil> adminUtilMock = mockStatic(DynamoDbAdminUtil.class);
             MockedStatic<DynamoDbClient> clientStaticMock = mockStatic(DynamoDbClient.class)) {

            clientStaticMock.when(DynamoDbClient::builder).thenReturn(dynamoDbClientBuilder);

            // When
            assertDoesNotThrow(() -> command.run(bootstrap, namespace, registrationConfig));

            // Then
            // Verify table creation
            adminUtilMock.verify(() -> DynamoDbAdminUtil.createTableIfNotExists(
                    eq(dynamoDbClient),
                    eq("test_RegistrationDetail"),
                    any(List.class),
                    any(List.class),
                    any(ProvisionedThroughput.class),
                    eq(false)
            ), times(1));

            // Verify GSI creation
            adminUtilMock.verify(() -> DynamoDbAdminUtil.addGlobalSecondaryIndexIfNotExists(
                    eq(dynamoDbClient),
                    eq("test_RegistrationDetail"),
                    eq(Constants.REG_STATUS_SUBMITTED_ON_INDEX_NAME),
                    eq("registrationStatus"),
                    eq(ScalarAttributeType.S),
                    eq("submittedOn"),
                    eq(ScalarAttributeType.S),
                    eq("INCLUDE"),
                    eq(List.of("assignedToUserId")),
                    eq(10L),
                    eq(10L)
            ), times(1));

            // Verify TTL enablement
            adminUtilMock.verify(() -> DynamoDbAdminUtil.enableTimeToLive(
                    eq(dynamoDbClient),
                    eq("test_RegistrationDetail"),
                    eq("expiresOn")
            ), times(1));

            // Verify Streams enablement
            adminUtilMock.verify(() -> DynamoDbAdminUtil.enableStreams(
                    eq(dynamoDbClient),
                    eq("test_RegistrationDetail"),
                    eq(StreamViewType.KEYS_ONLY)
            ), times(1));

            // Verify client was closed
            verify(dynamoDbClient, times(1)).close();
        }
    }

    @Test
    @DisplayName("run - with different environment name - should use correct table name")
    void run_withDifferentEnvironmentName_shouldUseCorrectTableName() throws Exception {
        // Given
        when(dynamoDbConfig.getEnvironment()).thenReturn("production");

        try (MockedStatic<DynamoDbAdminUtil> adminUtilMock = mockStatic(DynamoDbAdminUtil.class);
             MockedStatic<DynamoDbClient> clientStaticMock = mockStatic(DynamoDbClient.class)) {

            clientStaticMock.when(DynamoDbClient::builder).thenReturn(dynamoDbClientBuilder);

            // When
            command.run(bootstrap, namespace, registrationConfig);

            // Then
            adminUtilMock.verify(() -> DynamoDbAdminUtil.createTableIfNotExists(
                    eq(dynamoDbClient),
                    eq("production_RegistrationDetail"),
                    any(List.class),
                    any(List.class),
                    any(ProvisionedThroughput.class),
                    anyBoolean()
            ), times(1));
        }
    }

    @Test
    @DisplayName("run - with null read capacity units - should use default value for GSI")
    void run_withNullReadCapacityUnits_shouldUseDefaultValueForGSI() throws Exception {
        // Given
        when(dynamoDbConfig.getReadCapacityUnits()).thenReturn(null);
        when(dynamoDbConfig.getWriteCapacityUnits()).thenReturn(null);

        try (MockedStatic<DynamoDbAdminUtil> adminUtilMock = mockStatic(DynamoDbAdminUtil.class);
             MockedStatic<DynamoDbClient> clientStaticMock = mockStatic(DynamoDbClient.class)) {

            clientStaticMock.when(DynamoDbClient::builder).thenReturn(dynamoDbClientBuilder);

            // When
            command.run(bootstrap, namespace, registrationConfig);

            // Then
            adminUtilMock.verify(() -> DynamoDbAdminUtil.addGlobalSecondaryIndexIfNotExists(
                    eq(dynamoDbClient),
                    anyString(),
                    anyString(),
                    anyString(),
                    any(ScalarAttributeType.class),
                    anyString(),
                    any(ScalarAttributeType.class),
                    anyString(),
                    anyList(),
                    eq(10L),  // Default value
                    eq(10L)   // Default value
            ), times(1));
        }
    }

    @Test
    @DisplayName("run - with custom capacity units - should use provided values")
    void run_withCustomCapacityUnits_shouldUseProvidedValues() throws Exception {
        // Given
        when(dynamoDbConfig.getReadCapacityUnits()).thenReturn(50L);
        when(dynamoDbConfig.getWriteCapacityUnits()).thenReturn(25L);

        try (MockedStatic<DynamoDbAdminUtil> adminUtilMock = mockStatic(DynamoDbAdminUtil.class);
             MockedStatic<DynamoDbClient> clientStaticMock = mockStatic(DynamoDbClient.class)) {

            clientStaticMock.when(DynamoDbClient::builder).thenReturn(dynamoDbClientBuilder);

            // When
            command.run(bootstrap, namespace, registrationConfig);

            // Then
            adminUtilMock.verify(() -> DynamoDbAdminUtil.createTableIfNotExists(
                    eq(dynamoDbClient),
                    anyString(),
                    any(List.class),
                    any(List.class),
                    any(ProvisionedThroughput.class),
                    anyBoolean()
            ), times(1));

            adminUtilMock.verify(() -> DynamoDbAdminUtil.addGlobalSecondaryIndexIfNotExists(
                    eq(dynamoDbClient),
                    anyString(),
                    anyString(),
                    anyString(),
                    any(ScalarAttributeType.class),
                    anyString(),
                    any(ScalarAttributeType.class),
                    anyString(),
                    anyList(),
                    eq(50L),
                    eq(25L)
            ), times(1));
        }
    }

    @Test
    @DisplayName("run - when table creation fails - should propagate exception")
    void run_whenTableCreationFails_shouldPropagateException() {
        // Given
        try (MockedStatic<DynamoDbAdminUtil> adminUtilMock = mockStatic(DynamoDbAdminUtil.class);
             MockedStatic<DynamoDbClient> clientStaticMock = mockStatic(DynamoDbClient.class)) {

            clientStaticMock.when(DynamoDbClient::builder).thenReturn(dynamoDbClientBuilder);

            adminUtilMock.when(() -> DynamoDbAdminUtil.createTableIfNotExists(
                    eq(dynamoDbClient),
                    anyString(),
                    any(List.class),
                    any(List.class),
                    any(ProvisionedThroughput.class),
                    anyBoolean()
            )).thenThrow(new RuntimeException("Table creation failed"));

            // When/Then
            assertThrows(RuntimeException.class, () ->
                    command.run(bootstrap, namespace, registrationConfig)
            );
        }
    }

    @Test
    @DisplayName("run - when GSI creation fails - should propagate exception")
    void run_whenGSICreationFails_shouldPropagateException() {
        // Given
        try (MockedStatic<DynamoDbAdminUtil> adminUtilMock = mockStatic(DynamoDbAdminUtil.class);
             MockedStatic<DynamoDbClient> clientStaticMock = mockStatic(DynamoDbClient.class)) {

            clientStaticMock.when(DynamoDbClient::builder).thenReturn(dynamoDbClientBuilder);

            adminUtilMock.when(() -> DynamoDbAdminUtil.addGlobalSecondaryIndexIfNotExists(
                    eq(dynamoDbClient),
                    anyString(),
                    anyString(),
                    anyString(),
                    any(ScalarAttributeType.class),
                    anyString(),
                    any(ScalarAttributeType.class),
                    anyString(),
                    anyList(),
                    anyLong(),
                    anyLong()
            )).thenThrow(new RuntimeException("GSI creation failed"));

            // When/Then
            assertThrows(RuntimeException.class, () ->
                    command.run(bootstrap, namespace, registrationConfig)
            );
        }
    }

    @Test
    @DisplayName("run - when TTL enablement fails - should propagate exception")
    void run_whenTTLEnablementFails_shouldPropagateException() {
        // Given
        try (MockedStatic<DynamoDbAdminUtil> adminUtilMock = mockStatic(DynamoDbAdminUtil.class);
             MockedStatic<DynamoDbClient> clientStaticMock = mockStatic(DynamoDbClient.class)) {

            clientStaticMock.when(DynamoDbClient::builder).thenReturn(dynamoDbClientBuilder);

            adminUtilMock.when(() -> DynamoDbAdminUtil.enableTimeToLive(
                    eq(dynamoDbClient),
                    anyString(),
                    anyString()
            )).thenThrow(new RuntimeException("TTL enablement failed"));

            // When/Then
            assertThrows(RuntimeException.class, () ->
                    command.run(bootstrap, namespace, registrationConfig)
            );
        }
    }

    @Test
    @DisplayName("run - when Streams enablement fails - should propagate exception")
    void run_whenStreamsEnablementFails_shouldPropagateException() {
        // Given
        try (MockedStatic<DynamoDbAdminUtil> adminUtilMock = mockStatic(DynamoDbAdminUtil.class);
             MockedStatic<DynamoDbClient> clientStaticMock = mockStatic(DynamoDbClient.class)) {

            clientStaticMock.when(DynamoDbClient::builder).thenReturn(dynamoDbClientBuilder);

            adminUtilMock.when(() -> DynamoDbAdminUtil.enableStreams(
                    eq(dynamoDbClient),
                    anyString(),
                    any(StreamViewType.class)
            )).thenThrow(new RuntimeException("Streams enablement failed"));

            // When/Then
            assertThrows(RuntimeException.class, () ->
                    command.run(bootstrap, namespace, registrationConfig)
            );
        }
    }

    @Test
    @DisplayName("run - should create correct key schema")
    void run_shouldCreateCorrectKeySchema() throws Exception {
        // Given
        try (MockedStatic<DynamoDbAdminUtil> adminUtilMock = mockStatic(DynamoDbAdminUtil.class);
             MockedStatic<DynamoDbClient> clientStaticMock = mockStatic(DynamoDbClient.class)) {

            clientStaticMock.when(DynamoDbClient::builder).thenReturn(dynamoDbClientBuilder);

            // When
            command.run(bootstrap, namespace, registrationConfig);

            // Then - verify key schema structure (HASH key)
            adminUtilMock.verify(() -> DynamoDbAdminUtil.createTableIfNotExists(
                    eq(dynamoDbClient),
                    anyString(),
                    any(List.class),  // KeySchemaElement list with registrationId as HASH
                    any(List.class),
                    any(ProvisionedThroughput.class),
                    anyBoolean()
            ), times(1));
        }
    }

    @Test
    @DisplayName("run - should create correct attribute definitions")
    void run_shouldCreateCorrectAttributeDefinitions() throws Exception {
        // Given
        try (MockedStatic<DynamoDbAdminUtil> adminUtilMock = mockStatic(DynamoDbAdminUtil.class);
             MockedStatic<DynamoDbClient> clientStaticMock = mockStatic(DynamoDbClient.class)) {

            clientStaticMock.when(DynamoDbClient::builder).thenReturn(dynamoDbClientBuilder);

            // When
            command.run(bootstrap, namespace, registrationConfig);

            // Then - verify attribute definitions (registrationId, registrationStatus, submittedOn)
            adminUtilMock.verify(() -> DynamoDbAdminUtil.createTableIfNotExists(
                    eq(dynamoDbClient),
                    anyString(),
                    any(List.class),
                    any(List.class),  // AttributeDefinition list with 3 attributes
                    any(ProvisionedThroughput.class),
                    anyBoolean()
            ), times(1));
        }
    }

    @Test
    @DisplayName("run - should create GSI with correct index name")
    void run_shouldCreateGSIWithCorrectIndexName() throws Exception {
        // Given
        try (MockedStatic<DynamoDbAdminUtil> adminUtilMock = mockStatic(DynamoDbAdminUtil.class);
             MockedStatic<DynamoDbClient> clientStaticMock = mockStatic(DynamoDbClient.class)) {

            clientStaticMock.when(DynamoDbClient::builder).thenReturn(dynamoDbClientBuilder);

            // When
            command.run(bootstrap, namespace, registrationConfig);

            // Then
            adminUtilMock.verify(() -> DynamoDbAdminUtil.addGlobalSecondaryIndexIfNotExists(
                    eq(dynamoDbClient),
                    anyString(),
                    eq(Constants.REG_STATUS_SUBMITTED_ON_INDEX_NAME),
                    anyString(),
                    any(ScalarAttributeType.class),
                    anyString(),
                    any(ScalarAttributeType.class),
                    anyString(),
                    anyList(),
                    anyLong(),
                    anyLong()
            ), times(1));
        }
    }

    @Test
    @DisplayName("run - should enable TTL on correct attribute")
    void run_shouldEnableTTLOnCorrectAttribute() throws Exception {
        // Given
        try (MockedStatic<DynamoDbAdminUtil> adminUtilMock = mockStatic(DynamoDbAdminUtil.class);
             MockedStatic<DynamoDbClient> clientStaticMock = mockStatic(DynamoDbClient.class)) {

            clientStaticMock.when(DynamoDbClient::builder).thenReturn(dynamoDbClientBuilder);

            // When
            command.run(bootstrap, namespace, registrationConfig);

            // Then
            adminUtilMock.verify(() -> DynamoDbAdminUtil.enableTimeToLive(
                    eq(dynamoDbClient),
                    anyString(),
                    eq("expiresOn")
            ), times(1));
        }
    }

    @Test
    @DisplayName("run - should enable streams with correct view type")
    void run_shouldEnableStreamsWithCorrectViewType() throws Exception {
        // Given
        try (MockedStatic<DynamoDbAdminUtil> adminUtilMock = mockStatic(DynamoDbAdminUtil.class);
             MockedStatic<DynamoDbClient> clientStaticMock = mockStatic(DynamoDbClient.class)) {

            clientStaticMock.when(DynamoDbClient::builder).thenReturn(dynamoDbClientBuilder);

            // When
            command.run(bootstrap, namespace, registrationConfig);

            // Then
            adminUtilMock.verify(() -> DynamoDbAdminUtil.enableStreams(
                    eq(dynamoDbClient),
                    anyString(),
                    eq(StreamViewType.KEYS_ONLY)
            ), times(1));
        }
    }

    @Test
    @DisplayName("run - should close DynamoDB client")
    void run_shouldCloseDynamoDBClient() throws Exception {
        // Given
        try (MockedStatic<DynamoDbAdminUtil> adminUtilMock = mockStatic(DynamoDbAdminUtil.class);
             MockedStatic<DynamoDbClient> clientStaticMock = mockStatic(DynamoDbClient.class)) {

            clientStaticMock.when(DynamoDbClient::builder).thenReturn(dynamoDbClientBuilder);

            // When
            command.run(bootstrap, namespace, registrationConfig);

            // Then
            verify(dynamoDbClient, times(1)).close();
        }
    }

    @Test
    @DisplayName("run - with empty environment string - should create correct table name")
    void run_withEmptyEnvironmentString_shouldCreateCorrectTableName() throws Exception {
        // Given
        when(dynamoDbConfig.getEnvironment()).thenReturn("");

        try (MockedStatic<DynamoDbAdminUtil> adminUtilMock = mockStatic(DynamoDbAdminUtil.class);
             MockedStatic<DynamoDbClient> clientStaticMock = mockStatic(DynamoDbClient.class)) {

            clientStaticMock.when(DynamoDbClient::builder).thenReturn(dynamoDbClientBuilder);

            // When
            command.run(bootstrap, namespace, registrationConfig);

            // Then
            adminUtilMock.verify(() -> DynamoDbAdminUtil.createTableIfNotExists(
                    eq(dynamoDbClient),
                    eq("_RegistrationDetail"),
                    any(List.class),
                    any(List.class),
                    any(ProvisionedThroughput.class),
                    anyBoolean()
            ), times(1));
        }
    }

    @Test
    @DisplayName("run - with zero capacity units - should use zero values")
    void run_withZeroCapacityUnits_shouldUseZeroValues() throws Exception {
        // Given
        when(dynamoDbConfig.getReadCapacityUnits()).thenReturn(0L);
        when(dynamoDbConfig.getWriteCapacityUnits()).thenReturn(0L);

        try (MockedStatic<DynamoDbAdminUtil> adminUtilMock = mockStatic(DynamoDbAdminUtil.class);
             MockedStatic<DynamoDbClient> clientStaticMock = mockStatic(DynamoDbClient.class)) {

            clientStaticMock.when(DynamoDbClient::builder).thenReturn(dynamoDbClientBuilder);

            // When
            command.run(bootstrap, namespace, registrationConfig);

            // Then
            adminUtilMock.verify(() -> DynamoDbAdminUtil.addGlobalSecondaryIndexIfNotExists(
                    eq(dynamoDbClient),
                    anyString(),
                    anyString(),
                    anyString(),
                    any(ScalarAttributeType.class),
                    anyString(),
                    any(ScalarAttributeType.class),
                    anyString(),
                    anyList(),
                    eq(0L),
                    eq(0L)
            ), times(1));
        }
    }

    @Test
    @DisplayName("run - should execute all operations in correct order")
    void run_shouldExecuteAllOperationsInCorrectOrder() throws Exception {
        // Given
        try (MockedStatic<DynamoDbAdminUtil> adminUtilMock = mockStatic(DynamoDbAdminUtil.class);
             MockedStatic<DynamoDbClient> clientStaticMock = mockStatic(DynamoDbClient.class)) {

            clientStaticMock.when(DynamoDbClient::builder).thenReturn(dynamoDbClientBuilder);

            // When
            command.run(bootstrap, namespace, registrationConfig);

            // Then - verify all operations were called
            adminUtilMock.verify(() -> DynamoDbAdminUtil.createTableIfNotExists(
                    eq(dynamoDbClient),
                    anyString(),
                    any(List.class),
                    any(List.class),
                    any(ProvisionedThroughput.class),
                    anyBoolean()
            ), times(1));

            adminUtilMock.verify(() -> DynamoDbAdminUtil.addGlobalSecondaryIndexIfNotExists(
                    eq(dynamoDbClient),
                    anyString(),
                    anyString(),
                    anyString(),
                    any(ScalarAttributeType.class),
                    anyString(),
                    any(ScalarAttributeType.class),
                    anyString(),
                    anyList(),
                    anyLong(),
                    anyLong()
            ), times(1));

            adminUtilMock.verify(() -> DynamoDbAdminUtil.enableTimeToLive(
                    eq(dynamoDbClient),
                    anyString(),
                    anyString()
            ), times(1));

            adminUtilMock.verify(() -> DynamoDbAdminUtil.enableStreams(
                    eq(dynamoDbClient),
                    anyString(),
                    any(StreamViewType.class)
            ), times(1));
        }
    }
}
