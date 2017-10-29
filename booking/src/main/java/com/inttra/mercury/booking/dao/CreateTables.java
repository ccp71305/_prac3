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
import com.inttra.mercury.booking.dynamodb.Expires;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.util.CollectionSupport;

import net.sourceforge.argparse4j.inf.ArgumentParser;
import net.sourceforge.argparse4j.inf.Namespace;

public class CreateTables extends AbstractDynamoCommand {
	
	private static final Logger logger = LoggerFactory.getLogger(CreateTables.class);
	
	@Override
	public String getDescription() {
		return "Create all of the booking DynamoDB tables";
	}
	
	@Override
	public void doCommand(AmazonDynamoDB client, Namespace ns) throws Exception {

		ProvisionedThroughput pt = new ProvisionedThroughput(ns.getLong("read_capacity_units"),  ns.getLong("write_capacity_units"));

		DynamoDBMapper mapper = DynamoSupport.newMapper(client, ns); 
		
		List<Class<?>> tables = CollectionSupport.list(Booking.class, BookingDetail.class);
		
		for (Class<?> table : tables) {
			DynamoDBTableMapper<?, ?, ?> ddtm = mapper.newTableMapper(table);
			if (ddtm.createTableIfNotExists(pt)) {
				String tableName = ddtm.describeTable().getTableName();
				logger.info(String.format("Created %s", tableName));
				try {
					if (Expires.class.isAssignableFrom(table)) {
						UpdateTimeToLiveRequest uttlr = new UpdateTimeToLiveRequest();
						uttlr.setTableName(ddtm.describeTable().getTableName());
						TimeToLiveSpecification ttls = new TimeToLiveSpecification();
						ttls.setAttributeName(Expires.EXPIRES_ON_ATTRIBUTE_NAME);
						ttls.setEnabled(true);
						uttlr.setTimeToLiveSpecification(ttls);
						client.updateTimeToLive(uttlr);
						logger.info(String.format("Set TTL on table %s", tableName));
					}
				}
				catch (Exception e) {
					logger.warn(String.format("Unable to set TTL on table %s", tableName));
				}
			}
			else {
				logger.warn(String.format("Table for class %s already exists, skipping", table));
			}
		}
		
		logger.info("Created tables");
	}
	
	@Override
	public ArgumentParser newArgumentParser() {
		ArgumentParser ap = super.newArgumentParser();
		ap.addArgument("-r", "--read-capacity-units").type(Long.class).setDefault(25L).help("Read capacity units for provisioned throughput");
		ap.addArgument("-w", "--write-capacity-units").type(Long.class).setDefault(25L).help("Write capacity units for provisioned throughput");
		return ap;
	}
	
	public static void main(String[] args) throws Exception {
		new CreateTables().doMain(args);
	}
	
}
