package com.inttra.mercury.bl.dynamodb;

import com.inttra.mercury.bl.config.BillOfLadingConfig;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.dynamo.respository.TimeToLive;
import com.inttra.mercury.dynamo.respository.command.AbstractDynamoCommand;
import io.dropwizard.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;

import java.util.function.Predicate;

public class DynamoDBCommand extends AbstractDynamoCommand<BillOfLadingConfig> {

    public DynamoDBCommand() {
        super();
    }

    @Override
    protected void run(Bootstrap<BillOfLadingConfig> bootstrap, Namespace namespace, BillOfLadingConfig config) throws Exception {
        this.execute((client, dynamoDBMapper, dynamoDBMapperConfig) -> {

            createTableAndWaitUntilActive(client,
                    dynamoDBMapper,
                    EblDocument.class,
                    config.getDynamoDbConfig().getReadCapacityUnits(),
                    config.getDynamoDbConfig().getWriteCapacityUnits(),
                    EblDocument.getGSIProjections());

        }, config.getDynamoDbConfig());
    }
}
