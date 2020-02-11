package com.inttra.mercury.booking.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.CancelRequest;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.booking.service.BookingSummaryService;
import com.inttra.mercury.booking.service.ValidationService;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.dynamo.respository.exception.DBRecordNotFoundException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.validator.constraints.NotEmpty;

import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Path("/")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Customer Booking API")
public class CustomerBookingResource {

    private static final MessageSupport messages = new MessageSupport("BookingResource");

    private BookingService bookingService;

    private ValidationService validationService;

    private NetworkParticipantService participantService;

    private BookingSummaryService bookingSummaryService;

    @Inject
    CustomerBookingResource(BookingService bookingService,
                           ValidationService validationService,
                           NetworkParticipantService networkParticipantService, BookingSummaryService bookingSummaryService) {
        this.bookingService = bookingService;
        this.validationService = validationService;
        this.participantService = networkParticipantService;
        this.bookingSummaryService = bookingSummaryService;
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
        contract.setChannel(BookingResourceUtil.calcDefaultChannel(actor));
        return BookingResourceUtil.calcResponse(bookingService.request(actor, contract, null));
    }

    @Timed
    @POST
    @Path("/request/validate")
    @RolesAllowed({"BOOKING_ADMIN"})
    @ApiOperation(value = "Validate a new booking message, but make no changes to the system", notes = "BOOKING_ADMIN role is required")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public ValidationContext validateRequest(@Context SecurityContext sc, BookingRequestContract contract) {
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        contract.setChannel(BookingResourceUtil.calcDefaultChannel(actor));
        return validationService.validate(actor, contract);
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
        contract.setChannel(BookingResourceUtil.calcDefaultChannel(actor));
        return BookingResourceUtil.calcResponse(bookingService.amend(actor, contract, null));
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
        contract.setChannel(BookingResourceUtil.calcDefaultChannel(actor));
        return validationService.validate((InttraPrincipal) sc.getUserPrincipal(), contract);
    }

    @Timed
    @POST
    @Path("{inttraReferenceId}/cancel")
    @RolesAllowed({"BOOKING_RAC"})
    @ApiOperation(value = "Cancel a submitted booking", response = BookingResult.class)
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public Response cancel(@Context SecurityContext sc,
                                @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference,
                                CancelRequest contract) {
        final InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        CancelMessage cancelMessage = new CancelMessage();
        cancelMessage.setInttraReference(inttraReference);
        if (contract != null) {
            cancelMessage.setGeneralComments(Collections.singletonList(contract.getGeneralComments()));
        }
        try {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DateFormat.CCYYMMDDHHMM.toString());
            cancelMessage.setCreationDate(new com.inttra.mercury.booking.model.Common.Artifacts.Date(
                    simpleDateFormat.parse(cancelMessage.getCreationDate().getDateValue()).toString() ,
                    DateFormat.CCYYMMDDHHMM));
        } catch (Exception e) {
            cancelMessage.setCreationDate(new com.inttra.mercury.booking.model.Common.Artifacts.Date(
                    DateFormat.CCYYMMDDHHMM.toString(LocalDateTime.now()),
                    DateFormat.CCYYMMDDHHMM));
        }
        cancelMessage.setTransactionContact(new Contact(actor.calcFullName(),
                ContactType.InformationContact,
                ((User) actor).getPrimaryPhone() != null ? Collections.singletonList(((User) actor).getPrimaryPhone()) : Collections.emptyList(),
                ((User) actor).getFax() != null ? Collections.singletonList(((User) actor).getFax()) : Collections.emptyList(),
                ((User) actor).getEmailAddress() != null ? Collections.singletonList(((User) actor).getEmailAddress()) : Collections.emptyList()));

        cancelMessage.setChannel(BookingResourceUtil.calcDefaultChannel(actor));
        return BookingResourceUtil.calcResponse(bookingService.cancel(actor, cancelMessage, null));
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
        contract.setChannel(BookingResourceUtil.calcDefaultChannel(actor));
        return validationService.validate(actor, contract);
    }

    @Timed
    @DELETE
    @Path("{inttraReferenceId}")
    @RolesAllowed({"BOOKING_ADMIN"})
    @ApiOperation(value = "Delete all booking versions for a given inttraRef", notes = "BOOKING_ADMIN role is required")
    @ApiImplicitParams({ @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header") })
    public Response delete(@Context SecurityContext sc,
                          @NotNull @NotEmpty @PathParam("inttraReferenceId") String inttraReference) {
        try {
            return BookingResourceUtil.calcResponse(bookingService.delete(inttraReference));
        } catch (DBRecordNotFoundException ex){
            throw new NotFoundException(String.format("Booking not found in db %s",inttraReference));
        }
    }

    private void setBooker(InttraPrincipal principal, TransactionParty party) {
        // This exception should never happen.
        NetworkParticipant participant = participantService.getByNetworkParticipantId(principal.getNetworkParticipantId())
                .orElseThrow(() -> new IllegalStateException("Network Participant not found for User: " + principal.getId() + " with ParticipantId: " + principal.getNetworkParticipantId()));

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

            Address address = Address.builder()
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

        // Add Booker contacts from Submitter if missing
        // if no contacts are available - set information contact list to empty list
        List<Contact> informationContacts = party.getContacts() == null ? Collections.emptyList() :
                party.getContacts()
                        .stream()
                        .filter( contact ->
                        contact.getContactType().equals(ContactType.InformationContact))
                        .collect(Collectors.toList());

        // if no information contact is available or if no contacts are available
        if (informationContacts.isEmpty()) {
            User user = (User) principal;
            if (user.getPrimaryPhone() != null && !user.getPrimaryPhone().isEmpty()) {
                Contact userInformationContact = Contact.builder()
                        .name(user.getFirstName().concat(" ").concat(user.getSurName()))
                        .contactType(ContactType.InformationContact)
                        .phones(Collections.singletonList(user.getPrimaryPhone()))
                        .build();
                if (party.getContacts() == null) {
                    List<Contact> contacts = new ArrayList<>();
                    contacts.add(userInformationContact);
                    party.setContacts(contacts);
                } else {
                    party.getContacts().add(userInformationContact);
                }
            }
        }
    }

	@GET
	@Timed
	@Path("/ov/{carrierId}")
	@ApiOperation(value = "List the optional validations configured for the specified carrier for the supplied places of receipt/delivery and channel")
	@ApiImplicitParams({@ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
	public List<String> calcCarrierRules(
			@Context SecurityContext secCtx,
			@NotNull @PathParam("carrierId") Integer carrierId,
			@QueryParam("placeOfReceiptLocationCode") String placeOfReceiptLocationCode,
			@QueryParam("placeOfDeliveryLocationCode") String placeOfDeliveryLocationCode,
			@QueryParam("channel") Channel channel) {
        final InttraPrincipal actor = (InttraPrincipal) secCtx.getUserPrincipal();
		return validationService.calcCarrierRules(actor, String.valueOf(carrierId), String.valueOf(actor.getCompanyId()), placeOfReceiptLocationCode, placeOfDeliveryLocationCode, channel);
	}

    @GET
    @Path("/bo/summary")
    @ApiOperation(value = "Booking Summary - counts of each state ")
    @ApiImplicitParams({@ApiImplicitParam(name = "Authorization", example = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header")})
    public BookingSummaryResponse getSummaryByCompanyId(@Context SecurityContext sc,
                                                        @NotNull @QueryParam("rangeInDays") Integer rangeInDays) {
        InttraPrincipal actor = (InttraPrincipal) sc.getUserPrincipal();
        return bookingSummaryService.getBookingSummary(actor.getCompanyId(), rangeInDays);
    }

}


