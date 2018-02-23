package com.inttra.mercury.booking.service;

import javax.inject.Inject;

import com.inttra.mercury.booking.elasticsearch.Indexer;
import com.inttra.mercury.booking.model.Booking;

public class BookingEventRelay {

	// XXX remove when Elasticsearch environments are provisioned
	private static final boolean enabled = false;
	
	private Indexer indexer;
	
	@Inject
    public BookingEventRelay(Indexer indexer) {
		this.indexer = indexer;
	}

    public void bookingWasUpdated(Booking booking) throws Exception {
    	if (enabled) {
    		// XXX first-pass at writing to index; will move to DynamoDB trigger
    		indexer.index(booking);
    	}
    }

    public void bookingWasCreated(Booking booking) throws Exception {
    	if (enabled) {
    		// XXX first-pass at writing to index; will move to DynamoDB trigger
    		indexer.index(booking);
    	}
    }
    
}
