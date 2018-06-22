package com.inttra.mercury.booking.elasticsearch;

import java.io.IOException;

import javax.inject.Inject;

import org.eclipse.jetty.io.RuntimeIOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.util.JsonSupport;

import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Delete;
import io.searchbox.core.Get;
import io.searchbox.core.Index;

public class Indexer {

	private static final Logger logger = LoggerFactory.getLogger(Indexer.class);
	
	private JestClient jestClient;
	
	@Inject
	public Indexer(JestClient jestClient) {
		this.jestClient = jestClient;
	}
	
	public IndexedBooking index(Booking booking) {

		long start = System.currentTimeMillis();

		try { 
			IndexedBooking indexedBooking = new IndexedBooking(booking);

			String json = JsonSupport.toJson(indexedBooking);

			try {
				jestClient.execute(new Index.Builder(json)
						.index(ElasticsearchSupport.INDEX_NAME)
						.type(ElasticsearchSupport.BOOKING_MAPPING_NAME)
						.id(indexedBooking.getId())
						.build());
			} catch (IOException e) {
				throw new RuntimeIOException(e);
			}

			logger.info(String.format("Indexed booking %s", indexedBooking.getId()));

			return indexedBooking;

		}
		finally {

			long end = System.currentTimeMillis();
			logger.info(String.format("index() took %d ms", (end - start)));
		}	
	}
	
	public JestResult get(String bookingId) throws Exception {
		
		long start = System.currentTimeMillis();

		try {

			Get get = new Get.Builder(ElasticsearchSupport.INDEX_NAME, bookingId)
					.type(ElasticsearchSupport.BOOKING_MAPPING_NAME)
					.build();

			JestResult result = jestClient.execute(get);

			return result;

		}
		finally {
			
			long end = System.currentTimeMillis();
			logger.info(String.format("get() took %d ms", (end - start)));
			
		}
	}

	public JestResult delete(String id) {
		try {
			JestResult result = jestClient.execute(new Delete.Builder(id)
					.index(ElasticsearchSupport.INDEX_NAME)
					.type(ElasticsearchSupport.BOOKING_MAPPING_NAME)
					.build());
			logger.info(String.format("Deleted booking %s", id));
			return result;
		} catch (IOException e) {
			throw new RuntimeIOException(e);
		}
	}

}
