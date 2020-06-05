package com.inttra.mercury.booking.elasticsearch;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.util.JsonSupport;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Delete;
import io.searchbox.core.DocumentResult;
import io.searchbox.core.Get;
import io.searchbox.core.Index;
import io.searchbox.params.Parameters;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.jetty.io.RuntimeIOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.io.IOException;


@Slf4j
public class Indexer {

	private static final Logger logger = LoggerFactory.getLogger(Indexer.class);

	private JestClient jestClient;

	@Inject
	public Indexer(JestClient jestClient) {
		this.jestClient = jestClient;
	}

	@Timed
	public IndexedBooking index(Booking booking) {

		IndexedBooking indexedBooking = new IndexedBooking(booking);

		IndexedComplianceRisk indexedComplianceRisk = getIndexedComplianceRisk(indexedBooking, booking);
		indexedBooking.setComplianceRisk(indexedComplianceRisk.getComplianceRisk());

		String json = JsonSupport.toJson(indexedBooking);

		try {
			Index.Builder builder = new Index.Builder(json)
					.index(ElasticsearchSupport.INDEX_NAME)
					.type(ElasticsearchSupport.BOOKING_MAPPING_NAME)
					.id(indexedBooking.getId());
			if (indexedComplianceRisk.getVersionId() != null) {
				builder.setParameter(Parameters.VERSION, indexedComplianceRisk.getVersionId()); //optimistic locking impl;
			} else if (indexedComplianceRisk.getBkIndexFound() != null && indexedComplianceRisk.getBkIndexFound() == false) {
				builder.setParameter(Parameters.OP_TYPE, "create"); //will fail if a record already exist
			}

			JestResult result = jestClient.execute(builder.build());

			if (result != null && !result.isSucceeded() && result.getResponseCode() == 409) {
				log.error(String.format("Conflict while updating ES Record inttraReference : %s , Result : %s",
						booking.getInttraReferenceNumber(), result));
				throw new RuntimeIOException("Retry again...Conflict!!!");
			}
		} catch (IOException e) {
			throw new RuntimeIOException(e);
		}

		logger.info(String.format("Indexed booking %s", indexedBooking.getId()));

		return indexedBooking;

	}

	@Timed
	public JestResult get(String bookingId) throws Exception {

		Get get = new Get.Builder(ElasticsearchSupport.INDEX_NAME, bookingId)
				.type(ElasticsearchSupport.BOOKING_MAPPING_NAME)
				.build();

		JestResult result = jestClient.execute(get);

		return result;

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

	private IndexedComplianceRisk getIndexedComplianceRisk(IndexedBooking indexedBooking, Booking booking) {
		IndexedComplianceRisk indexedComplianceRisk = new IndexedComplianceRisk();
		try {
			Get get = new Get.Builder(ElasticsearchSupport.INDEX_NAME, indexedBooking.getId())
					.type(ElasticsearchSupport.BOOKING_MAPPING_NAME)
					.build();

			DocumentResult result = jestClient.execute(get);

			if (result != null && result.isSucceeded()) {
				indexedComplianceRisk = result.getSourceAsObject(IndexedComplianceRisk.class);
				indexedComplianceRisk.setVersionId(result.getVersion());
				indexedComplianceRisk.setBkIndexFound(true);
			} else if (result != null && !result.isSucceeded() && result.getResponseCode() == 404) {
				indexedComplianceRisk.setBkIndexFound(false);
			} else {
				log.error("Request Failed: " +
						result != null && !result.isSucceeded() ? result.getJsonString() : "Results null"
				);
			}
		} catch (IOException ex) {
			//ignore, No Retry, ComplianceRisk Value could get overwritten
			log.error("Error during GET inttraReference :" + booking.getInttraReferenceNumber(), ex);
		}
		return indexedComplianceRisk;
	}
}

@Data
class IndexedComplianceRisk {
	private Boolean complianceRisk;
	private Long versionId;
	private Boolean bkIndexFound;
}