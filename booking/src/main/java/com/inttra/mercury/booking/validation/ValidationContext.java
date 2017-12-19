package com.inttra.mercury.booking.validation;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.PartyRole;
import com.inttra.mercury.booking.service.BookingService;

public class ValidationContext {
	
	private BookingService bookingService;
	
	private InttraPrincipal actor;
	
	private Booking booking;
	
	private Set<Party> resolvedParties = new HashSet<Party>();
		
	public ValidationContext(BookingService bookingService, InttraPrincipal actor, Booking booking, Set<Party> resolvedParties) {
		this.bookingService = bookingService;
		this.actor = actor;
		this.booking = booking;
		this.resolvedParties = resolvedParties;
	}

	public BookingService getBookingService() {
		return bookingService;
	}
	
	public InttraPrincipal getActor() {
		return actor;
	}

	public Booking getBooking() {
		return booking;
	}
	
	public Optional<Party> getSingleResolvedPartyOfType(PartyRole pr) {
		return resolvedParties.stream().filter(x -> x.getRole() == pr).findFirst();
	}
	
	public Party getCarrier() {
		return getSingleResolvedPartyOfType(PartyRole.CARRIER).orElse(null);
	}

	public Party getSubmitter() {
		return getSingleResolvedPartyOfType(PartyRole.SUBMITTER).orElse(null);
	}
	
	public Party getShipper() {
		return getSingleResolvedPartyOfType(PartyRole.SHIPPER).orElse(null);
	}
	
	public Party getForwarder() {
		return getSingleResolvedPartyOfType(PartyRole.FORWARDER).orElse(null);
	}
	
	public boolean isActorAssociatedWithCounterParty() {
		return resolvedParties.stream().filter(x -> x.getPartyId().equals(String.valueOf(actor.getCompanyId()))).findFirst().isPresent();
	}
	
}
