package com.inttra.mercury.booking.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.common.event.EventLogger;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.booking.service.ValidationService;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.containertracking.model.Container;
import com.inttra.mercury.containertracking.model.ContainerTrackingEventMessage;
import com.inttra.mercury.containertracking.service.ContainerTrackingService;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalInt;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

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

import org.apache.commons.lang3.StringUtils;
import org.hibernate.validator.constraints.NotEmpty;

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

    private NetworkParticipantService participantService;
    
    private EventLogger eventLogger;
    
	private ContainerTrackingService containerTrackingService;

    @Inject
    public BookingResource(BookingService bookingService,
                           ValidationService validationService,
                           NetworkParticipantServiceImpl networkParticipantService,
                           ContainerTrackingService containerTrackingService) {
        this.bookingService = bookingService;
        this.validationService = validationService;
        this.participantService = networkParticipantService;
        this.containerTrackingService = containerTrackingService;
    }

    @Timed
    @GET
    @Path("/{inttraReferenceId}")
    @ApiOperation("Retrieve a booking given its INTTRA reference ID")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public List<BookingDetail> getBooking(@Context SecurityContext sc,
                                          @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference) {
        Booking booking = bookingService.getBooking((InttraPrincipal) sc.getUserPrincipal(), inttraReference);
        if (booking != null) {
            return booking.getDetails();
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
    @RolesAllowed({"BOOKING_RAC"})
    @ApiOperation(value = "Submit a new booking request", response = BookingResult.class)
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public Response request(@Context SecurityContext sc, BookingRequestContract contract) {
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();

        TransactionParty party = contract.getParty(PartyRole.Booker);
        if ( party == null ) {
            party = new TransactionParty();
            contract.addTransactionParty(party);
        }
        setBooker(actor, party);
        return calcResponse(bookingService.request((InttraPrincipal) actor, contract, calcDefaultChannel(actor), null));
    }

    @Timed
    @POST
    @Path("/request/validate")
	@RolesAllowed({"BOOKING_ADMIN"})
    @ApiOperation(value = "Validate a new booking message, but make no changes to the system", notes = "BOOKING_ADMIN role is required")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public ValidationContext validateRequest(@Context SecurityContext sc, BookingRequestContract contract) {
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        return validationService.validate((InttraPrincipal) actor, contract, calcDefaultChannel(actor));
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
        return calcResponse(bookingService.confirm((InttraPrincipal) actor, contract, calcDefaultChannel(actor), null));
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
        return validationService.validate((InttraPrincipal) sc.getUserPrincipal(), contract, calcDefaultChannel(actor));
    }

    @Timed
    @POST
    @Path("{inttraReferenceId}/amend")
    @RolesAllowed({"BOOKING_RAC"})
    @ApiOperation(value = "Amend a submitted booking", response = BookingResult.class)
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public Response amend(@Context SecurityContext sc,
                               @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
                               BookingRequestContract contract) {
        contract.setInttraReference(inttraReference);
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        return calcResponse(bookingService.amend((InttraPrincipal) actor, contract, calcDefaultChannel(actor), null));
    }

    @Timed
    @POST
    @Path("{inttraReferenceId}/amend/validate")
	@RolesAllowed({"BOOKING_ADMIN"})
    @ApiOperation(value = "Validate an amendment message, but make no changes to the system", notes = "BOOKING_ADMIN role is required")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public ValidationContext validateAmend(@Context SecurityContext sc,
                                           @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
                                           BookingRequestContract contract) {
        contract.setInttraReference(inttraReference);
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        return validationService.validate((InttraPrincipal) sc.getUserPrincipal(), contract, calcDefaultChannel(actor));
    }

    @Timed
    @POST
    @Path("{inttraReferenceId}/cancel")
    @RolesAllowed({"BOOKING_RAC"})
    @ApiOperation(value = "Cancel a submitted booking", response = BookingResult.class)
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public Response cancel(@Context SecurityContext sc,
                                @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
                                CancelMessage contract) {
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        contract.setInttraReference(inttraReference);
        try {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DateFormat.CCYYMMDDHHMM.toString());
            contract.setMessageDate(new com.inttra.mercury.booking.model.Common.Artifacts.Date(
                    simpleDateFormat.parse(contract.getCreationDate().getDateValue()).toString() ,
                    DateFormat.CCYYMMDDHHMM));
        } catch (Exception e) {
            contract.setMessageDate(new com.inttra.mercury.booking.model.Common.Artifacts.Date(
                    DateFormat.CCYYMMDDHHMM.toString(LocalDateTime.now()),
                    DateFormat.CCYYMMDDHHMM));
        }
        contract.setTransactionContact(new Contact(actor.calcFullName(),
                ContactType.InformationContact,
                ((User) actor).getPrimaryPhone() != null ? Collections.singletonList(((User) actor).getPrimaryPhone()) : Collections.emptyList(),
                ((User) actor).getFax() != null ? Collections.singletonList(((User) actor).getFax()) : Collections.emptyList(),
                ((User) actor).getEmailAddress() != null ? Collections.singletonList(((User) actor).getEmailAddress()) : Collections.emptyList()));

        return calcResponse(bookingService.cancel(actor, contract, calcDefaultChannel(actor), null));
    }

    @Timed
    @POST
    @Path("{inttraReferenceId}/cancel/validate")
	@RolesAllowed({"BOOKING_ADMIN"})
    @ApiOperation(value = "Validate an cancellation message, but make no changes to the system", notes = "BOOKING_ADMIN role is required")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public ValidationContext validateCancel(@Context SecurityContext sc,
                                            @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
                                            CancelMessage contract) {
        contract.setInttraReference(inttraReference);
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        return validationService.validate(actor, contract, calcDefaultChannel(actor));
    }

    @Timed
    @POST
    @Path("{inttraReferenceId}/decline")
    @RolesAllowed({"BOOKING_CPD"})
    @ApiOperation(value = "Decline a submitted booking", notes = "Carrier operation", response = BookingResult.class)
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public Response decline(@Context SecurityContext sc,
                                 @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
                                 DeclineReplaceMessage contract) {
        contract.setInttraReference(inttraReference);
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        return calcResponse(bookingService.decline(actor, contract, calcDefaultChannel(actor), null));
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
        return validationService.validate(actor, contract, calcDefaultChannel(actor));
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
        return calcResponse(bookingService.replace(actor, contract, calcDefaultChannel(actor), null));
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
        return validationService.validate(actor, contract, calcDefaultChannel(actor));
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
        return calcResponse(bookingService.pending(actor, contract, calcDefaultChannel(actor), null));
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
        return validationService.validate(actor, contract, calcDefaultChannel(actor));
    }


    /**
     * Calculate the default channel for a given actor. Assumes users are coming in
     * through the web, clients through API.
     *
     * EDI will be managed / submitted through BookingProcessorTask
     * Email will be handled by a email receiver service.
     *
     */
    public static final Channel calcDefaultChannel(InttraPrincipal actor) {
        return actor instanceof User ? Channel.WEB : Channel.API;
    }

    private Party setBooker(InttraPrincipal principal, TransactionParty party) {
        //This exception should never happen.
        NetworkParticipant participant = participantService.getByNetworkParticipantId(principal.getNetworkParticipantId())
                .orElseThrow(() -> {
            return new IllegalStateException("Network Participant not found for User: "
                        + principal.getId() + " with ParticipantId: " + principal.getNetworkParticipantId() );
        });

        party.setPartyINTTRACompanyId(principal.getCompanyId().toString());
        party.setPartyName1(participant.getName1());
        party.setPartyName2(participant.getName2());

        if (participant.getAddress() != null && !participant.getAddress().isEmpty()) {
            com.inttra.mercury.booking.networkservices.participant.model.Address participantAddress = participant.getAddress().get(0);
            String street1 = null;
            String street2 = null;
            String street3 = null;

            if (StringUtils.isNotBlank(participantAddress.getStreet1())) {
                street1 = participantAddress.getStreet1();
                if(street1.length() > 35) {
                    street1 = street1.substring(0,35);
                }
            }
            if (StringUtils.isNotBlank(participantAddress.getStreet2())) {
                street2 = participantAddress.getStreet2();
                if(street2.length() > 35) {
                    street2 = street2.substring(0,35);
                }
            }
            if (StringUtils.isNotBlank(participantAddress.getStreet3())) {
                street3 = participantAddress.getStreet3();
                if(street3.length() > 35) {
                    street3 = street3.substring(0,35);
                }
            }

            Address address =
                    Address.builder()
                            .unstructuredAddress01(street1)
                            .unstructuredAddress02(street2)
                            .unstructuredAddress03(street3)
                            .city(participantAddress.getCity())
                            .postalCode(participantAddress.getPostalCode())
                            .state(participantAddress.getSubdivision())
                            .country(Country.builder().countryName(participantAddress.getCountry()).build())
                            .build();
            party.setAddress(address);
        }

        return party;
    }
    
    Response calcResponse(BookingResult bookingResult) {
    	switch (bookingResult.getDisposition()) {
    	case APPLIED:
    	case APPLIED_WITH_WARNINGS:
    	case IGNORED:
    		return Response.ok(bookingResult).build();
    	case REJECTED:
    		return Response.status(Response.Status.BAD_REQUEST).entity(bookingResult).build();
    	default:
    		throw new IllegalArgumentException(String.format("Unknown BookingDisposition %s", bookingResult.getDisposition()));
    	}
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

    @Timed
    @GET
    @Path("/{inttraReferenceNumber}/{sequenceNumber}")
    @ApiOperation("Retrieve index of a booking version given its INTTRA reference Number and sequence Number")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public Integer getBookingVersionIndex(@Context SecurityContext sc,
                                          @NotNull @NotEmpty @PathParam("inttraReferenceNumber") String inttraReferenceNumber,
                                          @NotNull @NotEmpty @PathParam("sequenceNumber") String sequenceNumber) throws Exception {
        Booking booking = bookingService.getBooking((InttraPrincipal) sc.getUserPrincipal(), inttraReferenceNumber);
        if (booking != null) {
            List<BookingDetail> sortedBookingDetails =
                    booking.getDetails().stream()
                            // sort by received date asc
                            .sorted(Comparator.comparing(BookingDetail::getExpiresOn))
                            .collect(Collectors.toList());
            OptionalInt index = IntStream.range(0, sortedBookingDetails.size())
                    .filter(i -> sequenceNumber.equals(sortedBookingDetails.get(i).getSequenceNumber()))
                    .findFirst();
            return !index.isPresent() ? 1 : index.getAsInt();
        } else {
            throw new NotFoundException(
                    messages.resolveMessage(
                            "bookingNotFound",
                            MessageSupport.newELContext("bookingId", inttraReferenceNumber)));
        }
    }

}
