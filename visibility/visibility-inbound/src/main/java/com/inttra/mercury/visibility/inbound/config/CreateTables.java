package com.inttra.mercury.visibility.inbound.config;

import io.dropwizard.core.cli.ConfiguredCommand;
import io.dropwizard.core.setup.Bootstrap;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.argparse4j.inf.Namespace;

@Slf4j
public class CreateTables extends ConfiguredCommand<VisibilityInboundApplicationConfig> {
    private DynamoContainerEventsTableCommand containerEventsTable;
    private DynamoContainerEventsOutboundTableCommand containerEventsOutboundTable;
    private DynamoContainerEventsPendingTableCommand containerEventsPendingTable;
    public CreateTables() {
        super("create-tables", "Create all tables for Container Events");
    }

    @Override
    public void run(Bootstrap<VisibilityInboundApplicationConfig> bootstrap,
                    Namespace namespace,
                    VisibilityInboundApplicationConfig applicationConfig) throws InterruptedException {
        log.info("Starting creating containerEventsTable");
        containerEventsTable = new DynamoContainerEventsTableCommand();
        containerEventsTable.run(bootstrap, namespace, applicationConfig);
        log.info("Done creating containerEventsTable");

        log.info("Starting creating containerEventsOutboundTable");
        containerEventsOutboundTable = new DynamoContainerEventsOutboundTableCommand();
        containerEventsOutboundTable.run(bootstrap, namespace, applicationConfig);
        log.info("Done creating containerEventsOutboundTable");

        log.info("Starting creating containerEventsPendingTable");
        containerEventsPendingTable = new DynamoContainerEventsPendingTableCommand();
        containerEventsPendingTable.run(bootstrap, namespace, applicationConfig);
        log.info("Done creating containerEventsPendingTable");
    }

}
