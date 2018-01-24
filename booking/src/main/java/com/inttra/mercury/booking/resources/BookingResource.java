package com.inttra.mercury.booking.resources;

import com.inttra.mercury.booking.model.Contract;
import javax.inject.Inject;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;

import org.hibernate.validator.constraints.NotEmpty;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.model.BookingConfirmContract;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingConfirmationStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.util.CollectionSupport;

@Path("/")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class BookingResource {

    private static final MessageSupport messages = new MessageSupport("BookingResource");

    private BookingService bookingService;

    @Inject
    public BookingResource(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @Timed
    @GET
    @Path("/{bookingId}")
    public BookingResponse<BookingView> getBooking(
        @Context SecurityContext sc, @NotNull @NotEmpty @PathParam("bookingId") String bookingId)
        throws Exception {
        BookingView bookingView =
            bookingService.getBooking((InttraPrincipal) sc.getUserPrincipal(), bookingId);
        if (bookingView != null) {
            return new BookingResponse<BookingView>(bookingView);
        } else {
            throw new NotFoundException(
                messages.resolveMessage(
                    "bookingNotFound",
                    MessageSupport.newELContext(CollectionSupport.map("bookingId", bookingId))));
        }
    }

    @Timed
    @POST
    @Path("/")
    public BookingResponse<BookingResult> handle(
        @Context SecurityContext sc, @Valid Contract contract) throws Exception {
    	// XXX the type of the contract parameter is incorrect, can only handle request/amend/cancel
        BookingResult bookingResult = bookingService.handle((InttraPrincipal) sc.getUserPrincipal(), contract);
        return new BookingResponse<BookingResult>(bookingResult);
    }

    @Timed
    @POST
    @Path("/request")
    public Response request(@Context SecurityContext sc, Contract contract) throws Exception {
    	contract.setBookingState(BookingRequestStateType.BookingRequest);
        return Response.ok(bookingService.handle((InttraPrincipal) sc.getUserPrincipal(), contract)).build();
    }

    @Timed
    @POST
    @Path("/{bookingId}/confirm")
    public Response confirm(
        @Context SecurityContext sc,
        @NotNull @NotEmpty @PathParam("bookingId") String bookingId,
        BookingConfirmContract contract)
        throws Exception {
    	contract.setBookingState(BookingConfirmationStateType.BookingConfirmation);
        contract.setBookingId(bookingId);
        return Response.ok(bookingService.handle((InttraPrincipal) sc.getUserPrincipal(), contract))
            .build();
    }

    @Timed
    @POST
    @Path("/{bookingId}/amend")
    public Response amend(
        @Context SecurityContext sc,
        @NotNull @NotEmpty @PathParam("bookingId") String bookingId,
        BookingRequestContract contract)
        throws Exception {
    	contract.setBookingState(BookingRequestStateType.BookingAmendment);
        contract.setBookingId(bookingId);
        return Response.ok(bookingService.handle((InttraPrincipal) sc.getUserPrincipal(), contract))
            .build();
    }

    @Timed
    @POST
    @Path("/{bookingId}/cancel")
    public Response cancel(
        @Context SecurityContext sc,
        @NotNull @NotEmpty @PathParam("bookingId") String bookingId,
        BookingRequestContract contract)
        throws Exception {
    	contract.setBookingState(BookingRequestStateType.BookingCancellation);
        contract.setBookingId(bookingId);
        return Response.ok(bookingService.handle((InttraPrincipal) sc.getUserPrincipal(), contract))
            .build();
    }

    @Timed
    @POST
    @Path("/{bookingId}/decline")
    public Response decline(
        @Context SecurityContext sc,
        @NotNull @NotEmpty @PathParam("bookingId") String bookingId,
        BookingConfirmContract contract)
        throws Exception {
    	contract.setBookingState(BookingConfirmationStateType.BookingDeclination);
        contract.setBookingId(bookingId);
        return Response.ok(bookingService.handle((InttraPrincipal) sc.getUserPrincipal(), contract))
            .build();
    }

    @Timed
    @POST
    @Path("/{bookingId}/replace")
    public Response replace(
        @Context SecurityContext sc,
        @NotNull @NotEmpty @PathParam("bookingId") String bookingId,
        BookingConfirmContract contract)
        throws Exception {
    	contract.setBookingState(BookingConfirmationStateType.BookingReplace);
        contract.setBookingId(bookingId);
        return Response.ok(bookingService.handle((InttraPrincipal) sc.getUserPrincipal(), contract))
            .build();
    }

    @Timed
    @POST
    @Path("/{bookingId}/acknowledge")
    public Response acknowledge(
        @Context SecurityContext sc,
        @NotNull @NotEmpty @PathParam("bookingId") String bookingId,
        BookingConfirmContract contract)
        throws Exception {
    	contract.setBookingState(BookingConfirmationStateType.BookingPending);
        contract.setBookingId(bookingId);
        return Response.ok(bookingService.handle((InttraPrincipal) sc.getUserPrincipal(), contract))
            .build();
    }
}
