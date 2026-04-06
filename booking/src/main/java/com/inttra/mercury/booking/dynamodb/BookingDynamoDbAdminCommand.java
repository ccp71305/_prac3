package com.inttra.mercury.booking.dynamodb;

import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRatesDetail;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRatesToInttraRefDetail;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.rapidreservation.model.RapidReservation;
import com.inttra.mercury.booking.template.model.TemplateSummary;
import com.inttra.mercury.booking.util.SequenceId;
import com.inttra.mercury.booking.util.UniqueId;
import com.inttra.mercury.cloudsdk.database.command.DynamoDbAdminCommand;
import com.inttra.mercury.cloudsdk.database.config.BaseDynamoDbConfig;
import com.inttra.mercury.cloudsdk.database.config.DynamoDbClientConfig;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * DynamoDB admin command for Booking service using cloud-sdk-aws wrappers.
 * <p>
 * This command extends {@link DynamoDbAdminCommand} and creates/manages the following DynamoDB tables:
 * <ul>
 *   <li><strong>BookingDetail</strong> - Main booking entity with composite key and 4 GSIs</li>
 *   <li><strong>UniqueId</strong> - Unique ID generation table</li>
 *   <li><strong>SequenceId</strong> - Sequence ID generation with optimistic locking</li>
 *   <li><strong>RapidReservation</strong> - Rapid reservation configuration</li>
 *   <li><strong>TemplateSummary</strong> - Template summary storage (table name: Template)</li>
 *   <li><strong>SpotRatesDetail</strong> - Spot rates storage with GSI</li>
 *   <li><strong>SpotRatesToInttraRefDetail</strong> - Spot rates to INTTRA reference linking with 2 GSIs</li>
 * </ul>
 * <p>
 * The command provides:
 * <ul>
 *   <li>Automatic table metadata extraction from entity annotations</li>
 *   <li>Automatic GSI creation and management</li>
 *   <li>Automatic TTL configuration</li>
 *   <li>Consistent error handling and logging</li>
 *   <li>Table name prefix management</li>
 * </ul>
 *
 * <h3>Configuration</h3>
 * The command reads configuration from {@link BookingConfig} which includes:
 * <ul>
 *   <li>DynamoDB region and endpoint</li>
 *   <li>Table name environment prefix</li>
 *   <li>Provisioned throughput settings</li>
 *   <li>Credentials configuration</li>
 * </ul>
 * 
 * <h3>Usage</h3>
 * <pre>
 * java -jar booking-1.0.jar dynamo-create booking/conf/config.yaml
 * </pre>
 *
 * @see DynamoDbAdminCommand
 */
@Slf4j
public class BookingDynamoDbAdminCommand extends DynamoDbAdminCommand<BookingConfig> {

    /** 
     * List of entity classes representing Booking DynamoDB tables.
     * All tables have been migrated to AWS SDK 2.x Enhanced Client.
     */
    private static final List<Class<?>> ENTITY_CLASSES = List.of(
        BookingDetail.class,
        UniqueId.class,
        SequenceId.class,
        RapidReservation.class,
        TemplateSummary.class,
        SpotRatesDetail.class,
        SpotRatesToInttraRefDetail.class
    );

    /** Default constructor. */
    public BookingDynamoDbAdminCommand() {
        super(ENTITY_CLASSES);
        log.info("BookingDynamoDbAdminCommand initialized with {} entity classes", ENTITY_CLASSES.size());
    }

    @Override
    protected DynamoDbClientConfig resolveClientConfig(final BookingConfig configuration) {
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
