package com.inttra.mercury.booking.outbound.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.services.BookingViewService;
import com.inttra.mercury.booking.outbound.services.EmailReferences;
import com.inttra.mercury.booking.outbound.services.OutboundService;
import com.inttra.mercury.booking.service.BookingService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import java.util.Map;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.container.AsyncResponse;
import javax.ws.rs.container.Suspended;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import org.glassfish.jersey.server.ManagedAsync;
import org.hibernate.validator.constraints.NotEmpty;

@Path("/outbound")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Booking Outobund API")
public class OutboundResource {

    private OutboundService outboundService;
    private BookingService bookingService;
    private BookingViewService bookingViewService;

    @Inject
    public OutboundResource(OutboundService outboundService, BookingService bookingService, BookingViewService bookingViewService) {
        this.outboundService = outboundService;
        this.bookingService = bookingService;
        this.bookingViewService = bookingViewService;
    }


    @Timed
    @GET
    @Path("/{inttraReferenceId}")
    @ApiOperation(value = "See a pancaked view of the booking, get's relevant fields from Carrier & Shipper messages to show a combined view")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public Map<String, String> pancakeView(@Context SecurityContext sc,
                                           @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference) {
        Booking booking = bookingService.getBooking((InttraPrincipal)sc.getUserPrincipal(), inttraReference);
        return bookingViewService.getBookingView(booking.getDetails());
    }
}
