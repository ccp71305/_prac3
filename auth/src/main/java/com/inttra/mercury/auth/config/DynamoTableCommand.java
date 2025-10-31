package com.inttra.mercury.auth.config;

import com.inttra.mercury.AuthServiceConfig;
import com.inttra.mercury.auth.model.TokenWrapper;
import com.inttra.mercury.cloudsdk.aws.config.AwsCredentialsProviderWrapper;
import com.inttra.mercury.cloudsdk.aws.config.AwsRegionWrapper;
import com.inttra.mercury.cloudsdk.database.config.DynamoDbClientConfig;
import com.inttra.mercury.cloudsdk.database.factory.DynamoRepositoryFactory;
import com.inttra.mercury.cloudsdk.database.util.DynamoDbAdminUtil;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import com.inttra.mercury.sso.saml.model.SAMLMetadata;
import io.dropwizard.core.cli.ConfiguredCommand;
import io.dropwizard.core.setup.Bootstrap;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.argparse4j.inf.Namespace;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.regions.providers.DefaultAwsRegionProviderChain;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeDefinition;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.ProvisionedThroughput;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;
import software.amazon.awssdk.services.dynamodb.model.StreamViewType;

import java.net.URI;
import java.util.List;

/**
 * Dropwizard command for initializing DynamoDB tables and indexes for Auth using cloud-sdk-aws.
 * 
 * This command creates the following tables:
 * - TokenWrapper: for token storage
 * - SAMLMetadata: for SAML IdP metadata
 * - OAuthMetadata: for OAuth/OIDC provider metadata
 * - SSOMessageDetail: for SSO message state tracking
 * - SamlMessageDetail
 *
 */
@Slf4j
public class DynamoTableCommand extends ConfiguredCommand<AuthServiceConfig> {
    
    public DynamoTableCommand() {
        super("dynamodb-init", "Initializes DynamoDB tables and indexes for Auth using cloud-sdk");
    }
    
    @Override
    protected void run(Bootstrap<AuthServiceConfig> bootstrap, Namespace namespace, AuthServiceConfig config) throws Exception {
        final AuthDynamoConfig dynamoConfig = config.getDynamoDbConfig();
        final String tablePrefix = dynamoConfig.getEnvironment() + "_";
        
        final DynamoDbClientConfig clientConfig = createDynamoDbClientConfig(dynamoConfig);
        
        try (DynamoDbClient dynamoDbClient = createDynamoDbClient(clientConfig)) {
            
            // 1. TokenWrapper table
            createTokenWrapperTable(dynamoDbClient, tablePrefix, dynamoConfig);
            
            // 2. SAMLMetadata table
            createSAMLMetadataTable(dynamoDbClient, tablePrefix, dynamoConfig);
            
            // 3. OAuthMetadata table
            createOAuthMetadataTable(dynamoDbClient, tablePrefix, dynamoConfig);
            
            // 4. SSOMessageDetail table
            createSSOMessageDetailTable(dynamoDbClient, tablePrefix, dynamoConfig);
            
            // 5. SamlMessageDetail table
            createSamlMessageDetailTable(dynamoDbClient, tablePrefix, dynamoConfig);
            
            log.info("DynamoDB table initialization completed successfully for Auth service");
        }
    }
    
    /**
     * Creates a DynamoDbClient using the cloud-sdk configuration.
     * This uses the same client creation pattern as the cloud-sdk factory.
     *
     * @param config the DynamoDB client configuration
     * @return configured DynamoDbClient
     */
    private DynamoDbClient createDynamoDbClient(final DynamoDbClientConfig config) {
        var builder = DynamoDbClient.builder()
            .region(config.getRegion().getRegionDelegate())
            .credentialsProvider(config.getCredentialsProvider().getCredentialProviderDelegate());
        
        // Apply endpoint override if configured
        if (config.getEndpointOverride() != null) {
            builder.endpointOverride(config.getEndpointOverride());
        }
        
        // Apply HTTP client if configured
        if (config.getHttpClient() != null) {
            builder.httpClient(config.getHttpClient().getTypedClient());
        }
        
        return builder.build();
    }
    
