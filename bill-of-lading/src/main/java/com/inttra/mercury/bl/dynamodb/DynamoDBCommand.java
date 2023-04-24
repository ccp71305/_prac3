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
    protected void run(Bootstrap<BillOfLadingConfig> bootstrap, Namespace namespace, BillOfLadingConfig registrationConfig) throws Exception {
        this.execute((client, dynamoDBMapper, dynamoDBMapperConfig) -> {

            createTableAndWaitUntilActive(client,
                    dynamoDBMapper,
                    EblDocument.class,
                    registrationConfig.getDynamoDbConfig().getReadCapacityUnits(),
                    registrationConfig.getDynamoDbConfig().getWriteCapacityUnits(),
                    EblDocument.getGSIProjections());
            addGolbalSecondaryIndex(EblDocument.class,
                    dynamoDBMapper,
                    dynamoDBMapperConfig,
                    client,
                    5L,
                    5L,
                    EblDocument.getGSIProjections());
            Predicate<Class<TimeToLive>> checkForTTL = ttlClazz -> ttlClazz.isAssignableFrom(EblDocument.class);
            enableTimeToLive(client, dynamoDBMapper, EblDocument.class, checkForTTL, TimeToLive.EXPIRES_ON_ATTRIBUTE_NAME);
            enableTableStreaming(client, dynamoDBMapper, EblDocument.class);

        }, registrationConfig.getDynamoDbConfig());
    }
}
