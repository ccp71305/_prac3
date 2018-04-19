package com.inttra.mercury.booking.service;

import javax.inject.Inject;

import com.inttra.mercury.booking.config.ElasticsearchConfig;
import com.inttra.mercury.booking.elasticsearch.Indexer;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.validation.ValidationContext;

public class BookingEventRelay {

	private Indexer indexer;
	
	private ElasticsearchConfig elasticsearchConfig;
	
	@Inject
    public BookingEventRelay(Indexer indexer, ElasticsearchConfig elasticsearchConfig) {
		this.indexer = indexer;
		this.elasticsearchConfig = elasticsearchConfig;
	}

    public void bookingWasUpdated(Booking booking, ValidationContext context) {
    	if (elasticsearchConfig.isIndexingEnabled()) {
    		// XXX first-pass at writing to index; will move to DynamoDB trigger
    		indexer.index(booking, context);
    	}
    }

    public void bookingWasCreated(Booking booking, ValidationContext context) {
    	if (elasticsearchConfig.isIndexingEnabled()) {
    		// XXX first-pass at writing to index; will move to DynamoDB trigger
    		indexer.index(booking, context);
    	}
    }
    
}
