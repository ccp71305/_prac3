package com.inttra.mercury.shipment.resource;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.shipment.rto.Booking;
import com.inttra.mercury.shipment.service.BookingDataService;
import com.inttra.mercury.shipment.validation.QueryValidator;
import java.util.List;
import javax.annotation.security.RolesAllowed;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;

/**
 *
 *
 */
@Path("/booking")
@Slf4j
public class BookingDataResource {

    private final BookingDataService bookingDataService;

    @Inject
    public BookingDataResource(BookingDataService bookingDataService) {
        this.bookingDataService = bookingDataService;
    }

    @GET
    @RolesAllowed({"SHIPMENT_API_USER"})
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public Response getBookingData(
            @QueryParam("billOfLadingNumber") String billOfLadingNumber,
            @QueryParam("scac") String scac,
            @QueryParam("source") String source) {
        QueryValidator.validateBookingParameters(billOfLadingNumber, scac, source);
        List<Booking> bookings = bookingDataService.searchBookingData(billOfLadingNumber, scac, source);
        return Response.status(Response.Status.OK).entity(bookings).build();
    }
}
