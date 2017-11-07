package com.inttra.mercury.booking.service;

import java.security.Principal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import javax.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.inttra.mercury.booking.dao.BookingDao;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingAction;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Input;
import com.inttra.mercury.booking.model.PartyRole;
import com.inttra.mercury.booking.resources.BookingView;

public class BookingService {
	
	private static final Logger logger = LoggerFactory.getLogger(BookingService.class);
	
	private PlatformService platformService;
	
	private BookingDao bookingDao;
	
	private BookingDetailDao bookingDetailDao;
	
	private PartyLocator carrierLocator;
	
	private PartyLocator submitterLocator;
	
	private BookingLocator bookingLocator;
	
	private BookingEventRelay relay;
		
	@Inject
	public BookingService(PlatformService platformService, BookingDao bookingDao, BookingDetailDao bookingDetailDao, 
			CarrierLocator carrierLocator, SubmitterLocator submitterLocator, BookingLocator bookingLocator, 
			BookingEventRelay relay) {
		this.platformService = platformService;
		this.bookingDao = bookingDao;
		this.bookingDetailDao = bookingDetailDao;
		this.carrierLocator = carrierLocator;
		this.submitterLocator = submitterLocator;
		this.bookingLocator = bookingLocator;
		this.relay = relay;
	}
	
	Audit newAudit(Principal actor, OffsetDateTime now) {
		Audit a = new Audit();
		a.setCreatedBy(actor.getName());
		a.setCreatedDateUtc(now.toLocalDate());
		a.setLastModifiedBy(actor.getName());
		a.setLastModifiedDateUtc(now.toLocalDate());
		return a;
	}
	
	/**
	 * Compute a 400 day expiry date from the given instant.
	 */
	public static final Date calcExpiresOn(OffsetDateTime odt) {
		OffsetDateTime expiresOn = odt.plusDays(400);
		return Date.from(expiresOn.toInstant());
	}
	
	public Optional<BookingView> getBooking(Principal actor, String bookingId) throws Exception {
		Optional<Booking> b = bookingDao.findOne(bookingId);
		if (b.isPresent()) {
			return Optional.of(new BookingView(b.get(), bookingDetailDao.findByBookingId(bookingId)));
		}
		else {
			return Optional.empty();
		}
	}
	
	BookingResult create(Principal actor, String carrierId, Optional<String> submitterId, PartyRole role, Input input) throws Exception {

		Optional<BookingState> to = BookingState.calcTransition(Optional.empty(), role, input.getAction());
		
		OffsetDateTime now = OffsetDateTime.now();
		
		Audit a = newAudit(actor, now);
		
		Booking booking = new Booking();
		booking.setCarrierId(carrierId);
		booking.setSubmitterId(submitterId);
		booking.setCarrierReferenceNumber(input.getCarrierReferenceNumber());
		booking.setShipmentId(input.getShipmentId());
		booking.setShipperId(input.getShipperId());
		booking.setForwarderId(input.getForwarderId());
		booking.setAudit(a);
		booking.setState(to.get());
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
		
		logger.info(String.format("Created new booking %s in state %s", booking.getBookingId(), booking.getState()));
		
		return new BookingResult(booking, detail);
	}
	
	BookingResult update(Principal actor, PartyRole role, Input input, Booking booking, BookingState to) throws Exception {
		
		OffsetDateTime now = OffsetDateTime.now();
		
		Audit a = newAudit(actor, now);
		
		booking.setAudit(a);
		booking.setState(to);
		
		input.getCarrierReferenceNumber().ifPresent(x -> booking.setCarrierReferenceNumber(Optional.of(x)));
		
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
		
		logger.info(String.format("Applied action %s to booking %s, current state is %s", input.getAction(), booking.getBookingId(), booking.getState()));
		
		return new BookingResult(booking, details);
	}
	
	BookingResult ignore(BookingAction action, Optional<Booking> booking) {
		if (booking.isPresent()) {
			Booking b = booking.get();
			logger.info(String.format("Ignoring action %s on booking %s in state %s", action, b.getBookingId(), b.getState()));
			return new BookingResult();
		}
		else {
			logger.info(String.format("Ignoring action %s on non-existent booking", action));
			return new BookingResult();
		}
	}
	
	public BookingResult confirm(Principal actor, Optional<String> carrierId, Optional<String> submitterId, Booking booking, Input input) throws Exception {
		Optional<BookingState> to = BookingState.calcTransition(Optional.of(booking.getState()), PartyRole.CARRIER, input.getAction());
		return update(actor, PartyRole.CARRIER, input, booking, to.get());
	}
	
