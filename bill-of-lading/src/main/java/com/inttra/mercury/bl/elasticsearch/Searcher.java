package com.inttra.mercury.bl.elasticsearch;

import com.google.gson.Gson;
import com.inttra.mercury.bl.elasticsearch.query.Bool;
import com.inttra.mercury.bl.elasticsearch.query.FieldSortSpec;
import com.inttra.mercury.bl.elasticsearch.query.Query;
import com.inttra.mercury.bl.elasticsearch.query.Sort;
import com.inttra.mercury.bl.elasticsearch.query.SortOrder;
import com.inttra.mercury.bl.elasticsearch.query.Term;
import com.inttra.mercury.util.JsonSupport;
import io.searchbox.action.Action;
import io.searchbox.client.JestClient;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import jakarta.inject.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class Searcher {
	private static final Logger logger = LoggerFactory.getLogger(Searcher.class);

	public static final Sort DEFAULT_SORT = new Sort(new FieldSortSpec("lastModifiedDateUtc", SortOrder.desc));

	private final JestClient jestClient;

	@Inject
	public Searcher(JestClient jestClient) {
		this.jestClient = jestClient;
	}

	public SearchResult findBooking(String billOfLadingNumber, String carrierScac) {
		try {
			logger.info("Finding confirmed booking with {}, {}", billOfLadingNumber, carrierScac);
			Bool bool = new Bool();
			bool.setMust(List.of(
					new Term<>("billOfLadingNumbers", billOfLadingNumber),
					new Term<>("carrierScac", carrierScac),
					new Term<>("state", "Confirmed")
				));
			Query query = new Query(0, 1, bool);
			query.setSort(DEFAULT_SORT);
			Action<SearchResult> action = new Search.Builder(JsonSupport.toJson(query))
					.addIndex("booking")
					.addType("Booking")
					.build();
			return jestClient.execute(action);
		} catch (Exception e) {
			logger.error("Elastic search failed: {}", billOfLadingNumber, e);
			SearchResult ret = new SearchResult((new Gson()));
			ret.setSucceeded(false);
			ret.setResponseCode(500);
			return ret;
		}
	}

}
