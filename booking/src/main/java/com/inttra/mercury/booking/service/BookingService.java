package com.inttra.mercury.booking.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.dao.BookingDao;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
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
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Singleton
public class BookingService {

    private static final Logger logger = LoggerFactory.getLogger(BookingService.class);

    private static final MessageSupport messages = new MessageSupport("messages");

    private PlatformService platformService;

    private BookingDao bookingDao;

    private BookingDetailDao bookingDetailDao;

    private CarrierLocator carrierLocator;

    private BookerLocator bookerLocator;

    private BookingLocator bookingLocator;

    private BookingEventRelay relay;

    private ValidationPlanFactory validationPlanFactory;

    private BookingAuthorizer authorizer;

    @Inject
    public BookingService(
        PlatformService platformService,
        BookingDao bookingDao,
        BookingDetailDao bookingDetailDao,
        CarrierLocator carrierLocator,
        BookerLocator bookerLocator,
        BookingLocator bookingLocator,
        BookingEventRelay relay,
        ValidationPlanFactory validationPlanFactory,
        BookingAuthorizer authorizer) {
        this.platformService = platformService;
        this.bookingDao = bookingDao;
        this.bookingDetailDao = bookingDetailDao;
        this.carrierLocator = carrierLocator;
        this.bookerLocator = bookerLocator;
        this.bookingLocator = bookingLocator;
        this.relay = relay;
        this.validationPlanFactory = validationPlanFactory;
        this.authorizer = authorizer;
    }

    /** Compute a 400 day expiry date from the given instant. */
    public static final Date calcExpiresOn(OffsetDateTime odt) {
        OffsetDateTime expiresOn = odt.plusDays(400);
        return Date.from(expiresOn.toInstant());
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
        Optional<Booking> b = bookingDao.findOne(bookingId);
        if (b.isPresent()) {
            return new BookingView(b.get(), bookingDetailDao.findByBookingId(bookingId));
        } else {
            return null;
        }
    }

    BookingResult create(Contract contract, ValidationContext context, BookingState to)
        throws Exception {

        OffsetDateTime now = OffsetDateTime.now();

        Audit a = newAudit(context.getActor(), now);

        Booking booking = new Booking();
        booking.setCarrierId(context.getCarrier().getPartyId());
        booking.setCarrierName(context.getCarrier().getPartyName());
        booking.setBookerId(context.getBooker().getPartyId());
        booking.setBookerName(context.getBooker().getPartyName());
        booking.setCarrierReferenceNumber(contract.getCarrierReferenceNumber());
        booking.setShipmentId(contract.getShipmentId());
        if (contract.getShipperId() != null) {
            Party shipper =
                carrierLocator.getParty(
                    new SimpleParty(PartyRole.Shipper, contract.getShipperId(), null),
                    context.getBooker());
            booking.setShipperId(shipper.getPartyId());
            booking.setShipperName(shipper.getPartyName());
        }
        if (contract.getForwarderId() != null) {
            Party forwarder =
                carrierLocator.getParty(
                    new SimpleParty(PartyRole.Forwarder, contract.getForwarderId(), null),
                    context.getBooker());
            booking.setShipperId(forwarder.getPartyId());
            booking.setShipperName(forwarder.getPartyName());
        }
        booking.setAudit(a);
        booking.setState(to);
        booking.setExpiresOn(calcExpiresOn(now));
        bookingDao.save(booking);

        BookingDetail detail = new BookingDetail();
        detail.setBookingId(booking.getBookingId());
        detail.setSequenceNumber(0);
        detail.setAudit(a);
        detail.setPayload(contract);
        detail.setExpiresOn(booking.getExpiresOn());

        bookingDetailDao.save(detail);

        relay.bookingWasCreated(booking, detail);

        logger.info(
            String.format(
                "Created new booking %s in state %s", booking.getBookingId(), booking.getState()));

        return new BookingResult(booking, detail);
    }

    BookingResult update(InttraPrincipal actor, Contract contract, Booking booking, BookingState to)
        throws Exception {

        OffsetDateTime now = OffsetDateTime.now();

        Audit a = newAudit(actor, now);

        booking.setAudit(a);
        booking.setState(to);

        String carrierReferenceNumber = contract.getCarrierReferenceNumber();
        if (carrierReferenceNumber != null) {
            booking.setCarrierReferenceNumber(carrierReferenceNumber);
        }

        bookingDao.save(booking);

        List<BookingDetail> details = bookingDetailDao.findByBookingId(booking.getBookingId());

        BookingDetail detail = new BookingDetail();
        detail.setBookingId(booking.getBookingId());
        detail.setSequenceNumber(details.size());
        detail.setAudit(a);
        detail.setPayload(contract);
        detail.setExpiresOn(booking.getExpiresOn());
        bookingDetailDao.save(detail);

        details = new ArrayList<BookingDetail>(details);
        details.add(detail);

        relay.bookingWasUpdated(booking, detail);

        logger.info(
            String.format(
                "Applied action %s to booking %s, current state is %s",
                contract.getBookingStateValue(), booking.getBookingId(), booking.getState()));

        return new BookingResult(booking, details);
    }