    /**
     * Creates a DynamoDbClientConfig from AuthDynamoConfig using cloud-sdk API.
     *
     * @param dynamoConfig the auth DynamoDB configuration
     * @return configured DynamoDbClientConfig
     */
    private DynamoDbClientConfig createDynamoDbClientConfig(final AuthDynamoConfig dynamoConfig) {
        // Determine region: use config value, else AWS default provider chain, else us-east-1
        String regionValue = null;
        if (dynamoConfig.getRegion() != null && !dynamoConfig.getRegion().trim().isEmpty()) {
            regionValue = dynamoConfig.getRegion();
        } else {
            try {
                DefaultAwsRegionProviderChain regionProvider = new DefaultAwsRegionProviderChain();
                Region resolved = regionProvider.getRegion();
                if (resolved != null) {
                    regionValue = resolved.id();
                } else {
                    regionValue = Region.US_EAST_1.id();
                }
            } catch (Exception e) {
                log.warn("Could not resolve AWS region from default provider chain, defaulting to us-east-1", e);
                regionValue = Region.US_EAST_1.id();
            }
        }
        
        log.info("Configuring DynamoDB client for table initialization with region: {}", regionValue);
        
        final DynamoDbClientConfig.Builder configBuilder = DynamoDbClientConfig.builder()
            .region(AwsRegionWrapper.of(regionValue))
            .credentialsProvider(AwsCredentialsProviderWrapper.of(DefaultCredentialsProvider.create()))
            .tablePrefix(dynamoConfig.getEnvironment() + "_")
            .readCapacityUnits(dynamoConfig.getReadCapacityUnits())
            .writeCapacityUnits(dynamoConfig.getWriteCapacityUnits())
            .consistentRead(false); // Default to eventual consistency
        
        // Apply endpoint override if configured
        if (dynamoConfig.getEndpointOverride() != null && !dynamoConfig.getEndpointOverride().trim().isEmpty()) {
            try {
                final URI endpointUri = URI.create(dynamoConfig.getEndpointOverride());
                configBuilder.endpointOverride(endpointUri);
                log.info("Using DynamoDB endpoint override: {}", endpointUri);
            } catch (IllegalArgumentException e) {
                log.error("Invalid endpoint override URI: {}. Using default AWS endpoint.",
                    dynamoConfig.getEndpointOverride(), e);
            }
        }
        
        return configBuilder.build();
    }
    
    /**
     * Creates TokenWrapper table with GSI on principalId.
     *
     * @param client DynamoDB client
     * @param tablePrefix table name prefix
     * @param config DynamoDB configuration
     */
    private void createTokenWrapperTable(DynamoDbClient client, String tablePrefix, AuthDynamoConfig config) {
        final String tableName = tablePrefix + "token";
        
        final List<KeySchemaElement> keySchema = List.of(
            KeySchemaElement.builder()
                .attributeName("hashKey")
                .keyType(KeyType.HASH)
                .build()
        );
        
        final List<AttributeDefinition> attributeDefinitions = List.of(
            AttributeDefinition.builder()
                .attributeName("hashKey")
                .attributeType(ScalarAttributeType.S)
                .build(),
            AttributeDefinition.builder()
                .attributeName("principalId")
                .attributeType(ScalarAttributeType.S)
                .build()
        );
        
        final ProvisionedThroughput throughput = ProvisionedThroughput.builder()
            .readCapacityUnits(config.getReadCapacityUnits())
            .writeCapacityUnits(config.getWriteCapacityUnits())
            .build();
        
        // Create table
        DynamoDbAdminUtil.createTableWithSSEEnabledIfNotExists(
            client,
            tableName,
            keySchema,
            attributeDefinitions,
            throughput,
            false,
            true
        );
        
        // Add GSI for principalId lookup
        DynamoDbAdminUtil.addGlobalSecondaryIndexIfNotExists(
            client,
            tableName,
            TokenWrapper.TOKEN_PRINCIPAL_ID,
            "principalId",
            ScalarAttributeType.S,
            null,
            null,
            "KEYS_ONLY",
            null,
            config.getReadCapacityUnits() != null ? config.getReadCapacityUnits() : 10L,
            config.getWriteCapacityUnits() != null ? config.getWriteCapacityUnits() : 5L
        );
        
        // Enable streaming
        DynamoDbAdminUtil.enableStreams(
            client,
            tableName,
            StreamViewType.NEW_IMAGE
        );
        
        log.info("TokenWrapper table created/verified: {}", tableName);
    }
    
