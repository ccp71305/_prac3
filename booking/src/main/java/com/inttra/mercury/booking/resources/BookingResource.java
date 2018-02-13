package com.inttra.mercury.booking.resources;

import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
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
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.booking.service.ValidationService;
import com.inttra.mercury.booking.util.MessageSupport;

@Path("/")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class BookingResource {

    private static final MessageSupport messages = new MessageSupport("BookingResource");

    private BookingService bookingService;

    private ValidationService validationService;

    @Inject
    public BookingResource(BookingService bookingService, ValidationService validationService) {
        this.bookingService = bookingService;
        this.validationService = validationService;
    }

    @Timed
    @GET
    @Path("/{inttrareference}")
    public BookingResponse<BookingView> getBooking(
            @Context SecurityContext sc, @NotNull @NotEmpty @PathParam("inttrareference") String inttraReference)
            throws Exception {
        BookingView bookingView =
                bookingService.getBooking((InttraPrincipal) sc.getUserPrincipal(), inttraReference);
        if (bookingView != null) {
            return new BookingResponse<BookingView>(bookingView);
        } else {
            throw new NotFoundException(
                    messages.resolveMessage(
                            "bookingNotFound",
                            MessageSupport.newELContext("bookingId", inttraReference)));
        }
    }

    @Timed
    @POST
    @Path("/request")
    public Response request(
            @Context SecurityContext sc,
            BookingRequestContract contract)
            throws Exception {
        return Response.ok(bookingService.request((InttraPrincipal) sc.getUserPrincipal(), contract))
                .build();
    }

    @Timed
    @POST
    @Path("/request/validate")
    @RolesAllowed({"BOOKING_ADMIN"})
    public Response validateRequest(
            @Context SecurityContext sc,
            BookingRequestContract contract)
            throws Exception {
        return Response.ok(validationService.validate((InttraPrincipal) sc.getUserPrincipal(), contract))
                .build();
    }


    @Timed
    @POST
    @Path("{inttrareference}/confirm")
    public Response confirm(
            @Context SecurityContext sc,
            @NotNull @NotEmpty @PathParam("inttrareference") String inttraReference,
            BookingConfirmContract contract)
            throws Exception {
        contract.setInttraReference(inttraReference);
        return Response.ok(bookingService.confirm((InttraPrincipal) sc.getUserPrincipal(), contract))
                .build();
    }

    @Timed
    @POST
    @Path("{inttrareference}/confirm/validate")
    @RolesAllowed({"BOOKING_ADMIN"})
    public Response validateConfirm(
            @Context SecurityContext sc,
            @NotNull @NotEmpty @PathParam("inttrareference") String inttraReference,
            BookingConfirmContract contract)
            throws Exception {
        contract.setInttraReference(inttraReference);
        return Response.ok(validationService.validate((InttraPrincipal) sc.getUserPrincipal(), contract))
                .build();
    }

    @Timed
    @POST
    @Path("{inttrareference}/amend")
    public Response amend(
            @Context SecurityContext sc,
            @NotNull @NotEmpty @PathParam("inttrareference") String inttraReference,
            BookingRequestContract contract)
            throws Exception {
        contract.setInttraReference(inttraReference);
        return Response.ok(bookingService.amend((InttraPrincipal) sc.getUserPrincipal(), contract))
                .build();
    }

    @Timed
    @POST
    @Path("{inttrareference}/amend/validate")
    @RolesAllowed({"BOOKING_ADMIN"})
    public Response validateAmend(
            @Context SecurityContext sc,
            @NotNull @NotEmpty @PathParam("inttrareference") String inttraReference,
            BookingRequestContract contract)
            throws Exception {
        contract.setInttraReference(inttraReference);
        return Response.ok(validationService.validate((InttraPrincipal) sc.getUserPrincipal(), contract))
                .build();
    }

    @Timed
    @POST
    @Path("{inttrareference}/cancel")
    public Response cancel(
            @Context SecurityContext sc,
            @NotNull @NotEmpty @PathParam("inttrareference") String inttraReference,
            CancelMessage contract)
            throws Exception {
        contract.setInttraReference(inttraReference);
        return Response.ok(bookingService.cancel((InttraPrincipal) sc.getUserPrincipal(), contract))
                .build();
    }

    @Timed
    @POST
    @Path("{inttrareference}/cancel/validate")
    @RolesAllowed({"BOOKING_ADMIN"})
    public Response validateCancel(
            @Context SecurityContext sc,
            @NotNull @NotEmpty @PathParam("inttrareference") String inttraReference,
            CancelMessage contract)
            throws Exception {
        contract.setInttraReference(inttraReference);
        return Response.ok(validationService.validate((InttraPrincipal) sc.getUserPrincipal(), contract))
                .build();
    }

    @Timed
    @POST
    @Path("{inttrareference}/decline")
    public Response decline(
            @Context SecurityContext sc,
            @NotNull @NotEmpty @PathParam("inttrareference") String inttraReference,
            BookingConfirmContract contract)
            throws Exception {
        contract.setInttraReference(inttraReference);
        return Response.ok(bookingService.decline((InttraPrincipal) sc.getUserPrincipal(), contract))
                .build();
    }

    @Timed
    @POST
    @Path("{inttrareference}/decline/validate")
    @RolesAllowed({"BOOKING_ADMIN"})
    public Response validateDecline(
            @Context SecurityContext sc,
            @NotNull @NotEmpty @PathParam("inttrareference") String inttraReference,
            BookingConfirmContract contract)
            throws Exception {
        contract.setInttraReference(inttraReference);
        return Response.ok(validationService.validate((InttraPrincipal) sc.getUserPrincipal(), contract))
                .build();
    }

    @Timed
    @POST
    @Path("{inttrareference}/replace")
    public Response replace(
            @Context SecurityContext sc,
            @NotNull @NotEmpty @PathParam("inttrareference") String inttraReference,
            BookingConfirmContract contract)
            throws Exception {
        contract.setInttraReference(inttraReference);
        return Response.ok(bookingService.replace((InttraPrincipal) sc.getUserPrincipal(), contract))
                .build();
    }

    @Timed
    @POST
    @Path("{inttrareference}/replace/validate")
    @RolesAllowed({"BOOKING_ADMIN"})
    public Response validateReplace(
            @Context SecurityContext sc,
            @NotNull @NotEmpty @PathParam("inttrareference") String inttraReference,
            BookingConfirmContract contract)
            throws Exception {
        contract.setInttraReference(inttraReference);
        return Response.ok(validationService.validate((InttraPrincipal) sc.getUserPrincipal(), contract))
                .build();
    }

    @Timed
    @POST
    @Path("{inttrareference}/acknowledge")
    public Response acknowledge(
            @Context SecurityContext sc,
            @NotNull @NotEmpty @PathParam("inttrareference") String inttraReference,
            BookingConfirmContract contract)
            throws Exception {
        contract.setInttraReference(inttraReference);
        return Response.ok(bookingService.pending((InttraPrincipal) sc.getUserPrincipal(), contract))
                .build();
    }

    @Timed
    @POST
    @Path("{inttrareference}/acknowledge/validate")
    @RolesAllowed({"BOOKING_ADMIN"})
    public Response validateAcknowledge(
            @Context SecurityContext sc,
            @NotNull @NotEmpty @PathParam("inttrareference") String inttraReference,
            BookingConfirmContract contract)
            throws Exception {
        contract.setInttraReference(inttraReference);
        return Response.ok(validationService.validate((InttraPrincipal) sc.getUserPrincipal(), contract))
                .build();
    }

}
