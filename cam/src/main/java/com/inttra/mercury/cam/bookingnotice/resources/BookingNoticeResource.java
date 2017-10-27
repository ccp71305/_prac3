package com.inttra.mercury.cam.bookingnotice.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.service.BookingNoticeService;
import com.inttra.mercury.cam.bookingnotice.service.ValidationException;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.List;

@Path("/booking-notices")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Slf4j
public class BookingNoticeResource {
    private final static int REQUEST_SIZE_LIMIT_IN_KB = 32 * 1024;
    private final BookingNoticeService bookingNoticeService;
    private final ResponseHandler responseHandler;

    @Inject
    public BookingNoticeResource(BookingNoticeService bookingNoticeService, ResponseHandler responseHandler) {
        this.bookingNoticeService = bookingNoticeService;
        this.responseHandler = responseHandler;
    }

    @POST
    @Timed
    @Path("/")
    public Response submitBookings(@Context final HttpServletRequest request,
                                   @Context SecurityContext securityContext,
                                   List<BookingNotice> bookingNotices) {
        final User user = (User) securityContext.getUserPrincipal();
        Response response;
        try {
            checkIfRequestLarge(request);
            String trackingId = bookingNoticeService.submitBookings(bookingNotices, user);
            response = Response.status(Response.Status.OK)
                    .entity(responseHandler.createSuccessResponse(trackingId))
                    .build();
        } catch (ValidationException e) {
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

    private void checkIfRequestLarge(final HttpServletRequest request) throws RequestLargeException {
        if (request.getContentLength() > REQUEST_SIZE_LIMIT_IN_KB)
            throw new RequestLargeException("Request payload large");
    }
}
