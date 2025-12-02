package com.inttra.mercury.registration.dynamodb;

import com.inttra.mercury.cloudsdk.aws.config.AwsCredentialsProviderWrapper;
import com.inttra.mercury.cloudsdk.aws.config.AwsRegionWrapper;
import com.inttra.mercury.cloudsdk.database.config.DynamoDbClientConfig;
import com.inttra.mercury.cloudsdk.database.util.DynamoDbAdminUtil;
import com.inttra.mercury.registration.config.RegistrationConfig;
import com.inttra.mercury.registration.model.Constants;
import io.dropwizard.core.cli.ConfiguredCommand;
import io.dropwizard.core.setup.Bootstrap;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.argparse4j.inf.Namespace;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeDefinition;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.ProvisionedThroughput;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;
import software.amazon.awssdk.services.dynamodb.model.StreamViewType;

import java.util.List;

/**
 * Dropwizard command for initializing DynamoDB tables and indexes for Registration using cloud-sdk-aws.
 */
@Slf4j
public class DynamoDBCommand extends ConfiguredCommand<RegistrationConfig> {
    
    public DynamoDBCommand() {
        super("dynamodb-create", "Initializes DynamoDB tables and indexes for Registration using cloud-sdk");
    }
    
    @Override
    protected void run(Bootstrap<RegistrationConfig> bootstrap, Namespace namespace, RegistrationConfig config) throws Exception {
        
        try (DynamoDbClient dynamoDbClient = createDynamoDbClient()) {
            String tableName = config.getDynamoDbConfig().getEnvironment() + "_" + "RegistrationDetail";
            
            // Create key schema and attribute definitions manually for cloud-sdk
            List<KeySchemaElement> keySchema = List.of(
                KeySchemaElement.builder()
                    .attributeName("registrationId")
                    .keyType(KeyType.HASH)
                    .build()
            );
            
            List<AttributeDefinition> attributeDefinitions = List.of(
                AttributeDefinition.builder()
                    .attributeName("registrationId")
                    .attributeType(ScalarAttributeType.S)
                    .build(),
                AttributeDefinition.builder()
                    .attributeName("registrationStatus")
                    .attributeType(ScalarAttributeType.S)
                    .build(),
                AttributeDefinition.builder()
                    .attributeName("submittedOn")
                    .attributeType(ScalarAttributeType.S)
                    .build()
            );
            
            // Create provisioned throughput from config
            ProvisionedThroughput provisionedThroughput = ProvisionedThroughput.builder()
                .readCapacityUnits(config.getDynamoDbConfig().getReadCapacityUnits())
                .writeCapacityUnits(config.getDynamoDbConfig().getWriteCapacityUnits())
                .build();
            
            // 1. Create table if not exists
            DynamoDbAdminUtil.createTableIfNotExists(
                dynamoDbClient,
                tableName,
                keySchema,
                attributeDefinitions,
                provisionedThroughput,
                false  // not pay-per-request
            );
            
            // 2. Add GSI if not exists (REGISTRATION_STATUS_SUBMITTED_ON_INDEX)
            DynamoDbAdminUtil.addGlobalSecondaryIndexIfNotExists(
                dynamoDbClient,
                tableName,
                Constants.REG_STATUS_SUBMITTED_ON_INDEX_NAME,
                "registrationStatus",
                ScalarAttributeType.S,
                "submittedOn",
                ScalarAttributeType.S,
                "INCLUDE",
                List.of("assignedToUserId"),
                config.getDynamoDbConfig().getReadCapacityUnits() != null ? config.getDynamoDbConfig().getReadCapacityUnits() : 10L,
                config.getDynamoDbConfig().getWriteCapacityUnits() != null ? config.getDynamoDbConfig().getWriteCapacityUnits() : 10L
            );
            
            // 3. Enable TTL
            DynamoDbAdminUtil.enableTimeToLive(
                dynamoDbClient,
                tableName,
                "expiresOn"
            );
            
            // 4. Enable Streams
            DynamoDbAdminUtil.enableStreams(
                dynamoDbClient,
                tableName,
                StreamViewType.KEYS_ONLY
            );
            
            log.info("DynamoDB table initialization completed successfully for: {}", tableName);
        }
    }
    
    private DynamoDbClient createDynamoDbClient() {
        
        return DynamoDbClient.builder()
            .region(Region.US_EAST_1)
            .build();
    }
    
    private DynamoDbClientConfig mapToClientConfig(RegistrationConfig config) {
        return DynamoDbClientConfig.builder()
            .region(AwsRegionWrapper.of(String.valueOf(Region.US_EAST_1)))
            .credentialsProvider(AwsCredentialsProviderWrapper.of(DefaultCredentialsProvider.create()))
            .tablePrefix(config.getDynamoDbConfig().getEnvironment() + "_")
            .readCapacityUnits(config.getDynamoDbConfig().getReadCapacityUnits())
            .writeCapacityUnits(config.getDynamoDbConfig().getWriteCapacityUnits())
            .build();
    }
}