package com.inttra.mercury.booking.resources;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;

import org.hibernate.validator.constraints.NotEmpty;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.elasticsearch.IndexedBooking;
import com.inttra.mercury.booking.elasticsearch.Indexer;
import com.inttra.mercury.booking.elasticsearch.Searcher;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.booking.service.ValidationService;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;

import io.searchbox.core.SearchResult;
import io.searchbox.core.search.aggregation.MetricAggregation;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

@Path("/search")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Search API")
public class SearchResource {

    private static final MessageSupport messages = new MessageSupport("BookingResource");

	private Searcher searcher;
	
	private Indexer indexer;
	
	private BookingService bookingService;
	
	private ValidationService validationService;
	
	@Inject
	public SearchResource(Searcher searcher, Indexer indexer, BookingService bookingService, ValidationService validationService) {
		this.searcher = searcher;
		this.indexer = indexer;
		this.bookingService = bookingService;
		this.validationService = validationService;
	}
	
	@GET
	@Path("{inttraReferenceNumber}")
	@RolesAllowed({"BOOKING_USER", "BOOKING_ADMIN"})
	@ApiOperation(value = "Fetch a booking reecord by its INTTRA reference number")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
	public SearchResponse findByInttraReferenceNumber(@Context SecurityContext sc, @NotNull @NotEmpty @PathParam("inttraReferenceNumber") String inttraReferenceNumber) throws Exception {
	
		InttraPrincipal actor = (InttraPrincipal)sc.getUserPrincipal();

		SearchResult result = searcher.findByInttraReferenceNumber(actor, inttraReferenceNumber);

		return newSearchResponse(result, 0L);

	}
	
	@POST
	@Path("/{inttraReferenceNumber}/reindex")
	@RolesAllowed({"BOOKING_USER", "BOOKING_ADMIN"})
	@ApiOperation(value = "Reindex a booking record given its INTTRA reference number")
	@ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
	public IndexedBooking reindex(@Context SecurityContext sc, @NotNull @NotEmpty @PathParam("inttraReferenceNumber") String inttraReferenceNumber) throws Exception {

		InttraPrincipal actor = (InttraPrincipal)sc.getUserPrincipal();

		BookingView bookingView = bookingService.getBooking(actor, inttraReferenceNumber);

		if (bookingView != null) {
			Booking booking = bookingView.getBooking();
			List<BookingDetail> details = booking.getDetails();
			BookingDetail lastDetail = details.get(details.size() - 1);
			Contract lastContract = lastDetail.getPayload();
			ValidationContext context = validationService.buildValidationContext(actor, lastContract, booking.getChannel());
			return indexer.index(booking, context);
		}

		throw new NotFoundException(
				messages.resolveMessage(
						"bookingNotFound",
						MessageSupport.newELContext("bookingId", inttraReferenceNumber)));


	}
	
	@POST
	@Path("/simple")
	@RolesAllowed({"BOOKING_USER", "BOOKING_ADMIN"})
	@ApiOperation(value = "Perform a simple search")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
	public SearchResponse simpleSearch(@Context SecurityContext sc, SimpleSearchRequest req) throws Exception { 

		InttraPrincipal actor = (InttraPrincipal)sc.getUserPrincipal();

		SearchResult result = searcher.simpleSearch(actor, 
				req.getFrom(), 
				req.getSize(), 
				Optional.ofNullable(req.getSort()), 
				req.getQuery(), 
				Searcher.calcQueryComponents(req.getFilters()));
		
		return newSearchResponse(result, req.getFrom());
	}
	
	private SearchResponse newSearchResponse(SearchResult result, long from) {
		
		SearchResultSummary summary = null;

		if (result.getTotal() > 0) {
			
			summary = new SearchResultSummary(); // only return when results found

			MetricAggregation aggregations = result.getAggregations();

			summary.setState(aggregations.getTermsAggregation(Searcher.STATE_AGGREGATION_NAME)
					.getBuckets()
					.stream()
					.map(x -> new SearchResultSummaryEntry(x))
					.collect(Collectors.toList()));

			summary.setCarrierId(aggregations.getTermsAggregation(Searcher.CARRIER_ID_AGGREGATION_NAME)
					.getBuckets()
					.stream()
					.map(x -> { String[] parts = x.getKey().split("\\|", 2); return new SearchResultSummaryEntry(x, parts[0], parts[1]); })
					.collect(Collectors.toList()));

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
		
		List<String> source = result.getSourceAsStringList();
		
		return new SearchResponse(from, result.getTotal(), source.size(), summary, result.getSourceAsString());
	}

}
