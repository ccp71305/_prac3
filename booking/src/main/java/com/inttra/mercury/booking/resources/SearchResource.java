package com.inttra.mercury.booking.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.elasticsearch.IndexedBooking;
import com.inttra.mercury.booking.elasticsearch.Indexer;
import com.inttra.mercury.booking.elasticsearch.Searcher;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingSummaryResponse;
import com.inttra.mercury.booking.model.DGSDetails;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.userservice.UserService;
import com.inttra.mercury.booking.preferences.CargoScreenPreference;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.booking.util.MessageSupport;
import io.searchbox.core.SearchResult;
import io.searchbox.core.search.aggregation.MetricAggregation;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.validator.constraints.NotEmpty;

import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Path("/search")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Search API")
public class SearchResource {

	private static final String COMPLIANCE_RISK_ES_FIELD = "complianceRisk";

    private static final MessageSupport messages = new MessageSupport("BookingResource");

	private Searcher searcher;
	
	private Indexer indexer;
	
	private BookingService bookingService;
	
	private NetworkParticipantService networkParticipantService;

	private BookingConfig bookingConfig;

	private CargoScreenPreference cargoScreenPreference;

	private UserService userService;

	@Inject
	public SearchResource(Searcher searcher, Indexer indexer, BookingService bookingService, NetworkParticipantService networkParticipantService,
                          BookingConfig bookingConfig, CargoScreenPreference cargoScreenPreference, UserService userService
                          ) {
		this.searcher = searcher;
		this.indexer = indexer;
		this.bookingService = bookingService;
		this.networkParticipantService = networkParticipantService;
		this.bookingConfig = bookingConfig;
		this.cargoScreenPreference = cargoScreenPreference;
		this.userService = userService;
	}
	
	@GET
	@Path("{inttraReferenceNumber}")
	@ApiOperation(value = "Fetch a booking reecord by its INTTRA reference number")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
	public SearchResponse findByInttraReferenceNumber(@Context SecurityContext sc, @NotNull @NotEmpty @PathParam("inttraReferenceNumber") String inttraReferenceNumber){
	
		InttraPrincipal actor = (InttraPrincipal)sc.getUserPrincipal();

		SearchResult result = searcher.findByInttraReferenceNumber(actor, inttraReferenceNumber);

		return newSearchResponse(result, 0L);

	}
	
	@POST
	@Path("/{inttraReferenceNumber}/reindex")
	@RolesAllowed({"BOOKING_ADMIN"})
	@ApiOperation(value = "Reindex a booking record given its INTTRA reference number")
	@ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
	public IndexedBooking reindex(@Context SecurityContext sc, @NotNull @NotEmpty @PathParam("inttraReferenceNumber") String inttraReferenceNumber) throws Exception {

		Booking booking = bookingService.getBooking(inttraReferenceNumber);

		if (booking != null) {
			return indexer.index(booking);
		}

		throw new NotFoundException(
				messages.resolveMessage(
						"bookingNotFound",
						MessageSupport.newELContext("bookingId", inttraReferenceNumber)));


	}
	
	@POST
	@Path("/simple")
	@ApiOperation(value = "Perform a simple search")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
	@Timed
	public SearchResponse simpleSearch(@Context SecurityContext sc, @NotNull SimpleSearchRequest req){

		InttraPrincipal actor = (InttraPrincipal)sc.getUserPrincipal();
        boolean cargoScreenEnabled = bookingConfig.isCargoScreenTrialPeriod() ||
                cargoScreenPreference.isCargoScreenBookingAllowed(actor.getCompanyId().toString());

		SearchResult result = searcher.simpleSearch(actor, 
				req.getFrom(), 
				req.getSize(), 
				Optional.ofNullable(req.getSort()), 
				StringUtils.isBlank(req.getQuery()) ? Optional.empty() : Optional.of(req.getQuery()),
				Searcher.calcQueryComponents(req.getFilters()),
                cargoScreenEnabled ? Collections.EMPTY_LIST : Arrays.asList(COMPLIANCE_RISK_ES_FIELD));
		
		return newSearchResponse(result, req.getFrom());
	}

