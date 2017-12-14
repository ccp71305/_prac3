package com.inttra.mercury.booking.service;

import java.security.Principal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import javax.inject.Inject;
import javax.inject.Singleton;

import com.inttra.mercury.booking.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.inttra.mercury.booking.dao.BookingDao;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Party;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRoleType;
import com.inttra.mercury.booking.resources.BookingView;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationPlan;
import com.inttra.mercury.booking.validation.ValidationPlanFactory;
import com.inttra.mercury.util.CollectionSupport;

@Singleton
public class BookingService {

  private static final Logger logger = LoggerFactory.getLogger(BookingService.class);

  private static final MessageSupport messages = new MessageSupport("messages");

  private PlatformService platformService;

  private BookingDao bookingDao;

  private BookingDetailDao bookingDetailDao;

  private PartyLocator carrierLocator;

  private PartyLocator submitterLocator;

  private BookingLocator bookingLocator;

  private BookingEventRelay relay;

  private ValidationPlanFactory validationPlanFactory;

  @Inject
  public BookingService(
      PlatformService platformService,
      BookingDao bookingDao,
      BookingDetailDao bookingDetailDao,
      CarrierLocator carrierLocator,
      SubmitterLocator submitterLocator,
      BookingLocator bookingLocator,
      BookingEventRelay relay,
      ValidationPlanFactory validationPlanFactory) {
    this.platformService = platformService;
    this.bookingDao = bookingDao;
    this.bookingDetailDao = bookingDetailDao;
    this.carrierLocator = carrierLocator;
    this.submitterLocator = submitterLocator;
    this.bookingLocator = bookingLocator;
    this.relay = relay;
    this.validationPlanFactory = validationPlanFactory;
  }

  Audit newAudit(Principal actor, OffsetDateTime now) {
    Audit a = new Audit();
    a.setCreatedBy(actor.getName());
    a.setCreatedDateUtc(now.toLocalDate());
    a.setLastModifiedBy(actor.getName());
    a.setLastModifiedDateUtc(now.toLocalDate());
    return a;
  }

  /** Compute a 400 day expiry date from the given instant. */
  public static final Date calcExpiresOn(OffsetDateTime odt) {
    OffsetDateTime expiresOn = odt.plusDays(400);
    return Date.from(expiresOn.toInstant());
  }

  public BookingView getBooking(Principal actor, String bookingId) throws Exception {
    Optional<Booking> b = bookingDao.findOne(bookingId);
    if (b.isPresent()) {
      return new BookingView(b.get(), bookingDetailDao.findByBookingId(bookingId));
    } else {
      return null;
    }
  }

  BookingResult create(BookingRequestContract input, ValidationContext context, BookingState to) throws Exception {

    OffsetDateTime now = OffsetDateTime.now();

    Audit a = newAudit(context.getActor(), now);

    Booking booking = new Booking();
    booking.setCarrierId(context.getCarrier().getPartyId());
    booking.setSubmitterId(context.getSubmitter().getPartyId());
    booking.setCarrierReferenceNumber(input.getCarrierReferenceNumber());
    booking.setShipmentId(input.getShipmentId());
    booking.setShipperId(input.getShipperId());
    booking.setForwarderId(input.getForwarderId());
    booking.setAudit(a);
    booking.setState(to);
    booking.setExpiresOn(calcExpiresOn(now));

    bookingDao.save(booking);

    BookingDetail detail = new BookingDetail();
    detail.setBookingId(booking.getBookingId());
    detail.setSequenceNumber(0);
    detail.setAudit(a);
    detail.setPayload(input);
    detail.setExpiresOn(booking.getExpiresOn());

    bookingDetailDao.save(detail);

    relay.bookingWasCreated(booking, detail);

    logger.info(
        String.format(
            "Created new booking %s in state %s", booking.getBookingId(), booking.getState()));

    return new BookingResult(booking, detail);
  }

  BookingResult update(Principal actor, Input input, Booking booking, BookingState to)
      throws Exception {

    OffsetDateTime now = OffsetDateTime.now();

    Audit a = newAudit(actor, now);

    booking.setAudit(a);
    booking.setState(to);

    String carrierReferenceNumber = input.getCarrierReferenceNumber();
    if (carrierReferenceNumber != null) {
      booking.setCarrierReferenceNumber(carrierReferenceNumber);
    }

    bookingDao.save(booking);

    List<BookingDetail> details = bookingDetailDao.findByBookingId(booking.getBookingId());

    BookingDetail detail = new BookingDetail();
    detail.setBookingId(booking.getBookingId());
    detail.setSequenceNumber(details.size());
    detail.setAudit(a);
    detail.setPayload(input);
    detail.setExpiresOn(booking.getExpiresOn());
    bookingDetailDao.save(detail);

    details = new ArrayList<BookingDetail>(details);
    details.add(detail);

    relay.bookingWasUpdated(booking, detail);

    logger.info(
        String.format(
            "Applied action %s to booking %s, current state is %s",
            input.getAction(), booking.getBookingId(), booking.getState()));

    return new BookingResult(booking, details);
  }

