package com.inttra.mercury.booking.elasticsearch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.resources.FilterMode;
import com.inttra.mercury.booking.resources.SearchFilters;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.JsonSupport;

import io.searchbox.client.JestClient;
import io.searchbox.client.JestResult;
import io.searchbox.core.Get;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;

public class Searcher {

	public static final String LAST_MODIFIED_DATE_AGGREGATION_NAME = "lastModifiedDateUtc";

	public static final String STATE_AGGREGATION_NAME = "state";

	public static final String CARRIER_ID_FIELD_NAME = "carrierIdAndName";

	public static final String CARRIER_ID_AGGREGATION_NAME = "carrierId";
	
	public static final String CREATED_BY_FIELD_NAME = "createdByAndFullName";
	
	public static final String CREATED_BY_AGGREGATION_NAME = "createdBy";
	
	public static final String LAST_15_DAYS_BUCKET_NAME = "last15Days";
	
	public static final String LAST_15_DAYS_EXPRESSION = "now/d-15d";
	
	public static final String LAST_30_DAYS_BUCKET_NAME = "last30Days";
	
	public static final String LAST_30_DAYS_EXPRESSION = "now/d-30d";

	public static final String LAST_60_DAYS_BUCKET_NAME = "last60Days";
	
	public static final String LAST_60_DAYS_EXPRESSION = "now/d-60d";

	public static final String INTTRA_REFERENCE_NUMBER_FIELD_NAME = "inttraReferenceNumber";
	
	public static final Sort DEFAULT_SORT = new Sort(new FieldSortSpec("lastModifiedDateUtc", SortOrder.desc));

	private static final Logger logger = LoggerFactory.getLogger(Searcher.class);

	private NetworkParticipantService networkParticipantService;

	private JestClient jestClient;
	
	@Inject
	public Searcher(NetworkParticipantServiceImpl networkParticipantService, JestClient jestClient) {
		this.networkParticipantService = networkParticipantService;
		this.jestClient = jestClient;
	}
	
	public static final String calcDateRangeExpression(String bucketName) {
		switch (bucketName) {
		case LAST_15_DAYS_BUCKET_NAME:
			return LAST_15_DAYS_EXPRESSION;
		case LAST_30_DAYS_BUCKET_NAME:
			return LAST_30_DAYS_EXPRESSION;
		case LAST_60_DAYS_BUCKET_NAME:
			return LAST_60_DAYS_EXPRESSION;
		default:
			throw new IllegalArgumentException(bucketName);
		}
	}
	
	public static final List<QueryComponent<?>> calcQueryComponents(SearchFilters searchFilters) {

		List<QueryComponent<?>> must = new ArrayList<QueryComponent<?>>();

		if (searchFilters == null) {
			return must;
		}

		if (searchFilters.getState() != null) {
			if (searchFilters.getStateMode() == FilterMode.NOT_IN) {
				must.add(new CompositeQuery(new Bool(
						null,						
						null,
						null,
						searchFilters.getState()
						.stream()
						.map(y -> new Term<String>("state", y))
						.collect(Collectors.toList()))));
			}
			else {
				must.add(new CompositeQuery(new Bool(
						null,
						searchFilters.getState()
						.stream()
						.map(y -> new Term<String>("state", y))
						.collect(Collectors.toList()),
						null)));
			}
		}

		if (searchFilters.getCarrierId() != null) {
			if (searchFilters.getCarrierIdMode() == FilterMode.NOT_IN) {
				must.add(new CompositeQuery(new Bool(
						null,
						null,
						null,
						searchFilters.getCarrierId()
						.stream()
						.map(y -> new Term<String>("carrierId", y))
						.collect(Collectors.toList()))));
			}
			else {
				must.add(new CompositeQuery(new Bool(
						null,
						searchFilters.getCarrierId()
						.stream()
						.map(y -> new Term<String>("carrierId", y))
						.collect(Collectors.toList()),
						null)));
			}

		}

		if (searchFilters.getLastModifiedDateUtc() != null) {
			must.add(new Range<String>("lastModifiedDateUtc", searchFilters.getLastModifiedDateUtc(), null));
		}

		if (searchFilters.getCreatedBy() != null) {
			if (searchFilters.getCreatedByMode() == FilterMode.NOT_IN) {
				must.add(new CompositeQuery(new Bool(
						null,
						null,
						null,
						searchFilters.getCreatedBy()
						.stream()
						.map(y -> new Term<String>("createdBy", y))
						.collect(Collectors.toList()))));
			}
			else {
				must.add(new CompositeQuery(new Bool(
						null,
						searchFilters.getCreatedBy()
						.stream()
						.map(y -> new Term<String>("createdBy", y))
						.collect(Collectors.toList()),
						null)));
			}
		}

		return must;
	}

	
	static final DateRangeAggregation newDateRangeAggregation(String field) {
		DateRangeAggregationRange last15Days = new DateRangeAggregationRange(LAST_15_DAYS_BUCKET_NAME, LAST_15_DAYS_EXPRESSION, null);
		DateRangeAggregationRange last30Days = new DateRangeAggregationRange(LAST_30_DAYS_BUCKET_NAME, LAST_30_DAYS_EXPRESSION, null);
		DateRangeAggregationRange last60Days = new DateRangeAggregationRange(LAST_60_DAYS_BUCKET_NAME, LAST_60_DAYS_EXPRESSION, null);
		return new DateRangeAggregation(field, CollectionSupport.list(last15Days, last30Days, last60Days));
	}