    BookingResult ignore(BookingState state, Booking booking) {
        if (booking != null) {
            logger.info(
                String.format(
                    "Ignoring action %s on booking %s in state %s",
                    state, booking.getBookingId(), booking.getState()));
            return new BookingResult();
        } else {
            logger.info(String.format("Ignoring action %s on non-existent booking", state));
            return new BookingResult();
        }
    }

    BookingResult confirm(Contract contract, ValidationContext context) throws Exception {
        Booking booking = context.getBooking();
        if (booking != null) {
            Optional<BookingState> to =
                BookingState.calcTransition(
                    booking.getState(), PartyRole.Carrier, contract.getBookingStateValue());
            return update(context.getActor(), contract, booking, to.get());
        } else {
            return create(contract, context, BookingState.CONFIRM);
        }
    }

    BookingResult pending(Contract contract, ValidationContext context) throws Exception {
        Booking booking = context.getBooking();
        if (booking != null) {
            Optional<BookingState> to =
                BookingState.calcTransition(
                    booking.getState(), PartyRole.Carrier, contract.getBookingStateValue());
            return update(context.getActor(), contract, booking, to.get());
        } else {
            return ignore(BookingState.PENDING, booking);
        }
    }

    BookingResult decline(Contract contract, ValidationContext context) throws Exception {
        Booking booking = context.getBooking();
        if (booking != null) {
            if (booking.getState() == BookingState.DECLINE || booking.getState() == BookingState.CANCEL) {
                return ignore(BookingState.DECLINE, booking);
            } else {
                Optional<BookingState> to =
                    BookingState.calcTransition(
                        booking.getState(), PartyRole.Carrier, contract.getBookingStateValue());
                return update(context.getActor(), contract, booking, to.get());
            }
        } else {
            return ignore(BookingState.DECLINE, booking);
        }
    }

    BookingResult amend(Contract contract, ValidationContext context) throws Exception {
        Booking booking = context.getBooking();
        Optional<BookingState> to =
            BookingState.calcTransition(
                booking.getState(), PartyRole.Carrier_CounterParty, contract.getBookingStateValue());
        return update(context.getActor(), contract, booking, to.get());
    }

    BookingResult cancel(Contract contract, ValidationContext context) throws Exception {
        Booking booking = context.getBooking();
        Optional<BookingState> to =
            BookingState.calcTransition(
                booking.getState(), PartyRole.Carrier_CounterParty, contract.getBookingStateValue());
        if (booking.getState() == BookingState.CANCEL
            || booking.getState() == BookingState.DECLINE
            || booking.getState() == BookingState.REPLACE) {
            return ignore(BookingState.CANCEL, booking);
        } else {
            return update(context.getActor(), contract, booking, to.get());
        }
    }

    BookingResult replace(Contract contract, ValidationContext context) throws Exception {
        Booking booking = context.getBooking();
        if (booking != null) {
            Optional<BookingState> to =
                BookingState.calcTransition(
                    booking.getState(), PartyRole.Carrier, contract.getBookingStateValue());
            return update(context.getActor(), contract, booking, to.get());
        } else {
            return ignore(BookingState.REPLACE, booking);
        }
    }

    BookingResult split(Contract contract, ValidationContext context) throws Exception {
        return replace(contract, context);
    }

    BookingResult request(Contract contract, ValidationContext context) throws Exception {
        return create(contract, context, BookingState.REQUEST);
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

        ValidationContext context = new ValidationContext(this, actor, booking, resolvedParties);

        authorizer.checkAccess(context, contract);

        return context;
    }

    public MessageSupport getMessages() {
        return messages;
    }

    /** Generic entry point. */
    public BookingResult handle(InttraPrincipal actor, Contract contract) throws Exception {

        ValidationContext context = buildValidationContext(actor, contract);

        ValidationPlan plan = validationPlanFactory.newValidationPlan(contract, context);

        BookingState bookingState = contract.getBookingStateValue();

        List<ValidationError> errors = plan.apply(contract, context);

        if (errors.isEmpty()) {

            switch (bookingState) {
                case PENDING:
                    return pending(contract, context);

                case AMEND:
                    return amend(contract, context);

                case CANCEL:
                    return amend(contract, context);

                case DECLINE:
                    return decline(contract, context);

                case REPLACE:
                    return replace(contract, context);

                case REQUEST:
                    return request(contract, context);

                case CONFIRM:
                    return confirm(contract, context);

                default:
                    throw new IllegalStateException(String.format("Unkown action %s", bookingState));
            }

        } else {
            return new BookingResult(errors, BookingDisposition.REJECTED);
        }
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

    BookingDao getBookingDao() {
        return bookingDao;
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
}
