package com.inttra.mercury.cam.bookingnotice.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeSubmitResponse;
import com.inttra.mercury.cam.bookingnotice.service.BookingNoticeService;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.util.List;

@Path("/booking-notices")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Slf4j
public class BookingNoticeResource {
    private final BookingNoticeService bookingNoticeService;

    @Inject
    public BookingNoticeResource(BookingNoticeService bookingNoticeService) {
        this.bookingNoticeService = bookingNoticeService;
    }

    @POST
    @Timed
    @Path("/")
    public BookingNoticeSubmitResponse submitBookings(@Context SecurityContext securityContext,
                                                      List<BookingNotice> bookingNotices) {
        final User user = (User) securityContext.getUserPrincipal();
        return bookingNoticeService.submitBookings(bookingNotices, user);
    }
}
