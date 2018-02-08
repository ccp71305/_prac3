package com.inttra.mercury.booking.service;

import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Booker;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Carrier;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Carrier_CounterParty;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.values;

import java.time.OffsetDateTime;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import javax.inject.Inject;
import javax.inject.Singleton;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.enrichment.LocationEnrichment;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingConfirmContract;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.resources.BookingView;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationPlan;
import com.inttra.mercury.booking.validation.ValidationPlanFactory;

import lombok.extern.slf4j.Slf4j;

@Singleton
@Slf4j
public class BookingService {

    public static final String INTTRA_ALIAS_OWNER = "1000";

    private static final MessageSupport messages = new MessageSupport("PartyValidations");

    private PlatformService platformService;
    private BookingDetailDao bookingDetailDao;
    private PartyLocator partyLocator;
    private BookingLocator bookingLocator;
    private BookingEventRelay relay;
    private ValidationPlanFactory validationPlanFactory;
    private BookingAuthorizer authorizer;
    private GeographyService geographyService;
    private LocationEnrichment locationEnrichment;

    @Inject
    public BookingService(
            PlatformService platformService,
            BookingDetailDao bookingDetailDao,
            PartyLocator partyLocator,
            BookingLocator bookingLocator,
            BookingEventRelay relay,
            ValidationPlanFactory validationPlanFactory,
            BookingAuthorizer authorizer,
            GeographyService geographyService) {
        this.platformService = platformService;
        this.bookingDetailDao = bookingDetailDao;
        this.partyLocator = partyLocator;
        this.bookingLocator = bookingLocator;
        this.relay = relay;
        this.validationPlanFactory = validationPlanFactory;
        this.authorizer = authorizer;
        this.geographyService = geographyService;
        this.locationEnrichment = new LocationEnrichment(this.geographyService, this.platformService);
    }

    /**
     * Compute a 400 day expiry date from the given instant.
     */
    public static final Date calcExpiresOn(OffsetDateTime odt) {
        OffsetDateTime expiresOn = odt.plusDays(400);
        return Date.from(expiresOn.toInstant());
    }

    /**
     * Generate a new booking ID as a 32 character hex string without dashes.
     */
    public static final String calcBookingId() {
        return UUID.randomUUID().toString().replaceAll("\\-", "");
    }
    
    /**
     * Calculate the default channel for a given actor. Assumes users are coming in
     * through the web, clients through EDI.
     */
    public static final Channel calcDefaultChannel(InttraPrincipal actor) {
    	return actor instanceof User ? Channel.WEB : Channel.EDI; // XXX how to handle desktop?
    }

    Audit newAudit(InttraPrincipal actor, OffsetDateTime now) {
        Audit a = new Audit();
        a.setCreatedBy(actor.getName());
        a.setCreatedDateUtc(now.toLocalDate());
        a.setLastModifiedBy(actor.getName());
        a.setLastModifiedDateUtc(now.toLocalDate());
        return a;
    }

    public BookingView getBooking(InttraPrincipal actor, String inttraReference) throws Exception {
        Booking booking = bookingLocator.findByBookingId(inttraReference);
        if (booking != null) {
            return new BookingView(booking, bookingDetailDao.findByBookingId(inttraReference));
        } else {
            return null;
        }
    }

    BookingDetail newBookingDetail(
            Contract contract,
            ValidationContext context,
            BookingState to,
            String bookingId,
            Date expiresOn,
            Audit a,
            Channel channel)
            throws Exception {

    	if (channel == null) {
    		throw new IllegalArgumentException("Must specify channel when adding booking detail");
    	}

        BookingDetail detail = new BookingDetail(bookingId, contract, expiresOn);

        detail.setAudit(a);
        detail.setState(to);
        detail.setChannel(channel);

        detail.setCarrierId(context.getCarrier().getPartyId());
        detail.setCarrierName(context.getCarrier().getPartyName());
        detail.setBookerId(context.getBooker().getPartyId());
        detail.setBookerName(context.getBooker().getPartyName());
        detail.setCarrierReferenceNumber(contract.getCarrierReferenceNumber());
        detail.setShipmentId(contract.getShipmentId());

        if (contract.getShipperId() != null) {
            detail.setShipperId(context.getShipper().getPartyId());
            detail.setShipperName(context.getShipper().getPartyName());
        }

        if (contract.getForwarderId() != null) {
            detail.setForwarderId(context.getForwarder().getPartyId());
            detail.setForwarderName(context.getForwarder().getPartyName());
        }

        bookingDetailDao.save(detail);

        return detail;
    }