    /**
     * Creates SAMLMetadata table with GSI on idpProviderName.
     *
     * @param client DynamoDB client
     * @param tablePrefix table name prefix
     * @param config DynamoDB configuration
     */
    private void createSAMLMetadataTable(DynamoDbClient client, String tablePrefix, AuthDynamoConfig config) {
        final String tableName = tablePrefix + "SAMLMetadata";
        
        final List<KeySchemaElement> keySchema = List.of(
            KeySchemaElement.builder()
                .attributeName("entityId")
                .keyType(KeyType.HASH)
                .build()
        );
        
        final List<AttributeDefinition> attributeDefinitions = List.of(
            AttributeDefinition.builder()
                .attributeName("entityId")
                .attributeType(ScalarAttributeType.S)
                .build(),
            AttributeDefinition.builder()
                .attributeName("idpProviderName")
                .attributeType(ScalarAttributeType.S)
                .build()
        );
        
        final ProvisionedThroughput throughput = ProvisionedThroughput.builder()
            .readCapacityUnits(25L)
            .writeCapacityUnits(25L)
            .build();
        
        // Create table
        DynamoDbAdminUtil.createTableWithSSEEnabledIfNotExists(
            client,
            tableName,
            keySchema,
            attributeDefinitions,
            throughput,
            false,
            true
        );
        
        // Add GSI for idpProviderName lookup
        DynamoDbAdminUtil.addGlobalSecondaryIndexIfNotExists(
            client,
            tableName,
            SAMLMetadata.IDENTITY_PROVIDER_NAME_INDEX,
            "idpProviderName",
            ScalarAttributeType.S,
            null,
            null,
            "KEYS_ONLY",
            null,
            25L,
            25L
        );
        
        log.info("SAMLMetadata table created/verified: {}", tableName);
    }
    
    /**
     * Creates OAuthMetadata table with composite key (id + metadataType) and GSI on authenticationProviderName.
     *
     * @param client DynamoDB client
     * @param tablePrefix table name prefix
     * @param config DynamoDB configuration
     */
    private void  createOAuthMetadataTable(DynamoDbClient client, String tablePrefix, AuthDynamoConfig config) {
        final String tableName = tablePrefix + "OAuthMetadata";
        
        final List<KeySchemaElement> keySchema = List.of(
            KeySchemaElement.builder()
                .attributeName("id")
                .keyType(KeyType.HASH)
                .build(),
            KeySchemaElement.builder()
                .attributeName("metadataType")
                .keyType(KeyType.RANGE)
                .build()
        );
        
        final List<AttributeDefinition> attributeDefinitions = List.of(
            AttributeDefinition.builder()
                .attributeName("id")
                .attributeType(ScalarAttributeType.S)
                .build(),
            AttributeDefinition.builder()
                .attributeName("metadataType")
                .attributeType(ScalarAttributeType.S)
                .build(),
            AttributeDefinition.builder()
                .attributeName("authenticationProviderName")
                .attributeType(ScalarAttributeType.S)
                .build()
        );
        
        final ProvisionedThroughput throughput = ProvisionedThroughput.builder()
            .readCapacityUnits(10L)
            .writeCapacityUnits(10L)
            .build();
        
        // Create table
        DynamoDbAdminUtil.createTableWithSSEEnabledIfNotExists(
            client,
            tableName,
            keySchema,
            attributeDefinitions,
            throughput,
            false,
            true
        );
        
        // Add GSI for authenticationProviderName lookup
        DynamoDbAdminUtil.addGlobalSecondaryIndexIfNotExists(
            client,
            tableName,
            OAuthMetadata.AUTHENTICATION_PROVIDER_NAME_INDEX,
            "authenticationProviderName",
            ScalarAttributeType.S,
            null,
            null,
            "KEYS_ONLY",
            null,
            10L,
            10L
        );
        
        log.info("OAuthMetadata table created/verified: {}", tableName);
    }
    
