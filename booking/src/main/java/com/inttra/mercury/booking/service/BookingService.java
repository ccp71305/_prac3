package com.inttra.mercury.booking.service;


import com.inttra.mercury.booking.enrichment.LocationEnrichment;
import java.time.OffsetDateTime;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import javax.inject.Inject;
import javax.inject.Singleton;

import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.enrichment.LocationEnrichment;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingConfirmContract;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.resources.BookingView;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationPlan;
import com.inttra.mercury.booking.validation.ValidationPlanFactory;
import java.time.OffsetDateTime;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import javax.inject.Inject;
import javax.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Singleton
public class BookingService {

    private static final Logger logger = LoggerFactory.getLogger(BookingService.class);

    private static final MessageSupport messages = new MessageSupport("messages");

    private PlatformService platformService;

    private BookingDetailDao bookingDetailDao;

    private CarrierLocator carrierLocator;

    private BookerLocator bookerLocator;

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
        CarrierLocator carrierLocator,
        BookerLocator bookerLocator,
        BookingLocator bookingLocator,
        BookingEventRelay relay,
        ValidationPlanFactory validationPlanFactory,
        BookingAuthorizer authorizer,
        GeographyService geographyService) {
        this.platformService = platformService;
        this.bookingDetailDao = bookingDetailDao;
        this.carrierLocator = carrierLocator;
        this.bookerLocator = bookerLocator;
        this.bookingLocator = bookingLocator;
        this.relay = relay;
        this.validationPlanFactory = validationPlanFactory;
        this.authorizer = authorizer;
        this.geographyService = geographyService;
        this.locationEnrichment = new LocationEnrichment(this.geographyService,this.platformService);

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

    Audit newAudit(InttraPrincipal actor, OffsetDateTime now) {
        Audit a = new Audit();
        a.setCreatedBy(actor.getName());
        a.setCreatedDateUtc(now.toLocalDate());
        a.setLastModifiedBy(actor.getName());
        a.setLastModifiedDateUtc(now.toLocalDate());
        return a;
    }

    public BookingView getBooking(InttraPrincipal actor, String bookingId) throws Exception {
        Booking booking = bookingLocator.findByBookingId(bookingId);
        if (booking != null) {
            return new BookingView(booking, bookingDetailDao.findByBookingId(bookingId));
        } else {
            return null;
        }
    }
    
    BookingDetail newBookingDetail(Contract contract, ValidationContext context, BookingState to, String bookingId, Date expiresOn, Audit a)
    		throws Exception {

    	BookingDetail detail = new BookingDetail(bookingId, contract, expiresOn);

    	detail.setAudit(a);
    	detail.setState(to);

    	detail.setCarrierId(context.getCarrier().getPartyId());
    	detail.setCarrierName(context.getCarrier().getPartyName());
    	detail.setBookerId(context.getBooker().getPartyId());
    	detail.setBookerName(context.getBooker().getPartyName());
    	detail.setCarrierReferenceNumber(contract.getCarrierReferenceNumber());
    	detail.setShipmentId(contract.getShipmentId());

    	if (contract.getShipperId() != null) {
    		Party shipper =
    				carrierLocator.getParty(
    						new SimpleParty(PartyRole.Shipper, contract.getShipperId(), null),
    						context.getBooker());
    		detail.setShipperId(shipper.getPartyId());
    		detail.setShipperName(shipper.getPartyName());
    	}

    	if (contract.getForwarderId() != null) {
    		Party forwarder =
    				carrierLocator.getParty(
    						new SimpleParty(PartyRole.Forwarder, contract.getForwarderId(), null),
    						context.getBooker());
    		detail.setShipperId(forwarder.getPartyId());
    		detail.setShipperName(forwarder.getPartyName());
    	}

    	bookingDetailDao.save(detail);

    	return detail;

    }

    BookingResult create(Contract contract, ValidationContext context, BookingState to) throws Exception {
    	
    	OffsetDateTime now = OffsetDateTime.now();
    	
        Audit a = newAudit(context.getActor(), now);

    	BookingDetail detail = newBookingDetail(contract, context, to, calcBookingId(), calcExpiresOn(now), a);
    	
    	Booking booking = new Booking(detail);
    	
        relay.bookingWasCreated(booking, detail);

        logger.info(
            String.format(
                "Created new booking %s in state %s", booking.getBookingId(), to));

        return new BookingResult(booking, detail);

    }
    
    BookingResult update(Contract contract, ValidationContext context, BookingState to)
            throws Exception {
    	
    	OffsetDateTime now = OffsetDateTime.now();
    	
        Audit a = newAudit(context.getActor(), now);
        
        Booking booking = context.getBooking();

        BookingDetail detail = newBookingDetail(contract, context, to, booking.getBookingId(), booking.getExpiresOn(), a);
        booking.addDetail(detail);
    	
        relay.bookingWasUpdated(booking, detail);

        logger.info(
            String.format(
                "Applied action %s to booking %s, current state is %s",
                contract.getBookingStateValue(), booking.getBookingId(), booking.calcState()));

        return new BookingResult(booking, booking.getDetails());

    }
    
    BookingResult ignore(BookingState state, Booking booking) {
        if (booking != null) {
            logger.info(
                String.format(
                    "Ignoring action %s on booking %s in state %s",
                    state, booking.getBookingId(), booking.calcState()));
            return new BookingResult();
        } else {
            logger.info(String.format("Ignoring action %s on non-existent booking", state));
            return new BookingResult();
        }
    }

    public BookingResult confirm(InttraPrincipal actor, BookingConfirmContract contract) throws Exception {

        ValidationContext context = validate(actor, contract);

        if (context.getValidationErrors().size() > 0) {
            return new BookingResult(context.getValidationErrors(), BookingDisposition.REJECTED);
        }

        Booking booking = context.getBooking();
        if (booking != null) {
            Optional<BookingState> to =
                BookingState.calcTransition(
                    booking.calcState(), PartyRole.Carrier, contract.getBookingStateValue());
            return update(contract, context, to.get());
        } else {
            return create(contract, context, BookingState.CONFIRM);
        }
    }

    public BookingResult pending(InttraPrincipal actor, BookingConfirmContract contract)
        throws Exception {

        ValidationContext context = validate(actor, contract);

        if (context.getValidationErrors().size() > 0) {
            return new BookingResult(context.getValidationErrors(), BookingDisposition.REJECTED);
        }

        Booking booking = context.getBooking();
        if (booking != null) {
            Optional<BookingState> to =
                BookingState.calcTransition(
                    booking.calcState(), PartyRole.Carrier, contract.getBookingStateValue());
            return update(contract, context, to.get());
        } else {
            return ignore(BookingState.PENDING, booking);
        }
    }

    public BookingResult decline(InttraPrincipal actor, BookingConfirmContract contract)
        throws Exception {

        ValidationContext context = validate(actor, contract);

        if (context.getValidationErrors().size() > 0) {
            return new BookingResult(context.getValidationErrors(), BookingDisposition.REJECTED);
        }

        Booking booking = context.getBooking();
        if (booking != null) {
            BookingState state = booking.calcState();
            if (state == BookingState.DECLINE || state == BookingState.CANCEL) {
                return ignore(BookingState.DECLINE, booking);
            } else {
                Optional<BookingState> to =
                    BookingState.calcTransition(state, PartyRole.Carrier, contract.getBookingStateValue());
                return update(contract, context, to.get());
            }
        } else {
            return ignore(BookingState.DECLINE, booking);
        }
    }

    public BookingResult amend(InttraPrincipal actor, BookingRequestContract contract)
        throws Exception {
        ValidationContext context = validate(actor, contract);

        if (context.getValidationErrors().size() > 0) {
            return new BookingResult(context.getValidationErrors(), BookingDisposition.REJECTED);
        }

        Booking booking = context.getBooking();
        Optional<BookingState> to =
            BookingState.calcTransition(
                booking.calcState(), PartyRole.Carrier_CounterParty, contract.getBookingStateValue());
        return update(contract, context, to.get());
    }

    public BookingResult cancel(InttraPrincipal actor, BookingRequestContract contract)
        throws Exception {
        ValidationContext context = validate(actor, contract);

        if (context.getValidationErrors().size() > 0) {
            return new BookingResult(context.getValidationErrors(), BookingDisposition.REJECTED);
        }
        Booking booking = context.getBooking();
        BookingState state = booking.calcState();
        Optional<BookingState> to =
            BookingState.calcTransition(
                state, PartyRole.Carrier_CounterParty, contract.getBookingStateValue());
        if (state == BookingState.CANCEL
            || state == BookingState.DECLINE
            || state == BookingState.REPLACE) {
            return ignore(BookingState.CANCEL, booking);
        } else {
            return update(contract, context, to.get());
        }
    }

    public BookingResult replace(InttraPrincipal actor, BookingConfirmContract contract)
        throws Exception {

        ValidationContext context = validate(actor, contract);

        if (context.getValidationErrors().size() > 0) {
            return new BookingResult(context.getValidationErrors(), BookingDisposition.REJECTED);
        }

        Booking booking = context.getBooking();
        if (booking != null) {
            Optional<BookingState> to =
                BookingState.calcTransition(
                    booking.calcState(), PartyRole.Carrier, contract.getBookingStateValue());
            return update(contract, context, to.get());
        } else {
            return ignore(BookingState.REPLACE, booking);
        }
    }

    public BookingResult request(InttraPrincipal actor, BookingRequestContract contract)
        throws Exception {
        ValidationContext context = validate(actor, contract);

        if (context.getValidationErrors().size() > 0) {
            return new BookingResult(context.getValidationErrors(), BookingDisposition.REJECTED);
        }
        return create(contract, context, BookingState.REQUEST);
    }

    public ValidationContext validate(InttraPrincipal actor, Contract contract) throws Exception {
        ValidationContext context = buildValidationContext(actor, contract);
        ValidationPlan plan = validationPlanFactory.newValidationPlan(contract, context);
        List<ValidationError> errors = plan.apply(contract, context);
        context.setValidationErrors(errors);
        return context;
    }

    public ValidationContext buildValidationContext(InttraPrincipal actor, Contract contract)
        throws Exception {

        // Party P would like to take action A on booking B with input I

        BookingState action = contract.getBookingStateValue();

        if (action == null) {
            throw new IllegalArgumentException(
                String.format("Can't determine action for contract %s", contract));
        }

        Set<Party> resolvedParties = new HashSet<Party>();

        Party booker = bookerLocator.getParty(contract);
        if (booker != null) {
            resolvedParties.add(booker);
        }

        Party carrier = carrierLocator.getParty(contract);
        if (carrier != null) {
            resolvedParties.add(carrier);
        }

        Booking booking =
            bookingLocator.getBooking(
                carrier != null ? carrier.getPartyId() : null,
                booker != null ? booker.getPartyId() : null,
                contract);

        // add any other parties already present on the booking

        if (booking != null && booking.getShipperId() != null) {
            resolvedParties.add(
                new SimpleParty(PartyRole.Shipper, booking.getShipperId(), booking.getShipperName()));
        }

        if (booking != null && booking.getForwarderId() != null) {
            resolvedParties.add(
                new SimpleParty(
                    PartyRole.Forwarder, booking.getForwarderId(), booking.getForwarderName()));
        }

        if (booking != null && booking.getCarrierId() != null) {
            resolvedParties.add(
                new SimpleParty(PartyRole.Carrier, booking.getCarrierId(), booking.getCarrierName()));
        }

        if (booking != null && booking.getBookerId() != null) {
            resolvedParties.add(
                new SimpleParty(PartyRole.Booker, booking.getBookerId(), booking.getBookerName()));
        }

        Set<LocationAdditionalInfo> locationAdditionalInfoSet =
            new HashSet<LocationAdditionalInfo>(this.locationEnrichment.enrichTransactionLocation(contract));

        ValidationContext context = new ValidationContext(this, actor, booking, resolvedParties,locationAdditionalInfoSet);

        authorizer.checkAccess(context, contract);

        return context;
    }

    public MessageSupport getMessages() {
        return messages;
    }


    PlatformService getPlatformService() {
        return platformService;
    }

    PartyLocator getCarrierLocator() {
        return carrierLocator;
    }

    PartyLocator getBookerLocator() {
        return bookerLocator;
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

    LocationEnrichment getLocationEnrichment(){
        return this.locationEnrichment;
    }

    void setLocationEnrichment(LocationEnrichment locationEnrichment){
        this.locationEnrichment = locationEnrichment;
    }

    ValidationPlanFactory getValidationPlanFactory(){
        return this.validationPlanFactory;
    }
}
