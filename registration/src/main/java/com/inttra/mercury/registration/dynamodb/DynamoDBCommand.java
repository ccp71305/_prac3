package com.inttra.mercury.registration.dynamodb;

import com.inttra.mercury.dynamo.respository.TimeToLive;
import com.inttra.mercury.dynamo.respository.command.AbstractDynamoCommand;
import com.inttra.mercury.registration.config.RegistrationConfig;
import com.inttra.mercury.registration.model.RegistrationDetail;
import io.dropwizard.core.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;

import java.util.function.Predicate;

public class DynamoDBCommand extends AbstractDynamoCommand<RegistrationConfig> {

    public DynamoDBCommand() {
        super();
    }

    @Override
    protected void run(Bootstrap<RegistrationConfig> bootstrap, Namespace namespace, RegistrationConfig registrationConfig) throws Exception {
        this.execute((client, dynamoDBMapper, dynamoDBMapperConfig) -> {

            createTableAndWaitUntilActive(client,
                    dynamoDBMapper,
                    RegistrationDetail.class,
                    registrationConfig.getDynamoDbConfig().getReadCapacityUnits(),
                    registrationConfig.getDynamoDbConfig().getWriteCapacityUnits(),
                    RegistrationDetail.getGSIProjections());
            addGolbalSecondaryIndex(RegistrationDetail.class,
                    dynamoDBMapper,
                    dynamoDBMapperConfig,
                    client,
                    10L,
                    10L,
                    RegistrationDetail.getGSIProjections());
            Predicate<Class<TimeToLive>> checkForTTL = ttlClazz -> ttlClazz.isAssignableFrom(RegistrationDetail.class);
            enableTimeToLive(client, dynamoDBMapper, RegistrationDetail.class, checkForTTL, TimeToLive.EXPIRES_ON_ATTRIBUTE_NAME);
            enableTableStreaming(client, dynamoDBMapper, RegistrationDetail.class);

        }, registrationConfig.getDynamoDbConfig());
    }
}
