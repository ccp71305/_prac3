package com.inttra.mercury.rates.api.infrastructure.dropwizard;

import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoDbModule;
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
        new DynamoResourceCreator().createResources(new RatesBootstrapModule(config, null), new DynamoDbModule());
    }
}
