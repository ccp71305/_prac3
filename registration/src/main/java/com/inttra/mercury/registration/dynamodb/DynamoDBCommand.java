package com.inttra.mercury.registration.dynamodb;

import com.inttra.mercury.cloudsdk.database.config.DynamoDbClientConfig;
import com.inttra.mercury.cloudsdk.database.util.DynamoDbAdminUtil;
import com.inttra.mercury.registration.config.RegistrationConfig;
import io.dropwizard.core.cli.ConfiguredCommand;
import io.dropwizard.core.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;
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
public class DynamoDBCommand extends ConfiguredCommand<RegistrationConfig> {
    
    public DynamoDBCommand() {
        super("dynamodb-init", "Initializes DynamoDB tables and indexes for Registration using cloud-sdk");
    }
    
    @Override
    protected void run(Bootstrap<RegistrationConfig> bootstrap, Namespace namespace, RegistrationConfig config) throws Exception {
        // Map RegistrationConfig to DynamoDbClientConfig
        DynamoDbClientConfig clientConfig = mapToClientConfig(config);
        
        try (DynamoDbClient dynamoDbClient = createDynamoDbClient(clientConfig)) {
            String tableName = clientConfig.getTablePrefix() + "RegistrationDetail";
            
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
            
            // 2. Add GSI if not exists (REG_STATUS_SUBMITTED_ON_INDEX)
            DynamoDbAdminUtil.addGlobalSecondaryIndexIfNotExists(
                dynamoDbClient,
                tableName,
                "REG_STATUS_SUBMITTED_ON_INDEX",
                "registrationStatus",
                ScalarAttributeType.S,
                "submittedOn",
                ScalarAttributeType.S,
                "ALL",
                null,
                clientConfig.getReadCapacityUnits() != null ? clientConfig.getReadCapacityUnits() : 10L,
                clientConfig.getWriteCapacityUnits() != null ? clientConfig.getWriteCapacityUnits() : 10L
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
            
            System.out.println("DynamoDB table initialization completed successfully for: " + tableName);
        }
    }
    
    private DynamoDbClient createDynamoDbClient(DynamoDbClientConfig config) {
        
        return DynamoDbClient.builder()
            .region(software.amazon.awssdk.regions.Region.US_EAST_1) // Configure as needed
            .build();
    }
    
    private DynamoDbClientConfig mapToClientConfig(RegistrationConfig config) {
        return DynamoDbClientConfig.builder()
            .tablePrefix(config.getDynamoDbConfig().getEnvironment() + "_")
            .readCapacityUnits(config.getDynamoDbConfig().getReadCapacityUnits())
            .writeCapacityUnits(config.getDynamoDbConfig().getWriteCapacityUnits())
            .build();
    }
}