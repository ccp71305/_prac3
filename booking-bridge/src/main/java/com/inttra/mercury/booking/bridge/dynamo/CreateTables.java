package com.inttra.mercury.booking.bridge.dynamo;

import com.inttra.mercury.booking.bridge.config.BookingBridgeConfig;
import com.inttra.mercury.booking.bridge.model.XlogDetail;
import com.inttra.mercury.cloudsdk.database.command.DynamoDbAdminCommand;
import com.inttra.mercury.cloudsdk.database.config.BaseDynamoDbConfig;
import com.inttra.mercury.cloudsdk.database.config.DynamoDbClientConfig;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * DynamoDB admin command for BookingBridge service using cloud-sdk-aws wrappers.
 * <p>
 * This command extends {@link DynamoDbAdminCommand} and creates/manages the following DynamoDB tables:
 * <ul>
 *   <li><strong>XlogDetail</strong> - Xlog detail storage with TTL support</li>
 * </ul>
 * <p>
 * The command provides:
 * <ul>
 *   <li>Automatic table metadata extraction from entity annotations</li>
 *   <li>Automatic TTL configuration</li>
 *   <li>Consistent error handling and logging</li>
 *   <li>Table name prefix management</li>
 * </ul>
 *
 * <h3>Configuration</h3>
 * The command reads configuration from {@link BookingBridgeConfig} which includes:
 * <ul>
 *   <li>DynamoDB region and endpoint</li>
 *   <li>Table name environment prefix</li>
 *   <li>Provisioned throughput settings</li>
 *   <li>Credentials configuration</li>
 * </ul>
 *
 * @see DynamoDbAdminCommand
 */
@Slf4j
public class CreateTables extends DynamoDbAdminCommand<BookingBridgeConfig> {

    /** List of entity classes representing BookingBridge DynamoDB tables. */
    private static final List<Class<?>> ENTITY_CLASSES = List.of(
        XlogDetail.class
    );

    /** Default constructor. */
    public CreateTables() {
        super(ENTITY_CLASSES);
        log.info("CreateTables initialized with {} entity classes", ENTITY_CLASSES.size());
    }

    @Override
    protected DynamoDbClientConfig resolveClientConfig(final BookingBridgeConfig configuration) {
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