	static final Map<String, Aggregation> calcDefaultAggregations() {
		Map<String, Aggregation> defaultAggregations = new HashMap<String, Aggregation>();
		defaultAggregations.put(LAST_MODIFIED_DATE_AGGREGATION_NAME, newDateRangeAggregation(LAST_MODIFIED_DATE_AGGREGATION_NAME));
		defaultAggregations.put(STATE_AGGREGATION_NAME, new TermsAggregation(STATE_AGGREGATION_NAME));
		TermsAggregation carrierIdAggregation = new TermsAggregation(CARRIER_ID_FIELD_NAME);
		carrierIdAggregation.setSize(100);
		defaultAggregations.put(CARRIER_ID_AGGREGATION_NAME, carrierIdAggregation);
		TermsAggregation createdByAggregation = new TermsAggregation(CREATED_BY_FIELD_NAME);
		defaultAggregations.put(CREATED_BY_AGGREGATION_NAME, createdByAggregation);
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
	
	private SearchResult doSearch(InttraPrincipal actor, long from, long size, Optional<List<FieldSortSpec>> sortFields, List<QueryComponent<?>> must) throws Exception {
		
		Optional<CompositeQuery> companyIds = buildCompanyIdQuery(actor);
		
		Query q;
		if (companyIds.isPresent()) {
			must.add(companyIds.get());
		}

		q = ElasticsearchSupport.booleanQuery(
					from, 
					size, 
					must.toArray(new QueryComponent<?>[must.size()]));

		q.setAggs(calcDefaultAggregations());
		
		q.setSort(sortFields.map(x -> new Sort(x)).orElse(DEFAULT_SORT));
		
		String request = JsonSupport.toJson(q);
		
		logger.debug(request);

		SearchResult result = jestClient.execute(new Search.Builder(request)
                .addIndex(ElasticsearchSupport.INDEX_NAME)
                .addType(ElasticsearchSupport.BOOKING_MAPPING_NAME)
                .build());
		
		return result;
		
	}
	
	public SearchResult simpleSearch(InttraPrincipal actor, long from, long size, Optional<List<FieldSortSpec>> sort, String query, List<QueryComponent<?>> filters) throws Exception {
		List<QueryComponent<?>> must = filters != null ? filters : new ArrayList<QueryComponent<?>>();
		must.add(new SimpleQueryString(query != null ? query : "", ElasticsearchSupport.SIMPLE_SEARCH_FIELDS));
		return doSearch(actor, from, size, sort, must);
	}

	public SearchResult findByInttraReferenceNumber(InttraPrincipal actor, String inttraReferenceNumber) throws Exception {
		return doSearch(actor, 0, 1, Optional.empty(), CollectionSupport.list(new Term<String>(INTTRA_REFERENCE_NUMBER_FIELD_NAME, inttraReferenceNumber)));
	}

}
