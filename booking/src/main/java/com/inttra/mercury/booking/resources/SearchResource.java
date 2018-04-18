package com.inttra.mercury.booking.resources;

import java.util.List;
import java.util.Optional;

import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;

import org.hibernate.validator.constraints.NotEmpty;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.elasticsearch.Searcher;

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

	private Searcher searcher;
	
	@Inject
	public SearchResource(Searcher searcher) {
		this.searcher = searcher;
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
	@Path("/simple")
	@RolesAllowed({"BOOKING_USER", "BOOKING_ADMIN"})
	@ApiOperation(value = "Perform a simple search")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
	public SearchResponse simpleSearch(@Context SecurityContext sc, SimpleSearchRequest req) throws Exception { 

		InttraPrincipal actor = (InttraPrincipal)sc.getUserPrincipal();

		SearchResult result = searcher.simpleSearch(actor, req.getFrom(), req.getSize(), Optional.ofNullable(req.getSort()), req.getQuery());
		
		return newSearchResponse(result, req.getFrom());
	}
	
	private SearchResponse newSearchResponse(SearchResult result, long from) {

		MetricAggregation aggregations = result.getAggregations();
		
		SearchResultSummary summary = new SearchResultSummary(
				aggregations.getTermsAggregation(Searcher.CARRIER_ID_AND_NAME_FIELD_NAME).getBuckets(),
				aggregations.getTermsAggregation(Searcher.STATE_FIELD_NAME).getBuckets(),
				aggregations.getTermsAggregation(Searcher.LAST_MODIFIED_DATE_FIELD_NAME).getBuckets());
		
		List<String> source = result.getSourceAsStringList();
		
		return new SearchResponse(from, result.getTotal(), source.size(), summary, result.getSourceAsString());
	}

}
