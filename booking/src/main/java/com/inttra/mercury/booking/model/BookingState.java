package com.inttra.mercury.booking.model;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import com.inttra.mercury.booking.exceptions.BookingStateTransitionException;
import com.inttra.mercury.util.MessageSupport;

public enum BookingState {
	
	REQUESTED(true),
	PENDING(true),
	CONFIRMED(true),
	AMENDED(true),
	DECLINED(false),
	CANCELLED(false),
	REPLACED(false);
	
	private boolean active;
	
	private BookingState(boolean active) {
		this.active = active;
	}
	
	public boolean isActive() {
		return active;
	}
	
	public static final MessageSupport MESSAGES = new MessageSupport("BookingState");
	
	public static final Set<BookingState> ACTIVE = Arrays.stream(values()).filter(x -> x.isActive()).collect(Collectors.toSet());
	
	public static final Set<BookingState> INACTIVE = Arrays.stream(values()).filter(x -> !x.isActive()).collect(Collectors.toSet());

	private static final Map<Transition, Optional<BookingState>> transitions = new HashMap<Transition, Optional<BookingState>>();
	
	static {
		transitions.put(new Transition(Optional.empty(),                    PartyRole.CARRIER_COUNTERPARTY, BookingAction.REQUEST),     Optional.of(BookingState.REQUESTED));
		transitions.put(new Transition(Optional.of(BookingState.REQUESTED), PartyRole.CARRIER_COUNTERPARTY, BookingAction.CANCEL),      Optional.of(BookingState.CANCELLED));
		transitions.put(new Transition(Optional.of(BookingState.PENDING),   PartyRole.CARRIER_COUNTERPARTY, BookingAction.AMEND),       Optional.of(BookingState.AMENDED));
		transitions.put(new Transition(Optional.of(BookingState.PENDING),   PartyRole.CARRIER_COUNTERPARTY, BookingAction.CANCEL),      Optional.of(BookingState.CANCELLED));
		transitions.put(new Transition(Optional.of(BookingState.CONFIRMED), PartyRole.CARRIER_COUNTERPARTY, BookingAction.AMEND),       Optional.of(BookingState.AMENDED));
		transitions.put(new Transition(Optional.of(BookingState.CONFIRMED), PartyRole.CARRIER_COUNTERPARTY, BookingAction.CANCEL),      Optional.of(BookingState.CANCELLED));
		transitions.put(new Transition(Optional.of(BookingState.AMENDED),   PartyRole.CARRIER_COUNTERPARTY, BookingAction.CANCEL),      Optional.of(BookingState.CANCELLED));
		transitions.put(new Transition(Optional.of(BookingState.CANCELLED), PartyRole.CARRIER_COUNTERPARTY, BookingAction.CANCEL),      Optional.of(BookingState.CANCELLED));
		transitions.put(new Transition(Optional.of(BookingState.DECLINED),  PartyRole.CARRIER_COUNTERPARTY, BookingAction.CANCEL),      Optional.of(BookingState.DECLINED));
		transitions.put(new Transition(Optional.of(BookingState.REPLACED),  PartyRole.CARRIER_COUNTERPARTY, BookingAction.CANCEL),      Optional.of(BookingState.REPLACED));
		transitions.put(new Transition(Optional.empty(),                    PartyRole.CARRIER,              BookingAction.ACKNOWLEDGE), Optional.empty());
		transitions.put(new Transition(Optional.empty(),                    PartyRole.CARRIER,              BookingAction.DECLINE),     Optional.empty());
		transitions.put(new Transition(Optional.empty(),                    PartyRole.CARRIER,              BookingAction.REPLACE),     Optional.empty());
		transitions.put(new Transition(Optional.empty(),                    PartyRole.CARRIER,              BookingAction.CONFIRM),     Optional.of(BookingState.CONFIRMED));
		transitions.put(new Transition(Optional.of(BookingState.REQUESTED), PartyRole.CARRIER,              BookingAction.ACKNOWLEDGE), Optional.of(BookingState.PENDING));
		transitions.put(new Transition(Optional.of(BookingState.REQUESTED), PartyRole.CARRIER,              BookingAction.CONFIRM),     Optional.of(BookingState.CONFIRMED));
		transitions.put(new Transition(Optional.of(BookingState.REQUESTED), PartyRole.CARRIER,              BookingAction.DECLINE),     Optional.of(BookingState.DECLINED));
		transitions.put(new Transition(Optional.of(BookingState.REQUESTED), PartyRole.CARRIER,              BookingAction.REPLACE),     Optional.of(BookingState.REPLACED));
		transitions.put(new Transition(Optional.of(BookingState.AMENDED),   PartyRole.CARRIER,              BookingAction.ACKNOWLEDGE), Optional.of(BookingState.PENDING));
		transitions.put(new Transition(Optional.of(BookingState.AMENDED),   PartyRole.CARRIER,              BookingAction.CONFIRM),     Optional.of(BookingState.CONFIRMED));
		transitions.put(new Transition(Optional.of(BookingState.AMENDED),   PartyRole.CARRIER,              BookingAction.DECLINE),     Optional.of(BookingState.DECLINED));
		transitions.put(new Transition(Optional.of(BookingState.AMENDED),   PartyRole.CARRIER,              BookingAction.REPLACE),     Optional.of(BookingState.REPLACED));
		transitions.put(new Transition(Optional.of(BookingState.CANCELLED), PartyRole.CARRIER,              BookingAction.DECLINE),     Optional.of(BookingState.CANCELLED));
		transitions.put(new Transition(Optional.of(BookingState.PENDING),   PartyRole.CARRIER,              BookingAction.ACKNOWLEDGE), Optional.of(BookingState.PENDING));
		transitions.put(new Transition(Optional.of(BookingState.PENDING),   PartyRole.CARRIER,              BookingAction.CONFIRM),     Optional.of(BookingState.CONFIRMED));
		transitions.put(new Transition(Optional.of(BookingState.PENDING),   PartyRole.CARRIER,              BookingAction.DECLINE),     Optional.of(BookingState.DECLINED));
		transitions.put(new Transition(Optional.of(BookingState.PENDING),   PartyRole.CARRIER,              BookingAction.REPLACE),     Optional.of(BookingState.REPLACED));
		transitions.put(new Transition(Optional.of(BookingState.CONFIRMED), PartyRole.CARRIER,              BookingAction.CONFIRM),     Optional.of(BookingState.CONFIRMED));
		transitions.put(new Transition(Optional.of(BookingState.CONFIRMED), PartyRole.CARRIER,              BookingAction.DECLINE),     Optional.of(BookingState.DECLINED));
		transitions.put(new Transition(Optional.of(BookingState.CONFIRMED), PartyRole.CARRIER,              BookingAction.REPLACE),     Optional.of(BookingState.REPLACED));
		transitions.put(new Transition(Optional.of(BookingState.DECLINED),  PartyRole.CARRIER,              BookingAction.DECLINE),     Optional.of(BookingState.DECLINED));
	};
	
	/**
	 * Return the state indicated by the combination of from, role and action or throw an StateTransitionException if
	 * no transition is defined.
	 */
	public static final Optional<BookingState> calcTransition(Optional<BookingState> from, PartyRole pr, BookingAction action) {
		Transition bst = new Transition(from, pr, action);
		Optional<BookingState> to = transitions.get(bst);
		if (to == null) {
			String messageTemplate = MESSAGES.getString(String.format("calcTransition.%s", action), "calcTransition.default");
			throw new BookingStateTransitionException(messageTemplate, from, pr, action);
		}
		else {
			return to;
		}
	}
	
	public static final Optional<BookingState> calcTransition(BookingState from, PartyRole pr, BookingAction action) throws Exception {
		return calcTransition(Optional.of(from), pr, action);
	}
	
	private static final class Transition {

		private Optional<BookingState> from;
		
		private PartyRole role;
		
		private BookingAction action;
		
		public Transition(Optional<BookingState> from, PartyRole role, BookingAction action) {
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
			Transition other = (Transition) obj;
			if (action != other.action)
				return false;
			if (from == null) {
				if (other.from != null)
					return false;
			} else if (!from.equals(other.from))
				return false;
			if (role != other.role)
				return false;
			return true;
		}

		
	}

}
