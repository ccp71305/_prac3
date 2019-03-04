package com.inttra.mercury.rates.api.infrastructure.dropwizard;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.atlantida.persistence.DynamoClientModule;
import com.inttra.mercury.rates.api.infrastructure.persistence.SearchHistoryResourceCreator;
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoResourceCreator;
import io.dropwizard.cli.ConfiguredCommand;
import io.dropwizard.setup.Bootstrap;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.argparse4j.inf.Namespace;
import net.sourceforge.argparse4j.inf.Subparser;

@Slf4j
public class DynamoTableCommand extends ConfiguredCommand<RatesApplicationConfig> {

    public DynamoTableCommand() {
        super("dynamo-create", "Create DynamoDb resources.");
    }

    @Override
    public void configure(Subparser subparser) {
        super.configure(subparser);
    }

    @Override
    protected void run(Bootstrap<RatesApplicationConfig> bootstrap,
                       Namespace namespace, RatesApplicationConfig config) {
        Injector injector = Guice.createInjector(new DynamoClientModule(config.getDynamoDbOptions()));
        new DynamoResourceCreator().createResources(
                injector.getInstance(AmazonDynamoDB.class),
                config.getDynamoDbOptions().getTablesPrefix()
        );
        new SearchHistoryResourceCreator().createResource(
                injector.getInstance(AmazonDynamoDB.class),
                config.getDynamoDbOptions().getTablesPrefix()
        );
    }
}
