package com.inttra.mercury.shipment.command;

import com.amazonaws.services.simplesystemsmanagement.model.Command;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import com.inttra.mercury.shipment.config.ShipmentConfig;
import io.dropwizard.setup.Bootstrap;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import net.sourceforge.argparse4j.inf.Namespace;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 *
 *
 */
@RunWith(JMockit.class)
public class DynamoShipmentTableCommandTest {

    @Mocked
    private Namespace namespace;

    @Mocked
    private Bootstrap<ShipmentConfig> bootstrap;

    @Mocked
    private DynamoShipmentTableCommand dynamoShipmentTableCommand;

    ;

    public DynamoShipmentTableCommandTest() {
    }

    /**
     * Test of run method, of class DynamoShipmentTableCommand.
     */
    @Test
    public void testRun() throws Exception {
        System.out.println("testRun");
        ShipmentConfig config = new ShipmentConfig();

        new MockUp<DynamoShipmentTableCommand>() {
            @Mock
            void execute(Command command, DynamoDbConfig dynamoDbConfig) {
            }
        };
        dynamoShipmentTableCommand.run(bootstrap, namespace, config);
    }

}
