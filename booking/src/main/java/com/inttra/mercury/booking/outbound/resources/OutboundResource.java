package com.inttra.mercury.booking.outbound.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.outbound.services.OutboundService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import java.time.LocalDate;
import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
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
    @RolesAllowed({"BOOKING_ADMIN"})
    @ApiOperation(value = "Enrich Booking Detail", notes = "BOOKING_ADMIN role is required")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public BookingDetail getBookingDetail(@Context SecurityContext sc,
                                          @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
                                          @QueryParam("versionNumber") Integer versionNumber) {
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();

        versionNumber = versionNumber == null ? Integer.MAX_VALUE : versionNumber;
        return outboundService.getBookingDetail(actor, inttraReference, versionNumber);

    }
}
