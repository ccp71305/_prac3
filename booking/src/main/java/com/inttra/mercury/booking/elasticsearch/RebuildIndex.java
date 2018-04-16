package com.inttra.mercury.booking.elasticsearch;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedScanList;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.config.ElasticsearchConfig;
import com.inttra.mercury.booking.dynamodb.DynamoSupport;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.module.JestModule;

import io.dropwizard.cli.ConfiguredCommand;
import io.dropwizard.setup.Bootstrap;
import io.searchbox.client.JestClient;
import net.sourceforge.argparse4j.inf.Namespace;

public class RebuildIndex extends ConfiguredCommand<BookingConfig> {

	private static final Logger logger = LoggerFactory.getLogger(CreateIndex.class);

	public RebuildIndex() {
		super("rebuild-index", "Rebuild the booking Elasticsearch index from DynamoDB");
	}
	
    @Override
    protected void run(Bootstrap<BookingConfig> bootstrap, Namespace namespace,
                       BookingConfig bookingConfig) throws Exception {
    	
    	ElasticsearchConfig elasticConfig = bookingConfig.getElasticsearchConfig();
    	
    	JestClient jest = JestModule.newClient(elasticConfig);
    	
    	Indexer indexer = new Indexer(jest);
    	
    	AmazonDynamoDB dynamo = DynamoSupport.newClient(bookingConfig.getDynamoDbConfig());

    	DynamoDBMapper mapper = DynamoSupport.newMapper(dynamo, bookingConfig.getDynamoDbConfig());
    	
    	PaginatedScanList<BookingDetail> results = mapper.scan(BookingDetail.class, new DynamoDBScanExpression());
    	
    	int count = 0;
    	
    	List<BookingDetail> details = new ArrayList<BookingDetail>();
    	for (BookingDetail result : results) {
    		if (details.isEmpty() || details.get(0).getBookingId().equals(result.getBookingId())) {
    			details.add(result);
    		}
    		else {
    			Booking booking = new Booking(details);
    			indexer.index(booking, null); // XXX
    			details.clear();
    			count++;
    		}
    	}
    	
    	if (!details.isEmpty()) {
			Booking booking = new Booking(details);
			indexer.index(booking, null);
			details.clear();
			count++;
    	}
    	
    	logger.info(String.format("Reindexed %d bookings from %d details", count, results.size()));
    	
    }

}
