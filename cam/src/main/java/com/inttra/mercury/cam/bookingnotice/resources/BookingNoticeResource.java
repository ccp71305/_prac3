package com.inttra.mercury.cam.bookingnotice.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeError;
import com.inttra.mercury.cam.bookingnotice.service.BookingNoticeSubmitterService;
import com.inttra.mercury.cam.bookingnotice.service.ValidationException;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.tenant.TenantContextFactory;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;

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
import java.util.Collections;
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
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Booking notices are valid"),
            @ApiResponse(code = 202, message = "At least one of the booking notices is invalid"),
            @ApiResponse(code = 413, message = "Request contains more than " + REQUEST_SIZE_LIMIT + " booking notices")
    })
    public Response submitBookingNotices(@Context SecurityContext securityContext,
                                         List<BookingNotice> bookingNotices,
                                         @QueryParam("sync") boolean synchronously) {
        try {
            TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
            validateParameters(bookingNotices);

            final String trackingId;
            if (synchronously) {
                trackingId = bookingNoticeService.submitBookingNoticesSync(tenantContext, bookingNotices);
            } else {
                trackingId = bookingNoticeService.submitBookingNoticesAsync(tenantContext, bookingNotices);
            }
            return Response.status(Response.Status.OK)
                    .entity(responseHandler.createSuccessResponse(trackingId))
                    .build();
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e.getMessage(), Response.Status.BAD_REQUEST);
        } catch (ValidationException e) {
            log.info("Submitted invalid booking notices. " + e.getMessage());
            return Response.status(Response.Status.ACCEPTED)
                    .entity(responseHandler.createValidationErrorResponse(e))
                    .build();
        } catch (RequestLargeException e) {
            return Response.status(Response.Status.REQUEST_ENTITY_TOO_LARGE)
                    .entity(responseHandler.createRequestEntityLargeErrorResponse())
                    .build();
        }
    }

    private void validateParameters(final List<BookingNotice> bookingNotices) {
        if (bookingNotices == null) {
            final BookingNoticeError error = BookingNoticeError.builder()
                    .message("Request payload is empty").build();
            throw new ValidationException(StringUtils.EMPTY, Collections.singletonList(error));
        }

        if (bookingNotices.size() > REQUEST_SIZE_LIMIT) {
            throw new RequestLargeException("Request payload too large");
        }
    }
}