    BookingResult create(Contract contract, ValidationContext context, BookingState to, Channel channel)
            throws Exception {
    	
    	log.debug("Creating booking in state {}", to);
        
    	OffsetDateTime now = OffsetDateTime.now();

        Audit a = newAudit(context.getActor(), now);

        BookingDetail detail =
                newBookingDetail(contract, context, to, calcBookingId(), calcExpiresOn(now), a, channel);

        Booking booking = new Booking(detail);

        relay.bookingWasCreated(booking, detail);

        log.info("Created new booking {} in state {}", booking.getBookingId(), to);

        return new BookingResult(booking, detail);
    }

    BookingResult update(Contract contract, ValidationContext context, BookingState to, Channel channel)
            throws Exception {

        OffsetDateTime now = OffsetDateTime.now();

        Audit a = newAudit(context.getActor(), now);

        Booking booking = context.getBooking();

        BookingDetail detail =
                newBookingDetail(contract, context, to, booking.getBookingId(), booking.getExpiresOn(), a, channel);
        booking.addDetail(detail);

        relay.bookingWasUpdated(booking, detail);

        log.info("Applied action {} to booking {}, current state is {}", contract.getBookingStateValue(),
                booking.getBookingId(), booking.calcState());

        return new BookingResult(booking, booking.getDetails());
    }

    BookingResult ignore(BookingState state, Booking booking) {
        if (booking != null) {
            log.info("Ignoring action {} on booking {} in state {}", state, booking.getBookingId(), booking.calcState());
            return new BookingResult();
        } else {
            log.info("Ignoring action {} on non-existent booking", state);
            return new BookingResult();
        }
    }

    public BookingResult confirm(InttraPrincipal actor, BookingConfirmContract contract) throws Exception {
    	return confirm(actor, contract, calcDefaultChannel(actor));
    }
    
    public BookingResult confirm(InttraPrincipal actor, BookingConfirmContract contract, Channel channel)
            throws Exception {

        ValidationContext context = validate(actor, contract);

        BookingResult result = getBookingResultFromValidationContext(context);
        if (result != null) {
            return result;
        }

        Booking booking = context.getBooking();
        if (booking != null) {
            Optional<BookingState> to =
                    BookingState.calcTransition(
                            booking.calcState(), Carrier, contract.getBookingStateValue());
            return update(contract, context, to.get(), channel);
        } else {
            return create(contract, context, BookingState.CONFIRM, channel); 
        }
    }

    public BookingResult pending(InttraPrincipal actor, BookingConfirmContract contract)
            throws Exception {
    	return pending(actor, contract, calcDefaultChannel(actor));
    }
    
    public BookingResult pending(InttraPrincipal actor, BookingConfirmContract contract, Channel channel)
            throws Exception {

        ValidationContext context = validate(actor, contract);

        BookingResult result = getBookingResultFromValidationContext(context);
        if (result != null) {
            return result;
        }

        Booking booking = context.getBooking();
        if (booking != null) {
            Optional<BookingState> to =
                    BookingState.calcTransition(
                            booking.calcState(), Carrier, contract.getBookingStateValue());
            return update(contract, context, to.get(), channel);
        } else {
            return ignore(BookingState.PENDING, booking);
        }
    }

