package com.inttra.mercury.dynamodb;

import com.inttra.mercury.NetworkServicesConfig;
import com.inttra.mercury.dynamo.respository.command.AbstractDynamoCommand;
import com.inttra.mercury.emailservice.model.BlacklistedEmail;
import com.inttra.mercury.subscriptions.model.Subscription;
import io.dropwizard.setup.Bootstrap;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.argparse4j.inf.Namespace;

@Slf4j
public class DynamoTableCommand extends AbstractDynamoCommand<NetworkServicesConfig> {

    public DynamoTableCommand() {
        super();
    }

    @Override
    public void run(
        Bootstrap<NetworkServicesConfig> bootstrap,
        Namespace namespace, NetworkServicesConfig config)
        throws InterruptedException {

        this.execute((client, dynamoDBMapper) -> {

                // TODO : Add more command below such as index, tables etc.
                createTableAndWaitUntilActive(client, dynamoDBMapper, Subscription.class);
                createTableAndWaitUntilActive(client, dynamoDBMapper, BlacklistedEmail.class);
            },
            config.getDynamoDbConfig()
        );
    }

}