	public BookingResult acknowledge(Principal actor, Optional<String> carrierId, Optional<String> submitterId, Optional<Booking> booking, Input input) throws Exception {
		if (booking.isPresent()) {
			Booking b = booking.get();
			Optional<BookingState> to = BookingState.calcTransition(b.getState(), PartyRole.CARRIER, input.getAction());
			return update(actor, PartyRole.CARRIER, input, b, to.get());
		}
		else {
			return ignore(BookingAction.ACKNOWLEDGE, booking);
		}
	}
	
	public BookingResult decline(Principal actor, Optional<String> carrierId, Optional<String> submitterId, Optional<Booking> booking, Input i) throws Exception {
		if (booking.isPresent()) {
			Booking b = booking.get();
			if (b.getState() == BookingState.DECLINED || b.getState() == BookingState.CANCELLED) {
				return ignore(BookingAction.DECLINE, booking);
			}
			else {
				Optional<BookingState> to = BookingState.calcTransition(b.getState(), PartyRole.CARRIER, i.getAction());
				return update(actor, PartyRole.CARRIER, i, b, to.get());
			}
		}
		else {
			return ignore(BookingAction.DECLINE, booking);
		}
	}
	
	public BookingResult amend(Principal actor, Optional<String> carrierId, Optional<String> submitterId, Booking booking, Input input) throws Exception {
		Optional<BookingState> to = BookingState.calcTransition(booking.getState(), PartyRole.CARRIER_COUNTERPARTY, input.getAction());
		return update(actor, PartyRole.CARRIER_COUNTERPARTY, input, booking, to.get());
	}
	
	public BookingResult cancel(Principal actor, Optional<String> carrierId, Optional<String> submitterId, Booking booking, Input input) throws Exception {
		Optional<BookingState> to = BookingState.calcTransition(booking.getState(), PartyRole.CARRIER_COUNTERPARTY, input.getAction());
		if (booking.getState() == BookingState.CANCELLED || booking.getState() == BookingState.DECLINED || booking.getState() == BookingState.REPLACED) {
			return ignore(BookingAction.CANCEL, Optional.of(booking));
		}
		else {
			return update(actor, PartyRole.CARRIER_COUNTERPARTY, input, booking, to.get());	
		}
	}
	
	public BookingResult replace(Principal actor, Optional<String> carrierId, Optional<String> submitterId, Optional<Booking> booking, Input input) throws Exception {
		if (booking.isPresent()) {
			Booking b = booking.get();
			Optional<BookingState> to = BookingState.calcTransition(b.getState(), PartyRole.CARRIER, input.getAction());
			return update(actor, PartyRole.CARRIER, input, b, to.get());
		}
		else {
			return ignore(BookingAction.REPLACE, booking);
		}
	}

	public BookingResult split(Principal actor, Optional<String> carrierId, Optional<String> submitterId, Optional<Booking> booking, Input input) throws Exception {
		return replace(actor, carrierId, submitterId, booking, input);
	}
	
	/**
	 * Generic entry point.
	 */
	public BookingResult handle(Principal actor, Input input) throws Exception {

		// Party P would like to take action A on booking B with input I

		BookingAction action = input.getAction();
		if (action == null) {
			throw new IllegalArgumentException(String.format("Can't determine action for input %s", input));
		}
		
		Optional<String> submitterId = submitterLocator.getParty(input);
		
		Optional<String> carrierId = carrierLocator.getParty(input);
		
		// TODO: validate principal vs. carrierId/submitterId as defined in the message

		Optional<Booking> booking = bookingLocator.getBooking(carrierId, submitterId, input);
		
		switch (action) {
			case ACKNOWLEDGE:
				return acknowledge(actor, carrierId, submitterId, booking, input);
			case AMEND:
				return amend(actor, carrierId, submitterId, booking.get(), input);
			case CANCEL:
				return amend(actor, carrierId, submitterId, booking.get(), input);
			case DECLINE:
				return decline(actor, carrierId, submitterId, booking, input);
			case REPLACE:
				return replace(actor, carrierId, submitterId, booking, input);
			case REQUEST:
				return create(actor, carrierId.get(), submitterId, PartyRole.CARRIER_COUNTERPARTY, input);
			case CONFIRM:
				if (booking.isPresent()) {
					return confirm(actor, carrierId, submitterId, booking.get(), input);
				}
				else {
					return create(actor, carrierId.get(), submitterId, PartyRole.CARRIER, input);
				}
			default:
				throw new IllegalStateException(String.format("Unkown action %s", action));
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
