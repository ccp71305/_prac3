package com.inttra.mercury.cam.bookingnotice.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.service.BookingNoticeSubmitterService;
import com.inttra.mercury.cam.bookingnotice.service.ValidationException;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.tenant.TenantContextFactory;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.List;

@Path("/booking-notices")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Slf4j
@Api(value = "Booking Notice Submit API")
public class BookingNoticeResource {
    private final static int REQUEST_SIZE_LIMIT = 20;
    private final TenantContextFactory tenantContextFactory;
    private final BookingNoticeSubmitterService bookingNoticeService;
    private final ResponseHandler responseHandler;

    @Inject
    public BookingNoticeResource(TenantContextFactory tenantContextFactory, BookingNoticeSubmitterService bookingNoticeService, ResponseHandler responseHandler) {
        this.tenantContextFactory = tenantContextFactory;
        this.bookingNoticeService = bookingNoticeService;
        this.responseHandler = responseHandler;
    }

    @POST
    @RolesAllowed({"BOOKING_NOTICE_ADD"})
    @Timed
    public Response submitBookingNotices(@Context SecurityContext securityContext,
                                         List<BookingNotice> bookingNotices,
                                         @QueryParam("sync") boolean synchronously) {
        Response response;
        try {
            TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
            checkIfRequestLarge(bookingNotices);
            final String trackingId;
            if (synchronously) {
                trackingId = bookingNoticeService.submitBookingNoticesSync(tenantContext, bookingNotices);
            } else {
                trackingId = bookingNoticeService.submitBookingNoticesAsync(tenantContext, bookingNotices);
            }
            response = Response.status(Response.Status.OK)
                    .entity(responseHandler.createSuccessResponse(trackingId))
                    .build();
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e.getMessage(), Response.Status.BAD_REQUEST);
        } catch (ValidationException e) {
            log.error("Submitted invalid booking notices.", e);
            response = Response.status(Response.Status.BAD_REQUEST)
                    .entity(responseHandler.createValidationErrorResponse(e))
                    .build();
        } catch (RequestLargeException e) {
            response = Response.status(Response.Status.REQUEST_ENTITY_TOO_LARGE)
                    .entity(responseHandler.createRequestEntityLargeErrorResponse())
                    .build();
        }
        return response;
    }

    private void checkIfRequestLarge(final List<BookingNotice> bookingNotices) throws RequestLargeException {
        if (bookingNotices.size() > REQUEST_SIZE_LIMIT)
            throw new RequestLargeException("Request payload large");
    }
}
