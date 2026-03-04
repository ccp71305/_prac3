package com.inttra.mercury.webbl.dynamo;

import com.inttra.mercury.cloudsdk.database.command.DynamoDbAdminCommand;
import com.inttra.mercury.cloudsdk.database.config.BaseDynamoDbConfig;
import com.inttra.mercury.cloudsdk.database.config.DynamoDbClientConfig;
import com.inttra.mercury.webbl.config.WebBLConfig;
import com.inttra.mercury.webbl.model.BLVersion;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * DynamoDB admin command for WebBL service using cloud-sdk-aws wrappers.
 * <p>
 * This command extends {@link DynamoDbAdminCommand} and creates/manages the following DynamoDB tables:
 * <ul>
 *   <li><strong>bill_of_lading</strong> - Bill of Lading storage with TTL support and GSI on blInttraReferenceNumber</li>
 * </ul>
 * <p>
 * The command provides:
 * <ul>
 *   <li>Automatic table metadata extraction from entity annotations</li>
 *   <li>Automatic TTL configuration for expiresOn attribute</li>
 *   <li>GSI creation for INTTRA_REFERENCE_NUMBER_INDEX</li>
 *   <li>Consistent error handling and logging</li>
 *   <li>Table name prefix management</li>
 * </ul>
 *
 * <h3>Usage</h3>
 * <pre>
 * java -jar webbl-1.0.jar dynamo-create webbl/conf/int/config.yaml
 * </pre>
 *
 * @see DynamoDbAdminCommand
 */
@Slf4j
public class CreateTables extends DynamoDbAdminCommand<WebBLConfig> {

    /** List of entity classes representing WebBL DynamoDB tables. */
    private static final List<Class<?>> ENTITY_CLASSES = List.of(
        BLVersion.class
    );

    /** Default constructor. */
    public CreateTables() {
        super(ENTITY_CLASSES);
        log.info("CreateTables initialized with {} entity classes", ENTITY_CLASSES.size());
    }

    @Override
    protected DynamoDbClientConfig resolveClientConfig(final WebBLConfig configuration) {
        if (configuration == null) {
            throw new IllegalArgumentException("configuration must not be null");
        }

        final BaseDynamoDbConfig dynamoConfig = configuration.getDynamoDbConfig();
        if (dynamoConfig == null) {
            throw new IllegalArgumentException("dynamoDbConfig must not be null");
        }

        return dynamoConfig.toClientConfigBuilder()
            .consistentRead(false)
            .build();
    }
}
