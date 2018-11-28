package com.inttra.mercury.aw.uploads.infrastructure.dropwizard;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.aw.uploads.infrastructure.persistence.PersistenceModule;
import com.inttra.mercury.aw.uploads.infrastructure.persistence.TableCreator;
import io.dropwizard.cli.ConfiguredCommand;
import io.dropwizard.setup.Bootstrap;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.argparse4j.inf.Namespace;
import net.sourceforge.argparse4j.inf.Subparser;

@Slf4j
public class TableCreateCommand extends ConfiguredCommand<AwUploadsApplicationConfiguration> {
    private static final String COMMAND_NAME = "dynamo-create";

    public TableCreateCommand() {
        super(COMMAND_NAME, "Creates database resources.");
    }

    @Override
    public void configure(Subparser subparser) {
        super.configure(subparser);
    }

    @Override
    protected void run(
            Bootstrap<AwUploadsApplicationConfiguration> bootstrap,
            Namespace namespace,
            AwUploadsApplicationConfiguration configuration) {
        Injector injector = Guice.createInjector(
                new AwUploadsBootstrapModule(configuration, null),
                new PersistenceModule());

        new TableCreator(
                injector.getInstance(DynamoDBMapper.class),
                injector.getInstance(AmazonDynamoDB.class))
                .run();

        log.info("Finished " + COMMAND_NAME + " command.");
    }
}