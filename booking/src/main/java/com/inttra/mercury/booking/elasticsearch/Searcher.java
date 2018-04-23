package com.inttra.mercury.booking.elasticsearch;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.inject.Inject;

import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.util.CollectionSupport;

import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.util.JsonSupport;

import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Get;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;

public class Searcher {

	public static final String LAST_MODIFIED_DATE_FIELD_NAME = "lastModifiedDateUtc";

	public static final String STATE_FIELD_NAME = "state";

	public static final String CARRIER_ID_AND_NAME_FIELD_NAME = "carrierIdAndName";
	
	public static final String LAST_15_DAYS_BUCKET_NAME = "last15Days";
	
	public static final String LAST_30_DAYS_BUCKET_NAME = "last30Days";
	
	public static final String LAST_60_DAYS_BUCKET_NAME = "last60Days";
	
	public static final String INTTRA_REFERENCE_NUMBER_FIELD_NAME = "inttraReferenceNumber";

	private static final Logger logger = LoggerFactory.getLogger(Searcher.class);

	private NetworkParticipantService networkParticipantService;

	private JestClient jestClient;
	
	@Inject
	public Searcher(NetworkParticipantServiceImpl networkParticipantService, JestClient jestClient) {
		this.networkParticipantService = networkParticipantService;
		this.jestClient = jestClient;
	}
	
	static final DateRangeAggregation newDateRangeAggregation(String field) {
		DateRangeAggregationRange last15Days = new DateRangeAggregationRange(LAST_15_DAYS_BUCKET_NAME, "now/d-15d", null);
		DateRangeAggregationRange last30Days = new DateRangeAggregationRange(LAST_30_DAYS_BUCKET_NAME, "now/d-30d", null);
		DateRangeAggregationRange last60Days = new DateRangeAggregationRange(LAST_60_DAYS_BUCKET_NAME, "now/d-60d", null);
		return new DateRangeAggregation(field, CollectionSupport.list(last15Days, last30Days, last60Days));
	}

	static final Map<String, Aggregation> calcDefaultAggregations() {
		Map<String, Aggregation> defaultAggregations = new HashMap<String, Aggregation>();
		defaultAggregations.put(LAST_MODIFIED_DATE_FIELD_NAME, newDateRangeAggregation(LAST_MODIFIED_DATE_FIELD_NAME));
		defaultAggregations.put(STATE_FIELD_NAME, new TermsAggregation(STATE_FIELD_NAME));
		TermsAggregation carrierIdAggregation = new TermsAggregation(CARRIER_ID_AND_NAME_FIELD_NAME);
		carrierIdAggregation.setSize(100);
		defaultAggregations.put(CARRIER_ID_AND_NAME_FIELD_NAME, carrierIdAggregation);
		return defaultAggregations;
	}
	
	public Optional<CompositeQuery> buildCompanyIdQuery(InttraPrincipal actor) {
		if (actor.getRoles().contains("BOOKING_ADMIN")) {
			return Optional.empty();
		}
		else {

			List<String> companyIds = networkParticipantService
					.getOrganizations(actor.getCompanyId().toString())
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
	
	private SearchResult doSearch(InttraPrincipal actor, long from, long size, Optional<List<FieldSortSpec>> sort, QueryComponent<?> must) throws Exception {
		
		Optional<CompositeQuery> companyIds = buildCompanyIdQuery(actor);
		
		Query q;
		if (companyIds.isPresent()) {
			q = ElasticsearchSupport.booleanQuery(
					from, 
					size, 
					companyIds.get(), 
					must);
		}
		else {
			q = ElasticsearchSupport.booleanQuery(
					from, 
					size, 
					must);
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
	
	public SearchResult simpleSearch(InttraPrincipal actor, long from, long size, Optional<List<FieldSortSpec>> sort, String query) throws Exception {
		return doSearch(actor, from, size, sort, new SimpleQueryString(query != null ? query : "", ElasticsearchSupport.SIMPLE_SEARCH_FIELDS));
	}

	public SearchResult findByInttraReferenceNumber(InttraPrincipal actor, String inttraReferenceNumber) throws Exception {
		return doSearch(actor, 0, 1, Optional.empty(), new Term<String>(INTTRA_REFERENCE_NUMBER_FIELD_NAME, inttraReferenceNumber));
	}

}
