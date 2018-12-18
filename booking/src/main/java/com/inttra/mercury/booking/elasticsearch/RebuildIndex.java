package com.inttra.mercury.booking.elasticsearch;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.PaginatedScanList;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.booking.config.BookingApplicationInjector;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.module.ApplicationConfigurationInjector;
import com.inttra.mercury.module.JerseyClientModule;

import io.dropwizard.cli.ConfiguredCommand;
import io.dropwizard.setup.Bootstrap;
import io.dropwizard.setup.Environment;
import net.sourceforge.argparse4j.inf.Namespace;

public class RebuildIndex extends ConfiguredCommand<BookingConfig> {

	private static final Logger logger = LoggerFactory.getLogger(CreateIndex.class);

	public RebuildIndex() {
		super("rebuild-index", "Rebuild the booking Elasticsearch index from DynamoDB");
	}
	
    @Override
    protected void run(Bootstrap<BookingConfig> bootstrap, Namespace namespace,
                       BookingConfig bookingConfig) throws Exception {
    	
    	Environment environment = new Environment(getName(), 
				bootstrap.getObjectMapper(), 
				bootstrap.getValidatorFactory().getValidator(), 
				bootstrap.getMetricRegistry(), 
				bootstrap.getClassLoader());
    	
    	Injector injector = Guice.createInjector(new BookingApplicationInjector(bookingConfig, environment),
    			new JerseyClientModule(bookingConfig, environment),
        		new ApplicationConfigurationInjector<>(bookingConfig, BookingConfig.class));
    	
    	Indexer indexer = injector.getInstance(Indexer.class);
    	
    	DynamoDBMapper mapper = injector.getInstance(DynamoDBMapper.class);
    	
    	PaginatedScanList<BookingDetail> results = mapper.scan(BookingDetail.class, new DynamoDBScanExpression());
    	
    	int count = 0;
    	int failed = 0;
    	
    	List<BookingDetail> details = new ArrayList<BookingDetail>();
    	for (BookingDetail result : results) {
    		if (details.isEmpty() || details.get(0).getBookingId().equals(result.getBookingId())) {
    			details.add(result);
    		}
    		else {
    			Booking booking = new Booking(details);
    			try {
    				indexer.index(booking);
        			count++;
    			} catch (Exception e) {
    				logger.error(String.format("Unable to reindex booking %s: %s", booking.getBookingId(), e.getMessage()), e);
        			failed++;
    			}
    			details.clear();
    		}
    	}
    	
    	if (!details.isEmpty()) {
			Booking booking = new Booking(details);
			try {
				indexer.index(booking);
				count++;
			} catch (Exception e) {
				logger.error(String.format("Unable to reindex booking %s: %s", booking.getInttraReferenceNumber(), e.getMessage()), e);
    			failed++;
			}
			details.clear();
    	}
    	
    	logger.info(String.format("Reindexed %d bookings from %d details; %d failed to reindex", count, results.size(), failed));
    	
    }
    
}
