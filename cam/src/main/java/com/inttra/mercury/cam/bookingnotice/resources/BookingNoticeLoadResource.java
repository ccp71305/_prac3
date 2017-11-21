package com.inttra.mercury.cam.bookingnotice.resources;

import com.codahale.metrics.annotation.Timed;
import com.coreoz.wisp.Job;
import com.google.inject.name.Named;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.service.BookingLoaderService;
import com.inttra.mercury.cam.bookingnotice.service.BookingNoticeService;

import javax.inject.Inject;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.util.List;
import java.util.Objects;

@Path("/booking-notices/load")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class BookingNoticeLoadResource {

    private final BookingLoaderService bookingLoadService;
    private final BookingNoticeService bookingNoticeService;
    private final Job bookingLoadTriggerJob;

    @Inject
    public BookingNoticeLoadResource(BookingNoticeService bookingNoticeService, BookingLoaderService bookingLoadService,
                                     @Named("bookingLoadTrigger") Job bookingLoadTriggerJob) {
        this.bookingNoticeService = bookingNoticeService;
        this.bookingLoadService = bookingLoadService;

        // Workaround to start job eagerly.
        // CAM doesn't have control of DI resolution,
        // so attaching job to jersey resource is the only way to initialize it on startup.
        // Ideally job should start independently.
        this.bookingLoadTriggerJob = bookingLoadTriggerJob;
    }

    @GET
    @Timed
    public String loadBookingsTrigger(@Context SecurityContext securityContext,
                                      @QueryParam("processId") List<Integer> processIds) {

        final InttraPrincipal principal = (InttraPrincipal) securityContext.getUserPrincipal();

        verifyQuery(processIds);

        List<BookingNotice> notices = bookingLoadService.loadBookings(processIds);
        return bookingNoticeService.submitBookingNotices(principal, notices);
    }

    private void verifyQuery(List<Integer> processIds) {
        if (processIds == null || processIds.isEmpty() || processIds.stream().anyMatch(Objects::isNull)) {
            throw new BadRequestException("processId may not be null or empty");
        }
    }
}
