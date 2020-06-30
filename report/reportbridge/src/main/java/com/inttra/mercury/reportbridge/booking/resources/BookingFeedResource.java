package com.inttra.mercury.reportbridge.booking.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.reportbridge.booking.model.MessageDetail;
import com.inttra.mercury.reportbridge.booking.services.BookingFeedService;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Path("/booking/")
public class BookingFeedResource {

    private BookingFeedService bookingFeedService;

    @Inject
    public BookingFeedResource(BookingFeedService bookingFeedService) {
        this.bookingFeedService = bookingFeedService;
    }


    @Timed
    @POST
    @RolesAllowed("NETWORK_ADMIN")
    public void processBooking(MessageDetail messageDetail) {
        bookingFeedService.processMessage(messageDetail);
    }
}
