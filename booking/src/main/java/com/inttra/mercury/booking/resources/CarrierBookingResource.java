package com.inttra.mercury.booking.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineRequest;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.booking.service.ValidationService;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.booking.validation.ValidationContext;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.NotEmpty;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import java.util.Collections;
import java.util.List;

@Path("/")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Carrier Booking API")
@Slf4j
public class CarrierBookingResource {
    
    private BookingService bookingService;

    private ValidationService validationService;
    
    @Inject
    public CarrierBookingResource(BookingService bookingService,
                                  ValidationService validationService) {
        this.bookingService = bookingService;
        this.validationService = validationService;
    }
    
    @Timed
    @POST
    @Path("{inttraReferenceId}/confirm")
    @RolesAllowed({"BOOKING_CPD"})
    @ApiOperation(value = "Confirm a submitted booking", notes = "Carrier operation", response = BookingResult.class)
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public Response confirm(@Context SecurityContext sc,
                                 @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
                                 ConfirmPendingMessage contract) {
        contract.setInttraReference(inttraReference);
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        contract.setChannel(BookingResourceUtil.calcDefaultChannel(actor));
        if (contract.getChannel() == Channel.API || contract.getChannel() == Channel.WEB) {
            log.info("Booking Payload : "+ Json.toJsonString(contract));
        }
        return BookingResourceUtil.calcResponse(bookingService.confirm((InttraPrincipal) actor, contract, null));
    }

    @Timed
    @POST
    @Path("{inttraReferenceId}/confirm/validate")
	@RolesAllowed({"BOOKING_ADMIN"})
    @ApiOperation(value = "Validate a confirmation message, but make no changes to the system", notes = "BOOKING_ADMIN role is required")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public ValidationContext validateConfirm(@Context SecurityContext sc,
                                             @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
                                             ConfirmPendingMessage contract) {
        contract.setInttraReference(inttraReference);
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        contract.setChannel(BookingResourceUtil.calcDefaultChannel(actor));
        return validationService.validate((InttraPrincipal) sc.getUserPrincipal(), contract,null);
    }

    @Timed
    @POST
    @Path("{inttraReferenceId}/decline")
    @RolesAllowed({"BOOKING_CPD"})
    @ApiOperation(value = "Decline a submitted booking", notes = "Carrier operation", response = BookingResult.class)
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public Response decline(@Context SecurityContext sc,
                            @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
                            DeclineRequest contract) {
        DeclineReplaceMessage declineReplaceMessage = new DeclineReplaceMessage();
        declineReplaceMessage.setInttraReference(inttraReference);
        declineReplaceMessage.setBookingState(BookingState.DECLINE);
        declineReplaceMessage.setGeneralComments(Collections.singletonList(contract.getGeneralComments()));
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        BookingResourceUtil.setCreationDate(declineReplaceMessage);

        if (actor instanceof User ) {
            declineReplaceMessage.setTransactionContact(new Contact(actor.calcFullName(),
                ContactType.ConfirmedWith,
                ((User) actor).getPrimaryPhone() != null ? Collections.singletonList(((User) actor).getPrimaryPhone()) : Collections.emptyList(),
                ((User) actor).getFax() != null ? Collections.singletonList(((User) actor).getFax()) : Collections.emptyList(),
                ((User) actor).getEmailAddress() != null ? Collections.singletonList(((User) actor).getEmailAddress()) : Collections.emptyList()));
        } else {
            declineReplaceMessage.setTransactionContact(new Contact(actor.calcFullName(),
                    ContactType.ConfirmedWith,
                    Collections.emptyList(),
                    Collections.emptyList(),
                    ((Client) actor).getEmailAddress() != null ? Collections.singletonList(((Client) actor).getEmailAddress()) : Collections.emptyList()));
        }

            declineReplaceMessage.setChannel(BookingResourceUtil.calcDefaultChannel(actor));
        return BookingResourceUtil.calcResponse(bookingService.decline(actor, declineReplaceMessage, null));
    }