    public BookingResult decline(InttraPrincipal actor, BookingConfirmContract contract)
            throws Exception {
       	return decline(actor, contract, calcDefaultChannel(actor));
    }
            
    public BookingResult decline(InttraPrincipal actor, BookingConfirmContract contract, Channel channel)
            throws Exception {

        ValidationContext context = validate(actor, contract);

        BookingResult result = getBookingResultFromValidationContext(context);
        if (result != null) {
            return result;
        }

        Booking booking = context.getBooking();
        if (booking != null) {
            BookingState state = booking.calcState();
            if (state == BookingState.DECLINE || state == BookingState.CANCEL) {
                return ignore(BookingState.DECLINE, booking);
            } else {
                Optional<BookingState> to =
                        BookingState.calcTransition(state, Carrier, contract.getBookingStateValue());
                return update(contract, context, to.get(), channel);
            }
        } else {
            return ignore(BookingState.DECLINE, booking);
        }
    }
    
    public BookingResult amend(InttraPrincipal actor, BookingRequestContract contract)
            throws Exception {
    	return amend(actor, contract, calcDefaultChannel(actor));
    }

    public BookingResult amend(InttraPrincipal actor, BookingRequestContract contract, Channel channel)
            throws Exception {
        ValidationContext context = validate(actor, contract);

        BookingResult result = getBookingResultFromValidationContext(context);
        if (result != null) {
            return result;
        }

        Booking booking = context.getBooking();
        Optional<BookingState> to =
                BookingState.calcTransition(
                        booking.calcState(), Carrier_CounterParty, contract.getBookingStateValue());
        return update(contract, context, to.get(), channel);
    }
    
    public BookingResult cancel(InttraPrincipal actor, CancelMessage contract)
            throws Exception {
    	return cancel(actor, contract, calcDefaultChannel(actor));
    }

    public BookingResult cancel(InttraPrincipal actor, CancelMessage contract, Channel channel)
            throws Exception {
        ValidationContext context = validate(actor, contract);

        BookingResult result = getBookingResultFromValidationContext(context);
        if (result != null) {
            return result;
        }
        Booking booking = context.getBooking();
        BookingState state = booking.calcState();
        Optional<BookingState> to =
                BookingState.calcTransition(state, Carrier_CounterParty, contract.getBookingStateValue());
        if (state == BookingState.CANCEL
                || state == BookingState.DECLINE
                || state == BookingState.REPLACE) {
            return ignore(BookingState.CANCEL, booking);
        } else {
            return update(contract, context, to.get(), channel);
        }
    }
    
    public BookingResult replace(InttraPrincipal actor, BookingConfirmContract contract)
            throws Exception {
    	return replace(actor, contract, calcDefaultChannel(actor));
    }

    public BookingResult replace(InttraPrincipal actor, BookingConfirmContract contract, Channel channel)
            throws Exception {

        ValidationContext context = validate(actor, contract);

        BookingResult result = getBookingResultFromValidationContext(context);
        if (result != null) {
            return result;
        }

        Booking booking = context.getBooking();
        if (booking != null) {
            Optional<BookingState> to =
                    BookingState.calcTransition(
                            booking.calcState(), Carrier, contract.getBookingStateValue());
            return update(contract, context, to.get(), channel);
        } else {
            return ignore(BookingState.REPLACE, booking);
        }
    }
    
    public BookingResult request(InttraPrincipal actor, BookingRequestContract contract) throws Exception {
    	return request(actor, contract, calcDefaultChannel(actor));
    }
    
    public BookingResult request(InttraPrincipal actor, BookingRequestContract contract, Channel channel)
            throws Exception {
        ValidationContext context = validate(actor, contract);

        BookingResult result = getBookingResultFromValidationContext(context);
        if (result != null) {
            return result;
        }
        return create(contract, context, BookingState.REQUEST, channel);
    }

