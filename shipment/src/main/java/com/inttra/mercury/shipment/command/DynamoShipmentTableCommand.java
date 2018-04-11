package com.inttra.mercury.shipment.command;

import com.inttra.mercury.dynamo.respository.command.AbstractDynamoCommand;
import com.inttra.mercury.shipment.config.ShipmentConfig;
import com.inttra.mercury.shipment.model.DynamoDBShipmentBooking;
import com.inttra.mercury.shipment.model.DynamoDBShipmentSi;
import io.dropwizard.setup.Bootstrap;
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
            Namespace namespace, ShipmentConfig config)
            throws InterruptedException {

        this.execute((client, dynamoDBMapper) -> {
            createTableAndWaitUntilActive(client, dynamoDBMapper, DynamoDBShipmentBooking.class);
            createTableAndWaitUntilActive(client, dynamoDBMapper, DynamoDBShipmentSi.class);
        },
                config.getDynamoDbConfig()
        );
    }

}
