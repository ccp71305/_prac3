package com.inttra.mercury.booking.dynamodb;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.model.ResourceNotFoundException;
import com.inttra.mercury.booking.carrierrule.model.CarrierRule;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.rapidreservation.model.RapidReservation;
import com.inttra.mercury.booking.template.model.TemplateSummary;
import com.inttra.mercury.booking.util.SequenceId;
import com.inttra.mercury.booking.util.UniqueId;
import com.inttra.mercury.containertracking.model.ContainerTrackingEvent;
import com.inttra.mercury.util.CollectionSupport;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.dropwizard.cli.ConfiguredCommand;
import io.dropwizard.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;



public class DeleteTables extends ConfiguredCommand<BookingConfig> {

    private static final Logger logger = LoggerFactory.getLogger(DeleteTables.class);

    public DeleteTables() {
        super("delete-tables", "Delete all of the booking DynamoDB tables");
    }

    @Override
    protected void run(Bootstrap<BookingConfig> bootstrap, Namespace namespace,
                       BookingConfig bookingConfig) throws Exception {

        AmazonDynamoDB client = DynamoSupport.newClient(bookingConfig.getDynamoDbConfig());

        DynamoDBMapper mapper = DynamoSupport.newMapper(client, bookingConfig.getDynamoDbConfig());

        List<Class<?>> tables = CollectionSupport.list(BookingDetail.class, CarrierRule.class,
            UniqueId.class, ContainerTrackingEvent.class, RapidReservation.class, TemplateSummary.class, SequenceId.class);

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
