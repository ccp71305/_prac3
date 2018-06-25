package com.inttra.mercury.cam.bookingnotice.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.service.BookingLoaderService;
import com.inttra.mercury.cam.bookingnotice.service.BookingNoticeSubmitterService;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.tenant.TenantContextFactory;
import io.swagger.annotations.Api;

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
@Api(value = "Booking Notice Load API")
public class BookingNoticeLoadResource {
    private final TenantContextFactory tenantContextFactory;
    private final BookingLoaderService bookingLoadService;
    private final BookingNoticeSubmitterService bookingNoticeService;

    @Inject
    public BookingNoticeLoadResource(TenantContextFactory tenantContextFactory, BookingNoticeSubmitterService bookingNoticeService, BookingLoaderService bookingLoadService) {
        this.tenantContextFactory = tenantContextFactory;
        this.bookingNoticeService = bookingNoticeService;
        this.bookingLoadService = bookingLoadService;
    }

    @GET
    @Timed
    public String loadBookingsTrigger(@Context SecurityContext securityContext,
                                      @QueryParam("processId") List<Integer> processIds) {
        final TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());

        verifyQuery(processIds);

        List<BookingNotice> notices = bookingLoadService.loadBookings(processIds);
        return bookingNoticeService.submitBookingNoticesSync(tenantContext, notices);
    }

    private void verifyQuery(List<Integer> processIds) {
        if (processIds == null || processIds.isEmpty() || processIds.stream().anyMatch(Objects::isNull)) {
            throw new BadRequestException("processId may not be null or empty");
        }
    }
}
