package com.inttra.mercury.booking.outbound.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.outbound.services.OutboundService;
import com.inttra.mercury.subscription.model.Action;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.hibernate.validator.constraints.NotEmpty;

import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.util.List;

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
	@Path("/{inttraReferenceNumber}/reprocess")
	@RolesAllowed({"BOOKING_ADMIN"})
	@ApiOperation(value = "Reprocess the outbound messages for indicated booking message, returning the actions that were performed")
	@ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
	public List<Action> reprocessOutbound(@Context SecurityContext sc,
                                          @NotNull @NotEmpty @PathParam("inttraReferenceNumber") String inttraReferenceNumber,
                                          @Valid ReprocessOutboundRequest request) {
		return outboundService.reprocessOutbound(inttraReferenceNumber, 
				request.getSequenceNumber(),
				request.getSubscriptionHashKey(),
				request.getInttraCompanyId(),
				request.getRootWorkflowId(),
				request.getParentWorkflowId(),
				request.getWorkflowId());	
		}

	@POST
	@Path("/{inttraReferenceNumber}/email")
	@RolesAllowed({"BOOKING_ADMIN"})
	@ApiOperation(value = "Send an outbound email notification for the indicated booking message enriched for the supplied company, returning the actions that were performed")
	@ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
	public List<Action> reprocessEmail(@Context SecurityContext sc, 
				@NotNull @NotEmpty @PathParam("inttraReferenceNumber") String inttraReferenceNumber, 
				@Valid ReprocessEmailRequest request) {
		return outboundService.reprocessEmail(inttraReferenceNumber, 
				request.getSequenceNumber(), 
				request.getInttraCompanyId(),
				request.getEmail());
	}
	
	@POST
	@Path("/partnerintegration")
	@ApiOperation(value = "Processing subscriptions for Partner integration")
	@ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
	public boolean processPartnerIntegrationSubscriptions(@Context SecurityContext sc,
														  @NotNull @NotEmpty @QueryParam("bookingId") String bookingId,
														  @NotNull @NotEmpty @QueryParam("sequenceNumber") String sequenceNumber,
														  @NotNull @QueryParam("piInttraCompanyId") Integer piInttraCompanyId) {
		return outboundService.processPartnerIntegrationSubscriptions(bookingId, sequenceNumber, piInttraCompanyId);
	}


	@POST
	@Path("/reprocess-watermill-batch")
	@RolesAllowed({"BOOKING_ADMIN"})
	@ApiOperation(value = "Reprocess the watermill outbound message for indicated booking message, returning the actions that were performed")
	@ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
	public String reprocessWatermillOutbound(@Context SecurityContext sc,
												   @Valid List<WatermillReprocessOutboundRequest> input) {
		return outboundService.batchReprocessWatermillOutbound(input);
	}
}
