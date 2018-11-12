package com.inttra.mercury.booking.outbound.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.outbound.services.OutboundService;

import java.util.List;

import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.validation.Valid;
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

import org.apache.commons.lang3.StringUtils;
import org.hibernate.validator.constraints.NotEmpty;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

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
				StringUtils.isBlank(request.getRootWorkflowId()) ? request.getWorkflowId() : request.getRootWorkflowId(),
				StringUtils.isBlank(request.getParentWorkflowId()) ? request.getWorkflowId() : request.getParentWorkflowId(),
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
}
