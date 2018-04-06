package com.inttra.mercury.shipment.command;

import com.inttra.mercury.dynamo.respository.command.AbstractDynamoCommand;
import com.inttra.mercury.shipment.config.ShipmentConfig;
import com.inttra.mercury.shipment.model.DynamoDBShipment;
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

            // TODO : Add more command below such as index, tables etc.
            createTableAndWaitUntilActive(client, dynamoDBMapper, DynamoDBShipment.class);
        },
                config.getDynamoDbConfig()
        );
    }

}