    /**
     * Creates SSOMessageDetail table with composite key (messageId + messageType) and TTL enabled.
     *
     * @param client DynamoDB client
     * @param tablePrefix table name prefix
     * @param config DynamoDB configuration
     */
    private void createSSOMessageDetailTable(DynamoDbClient client, String tablePrefix, AuthDynamoConfig config) {
        final String tableName = tablePrefix + "sso_message_detail";
        
        final List<KeySchemaElement> keySchema = List.of(
            KeySchemaElement.builder()
                .attributeName("messageId")
                .keyType(KeyType.HASH)
                .build(),
            KeySchemaElement.builder()
                .attributeName("messageType")
                .keyType(KeyType.RANGE)
                .build()
        );
        
        final List<AttributeDefinition> attributeDefinitions = List.of(
            AttributeDefinition.builder()
                .attributeName("messageId")
                .attributeType(ScalarAttributeType.S)
                .build(),
            AttributeDefinition.builder()
                .attributeName("messageType")
                .attributeType(ScalarAttributeType.S)
                .build()
        );
        
        final ProvisionedThroughput throughput = ProvisionedThroughput.builder()
            .readCapacityUnits(25L)
            .writeCapacityUnits(25L)
            .build();
        
        // Create table
        DynamoDbAdminUtil.createTableWithSSEEnabledIfNotExists(
            client,
            tableName,
            keySchema,
            attributeDefinitions,
            throughput,
            false,
            true
        );
        
        // Enable TTL for automatic expiration
        DynamoDbAdminUtil.enableTimeToLive(
            client,
            tableName,
            "expiresOn"
        );
        
        log.info("SSOMessageDetail table created/verified with TTL: {}", tableName);
    }
    
    /**
     * Creates SamlMessageDetail table with a composite key (hashKey + entityId) and TTL enabled.
     *
     * @param client DynamoDB client
     * @param tablePrefix table name prefix
     * @param config DynamoDB configuration
     */
    private void createSamlMessageDetailTable(DynamoDbClient client, String tablePrefix, AuthDynamoConfig config) {
        final String tableName = tablePrefix + "samlmessagedetail";
        
        final List<KeySchemaElement> keySchema = List.of(
            KeySchemaElement.builder()
                .attributeName("hashKey")
                .keyType(KeyType.HASH)
                .build(),
            KeySchemaElement.builder()
                .attributeName("entityId")
                .keyType(KeyType.RANGE)
                .build()
        );
        
        final List<AttributeDefinition> attributeDefinitions = List.of(
            AttributeDefinition.builder()
                .attributeName("hashKey")
                .attributeType(ScalarAttributeType.S)
                .build(),
            AttributeDefinition.builder()
                .attributeName("entityId")
                .attributeType(ScalarAttributeType.S)
                .build()
        );
        
        final ProvisionedThroughput throughput = ProvisionedThroughput.builder()
            .readCapacityUnits(25L)
            .writeCapacityUnits(25L)
            .build();
        
        // Create table
        DynamoDbAdminUtil.createTableWithSSEEnabledIfNotExists(
            client,
            tableName,
            keySchema,
            attributeDefinitions,
            throughput,
            false,
            true
        );
        
        // Enable TTL for automatic expiration
        DynamoDbAdminUtil.enableTimeToLive(
            client,
            tableName,
            "ttl"
        );
        
        log.info("SamlMessageDetail table created/verified with TTL: {}", tableName);
    }
}
