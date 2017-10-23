package com.inttra.mercury.booking.service;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import javax.inject.Inject;

import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingAction;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Input;
import com.inttra.mercury.booking.model.PartyRole;

public class BookingService {

	private PlatformService ps;
	
	private BookingDetailDao bdd;
	
	private BookingLocator locator;
	
	private BookingEventRelay relay;
	
	private static final Map<BookingStateTransition, BookingState> transitions = new HashMap<BookingStateTransition, BookingState>();
	static {
		transitions.put(new BookingStateTransition(null,                   PartyRole.CARRIER_COUNTERPARTY, BookingAction.REQUEST),     BookingState.REQUESTED);
		transitions.put(new BookingStateTransition(BookingState.REQUESTED, PartyRole.CARRIER_COUNTERPARTY, BookingAction.CANCEL),      BookingState.CANCELLED);
		transitions.put(new BookingStateTransition(BookingState.PENDING,   PartyRole.CARRIER_COUNTERPARTY, BookingAction.AMEND),       BookingState.PENDING);
		transitions.put(new BookingStateTransition(BookingState.PENDING,   PartyRole.CARRIER_COUNTERPARTY, BookingAction.CANCEL),      BookingState.CANCELLED);
		transitions.put(new BookingStateTransition(BookingState.CONFIRMED, PartyRole.CARRIER_COUNTERPARTY, BookingAction.AMEND),       BookingState.PENDING);
		transitions.put(new BookingStateTransition(BookingState.CONFIRMED, PartyRole.CARRIER_COUNTERPARTY, BookingAction.CANCEL),      BookingState.CANCELLED);
		transitions.put(new BookingStateTransition(BookingState.AMENDED,   PartyRole.CARRIER_COUNTERPARTY, BookingAction.CANCEL),      BookingState.CANCELLED);
		transitions.put(new BookingStateTransition(BookingState.CANCELLED, PartyRole.CARRIER_COUNTERPARTY, BookingAction.CANCEL),      BookingState.CANCELLED);
		transitions.put(new BookingStateTransition(BookingState.DECLINED,  PartyRole.CARRIER_COUNTERPARTY, BookingAction.CANCEL),      BookingState.DECLINED);
		transitions.put(new BookingStateTransition(BookingState.REPLACED,  PartyRole.CARRIER_COUNTERPARTY, BookingAction.CANCEL),      BookingState.REPLACED);
		transitions.put(new BookingStateTransition(null,                   PartyRole.CARRIER, BookingAction.ACKNOWLEDGE), null);
		transitions.put(new BookingStateTransition(null,                   PartyRole.CARRIER, BookingAction.DECLINE),     null);
		transitions.put(new BookingStateTransition(null,                   PartyRole.CARRIER, BookingAction.REPLACE),     null);
		transitions.put(new BookingStateTransition(null,                   PartyRole.CARRIER, BookingAction.CONFIRM),     BookingState.CONFIRMED);
		transitions.put(new BookingStateTransition(BookingState.REQUESTED, PartyRole.CARRIER, BookingAction.ACKNOWLEDGE), BookingState.PENDING);
		transitions.put(new BookingStateTransition(BookingState.REQUESTED, PartyRole.CARRIER, BookingAction.CONFIRM),     BookingState.CONFIRMED);
		transitions.put(new BookingStateTransition(BookingState.REQUESTED, PartyRole.CARRIER, BookingAction.DECLINE),     BookingState.DECLINED);
		transitions.put(new BookingStateTransition(BookingState.REQUESTED, PartyRole.CARRIER, BookingAction.REPLACE),     BookingState.REPLACED);
		transitions.put(new BookingStateTransition(BookingState.AMENDED,   PartyRole.CARRIER, BookingAction.ACKNOWLEDGE), BookingState.PENDING);
		transitions.put(new BookingStateTransition(BookingState.AMENDED,   PartyRole.CARRIER, BookingAction.CONFIRM),     BookingState.CONFIRMED);
		transitions.put(new BookingStateTransition(BookingState.AMENDED,   PartyRole.CARRIER, BookingAction.DECLINE),     BookingState.DECLINED);
		transitions.put(new BookingStateTransition(BookingState.AMENDED,   PartyRole.CARRIER, BookingAction.REPLACE),     BookingState.REPLACED);
		transitions.put(new BookingStateTransition(BookingState.CANCELLED, PartyRole.CARRIER, BookingAction.DECLINE),     BookingState.CANCELLED);
		transitions.put(new BookingStateTransition(BookingState.PENDING,   PartyRole.CARRIER, BookingAction.ACKNOWLEDGE), BookingState.PENDING);
		transitions.put(new BookingStateTransition(BookingState.PENDING,   PartyRole.CARRIER, BookingAction.CONFIRM),     BookingState.CONFIRMED);
		transitions.put(new BookingStateTransition(BookingState.PENDING,   PartyRole.CARRIER, BookingAction.DECLINE),     BookingState.DECLINED);
		transitions.put(new BookingStateTransition(BookingState.PENDING,   PartyRole.CARRIER, BookingAction.REPLACE),     BookingState.REPLACED);
		transitions.put(new BookingStateTransition(BookingState.CONFIRMED, PartyRole.CARRIER, BookingAction.CONFIRM),     BookingState.CONFIRMED);
		transitions.put(new BookingStateTransition(BookingState.CONFIRMED, PartyRole.CARRIER, BookingAction.DECLINE),     BookingState.DECLINED);
		transitions.put(new BookingStateTransition(BookingState.CONFIRMED, PartyRole.CARRIER, BookingAction.REPLACE),     BookingState.REPLACED);
		transitions.put(new BookingStateTransition(BookingState.DECLINED,  PartyRole.CARRIER, BookingAction.DECLINE),     BookingState.DECLINED);
	};
	
