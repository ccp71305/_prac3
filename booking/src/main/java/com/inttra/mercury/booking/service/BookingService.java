package com.inttra.mercury.booking.service;

import java.security.Principal;
import java.time.OffsetDateTime;
import java.util.Optional;

import javax.inject.Inject;

import com.inttra.mercury.booking.dao.BookingDao;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingAction;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Input;
import com.inttra.mercury.booking.model.PartyRole;

public class BookingService {

	private PlatformService ps;
	
	private BookingDao bd;
	
	private BookingDetailDao bdd;
	
	private BookingLocator locator;
	
	private BookingEventRelay relay;
	
	@Inject
	public BookingService(PlatformService ps, BookingDao bd, BookingDetailDao bdd, BookingLocator locator, BookingEventRelay relay) {
		this.ps = ps;
		this.bd = bd;
		this.bdd = bdd;
		this.locator = locator;
		this.relay = relay;
	}
	
	public PartyRole calcRole(Principal p, Booking b) throws Exception {
		Optional<String> organization = ps.getOrganization(p);
		if (organization.map(x -> x.equals(b.getCarrierId())).orElse(false)) {
			return PartyRole.CARRIER;
		}
		else if (organization.map(x -> b.calcCarrierCounterParties().contains(x)).orElse(false)) {
			return PartyRole.CARRIER_COUNTERPARTY;
		}
		else {
			throw new SecurityException(String.format("No role for %s on booking %s", p, b.getBookingId()));
		}
	}
	
	public Optional<BookingState> calcTransition(PartyRole role, BookingAction action, Optional<Booking> b, Input i) throws Exception {
		return BookingState.calcTransition(b.map(x -> x.calcState()), role, action);
	}

	Audit newAudit(Principal p, OffsetDateTime now) {
		Audit a = new Audit();
		a.setCreatedBy(p.getName());
		a.setCreatedDateUtc(now.toLocalDate());
		a.setLastModifiedBy(p.getName());
		a.setLastModifiedDateUtc(now.toLocalDate());
		return a;
	}
	
	public void create(Principal p, Input i) throws Exception {

		OffsetDateTime now = OffsetDateTime.now();
		
		Audit a = newAudit(p, now);
		
		Booking b = new Booking();
		b.setAudit(a);

		bd.save(b);

		BookingDetail detail = new BookingDetail();
		detail.setAudit(a);
		
		bdd.save(detail);
		
		relay.bookingWasCreated(b);
	}
	
	public void update(Principal p, Input i, Booking b, PartyRole role) throws Exception {
		BookingDetail detail = new BookingDetail();
		bdd.save(detail);
		relay.bookingWasUpdated(b, detail);
	}

	public void split(Principal p, Input i, Booking b) throws Exception {
	}
	
	/**
	 * Generic entry point.
	 */
	public void handle(Principal p, Input i) throws Exception {

		// Party P would like to perform operation O on booking B with input I

		BookingAction action = i.getAction();
		if (action == null) {
			throw new IllegalArgumentException(String.format("Can't determine action for input %s", i));
		}

		Optional<Booking> b = locator.getBooking(i);
		
		if (b.isPresent()) {
			update(p, i, b.get(), calcRole(p, b.get()));
		}
		else if (BookingAction.REQUEST == action) {
			create(p, i);
		}
		else if (BookingAction.CONFIRM == action) {
			create(p, i);
		}
		else {
			throw new IllegalArgumentException(String.format("No booking found for action %s on input %s", action, i));
		}
	}

}
