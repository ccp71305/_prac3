package com.inttra.mercury.booking.dao;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.model.ResourceNotFoundException;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.util.CollectionSupport;

import net.sourceforge.argparse4j.inf.Namespace;

public class DeleteTables extends AbstractDynamoCommand {
	
	private static final Logger logger = LoggerFactory.getLogger(DeleteTables.class);
	
	@Override
	public String getDescription() {
		return "Delete all of the booking DynamoDB tables";
	}
	
	@Override
	public void doCommand(AmazonDynamoDB client, Namespace ns) throws Exception {
		
		DynamoDBMapper mapper = DynamoSupport.newMapper(client, ns);
		
		List<Class<?>> tables = CollectionSupport.list(BookingDetail.class, Booking.class);
		
		for (Class<?> table : tables) {
			DynamoDBTableMapper<?, ?, ?> ddtm = mapper.newTableMapper(table);
			try {
				String tableName = ddtm.describeTable().getTableName();
				ddtm.deleteTableIfExists();
				logger.info(String.format("Deleted table %s", tableName));
			}
			catch (ResourceNotFoundException e) {
				logger.warn(String.format("Table for class %s not found, skipping", table));
			}
		}
		
		logger.info("Deleted tables");
	}

	public static void main(String[] args) throws Exception {
		new DeleteTables().doMain(args);
	}

}
