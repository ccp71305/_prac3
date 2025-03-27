package com.inttra.mercury.booking.elasticsearch;

import com.codahale.metrics.annotation.Timed;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.gson.Gson;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.BookingSummaryResponse;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.participant.model.ParticipantHierarchy;
import com.inttra.mercury.booking.resources.FilterMode;
import com.inttra.mercury.booking.resources.SearchFilters;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.JsonSupport;
import io.searchbox.client.JestClient;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.inject.Inject;
import jakarta.validation.constraints.NotNull;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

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

	private static final Long SUMMARY_DEFAULT_COUNT_VAL = 0L;

	private static final Logger logger = LoggerFactory.getLogger(Searcher.class);

	private NetworkParticipantService networkParticipantService;

	private JestClient jestClient;
	
	@Inject
	public Searcher(NetworkParticipantService networkParticipantService, JestClient jestClient) {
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
			// [0] element is From Date and [1] element is To Date			
			if(searchFilters.getLastModifiedDateUtc().size() == 1)
			{
				must.add(new Range<String>("lastModifiedDateUtc", searchFilters.getLastModifiedDateUtc().get(0), null));
			}
			if(searchFilters.getLastModifiedDateUtc().size() == 2)
			{
				must.add(new Range<String>("lastModifiedDateUtc", 
					searchFilters.getLastModifiedDateUtc().get(0), 
					searchFilters.getLastModifiedDateUtc().get(1)));
			}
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
		
		if(searchFilters.getPlaceOfCarrierReceipt() != null && searchFilters.getPlorMode() == FilterMode.IN) {
			extractNestedQueryComponent(searchFilters.getPlaceOfCarrierReceipt(), "placeOfCarrierReceipt",
				"placeOfCarrierReceipt.identifierValue", must);			
		}
		
		if(searchFilters.getPlaceOfCarrierDelivery() != null && searchFilters.getPlodMode() == FilterMode.IN) {
			extractNestedQueryComponent(searchFilters.getPlaceOfCarrierDelivery(), "placeOfCarrierDelivery",
				"placeOfCarrierDelivery.identifierValue", must);
		}
		return must;
	}
	
	private static void extractNestedQueryComponent(@NotNull List<String> locationFilter, @NotNull String path, 
													@NotNull String nestedAttribute, @NotNull List<QueryComponent<?>> must) {
		must.add(new Nested(path, new CompositeQuery(
			new Bool(
				null,
				locationFilter
					.stream()
					.map(y -> new Term<String>(nestedAttribute, y))
					.collect(Collectors.toList()),
				null,
				null))));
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
		List<String> companyIds = getChildren(actor.getCompanyId().toString());
		companyIds.add(actor.getCompanyId().toString());
		return Optional.of(new CompositeQuery(new Bool(
				null,
				companyIds
						.stream()
						.map(y -> new Term<String>("companyIds", y))
						.collect(Collectors.toList()),
				null)));
	}
	
	@SuppressWarnings({ "rawtypes", "unchecked" })
	private SearchResult doSearch(InttraPrincipal actor, long from, long size, Optional<List<FieldSortSpec>> sortFields,
								  List<QueryComponent<?>> must, List<String> excludeFieldPatterns){

		try {
			Optional<CompositeQuery> companyIds = buildCompanyIdQuery(actor);

			Query q;
			if (companyIds.isPresent()) {
				must.add(companyIds.get());
			}

			if (must.isEmpty()) {
				Bool b = new Bool();
				b.setMust(new MatchAll());
				q = new Query(from, size, b);
			} else {
				q = ElasticsearchSupport.booleanQuery(
						from,
						size,
						must.toArray(new QueryComponent<?>[must.size()]));
			}

			q.setAggs(calcDefaultAggregations());

			q.setSort(sortFields.map(x -> new Sort(x)).orElse(DEFAULT_SORT));

			String request = JsonSupport.toJson(q);

			Search.Builder searchBuilder = new Search.Builder(request)
					.addIndex(ElasticsearchSupport.INDEX_NAME)
					.addType(ElasticsearchSupport.BOOKING_MAPPING_NAME);

			excludeFieldPatterns.stream().forEach(pattern -> searchBuilder.addSourceExcludePattern(pattern));
			return jestClient.execute(searchBuilder.build());
		}
		catch (Exception e) {
			String str = "elastic search failed: " + actor.toString();
			logger.error(str, e);
			//log exception, and inform client search failed, instead of scary exception propagating.
			SearchResult ret = new SearchResult((new Gson()));
			ret.setSucceeded(false);
			ret.setResponseCode(500);
			ret.setErrorMessage(str + ": " + e.toString());
			return ret;
		}
		
	}
	
	@Timed
	public SearchResult simpleSearch(InttraPrincipal actor, long from, long size, Optional<List<FieldSortSpec>> sort,
									 Optional<String> queryString, List<QueryComponent<?>> filters, List<String> excludePattern) {
		List<QueryComponent<?>> must = filters != null ? filters : new ArrayList<QueryComponent<?>>();
		if (queryString.isPresent()) {
			must.add(new SimpleQueryString(queryString.get(), ElasticsearchSupport.SIMPLE_SEARCH_FIELDS));
		}
		return doSearch(actor, from, size, sort, must, excludePattern);
	}

	@Timed
	public SearchResult findByInttraReferenceNumber(InttraPrincipal actor, String inttraReferenceNumber) {
		return doSearch(actor, 0, 1, Optional.empty(), CollectionSupport.list(new Term<String>(INTTRA_REFERENCE_NUMBER_FIELD_NAME, inttraReferenceNumber)), Collections.emptyList());
	}


	@Timed
	public SearchResult findByInttraReferenceNumberAndCompanyId(String inttraReferenceNumber, String inttraCompanyId) throws IOException {
		List<String> companyIds = getChildren(inttraCompanyId);
		companyIds.add(inttraCompanyId);
		BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery()
				.must(QueryBuilders.termQuery(ElasticsearchSupport.INTTRA_REFERENCE_FIELD, inttraReferenceNumber))
				.must(QueryBuilders.termsQuery(ElasticsearchSupport.COMPANYIDS, companyIds));

		SearchSourceBuilder searchSourceBuilder = SearchSourceBuilder.searchSource()
				.query(queryBuilder)
				.size(ElasticsearchSupport.MIN_RESULT_SET_SIZE);

		String request = searchSourceBuilder.toString();
		Search search = new Search.Builder(request)
						.addIndex(ElasticsearchSupport.INDEX_NAME)
						.addType(ElasticsearchSupport.BOOKING_MAPPING_NAME)
						.build();

		return jestClient.execute(search);
	}


    @SuppressWarnings({ "rawtypes", "unchecked" })
    public BookingSummaryResponse getBookingSummary(Integer companyId, int daysInRange) {

		SearchResult result = invoke(buildElasticSearchRequest(companyId, calculateFromDateTime(daysInRange)));

		Map<String, Long> bookingSummaryMap = new HashMap<>();
		if (result != null && result.getAggregations() != null) {
			io.searchbox.core.search.aggregation.TermsAggregation termsAggregation = result.getAggregations().getTermsAggregation(ElasticsearchSupport.AGGREGATION_NAME);
			if (termsAggregation != null && termsAggregation.getBuckets() != null) {
				termsAggregation.getBuckets().forEach(bucket -> bookingSummaryMap.put(bucket.getKey(), bucket.getCount()));
			}
		}

		return new BookingSummaryResponse(
				bookingSummaryMap.getOrDefault(BookingState.CANCEL.getDisplayCode(), SUMMARY_DEFAULT_COUNT_VAL),
				bookingSummaryMap.getOrDefault(BookingState.CONFIRM.getDisplayCode(), SUMMARY_DEFAULT_COUNT_VAL),
				bookingSummaryMap.getOrDefault(BookingState.DECLINE.getDisplayCode(), SUMMARY_DEFAULT_COUNT_VAL),
				bookingSummaryMap.getOrDefault(BookingState.PENDING.getDisplayCode(), SUMMARY_DEFAULT_COUNT_VAL),
				bookingSummaryMap.getOrDefault(BookingState.REPLACE.getDisplayCode(), SUMMARY_DEFAULT_COUNT_VAL),
				bookingSummaryMap.getOrDefault(BookingState.REQUEST.getDisplayCode(), SUMMARY_DEFAULT_COUNT_VAL),
				bookingSummaryMap.getOrDefault(BookingState.AMEND.getDisplayCode(), SUMMARY_DEFAULT_COUNT_VAL));
	}

	/**
	 * Finds the INTTRA reference number for a given Bill of Lading (BL) number, carrier SCAC, and booking state.
	 *
	 * @param actor The principal representing the authenticated user.
	 * @param billOfLadingNumber The Bill of Lading number to search for.
	 * @param carrierScac The Standard Carrier Alpha Code (SCAC) of the carrier.
	 * @param bookingState The state of the booking.
	 * @return The INTTRA reference number if found, otherwise null.
	 */
	@Timed
	public String findInttraReferenceNumber(InttraPrincipal actor, String billOfLadingNumber, String carrierScac, String bookingState ) {
		SearchResult searchResult = doSearch(actor, 0, 1, Optional.empty(),
				CollectionSupport.list(
						Term.<String>builder().name(ElasticsearchSupport.BOOKING_TRANSACTION_BILL_OF_LADING_NUMBERS).value(billOfLadingNumber).build(),
						Term.<String>builder().name(ElasticsearchSupport.BOOKING_TRANSACTION_CARRIER_SCAC).value(carrierScac).build(),
						Term.<String>builder().name(ElasticsearchSupport.BOOKING_TRANSACTION_STATE).value(bookingState).build()
				), Collections.emptyList());
		return searchResult.isSucceeded() && searchResult.getTotal() > 0 ? searchResult.getFirstHit(ObjectNode.class).id : null; // id is inttraReferenceNumber
	}

	private SearchSourceBuilder buildElasticSearchRequest(Integer companyId, LocalDateTime fromDateTime) {

        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery()
                .must(QueryBuilders.matchQuery(ElasticsearchSupport.BOOKING_TRANSACTION_COMPANYIDS, companyId))
                .must(QueryBuilders.rangeQuery(ElasticsearchSupport.LAST_MODIFIED_DATE_FIELD).gte(fromDateTime));

	    return SearchSourceBuilder.searchSource()
                .size(ElasticsearchSupport.MIN_RESULT_SET_SIZE)
                .query(boolQueryBuilder)
                .aggregation(AggregationBuilders.terms(ElasticsearchSupport.AGGREGATION_NAME).field(ElasticsearchSupport.STATE_FIELD));
	}

	@Timed
	private SearchResult invoke(SearchSourceBuilder searchSourceBuilder) {
		Search search = new Search.Builder(searchSourceBuilder.toString())
				.addIndex(ElasticsearchSupport.INDEX_NAME)
				.addType(ElasticsearchSupport.BOOKING_MAPPING_NAME)
				.build();
		try {
			return jestClient.execute(search);
		} catch (IOException e) {
			throw new RuntimeException("Error while invoking Elastic Search", e);
		}
	}

	private LocalDateTime calculateFromDateTime(int daysInRange) {
		return LocalDate.now().atStartOfDay().minusDays(daysInRange);
	}

	private List<String> getChildren(String inttraCompanyId){
		Optional<List<ParticipantHierarchy>> participantHierarchies = networkParticipantService.getAllChildren(inttraCompanyId);

		return participantHierarchies.map(hierarchies -> hierarchies.stream()
				.filter(Objects::nonNull)
				.map(ParticipantHierarchy::getChildInttraCompanyId)
				.map(String::valueOf)
				.collect(Collectors.toList()))
				.orElse(new ArrayList<>());

	}

}
