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
	
	private PlatformService ps;
	
	private BookingDao bd;
	
	private BookingDetailDao bdd;
	
	private PartyLocator cl;
	
	private PartyLocator sl;
	
	private BookingLocator bl;
	
	private BookingEventRelay relay;
		
	@Inject
	public BookingService(PlatformService ps, BookingDao bd, BookingDetailDao bdd, CarrierLocator cl, SubmitterLocator sl, BookingLocator bl, BookingEventRelay relay) {
		this.ps = ps;
		this.bd = bd;
		this.bdd = bdd;
		this.cl = cl;
		this.sl = sl;
		this.bl = bl;
		this.relay = relay;
	}
	
	Audit newAudit(Principal p, OffsetDateTime now) {
		Audit a = new Audit();
		a.setCreatedBy(p.getName());
		a.setCreatedDateUtc(now.toLocalDate());
		a.setLastModifiedBy(p.getName());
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
	
	public Optional<BookingView> getBooking(Principal p, String bookingId) throws Exception {
		Optional<Booking> b = bd.findOne(bookingId);
		if (b.isPresent()) {
			return Optional.of(new BookingView(b.get(), bdd.findByBookingId(bookingId)));
		}
		else {
			return Optional.empty();
		}
	}
	
	BookingResult create(Principal p, String carrierId, Optional<String> submitterId, PartyRole role, Input i) throws Exception {

		Optional<BookingState> to = BookingState.calcTransition(Optional.empty(), role, i.getAction());
		
		OffsetDateTime now = OffsetDateTime.now();
		
		Audit a = newAudit(p, now);
		
		Booking b = new Booking();
		b.setCarrierId(carrierId);
		b.setSubmitterId(submitterId);
		b.setCarrierReferenceNumber(i.getCarrierReferenceNumber());
		b.setShipmentId(i.getShipmentId());
		b.setShipperId(i.getShipperId());
		b.setForwarderId(i.getForwarderId());
		b.setAudit(a);
		b.setState(to.get());
		b.setExpiresOn(calcExpiresOn(now));

		bd.save(b);

		BookingDetail detail = new BookingDetail();
		detail.setBookingId(b.getBookingId());
		detail.setSequenceNumber(0);
		detail.setAudit(a);
		detail.setPayload(i);
		detail.setExpiresOn(b.getExpiresOn());
		
		bdd.save(detail);
		
		relay.bookingWasCreated(b, detail);
		
		logger.info(String.format("Created new booking %s in state %s", b.getBookingId(), b.getState()));
		
		return new BookingResult(b, detail);
	}
	
	BookingResult update(Principal p, PartyRole role, Input i, Booking b, BookingState to) throws Exception {
		
		OffsetDateTime now = OffsetDateTime.now();
		
		Audit a = newAudit(p, now);
		
		b.setAudit(a);
		b.setState(to);
		
		i.getCarrierReferenceNumber().ifPresent(x -> b.setCarrierReferenceNumber(Optional.of(x)));
		
		bd.save(b);
		
		List<BookingDetail> details = bdd.findByBookingId(b.getBookingId());

		BookingDetail detail = new BookingDetail();
		detail.setBookingId(b.getBookingId());
		detail.setSequenceNumber(details.size());
		detail.setAudit(a);
		detail.setPayload(i);
		detail.setExpiresOn(b.getExpiresOn());
		bdd.save(detail);
		
		details = new ArrayList<BookingDetail>(details);
		details.add(detail);
		
		relay.bookingWasUpdated(b, detail);
		
		logger.info(String.format("Applied action %s to booking %s, current state is %s", i.getAction(), b.getBookingId(), b.getState()));
		
		return new BookingResult(b, details);
	}
	
	BookingResult ignore(BookingAction action, Optional<Booking> ob) {
		if (ob.isPresent()) {
			Booking b = ob.get();
			logger.info(String.format("Ignoring action %s on booking %s in state %s", action, b.getBookingId(), b.getState()));
			return new BookingResult();
		}
		else {
			logger.info(String.format("Ignoring action %s on non-existent booking", action));
			return new BookingResult();
		}
	}
	
	public BookingResult confirm(Principal p, Optional<String> carrierId, Optional<String> submitterId, Booking b, Input i) throws Exception {
		Optional<BookingState> to = BookingState.calcTransition(Optional.of(b.getState()), PartyRole.CARRIER, i.getAction());
		return update(p, PartyRole.CARRIER, i, b, to.get());
	}
	
	public BookingResult acknowledge(Principal p, Optional<String> carrierId, Optional<String> submitterId, Optional<Booking> ob, Input i) throws Exception {
		if (ob.isPresent()) {
			Booking b = ob.get();
			Optional<BookingState> to = BookingState.calcTransition(b.getState(), PartyRole.CARRIER, i.getAction());
			return update(p, PartyRole.CARRIER, i, b, to.get());
		}
		else {
			return ignore(BookingAction.ACKNOWLEDGE, ob);
		}
	}
	
	public BookingResult decline(Principal p, Optional<String> carrierId, Optional<String> submitterId, Optional<Booking> ob, Input i) throws Exception {
		if (ob.isPresent()) {
			Booking b = ob.get();
			if (b.getState() == BookingState.DECLINED || b.getState() == BookingState.CANCELLED) {
				return ignore(BookingAction.DECLINE, ob);
			}
			else {
				Optional<BookingState> to = BookingState.calcTransition(b.getState(), PartyRole.CARRIER, i.getAction());
				return update(p, PartyRole.CARRIER, i, b, to.get());
			}
		}
		else {
			return ignore(BookingAction.DECLINE, ob);
		}
	}
	
	public BookingResult amend(Principal p, Optional<String> carrierId, Optional<String> submitterId, Booking b, Input i) throws Exception {
		Optional<BookingState> to = BookingState.calcTransition(b.getState(), PartyRole.CARRIER_COUNTERPARTY, i.getAction());
		return update(p, PartyRole.CARRIER_COUNTERPARTY, i, b, to.get());
	}
	
	public BookingResult cancel(Principal p, Optional<String> carrierId, Optional<String> submitterId, Booking b, Input i) throws Exception {
		Optional<BookingState> to = BookingState.calcTransition(b.getState(), PartyRole.CARRIER_COUNTERPARTY, i.getAction());
		if (b.getState() == BookingState.CANCELLED || b.getState() == BookingState.DECLINED || b.getState() == BookingState.REPLACED) {
			return ignore(BookingAction.CANCEL, Optional.of(b));
		}
		else {
			return update(p, PartyRole.CARRIER_COUNTERPARTY, i, b, to.get());	
		}
	}
	
	public BookingResult replace(Principal p, Optional<String> carrierId, Optional<String> submitterId, Optional<Booking> ob, Input i) throws Exception {
		if (ob.isPresent()) {
			Booking b = ob.get();
			Optional<BookingState> to = BookingState.calcTransition(b.getState(), PartyRole.CARRIER, i.getAction());
			return update(p, PartyRole.CARRIER, i, b, to.get());
		}
		else {
			return ignore(BookingAction.REPLACE, ob);
		}
	}

	public BookingResult split(Principal p, Optional<String> carrierId, Optional<String> submitterId, Optional<Booking> ob, Input i) throws Exception {
		return replace(p, carrierId, submitterId, ob, i);
	}
	
	/**
	 * Generic entry point.
	 */
	public BookingResult handle(Principal p, Input i) throws Exception {

		// Party P would like to take action A on booking B with input I

		BookingAction action = i.getAction();
		if (action == null) {
			throw new IllegalArgumentException(String.format("Can't determine action for input %s", i));
		}
		
		Optional<String> submitterId = sl.getParty(i);
		
		Optional<String> carrierId = cl.getParty(i);
		
		// TODO: validate principal vs. carrierId/submitterId as defined in the message

		Optional<Booking> b = bl.getBooking(carrierId, submitterId, i);
		
		switch (action) {
			case ACKNOWLEDGE:
				return acknowledge(p, carrierId, submitterId, b, i);
			case AMEND:
				return amend(p, carrierId, submitterId, b.get(), i);
			case CANCEL:
				return amend(p, carrierId, submitterId, b.get(), i);
			case DECLINE:
				return decline(p, carrierId, submitterId, b, i);
			case REPLACE:
				return replace(p, carrierId, submitterId, b, i);
			case REQUEST:
				return create(p, carrierId.get(), submitterId, PartyRole.CARRIER_COUNTERPARTY, i);
			case CONFIRM:
				if (b.isPresent()) {
					return confirm(p, carrierId, submitterId, b.get(), i);
				}
				else {
					return create(p, carrierId.get(), submitterId, PartyRole.CARRIER, i);
				}
			default:
				throw new IllegalStateException(String.format("Unkown action %s", action));
		}
	}
	
	PlatformService getPlatformService() {
		return ps;
	}
	
	PartyLocator getCarrierLocator() {
		return cl;
	}
	
	PartyLocator getSubmitterLocator() {
		return sl;
	}
	
	BookingDao getBookingDao() {
		return bd;
	}
	
	BookingDetailDao getBookingDetailDao() {
		return bdd;
	}
	
	BookingLocator getBookingLocator() {
		return bl;
	}
	
	BookingEventRelay getBookingEventRelay() {
		return relay;
	}
	
}
