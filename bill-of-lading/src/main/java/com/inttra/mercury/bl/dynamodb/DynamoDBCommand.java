package com.inttra.mercury.bl.dynamodb;

import com.inttra.mercury.bl.config.BillOfLadingConfig;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.dynamo.respository.command.AbstractDynamoCommand;
import io.dropwizard.core.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;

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

            addGolbalSecondaryIndex(EblDocument.class,
                    dynamoDBMapper,
                    dynamoDBMapperConfig,
                    client,
                    5L,
                    5L,
                    EblDocument.getGSIProjections());

        }, config.getDynamoDbConfig());
    }
}
