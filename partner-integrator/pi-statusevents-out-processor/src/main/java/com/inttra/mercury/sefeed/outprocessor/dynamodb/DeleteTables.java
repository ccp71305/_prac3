package com.inttra.mercury.sefeed.outprocessor.dynamodb;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.model.ResourceNotFoundException;
import com.inttra.mercury.common.dynamodb.DynamoSupport;
import com.inttra.mercury.sefeed.outprocessor.config.StatusEventPIApplicationConfig;
import com.inttra.mercury.sefeed.outprocessor.dao.CContainerEvent;
import com.inttra.mercury.util.CollectionSupport;
import io.dropwizard.cli.ConfiguredCommand;
import io.dropwizard.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;


public class DeleteTables extends ConfiguredCommand<StatusEventPIApplicationConfig> {

    private static final Logger logger = LoggerFactory.getLogger(DeleteTables.class);

    public DeleteTables() {
        super("delete-tables", "Delete all of the booking DynamoDB tables");
    }

    @Override
    protected void run(Bootstrap<StatusEventPIApplicationConfig> bootstrap, Namespace namespace,
                       StatusEventPIApplicationConfig bookingConfig) throws Exception {

        AmazonDynamoDB client = DynamoSupport.newClient(bookingConfig.getDynamoDbConfig());

        DynamoDBMapper mapper = DynamoSupport.newMapper(client, bookingConfig.getDynamoDbConfig());

        List<Class<?>> tables = CollectionSupport.list(CContainerEvent.class);

        for (Class<?> table : tables) {
            DynamoDBTableMapper<?, ?, ?> tableMapper = mapper.newTableMapper(table);
            try {
                String tableName = tableMapper.describeTable().getTableName();
                tableMapper.deleteTableIfExists();
                logger.info(String.format("Deleted table %s", tableName));
            } catch (ResourceNotFoundException e) {
                logger.warn(String.format("Table for class %s not found, skipping", table));
            }
        }

        logger.info("Deleted tables");
    }

}
