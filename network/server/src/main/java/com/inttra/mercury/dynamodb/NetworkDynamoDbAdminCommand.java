package com.inttra.mercury.dynamodb;

import com.inttra.mercury.NetworkServicesConfig;
import com.inttra.mercury.cloudsdk.database.command.DynamoDbAdminCommand;
import com.inttra.mercury.cloudsdk.database.config.BaseDynamoDbConfig;
import com.inttra.mercury.cloudsdk.database.config.DynamoDbClientConfig;
import com.inttra.mercury.connections.persistence.model.mercury.ConnectionsAuditTrail;
import com.inttra.mercury.emailservice.model.BlacklistEmail;
import com.inttra.mercury.messageRegister.model.MessageRegister;
import com.inttra.mercury.optionalvalidations.model.OptionalValidation;
import com.inttra.mercury.subscriptions.model.Subscription;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * DynamoDB admin command for Network services using cloud-sdk-aws wrappers.
 * <p>
 * This command extends {@link DynamoDbAdminCommand} and creates/manages the following DynamoDB tables:
 * <ul>
 *   <li><strong>Subscription</strong> - Subscription management with GSIs for company, EDI, and FTP lookups</li>
 *   <li><strong>OptionalValidation</strong> - Optional validation rules with GSI</li>
 *   <li><strong>BlacklistEmail</strong> - Blacklisted email addresses</li>
 *   <li><strong>MessageRegister</strong> - Message tracking with TTL support</li>
 *   <li><strong>ConnectionsAuditTrail</strong> - Connection audit trail with composite key and GSI</li>
 * </ul>
 * <p>
 * The command provides:
 * <ul>
 *   <li>Automatic table metadata extraction from entity annotations</li>
 *   <li>Automatic GSI creation and management</li>
 *   <li>Automatic TTL configuration</li>
 *   <li>Automatic Stream configuration</li>
 *   <li>Consistent error handling and logging</li>
 *   <li>Table name prefix management</li>
 * </ul>
 *
 * <h3>Configuration</h3>
 * The command reads configuration from {@link NetworkServicesConfig} which includes:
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
public final class NetworkDynamoDbAdminCommand extends DynamoDbAdminCommand<NetworkServicesConfig> {

    /** List of entity classes representing Network DynamoDB tables. */
    private static final List<Class<?>> ENTITY_CLASSES = List.of(
        Subscription.class,
        OptionalValidation.class,
        BlacklistEmail.class,
        MessageRegister.class,
        ConnectionsAuditTrail.class
    );

    /** Default constructor. */
    public NetworkDynamoDbAdminCommand() {
        super(ENTITY_CLASSES);
        log.info("NetworkDynamoDbAdminCommand initialized with {} entity classes", ENTITY_CLASSES.size());
    }

    @Override
    protected DynamoDbClientConfig resolveClientConfig(final NetworkServicesConfig configuration) {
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
