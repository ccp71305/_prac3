package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.model.BookingAction;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.PartyRole;

public class BookingStateTransition {

	private BookingState from;
	
	private PartyRole role;
	
	private BookingAction action;
	
	public BookingStateTransition(BookingState from, PartyRole role, BookingAction action) {
		this.from = from;
		this.role = role;
		this.action = action;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((action == null) ? 0 : action.hashCode());
		result = prime * result + ((from == null) ? 0 : from.hashCode());
		result = prime * result + ((role == null) ? 0 : role.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		BookingStateTransition other = (BookingStateTransition) obj;
		if (action != other.action)
			return false;
		if (from != other.from)
			return false;
		if (role != other.role)
			return false;
		return true;
	}

}