	@Inject
	public BookingService(PlatformService ps, BookingDetailDao bdd, BookingLocator locator, BookingEventRelay relay) {
		this.ps = ps;
		this.bdd = bdd;
		this.locator = locator;
		this.relay = relay;
	}
	
	public Optional<Booking> getBooking(Input i) {
		return locator.getBooking(i);
	}
	
	public Optional<PartyRole> calcRole(Principal p, Booking b) {
		String organization = ps.getOrganization(p);
		if (b.getCarrierId().equals(organization)) {
			return Optional.of(PartyRole.CARRIER);
		}
		else if (b.calcCarrierCounterParties().contains(organization)) {
			return Optional.of(PartyRole.CARRIER_COUNTERPARTY);
		}
		else {
			return Optional.empty();
		}
	}
	
	public Optional<BookingState> calcTransition(Principal p, BookingAction be, Booking b, Input i) throws Exception {
		Optional<PartyRole> pr = calcRole(p, b);
		if (pr.isPresent()) {
			BookingStateTransition bst = new BookingStateTransition(b.calcState(), pr.get(), be);
			BookingState to = transitions.get(bst);
			return Optional.ofNullable(to);
		}
		else {
			return Optional.empty();
		}
	}
	
	public void create(Principal p, Input i) throws Exception {
		
	}
	
	public void update(Principal p, Input i, Booking b) {
		
	}
	
	public void handle(Principal p, Input i) throws Exception {
		if (i.getAction() == BookingAction.REQUEST) {
			create(p, i);
		}
		else {
			Optional<Booking> b = locator.getBooking(i);
			BookingAction a = i.getAction();
			Optional<BookingState> to = calcTransition(p, a, b.get(), i);
			if (b.isPresent()) {
				if (to.isPresent()) {
					BookingDetail detail = new BookingDetail();
					bdd.save(detail);
					relay.bookingWasUpdated(b.get(), detail);
				}
				else {
					throw new Exception();
				}
			}
			else if (a == BookingAction.CONFIRM && to.isPresent()) {
				create(p, i);
			}
			else {
				throw new Exception();
			}
		}
	}

}