  BookingResult ignore(BookingAction action, Booking booking) {
    if (booking != null) {
      logger.info(
          String.format(
              "Ignoring action %s on booking %s in state %s",
              action, booking.getBookingId(), booking.getState()));
      return new BookingResult();
    } else {
      logger.info(String.format("Ignoring action %s on non-existent booking", action));
      return new BookingResult();
    }
  }

  BookingResult confirm(Input input, ValidationContext context) throws Exception {
    Booking booking = context.getBooking();
    if (booking != null) {
      Optional<BookingState> to =
          BookingState.calcTransition(booking.getState(), PartyRoleType.CARRIER, input.getAction());
      return update(context.getActor(), input, booking, to.get());
    } else {
      return create(input, context, BookingState.CONFIRMED);
    }
  }

  BookingResult acknowledge(Input input, ValidationContext context) throws Exception {
    Booking booking = context.getBooking();
    if (booking != null) {
      Optional<BookingState> to =
          BookingState.calcTransition(booking.getState(), PartyRoleType.CARRIER, input.getAction());
      return update(context.getActor(), input, booking, to.get());
    } else {
      return ignore(BookingAction.ACKNOWLEDGE, booking);
    }
  }

  BookingResult decline(Input input, ValidationContext context) throws Exception {
    Booking booking = context.getBooking();
    if (booking != null) {
      if (booking.getState() == BookingState.DECLINED
          || booking.getState() == BookingState.CANCELLED) {
        return ignore(BookingAction.DECLINE, booking);
      } else {
        Optional<BookingState> to =
            BookingState.calcTransition(
                booking.getState(), PartyRoleType.CARRIER, input.getAction());
        return update(context.getActor(), input, booking, to.get());
      }
    } else {
      return ignore(BookingAction.DECLINE, booking);
    }
  }

  BookingResult amend(Input input, ValidationContext context) throws Exception {
    Booking booking = context.getBooking();
    Optional<BookingState> to =
        BookingState.calcTransition(
            booking.getState(), PartyRoleType.CARRIER_COUNTERPARTY, input.getAction());
    return update(context.getActor(), input, booking, to.get());
  }

  BookingResult cancel(Input input, ValidationContext context) throws Exception {
    Booking booking = context.getBooking();
    Optional<BookingState> to =
        BookingState.calcTransition(
            booking.getState(), PartyRoleType.CARRIER_COUNTERPARTY, input.getAction());
    if (booking.getState() == BookingState.CANCELLED
        || booking.getState() == BookingState.DECLINED
        || booking.getState() == BookingState.REPLACED) {
      return ignore(BookingAction.CANCEL, booking);
    } else {
      return update(context.getActor(), input, booking, to.get());
    }
  }

  BookingResult replace(Input input, ValidationContext context) throws Exception {
    Booking booking = context.getBooking();
    if (booking != null) {
      Optional<BookingState> to =
          BookingState.calcTransition(booking.getState(), PartyRoleType.CARRIER, input.getAction());
      return update(context.getActor(), input, booking, to.get());
    } else {
      return ignore(BookingAction.REPLACE, booking);
    }
  }

  BookingResult split(Input input, ValidationContext context) throws Exception {
    return replace(input, context);
  }

  BookingResult request(Input input, ValidationContext context) throws Exception {
    return create(input, context, BookingState.REQUESTED);
  }

  ValidationContext buildValidationContext(Principal actor, Input input) throws Exception {

    // Party P would like to take action A on booking B with input I

    BookingAction action = input.getAction();

    if (action == null) {
      throw new IllegalArgumentException(
          String.format("Can't determine action for input %s", input));
    }

    Party submitter = submitterLocator.getParty(input);

    Party carrier = carrierLocator.getParty(input);

    Booking booking =
        bookingLocator.getBooking(
            carrier != null ? carrier.getPartyId() : null,
            submitter != null ? submitter.getPartyId() : null,
            input);

    ValidationContext context =
        new ValidationContext(this, actor, booking, CollectionSupport.list(submitter, carrier));

    return context;
  }

  public MessageSupport getMessages() {
    return messages;
  }

  /** Generic entry point. */
  public BookingResult handle(Principal actor, Input input) throws Exception {

    ValidationContext context = buildValidationContext(actor, input);

    ValidationPlan plan = validationPlanFactory.newValidationPlan(input, context);

    List<ValidationError> errors = plan.apply(input, context);

    if (errors.isEmpty()) {

      BookingAction action = input.getAction();

      switch (action) {
        case ACKNOWLEDGE:
          return acknowledge(input, context);

        case AMEND:
          return amend(input, context);

        case CANCEL:
          return amend(input, context);

        case DECLINE:
          return decline(input, context);

        case REPLACE:
          return replace(input, context);

        case REQUEST:
          return request(input, context);

        case CONFIRM:
          return confirm(input, context);

        default:
          throw new IllegalStateException(String.format("Unkown action %s", action));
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

  PartyLocator getSubmitterLocator() {
    return submitterLocator;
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
