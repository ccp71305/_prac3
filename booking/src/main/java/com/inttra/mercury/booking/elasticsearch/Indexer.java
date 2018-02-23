package com.inttra.mercury.booking.elasticsearch;

import javax.inject.Inject;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.util.JsonSupport;

import io.searchbox.client.JestClient;
import io.searchbox.core.Index;

public class Indexer {

	private static final ObjectMapper om = JsonSupport.newObjectMapper();
	
	private JestClient jestClient;
	
	@Inject
	public Indexer(JestClient jestClient) {
		this.jestClient = jestClient;
	}
	
	public void index(Booking booking) throws Exception {
		
		IndexedBooking source = new IndexedBooking(booking);
		
		jestClient.execute(new Index.Builder(JsonSupport.toJson(om, source))
				.index(ElasticsearchSupport.INDEX_NAME)
				.type(ElasticsearchSupport.BOOKING_MAPPING_NAME)
				.id(booking.getBookingId())
				.build());
	}

}
