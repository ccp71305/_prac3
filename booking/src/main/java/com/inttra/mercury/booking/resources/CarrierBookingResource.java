package com.inttra.mercury.booking.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineRequest;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.booking.service.ValidationService;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.containertracking.model.Container;
import com.inttra.mercury.containertracking.model.ContainerTrackingEventMessage;
import com.inttra.mercury.containertracking.service.ContainerTrackingService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.hibernate.validator.constraints.NotEmpty;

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
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Path("/")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Carrier Booking API")
public class CarrierBookingResource {

    private static final MessageSupport messages = new MessageSupport("BookingResource");

    private BookingService bookingService;

    private ValidationService validationService;

	private ContainerTrackingService containerTrackingService;

    @Inject
    public CarrierBookingResource(BookingService bookingService,
                                  ValidationService validationService,
                                  ContainerTrackingService containerTrackingService) {
        this.bookingService = bookingService;
        this.validationService = validationService;
        this.containerTrackingService = containerTrackingService;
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
        return validationService.validate((InttraPrincipal) sc.getUserPrincipal(), contract);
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
        try {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DateFormat.CCYYMMDDHHMM.toString());
            declineReplaceMessage.setCreationDate(new com.inttra.mercury.booking.model.Common.Artifacts.Date(
                    simpleDateFormat.parse(declineReplaceMessage.getCreationDate().getDateValue()).toString() ,
                    DateFormat.CCYYMMDDHHMM));
        } catch (Exception e) {
            declineReplaceMessage.setCreationDate(new com.inttra.mercury.booking.model.Common.Artifacts.Date(
                    DateFormat.CCYYMMDDHHMM.toString(LocalDateTime.now()),
                    DateFormat.CCYYMMDDHHMM));
        }
        declineReplaceMessage.setTransactionContact(new Contact(actor.calcFullName(),
                ContactType.InformationContact,
                ((User) actor).getPrimaryPhone() != null ? Collections.singletonList(((User) actor).getPrimaryPhone()) : Collections.emptyList(),
                ((User) actor).getFax() != null ? Collections.singletonList(((User) actor).getFax()) : Collections.emptyList(),
                ((User) actor).getEmailAddress() != null ? Collections.singletonList(((User) actor).getEmailAddress()) : Collections.emptyList()));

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
        return validationService.validate(actor, contract);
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
        return validationService.validate(actor, contract);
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
        return validationService.validate(actor, contract);
    }

	@GET
	@Path("/{inttraReferenceNumber}/containers")
	@ApiOperation(value = "Fetch all containers and associated events for a given booking")
	@ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
	public List<Container> findByInttraReferenceNumber(@Context SecurityContext sc, @NotNull @NotEmpty @PathParam("inttraReferenceNumber") String inttraReferenceNumber) throws Exception {
		InttraPrincipal actor = (InttraPrincipal)sc.getUserPrincipal();
		List<Container> containers = containerTrackingService.getContainers(actor, inttraReferenceNumber); 
		if (containers != null) {
			return containers;
		}
		else {
			throw new NotFoundException(
					messages.resolveMessage(
							"bookingNotFound",
							MessageSupport.newELContext("bookingId", inttraReferenceNumber)));
		}
	}

	@GET
	@Path("/{inttraReferenceNumber}/containers/{equipmentId}")
	@ApiOperation(value = "Fetch a single container and associated events for a given booking")
	@ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
	public Container findByInttraReferenceNumberAndEquipmentId(@Context SecurityContext sc, 
			@NotNull @NotEmpty @PathParam("inttraReferenceNumber") String inttraReferenceNumber, 
			@NotNull @NotEmpty @PathParam("equipmentId") String equipmentId) throws Exception {
		InttraPrincipal actor = (InttraPrincipal)sc.getUserPrincipal();
		Container container = containerTrackingService.getContainer(actor, inttraReferenceNumber, equipmentId);
		if (container != null) {
			return container;
		}
		else {
			throw new NotFoundException(
					messages.resolveMessage(
							"bookingNotFound",
							MessageSupport.newELContext("bookingId", inttraReferenceNumber)));
		}
	}
	
	@POST
	@Path("/containers")
	@ApiOperation(value = "Add container tracking events")
	@ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
	public int addContainerTrackingEvents(@Context SecurityContext sc, List<ContainerTrackingEventMessage> payloads) throws Exception {
		InttraPrincipal actor = (InttraPrincipal)sc.getUserPrincipal();
		payloads.forEach(x -> x.setZip("API"));
		return containerTrackingService.addEvents(actor, payloads);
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
