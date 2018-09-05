package com.inttra.mercury.shipment.command;

import com.inttra.mercury.dynamo.respository.command.AbstractDynamoCommand;
import com.inttra.mercury.shipment.config.DynamoDbTableConfig;
import com.inttra.mercury.shipment.config.ShipmentConfig;
import com.inttra.mercury.shipment.model.DynamoDBShipmentBooking;
import com.inttra.mercury.shipment.model.DynamoDBShipmentSi;
import io.dropwizard.setup.Bootstrap;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.argparse4j.inf.Namespace;

@Slf4j
public class DynamoShipmentTableCommand extends AbstractDynamoCommand<ShipmentConfig> {

    public DynamoShipmentTableCommand() {
        super();
    }

    @Override
    public void run(
            Bootstrap<ShipmentConfig> bootstrap,
            Namespace namespace, ShipmentConfig shipmentConfig)
            throws InterruptedException {

        List<DynamoDbTableConfig> dynamoDbTableConfigs = shipmentConfig.getDynamoDbTableConfig();
        DynamoDbTableConfig bookingTableConfig = getTableConfig(dynamoDbTableConfigs, DynamoDBShipmentBooking.TABLE_NAME);
        DynamoDbTableConfig siTableConfig = getTableConfig(dynamoDbTableConfigs, DynamoDBShipmentSi.TABLE_NAME);
        this.execute((client, dynamoDBMapper) -> {
            if (bookingTableConfig != null) {
                createTableAndWaitUntilActive(
                        client,
                        dynamoDBMapper,
                        DynamoDBShipmentBooking.class,
                        bookingTableConfig.getReadThroughput(),
                        bookingTableConfig.getWriteThroughput(),
                        bookingTableConfig.getGlobalSecondaryIndexes());
            }
            if (siTableConfig != null) {
                createTableAndWaitUntilActive(client,
                        dynamoDBMapper,
                        DynamoDBShipmentSi.class,
                        siTableConfig.getReadThroughput(),
                        siTableConfig.getWriteThroughput(),
                        siTableConfig.getGlobalSecondaryIndexes());
            }
        }, shipmentConfig.getDynamoDbConfig());
    }

    private DynamoDbTableConfig getTableConfig(List<DynamoDbTableConfig> dynamoDbTableConfigs, String tableName) {
        return dynamoDbTableConfigs.stream()
                .filter((DynamoDbTableConfig dynamoDbTableConfig) -> tableName.equals(dynamoDbTableConfig.getTableName()))
                .findFirst().orElse(null);
    }

}