    //TODO break this up so there isn't one path for all request types.
    public ValidationContext validate(InttraPrincipal actor, Contract contract) throws Exception {
        log.debug("Validating the booking contract from companyId {}", actor.getCompanyId());
        ValidationContext context = buildValidationContext(actor, contract);

        authorizer.checkAccess(context, contract);

        ValidationPlan plan = buildValidationPlan(contract, context);
        List<ValidationError> errors = plan.apply(contract, context);
        context.setValidationErrors(errors);
        return context;
    }
    
    ValidationPlan buildValidationPlan(Contract contract, ValidationContext context) {
        ValidationPlan plan = validationPlanFactory.newValidationPlan(contract, context);
        return plan;
    }

    ValidationContext buildValidationContext(InttraPrincipal actor, Contract contract)
            throws Exception {

        // Party P would like to take action A on booking B with input I
        BookingState action = contract.getBookingStateValue();

        if (action == null) {
            throw new IllegalArgumentException(
                    String.format("Can't determine action for contract %s", contract));
        }

        //TODO Remove this once Raghul adds CompanyName to InttraPrincipal.
        Party actorParty = partyLocator.resolveParty(
                new SimpleParty(PartyRole.Requestor, String.valueOf(actor.getCompanyId()), null), null);
        actor.setCompanyName(actorParty.getPartyName());

        Set<Party> resolvedParties = new HashSet<Party>();

        Party booker = partyLocator.resolveParty(contract.getBooker(), INTTRA_ALIAS_OWNER);
        if (booker != null) {
            resolvedParties.add(booker);
        } else {
            throw new IllegalArgumentException(
                    messages.resolveMessage("PV-17", MessageSupport.newELContext()));
        }

        Party carrier = partyLocator.resolveParty(contract.getCarrier(), booker.getPartyId());
        if (carrier != null) {
            resolvedParties.add(carrier);
        } else {
            throw new IllegalArgumentException(
                    messages.resolveMessage("PV-18", MessageSupport.newELContext()));
        }

        Booking booking =
                bookingLocator.getBooking(
                        carrier != null ? carrier.getPartyId() : null,
                        booker != null ? booker.getPartyId() : null,
                        contract);

        // add any other parties already present on the booking
        // have to inverse the loop once we get rid of party role enumerations and combine BRParty And
        // BCParty
        for (PartyRole role : values()) {
            Party party = contract.getParty(role);
            if (party != null && (party.getPartyRole() != Booker || party.getPartyRole() != Carrier)) {
                resolvedParties.add(partyLocator.resolveParty(party, booker.getPartyId()));
            }
        }

        Set<LocationAdditionalInfo> locationAdditionalInfoSet =
                new HashSet<LocationAdditionalInfo>(
                        this.locationEnrichment.enrichTransactionLocation(contract, booker.getPartyId()));

        ValidationContext context =
                new ValidationContext(this, actor, booking, resolvedParties, locationAdditionalInfoSet);

        return context;
    }

    private BookingResult getBookingResultFromValidationContext(ValidationContext context) {
        return (context.getValidationErrors().size() > 0
                ? new BookingResult(context.getValidationErrors(), BookingDisposition.REJECTED)
                : null);
    }

    public MessageSupport getMessages() {
        return messages;
    }

    PlatformService getPlatformService() {
        return platformService;
    }

    PartyLocator getPartyLocator() {
        return partyLocator;
    }

    void setPartyLocator(PartyLocator partyLocator) {
        this.partyLocator = partyLocator;
    }

    BookingDetailDao getBookingDetailDao() {
        return bookingDetailDao;
    }

    BookingLocator getBookingLocator() {
        return bookingLocator;
    }

    BookingEventRelay getBookingEventRelay() {
        return relay;
    }

    LocationEnrichment getLocationEnrichment() {
        return this.locationEnrichment;
    }

    void setLocationEnrichment(LocationEnrichment locationEnrichment) {
        this.locationEnrichment = locationEnrichment;
    }

    ValidationPlanFactory getValidationPlanFactory() {
        return this.validationPlanFactory;
    }
}
