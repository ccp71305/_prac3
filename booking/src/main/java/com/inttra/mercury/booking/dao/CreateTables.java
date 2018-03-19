package com.inttra.mercury.booking.dao;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.model.ProvisionedThroughput;
import com.amazonaws.services.dynamodbv2.model.TimeToLiveSpecification;
import com.amazonaws.services.dynamodbv2.model.UpdateTimeToLiveRequest;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.dynamodb.Expires;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.carrierrule.model.CarrierRule;
import com.inttra.mercury.util.CollectionSupport;

import io.dropwizard.cli.ConfiguredCommand;
import io.dropwizard.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;




public class CreateTables extends ConfiguredCommand<BookingConfig> {

    private static final Logger logger = LoggerFactory.getLogger(CreateTables.class);

    public CreateTables() {
        super("create-tables", "Create all of the booking DynamoDB tables");
    }

    @Override
    protected void run(Bootstrap<BookingConfig> bootstrap, Namespace namespace,
                       BookingConfig bookingConfig) throws Exception {

        AmazonDynamoDB client = DynamoSupport.newClient(bookingConfig);

        ProvisionedThroughput pt = new ProvisionedThroughput(bookingConfig.getDynamoDbConfig().getReadCapacityUnits(),
                bookingConfig.getDynamoDbConfig().getWriteCapacityUnits());

        DynamoDBMapper mapper = DynamoSupport.newMapper(client, bookingConfig);

        List<Class<?>> tables = CollectionSupport.list(BookingDetail.class, CarrierRule.class);

        for (Class<?> table : tables) {
            DynamoDBTableMapper<?, ?, ?> tableMapper = mapper.newTableMapper(table);
            if (tableMapper.createTableIfNotExists(pt)) {
                String tableName = tableMapper.describeTable().getTableName();
                logger.info(String.format("Created %s", tableName));
                try {
                    if (Expires.class.isAssignableFrom(table)) {
                        UpdateTimeToLiveRequest updateTimeToLiveRequest = new UpdateTimeToLiveRequest();
                        updateTimeToLiveRequest.setTableName(tableMapper.describeTable().getTableName());
                        TimeToLiveSpecification timeToLiveSpecification = new TimeToLiveSpecification();
                        timeToLiveSpecification.setAttributeName(Expires.EXPIRES_ON_ATTRIBUTE_NAME);
                        timeToLiveSpecification.setEnabled(true);
                        updateTimeToLiveRequest.setTimeToLiveSpecification(timeToLiveSpecification);
                        client.updateTimeToLive(updateTimeToLiveRequest);
                        logger.info(String.format("Set TTL on table %s", tableName));
                    }
                } catch (Exception e) {
                    logger.warn(String.format("Unable to set TTL on table %s", tableName));
                }
            } else {
                logger.warn(String.format("Table for class %s already exists, skipping", table));
            }
        }

        logger.info("Created tables");
    }

}