	@Timed
	SearchResponse newSearchResponse(SearchResult result, long from) {
		
		if (result != null) {

			SearchResultSummary summary = null;
			
			long total = result.getTotal() != null ? result.getTotal() : 0L;

			if (total > 0) {

				summary = new SearchResultSummary(); // only return when results found

				MetricAggregation aggregations = result.getAggregations();

				summary.setState(aggregations.getTermsAggregation(Searcher.STATE_AGGREGATION_NAME)
						.getBuckets()
						.stream()
						.map(x -> new SearchResultSummaryEntry(x))
						.collect(Collectors.toList()));

				// due to an old indexing bug, there may be redundant aggregations that
				// contain a blank carrier name. so sort the aggregations by carrier ID
				Map<String, List<SearchResultSummaryEntry>> byCarrierId = aggregations.getTermsAggregation(Searcher.CARRIER_ID_AGGREGATION_NAME)
						.getBuckets()
						.stream()
						.map(x -> { String[] parts = x.getKey().split("\\|", 2); return new SearchResultSummaryEntry(x, parts[0], parts[1]); })
						.collect(Collectors.groupingBy(x -> x.getKey()));

				// then merge them together, preserving their counts
				List<SearchResultSummaryEntry> carrierId = new ArrayList<SearchResultSummaryEntry>();
				for (List<SearchResultSummaryEntry> entries : byCarrierId.values()) {
					SearchResultSummaryEntry entry;
					if (entries.size() > 1) {
						entry = entries.stream().reduce((a, b) -> {
							if (StringUtils.isBlank(b.getKeyAsString())) {
								b.setKeyAsString(a.getKeyAsString());
							}
							b.setCount(a.getCount() + b.getCount()); 
							return b; 
						}).get();
					}
					else {
						entry = entries.get(0);
					}
					
					// and if there still isn't a carrier name, look it up from network
					if (StringUtils.isBlank(entry.getKeyAsString())) {
						String keyAsString = networkParticipantService.getByInttraCompanyId(entry.getKey()).map(x -> x.getName()).orElse(entry.getKey());
						entry.setKeyAsString(keyAsString);
					}
					
					carrierId.add(entry);
				}
				summary.setCarrierId(carrierId);

				summary.setLastModifiedDateUtc(aggregations.getTermsAggregation(Searcher.LAST_MODIFIED_DATE_AGGREGATION_NAME)
						.getBuckets()
						.stream()
						.map(x -> new SearchResultSummaryEntry(x, Searcher.calcDateRangeExpression(x.getKey()), x.getKeyAsString()))
						.collect(Collectors.toList()));

				summary.setCreatedBy(aggregations.getTermsAggregation(Searcher.CREATED_BY_AGGREGATION_NAME)
						.getBuckets()
						.stream()
						.map(x -> { String[] parts = x.getKey().split("\\|", 2); return new SearchResultSummaryEntry(x, parts[0], parts[1]); })
						.collect(Collectors.toList()));

			}

			List<String> source = result.getSourceAsStringList() != null ? result.getSourceAsStringList() : Collections.emptyList();

			return new SearchResponse(from, total, source.size(), summary, result.getSourceAsString());
		
		}
		else {
			
			return new SearchResponse(from, 0, 0, null, "[]");
		}
	}

	@GET
	@Path("/summary")
	@ApiOperation(value = "Booking Summary - counts of each state ")
	@ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
	public BookingSummaryResponse getSummaryByCompanyId(@Context SecurityContext sc,
														@NotNull @QueryParam("rangeInDays") Integer rangeInDays) {
		InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
		return searcher.getBookingSummary(actor.getCompanyId(), rangeInDays);
	}


	@GET
	@Path("/hasaccess")
	@ApiOperation(value = "Booking - Check User access on booking ")
	@ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
	public boolean doesUserHaveAccessOnBooking(@NotNull @QueryParam("inttrareferencenumber") String inttraReferenceNumber, @NotNull @QueryParam("loginname") String loginName) throws IOException {
		String inttraCompanyId = userService.getUserCompanyId(loginName);
		if(Strings.isNullOrEmpty(inttraCompanyId)) {
			throw new NotFoundException("User info not found.");
		}
		SearchResult searchResult = searcher.findByInttraReferenceNumberAndCompanyId(inttraReferenceNumber, inttraCompanyId);
		return searchResult.getTotal() > 0;
	}

	@GET
	@Path("/dgs/{undgNumber}")
	@ApiOperation(value = "Booking - Fetch Dangerous Goods details using undg number")
	@ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
	public DGSDetails getDGSDetails(@NotNull @PathParam("undgNumber") String undgNumber) {
      return DGSDetails.builder().build();
	}

}
