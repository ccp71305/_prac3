package com.inttra.mercury.booking.elasticsearch;

import com.codahale.metrics.annotation.Timed;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.util.JsonSupport;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Delete;
import io.searchbox.core.DocumentResult;
import io.searchbox.core.Get;
import io.searchbox.core.Index;
import io.searchbox.params.Parameters;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.jetty.io.RuntimeIOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.inject.Inject;
import java.io.IOException;

import static com.inttra.mercury.booking.elasticsearch.ElasticsearchSupport.COMPLIANCE_RISK_ES_FIELD;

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
		Long versionId = null;
		boolean isNew = false;
		// Get the Compliance Risk data from the existing ES BK Record to add to the new Index
		// Else the Compliance Risk data will get overwritten.
		try {
			Get get = new Get.Builder(ElasticsearchSupport.INDEX_NAME, indexedBooking.getId())
					.type(ElasticsearchSupport.BOOKING_MAPPING_NAME)
					.build();
			DocumentResult getResult = jestClient.execute(get);
			if(getResult != null && getResult.isSucceeded()) {
				JsonElement complianceRiskJsonObj = ((JsonObject)getResult.getJsonObject().get("_source")).get(COMPLIANCE_RISK_ES_FIELD);
				Boolean complianceRisk = complianceRiskJsonObj != null? complianceRiskJsonObj.getAsBoolean() : null;
				if(complianceRisk != null)
					indexedBooking.setComplianceRisk(complianceRisk);
				versionId = getResult.getVersion();
			} else if(getResult != null && !getResult.isSucceeded() && getResult.getResponseCode() == 404){
				isNew = true; //No Booking Record found, No version Id
			}
		} catch(IOException ex) {
			//ignore, No Retry, ComplianceRisk Value could get overwritten
			log.error("Error during GET inttraReference :" + booking.getInttraReferenceNumber(), ex);
		}

		String json = JsonSupport.toJson(indexedBooking);

		try {
			Index.Builder builder = new Index.Builder(json)
					.index(ElasticsearchSupport.INDEX_NAME)
					.type(ElasticsearchSupport.BOOKING_MAPPING_NAME)
					.id(indexedBooking.getId());
			if (versionId != null) {
				builder.setParameter(Parameters.VERSION, versionId); //Optimistic Locking Impl;
			} else if (isNew){
				builder.setParameter(Parameters.OP_TYPE, "create"); //Will fail if a record already exist
			}

			JestResult result = jestClient.execute(builder.build());

			if(result!= null && !result.isSucceeded() && result.getResponseCode() ==409){
				log.error(String.format("Conflict while updating ES Record inttraReference : %s , Result : %s",
						booking.getInttraReferenceNumber() , result.getSourceAsString()));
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

}
