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

import com.inttra.mercury.booking.model.BookingDeclineContract;
import org.hibernate.validator.constraints.NotEmpty;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.booking.service.ValidationService;
import com.inttra.mercury.booking.util.MessageSupport;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

@Path("/")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Booking API")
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
    @Path("/{inttraReferenceId}")
    @ApiOperation("Retreive a booking given its INTTRA reference ID")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public BookingResponse<BookingView> getBooking(
        @Context SecurityContext sc, @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference)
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
    @ApiOperation("Submit a new booking request")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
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
    @ApiOperation(value = "Validate a new booking message, but make no changes to the system", notes = "BOOKING_ADMIN role is required")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public Response validateRequest(
            @Context SecurityContext sc,
            BookingRequestContract contract)
            throws Exception {
            return Response.ok(validationService.validate((InttraPrincipal) sc.getUserPrincipal(), contract))
                .build();
        }
    

    @Timed
    @POST
    @Path("{inttraReferenceId}/confirm")
    @ApiOperation(value = "Confirm a submitted booking", notes = "Carrier operation")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public Response confirm(
        @Context SecurityContext sc,
        @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
        ConfirmPendingMessage contract)
        throws Exception {
        contract.setInttraReference(inttraReference);
        return Response.ok(bookingService.confirm((InttraPrincipal) sc.getUserPrincipal(), contract))
            .build();
    }

    @Timed
    @POST
    @Path("{inttraReferenceId}/confirm/validate")
	@RolesAllowed({"BOOKING_ADMIN"})
    @ApiOperation(value = "Validate a confirmation message, but make no changes to the system", notes = "BOOKING_ADMIN role is required")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public Response validateConfirm(
        @Context SecurityContext sc,
        @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
        ConfirmPendingMessage contract)
        throws Exception {
        contract.setInttraReference(inttraReference);
        return Response.ok(validationService.validate((InttraPrincipal) sc.getUserPrincipal(), contract))
            .build();
    }
    
    @Timed
    @POST
    @Path("{inttraReferenceId}/amend")
    @ApiOperation(value = "Amend a submitted booking")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public Response amend(
        @Context SecurityContext sc,
        @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
        BookingRequestContract contract)
        throws Exception {
        contract.setInttraReference(inttraReference);
        return Response.ok(bookingService.amend((InttraPrincipal) sc.getUserPrincipal(), contract))
            .build();
    }

    @Timed
    @POST
    @Path("{inttraReferenceId}/amend/validate")
	@RolesAllowed({"BOOKING_ADMIN"})
    @ApiOperation(value = "Validate an amendment message, but make no changes to the system", notes = "BOOKING_ADMIN role is required")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public Response validateAmend(
        @Context SecurityContext sc,
        @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
        BookingRequestContract contract)
        throws Exception {
        contract.setInttraReference(inttraReference);
        return Response.ok(validationService.validate((InttraPrincipal) sc.getUserPrincipal(), contract))
            .build();
    }

    @Timed
    @POST
    @Path("{inttraReferenceId}/cancel")
    @ApiOperation(value = "Cancel a submitted booking")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public Response cancel(
        @Context SecurityContext sc,
        @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
        CancelMessage contract)
        throws Exception {
        contract.setInttraReference(inttraReference);
        return Response.ok(bookingService.cancel((InttraPrincipal) sc.getUserPrincipal(), contract))
            .build();
    }

    @Timed
    @POST
    @Path("{inttraReferenceId}/cancel/validate")
	@RolesAllowed({"BOOKING_ADMIN"})
    @ApiOperation(value = "Validate an cancellation message, but make no changes to the system", notes = "BOOKING_ADMIN role is required")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public Response validateCancel(
        @Context SecurityContext sc,
        @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
        CancelMessage contract)
        throws Exception {
        contract.setInttraReference(inttraReference);
        return Response.ok(validationService.validate((InttraPrincipal) sc.getUserPrincipal(), contract))
            .build();
    }

    @Timed
    @POST
    @Path("{inttraReferenceId}/decline")
    @ApiOperation(value = "Decline a submitted booking", notes = "Carrier operation")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public Response decline(
        @Context SecurityContext sc,
        @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
        BookingDeclineContract contract)
        throws Exception {
        contract.setInttraReference(inttraReference);
        return Response.ok(bookingService.decline((InttraPrincipal) sc.getUserPrincipal(), contract))
            .build();
    }

    @Timed
    @POST
    @Path("{inttraReferenceId}/decline/validate")
	@RolesAllowed({"BOOKING_ADMIN"})
    @ApiOperation(value = "Validate a decline message, but make no changes to the system", notes = "BOOKING_ADMIN role is required")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public Response validateDecline(
        @Context SecurityContext sc,
        @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
        ConfirmPendingMessage contract)
        throws Exception {
        contract.setInttraReference(inttraReference);
        return Response.ok(validationService.validate((InttraPrincipal) sc.getUserPrincipal(), contract))
            .build();
    }

    @Timed
    @POST
    @Path("{inttraReferenceId}/replace")
    @ApiOperation(value = "Replace a submitted booking")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public Response replace(
        @Context SecurityContext sc,
        @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
        ConfirmPendingMessage contract)
        throws Exception {
        contract.setInttraReference(inttraReference);
        return Response.ok(bookingService.replace((InttraPrincipal) sc.getUserPrincipal(), contract))
            .build();
    }

    @Timed
    @POST
    @Path("{inttraReferenceId}/replace/validate")
	@RolesAllowed({"BOOKING_ADMIN"})
    @ApiOperation(value = "Validate an replace message, but make no changes to the system", notes = "BOOKING_ADMIN role is required")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public Response validateReplace(
        @Context SecurityContext sc,
        @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
        ConfirmPendingMessage contract)
        throws Exception {
        contract.setInttraReference(inttraReference);
        return Response.ok(validationService.validate((InttraPrincipal) sc.getUserPrincipal(), contract))
            .build();
    }

    @Timed
    @POST
    @Path("{inttraReferenceId}/acknowledge")
    @ApiOperation(value = "Acknowledge a submitted booking", notes = "Carrier operation")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public Response acknowledge(
        @Context SecurityContext sc,
        @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
        ConfirmPendingMessage contract)
        throws Exception {
        contract.setInttraReference(inttraReference);
        return Response.ok(bookingService.pending((InttraPrincipal) sc.getUserPrincipal(), contract))
            .build();
    }
	
    @Timed
    @POST
    @Path("{inttraReferenceId}/acknowledge/validate")
	@RolesAllowed({"BOOKING_ADMIN"})
    @ApiOperation(value = "Validate an acknowledge/pending message, but make no changes to the system", notes = "BOOKING_ADMIN role is required")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public Response validateAcknowledge(
        @Context SecurityContext sc,
        @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
        ConfirmPendingMessage contract)
        throws Exception {
        contract.setInttraReference(inttraReference);
        return Response.ok(validationService.validate((InttraPrincipal) sc.getUserPrincipal(), contract))
            .build();
    }

}
