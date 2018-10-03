package com.inttra.mercury.booking.outbound.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.outbound.services.OutboundService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import java.time.LocalDate;
import java.util.List;

import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import org.hibernate.validator.constraints.NotEmpty;

@Path("/outbound")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Booking Outobund API")
public class OutboundResource {

    private OutboundService outboundService;

    @Inject
    public OutboundResource(OutboundService outboundService) {
        this.outboundService = outboundService;
    }

    @Timed
    @GET
    @Path("/{inttraReferenceId}")
    @ApiOperation(value = "Enrich Booking Detail", notes = "BOOKING_ADMIN role is required")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public BookingDetail getBookingDetail(@Context SecurityContext sc,
                                          @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
                                          @QueryParam("versionnumber") Integer versionnumber) {
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        return outboundService.getBookingDetail(actor, inttraReference, versionnumber);
    }
    
	@POST
	@Path("/reprocess/{inttraReferenceNumber}/{sequenceNumber}/{subscriptionHashKey}")
	@RolesAllowed({"BOOKING_ADMIN"})
	@ApiOperation(value = "Reprocess the outbound messages for indicated booking message, returning the actions that were performed")
	@ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
	public List<Action> reprocessOutbound(@Context SecurityContext sc, 
			@NotNull @NotEmpty @PathParam("inttraReferenceNumber") String inttraReferenceNumber, 
			@NotNull @NotEmpty @PathParam("sequenceNumber") String sequenceNumber,
			@NotNull @NotEmpty @PathParam("subscriptionHashKey") String subscriptionHashKey) {
		return outboundService.reprocessOutbound(inttraReferenceNumber, sequenceNumber, subscriptionHashKey);
	}

	@POST
	@Path("/reprocess/{inttraReferenceNumber}/{sequenceNumber}/{inttraCompanyId}/{email}")
	@RolesAllowed({"BOOKING_ADMIN"})
	@ApiOperation(value = "Send an outbound email notification for the indicated booking message enriched for the supplied company, returning the actions that were performed")
	@ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
	public List<Action> reprocessEmail(@Context SecurityContext sc, 
				@NotNull @NotEmpty @PathParam("inttraReferenceNumber") String inttraReferenceNumber, 
				@NotNull @NotEmpty @PathParam("sequenceNumber") String sequenceNumber,
				@NotNull @PathParam("inttraCompanyId") Integer inttraCompanyId,
				@NotNull @NotEmpty @PathParam("email") String email) {
		return outboundService.reprocessEmail(inttraReferenceNumber, sequenceNumber, inttraCompanyId, email);
	}
}
