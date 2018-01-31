package com.inttra.mercury.booking.service;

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
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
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

import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.*;

@Singleton
public class BookingService {

    public static final String INTTRA_ALIAS_OWNER = "1000";

    private static final Logger logger = LoggerFactory.getLogger(BookingService.class);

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
            Audit a)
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

    /*if (contract.getShipperId() != null) {
      Party shipper =
              partyLocator.resolveParty(
              new SimpleParty(PartyRole.Shipper, contract.getShipperId(), null),
              context.getBooker());
      detail.setShipperId(shipper.getPartyId());
      detail.setShipperName(shipper.getPartyName());
    }

    if (contract.getForwarderId() != null) {
      Party forwarder =
          otherPartyLocator.getParty(
              new SimpleParty(PartyRole.Forwarder, contract.getForwarderId(), null),
              context.getBooker());
      detail.setShipperId(forwarder.getPartyId());
      detail.setShipperName(forwarder.getPartyName());
    }*/

        bookingDetailDao.save(detail);

        return detail;
    }

    BookingResult create(Contract contract, ValidationContext context, BookingState to)
            throws Exception {

        OffsetDateTime now = OffsetDateTime.now();

        Audit a = newAudit(context.getActor(), now);

        BookingDetail detail =
                newBookingDetail(contract, context, to, calcBookingId(), calcExpiresOn(now), a);

        Booking booking = new Booking(detail);

        relay.bookingWasCreated(booking, detail);

        logger.info(String.format("Created new booking %s in state %s", booking.getBookingId(), to));

        return new BookingResult(booking, detail);
    }

    BookingResult update(Contract contract, ValidationContext context, BookingState to)
            throws Exception {

        OffsetDateTime now = OffsetDateTime.now();

        Audit a = newAudit(context.getActor(), now);

        Booking booking = context.getBooking();

        BookingDetail detail =
                newBookingDetail(contract, context, to, booking.getBookingId(), booking.getExpiresOn(), a);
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

    public BookingResult confirm(InttraPrincipal actor, BookingConfirmContract contract)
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
            return update(contract, context, to.get());
        } else {
            return create(contract, context, BookingState.CONFIRM);
        }
    }

    public BookingResult pending(InttraPrincipal actor, BookingConfirmContract contract)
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
            return update(contract, context, to.get());
        } else {
            return ignore(BookingState.PENDING, booking);
        }
    }

    public BookingResult decline(InttraPrincipal actor, BookingConfirmContract contract)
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
                return update(contract, context, to.get());
            }
        } else {
            return ignore(BookingState.DECLINE, booking);
        }
    }

    public BookingResult amend(InttraPrincipal actor, BookingRequestContract contract)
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
        return update(contract, context, to.get());
    }

    public BookingResult cancel(InttraPrincipal actor, BookingRequestContract contract)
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
            return update(contract, context, to.get());
        }
    }

    public BookingResult replace(InttraPrincipal actor, BookingConfirmContract contract)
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
            return update(contract, context, to.get());
        } else {
            return ignore(BookingState.REPLACE, booking);
        }
    }

    public BookingResult request(InttraPrincipal actor, BookingRequestContract contract)
            throws Exception {
        ValidationContext context = validate(actor, contract);

        BookingResult result = getBookingResultFromValidationContext(context);
        if (result != null) {
            return result;
        }
        return create(contract, context, BookingState.REQUEST);
    }

    //TODO break this up so there isn't one path for all request types.
    public ValidationContext validate(InttraPrincipal actor, Contract contract) throws Exception {
        ValidationContext context = buildValidationContext(actor, contract);

        authorizer.checkAccess(context, contract);

        ValidationPlan plan = validationPlanFactory.newValidationPlan(contract, context);
        List<ValidationError> errors = plan.apply(contract, context);
        context.setValidationErrors(errors);
        return context;
    }

    ValidationContext buildValidationContext(InttraPrincipal actor, Contract contract)
            throws Exception {

        // Party P would like to take action A on booking B with input I
        BookingState action = contract.getBookingStateValue();

        if (action == null) {
            throw new IllegalArgumentException(
                    String.format("Can't determine action for contract %s", contract));
        }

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
        if (booking != null) {
            // have to inverse the loop once we get rid of party role enumerations and combine BRParty And
            // BCParty
            for (PartyRole role : values()) {
                Party party = contract.getParty(role);
                if (party != null && (party.getPartyRole() != Booker || party.getPartyRole() != Carrier)) {
                    resolvedParties.add(partyLocator.resolveParty(party, booker.getPartyId()));
                }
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
