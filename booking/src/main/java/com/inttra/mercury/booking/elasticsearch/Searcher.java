package com.inttra.mercury.booking.elasticsearch;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.service.PlatformService;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.JsonSupport;

import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Get;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;

public class Searcher {

	public static final String LAST_MODIFIED_DATE_FIELD_NAME = "lastModifiedDateUtc";

	public static final String STATE_FIELD_NAME = "state";

	public static final String CARRIER_ID_FIELD_NAME = "carrierId";
	
	public static final String LAST_30_DAYS_BUCKET_NAME = "last30Days";
	
	public static final String LAST_30_60_DAYS_BUCKET_NAME = "last30To60Days";
	
	public static final String OLDER_THAN_60_DAYS_BUCKET_NAME = "olderThan60Days";

	private static final Logger logger = LoggerFactory.getLogger(Searcher.class);
	
	private PlatformService platformService;
	
	private JestClient jestClient;
	
	@Inject
	public Searcher(PlatformService platformService, JestClient jestClient) {
		this.platformService = platformService;
		this.jestClient = jestClient;
	}
	
	static final DateRangeAggregation newDateRangeAggregation(String field) {
		DateRangeAggregationRange last30Days = new DateRangeAggregationRange(LAST_30_DAYS_BUCKET_NAME, "now/d-30d", null);
		DateRangeAggregationRange last30To60Days = new DateRangeAggregationRange(LAST_30_60_DAYS_BUCKET_NAME, "now/d-60d", "now/d-30d");
		DateRangeAggregationRange olderThan60Days = new DateRangeAggregationRange(OLDER_THAN_60_DAYS_BUCKET_NAME, null, "now/d-60d");
		return new DateRangeAggregation(field, CollectionSupport.list(last30Days, last30To60Days, olderThan60Days));
	}

	static final Map<String, Aggregation> calcDefaultAggregations() {
		Map<String, Aggregation> defaultAggregations = new HashMap<String, Aggregation>();
		defaultAggregations.put(LAST_MODIFIED_DATE_FIELD_NAME, newDateRangeAggregation(LAST_MODIFIED_DATE_FIELD_NAME));
		defaultAggregations.put(STATE_FIELD_NAME, new TermsAggregation(STATE_FIELD_NAME));
		defaultAggregations.put(CARRIER_ID_FIELD_NAME, new TermsAggregation(CARRIER_ID_FIELD_NAME));
		return defaultAggregations;
	}
	
	public Optional<CompositeQuery> buildCompanyIdQuery(InttraPrincipal actor) {
		if (actor.getRoles().contains("BOOKING_ADMIN")) {
			return Optional.empty();
		}
		else {

			List<String> companyIds = platformService
					.getOrganizations(actor)
					.stream()
					.map(x -> x.getInttraCompanyId())
					.collect(Collectors.toList());

			return Optional.of(new CompositeQuery(new Bool(
					null, 
					companyIds
						.stream()
						.map(y -> new Term<String>("companyIds", y))
						.collect(Collectors.toList()),
					null)));
		}
	}
	
	public JestResult get(String bookingId) throws Exception {
		
		Get get = new Get.Builder(ElasticsearchSupport.INDEX_NAME, bookingId)
				.type(ElasticsearchSupport.BOOKING_MAPPING_NAME)
				.build();

		JestResult result = jestClient.execute(get);
		
		return result;
	}
	
	public SearchResult simpleSearch(InttraPrincipal actor, long from, long size, Optional<List<FieldSortSpec>> sort, String query) throws Exception {
		
		Optional<CompositeQuery> companyIds = buildCompanyIdQuery(actor);
		
		Query q;
		if (companyIds.isPresent()) {
			q = ElasticsearchSupport.booleanQuery(
					from, 
					size, 
					companyIds.get(), 
					new SimpleQueryString(query != null ? query : "", ElasticsearchSupport.SIMPLE_SEARCH_FIELDS));
		}
		else {
			q = ElasticsearchSupport.booleanQuery(
					from, 
					size, 
					new SimpleQueryString(query != null ? query : "", ElasticsearchSupport.SIMPLE_SEARCH_FIELDS));
		}

		q.setAggs(calcDefaultAggregations());
		
		sort.ifPresent(x -> q.setSort(new Sort(x)));
		
		String request = JsonSupport.toJson(q);
		
		logger.debug(request);

		SearchResult result = jestClient.execute(new Search.Builder(request)
                .addIndex(ElasticsearchSupport.INDEX_NAME)
                .addType(ElasticsearchSupport.BOOKING_MAPPING_NAME)
                .build());
		
		return result;
		
	}



}
