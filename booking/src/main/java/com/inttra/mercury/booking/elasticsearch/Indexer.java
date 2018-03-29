package com.inttra.mercury.booking.elasticsearch;

import javax.inject.Inject;

import org.eclipse.jetty.io.RuntimeIOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.util.JsonSupport;

import io.searchbox.client.JestClient;
import io.searchbox.core.Index;

import java.io.IOException;

public class Indexer {

	private static final Logger logger = LoggerFactory.getLogger(Indexer.class);
	
	private JestClient jestClient;
	
	@Inject
	public Indexer(JestClient jestClient) {
		this.jestClient = jestClient;
	}
	
	public IndexedBooking index(Booking booking) {
		
		IndexedBooking indexedBooking = new IndexedBooking(booking);

		String json = JsonSupport.toJson(indexedBooking);

		try {
			jestClient.execute(new Index.Builder(json)
                    .index(ElasticsearchSupport.INDEX_NAME)
                    .type(ElasticsearchSupport.BOOKING_MAPPING_NAME)
                    .id(booking.getBookingId())
                    .build());
		} catch (IOException e) {
			throw new RuntimeIOException(e);
		}

		logger.info(String.format("Indexed booking %s", indexedBooking.getId()));
		
		return indexedBooking;
		
	}

}
