package com.inttra.mercury.sefeed.outprocessor.command;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.model.ResourceNotFoundException;
import com.inttra.mercury.common.dynamodb.DynamoSupport;
import com.inttra.mercury.common.vo.ContainerEvent;
import com.inttra.mercury.sefeed.outprocessor.config.SEFeedApplicationConfig;
import com.inttra.mercury.util.CollectionSupport;
import io.dropwizard.core.cli.ConfiguredCommand;
import io.dropwizard.core.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;


public class DeleteTables extends ConfiguredCommand<SEFeedApplicationConfig> {

    private static final Logger logger = LoggerFactory.getLogger(DeleteTables.class);

    public DeleteTables() {
        super("delete-tables", "Delete all of the booking DynamoDB tables");
    }

    @Override
    protected void run(Bootstrap<SEFeedApplicationConfig> bootstrap, Namespace namespace,
                       SEFeedApplicationConfig bookingConfig) throws Exception {

        AmazonDynamoDB client = DynamoSupport.newClient(bookingConfig.getDynamoDbConfig());

        DynamoDBMapper mapper = DynamoSupport.newMapper(client, bookingConfig.getDynamoDbConfig());

        List<Class<?>> tables = CollectionSupport.list(ContainerEvent.class);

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
