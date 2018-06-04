package com.inttra.mercury.booking.outbound.resources;

import com.inttra.mercury.booking.outbound.services.OutboundService;
import com.inttra.mercury.booking.service.BookingService;
import io.swagger.annotations.Api;
import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

@Path("/outbound")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Booking Outobund API")
public class OutboundResource {

    private OutboundService outboundService;
    private BookingService bookingService;

    @Inject
    public OutboundResource(OutboundService outboundService, BookingService bookingService) {
        this.outboundService = outboundService;
        this.bookingService = bookingService;
    }
}