    @Timed
    @POST
    @Path("{inttraReferenceId}/decline/validate")
	@RolesAllowed({"BOOKING_ADMIN"})
    @ApiOperation(value = "Validate a decline message, but make no changes to the system", notes = "BOOKING_ADMIN role is required")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public ValidationContext validateDecline(@Context SecurityContext sc,
                                             @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
                                             ConfirmPendingMessage contract) {
        contract.setInttraReference(inttraReference);
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        contract.setChannel(BookingResourceUtil.calcDefaultChannel(actor));
        return validationService.validate(actor, contract,null);
    }

    @Timed
    @POST
    @Path("{inttraReferenceId}/replace")
    @RolesAllowed({"BOOKING_CPD"})
    @ApiOperation(value = "Replace a submitted booking", response = BookingResult.class)
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public Response replace(@Context SecurityContext sc,
                                 @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
                                 DeclineReplaceMessage contract) {
        contract.setInttraReference(inttraReference);
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        contract.setChannel(BookingResourceUtil.calcDefaultChannel(actor));
        if (contract.getChannel() == Channel.API || contract.getChannel() == Channel.WEB) {
            log.info("Booking Payload : "+ Json.toJsonString(contract));
        }
        return BookingResourceUtil.calcResponse(bookingService.replace(actor, contract, null));
    }

    @Timed
    @POST
    @Path("{inttraReferenceId}/replace/validate")
	@RolesAllowed({"BOOKING_ADMIN"})
    @ApiOperation(value = "Validate an replace message, but make no changes to the system", notes = "BOOKING_ADMIN role is required")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public ValidationContext validateReplace(@Context SecurityContext sc,
                                             @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
                                             ConfirmPendingMessage contract) {
        contract.setInttraReference(inttraReference);
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        contract.setChannel(BookingResourceUtil.calcDefaultChannel(actor));
        return validationService.validate(actor, contract,null);
    }

    @Timed
    @POST
    @Path("{inttraReferenceId}/acknowledge")
    @RolesAllowed({"BOOKING_CPD"})
    @ApiOperation(value = "Acknowledge a submitted booking", notes = "Carrier operation", response = BookingResult.class)
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public Response acknowledge(@Context SecurityContext sc,
                                     @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
                                     ConfirmPendingMessage contract) {
        contract.setInttraReference(inttraReference);
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        contract.setChannel(BookingResourceUtil.calcDefaultChannel(actor));
        if (contract.getChannel() == Channel.API || contract.getChannel() == Channel.WEB) {
            log.info("Booking Payload : "+ Json.toJsonString(contract));
        }
        return BookingResourceUtil.calcResponse(bookingService.pending(actor, contract, null));
    }

    @Timed
    @POST
    @Path("{inttraReferenceId}/acknowledge/validate")
	@RolesAllowed({"BOOKING_ADMIN"})
    @ApiOperation(value = "Validate an acknowledge/pending message, but make no changes to the system", notes = "BOOKING_ADMIN role is required")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public ValidationContext validateAcknowledge(@Context SecurityContext sc,
                                                 @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
                                                 ConfirmPendingMessage contract) {
        contract.setInttraReference(inttraReference);
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        contract.setChannel(BookingResourceUtil.calcDefaultChannel(actor));
        return validationService.validate(actor, contract,null);
    }

	@POST
	@Path("/{inttraReferenceNumber}/s3archive")
	@ApiOperation(value = "Archive (or re-archive) all details for a given booking to S3")
	@ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
	public List<String> s3Archive(@Context SecurityContext sc, @PathParam("inttraReferenceNumber") String inttraReferenceNumber) {
		InttraPrincipal actor = (InttraPrincipal)sc.getUserPrincipal();
		return bookingService.s3Archive(actor, inttraReferenceNumber);
	}
	
}
