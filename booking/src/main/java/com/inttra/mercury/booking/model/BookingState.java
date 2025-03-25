package com.inttra.mercury.booking.model;

import com.inttra.mercury.booking.exceptions.StateTransitionException;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.util.MessageSupport;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public enum BookingState {
	
    REQUEST(true, false, "requestBooking", "Requested", "Booking Request", "Request"),
    PENDING(true, true, "confirmBooking", "Pending", "Your Booking in Pending Status", "Pending"),
    CONFIRM(true, true, "confirmBooking", "Confirmed", "Your Booking Confirmed", "Confirmation"),
    AMEND(true, false, "requestBooking", "Amended", "Booking Amended", "Amendment"),
    DECLINE(false, true, "confirmBooking", "Declined", "Your Booking Declined", "Decline"),
    CANCEL(false, false, "requestBooking", "Cancelled", "Booking Cancelled", "Cancellation"),
    REPLACE(false, true, "confirmBooking", "Replaced", "Your Booking Replaced with Splits", "Replaced");

	public static final String ERROR_213001 = "213001";

	public static final String ERROR_000200 = "000200";

	private static final MessageSupport messages = new MessageSupport("BookingState");
	
    public static final Set<BookingState> ACTIVE =
        Arrays.stream(values()).filter(x -> x.isActive()).collect(Collectors.toSet());
    public static final Set<BookingState> INACTIVE =
        Arrays.stream(values()).filter(x -> !x.isActive()).collect(Collectors.toSet());
    public static final Set<BookingState> CARRIER_STATUSES =
        Arrays.stream(values()).filter(x -> x.carrierStatus).collect(Collectors.toSet());
    private static final Map<Transition, TransitionResult> transitions =
        new HashMap<Transition, TransitionResult>();

    static {
        transitions.put(
            new Transition(Optional.empty(), PartyRole.Carrier_CounterParty, BookingState.REQUEST),
            new Success(BookingState.REQUEST));
        transitions.put(
            new Transition(
                Optional.of(BookingState.REQUEST), PartyRole.Carrier_CounterParty, BookingState.CANCEL),
            new Success(BookingState.CANCEL));
        transitions.put(
            new Transition(
                Optional.of(BookingState.PENDING), PartyRole.Carrier_CounterParty, BookingState.AMEND),
            new Success(BookingState.AMEND));
        transitions.put(
            new Transition(
                Optional.of(BookingState.PENDING), PartyRole.Carrier_CounterParty, BookingState.CANCEL),
            new Success(BookingState.CANCEL));
        transitions.put(
            new Transition(
                Optional.of(BookingState.CONFIRM), PartyRole.Carrier_CounterParty, BookingState.AMEND),
            new Success(BookingState.AMEND));
        transitions.put(
            new Transition(
                Optional.of(BookingState.CONFIRM), PartyRole.Carrier_CounterParty, BookingState.CANCEL),
            new Success(BookingState.CANCEL));
        transitions.put(
            new Transition(
                Optional.of(BookingState.AMEND), PartyRole.Carrier_CounterParty, BookingState.CANCEL),
            new Success(BookingState.CANCEL));
        transitions.put(
                new Transition(
                        Optional.of(BookingState.AMEND), PartyRole.Carrier_CounterParty, BookingState.AMEND),
                new Success(BookingState.AMEND));//ION-9971
        transitions.put(
                new Transition(
                        Optional.of(BookingState.REQUEST), PartyRole.Carrier_CounterParty, BookingState.AMEND),
                new Success(BookingState.AMEND));//ION-9971
        transitions.put(
            new Transition(
                Optional.of(BookingState.CANCEL), PartyRole.Carrier_CounterParty, BookingState.CANCEL),
            new Success(BookingState.CANCEL));
        transitions.put(
            new Transition(
                Optional.of(BookingState.DECLINE), PartyRole.Carrier_CounterParty, BookingState.CANCEL),
            new Success(BookingState.DECLINE));
        transitions.put(
            new Transition(
                Optional.of(BookingState.REPLACE), PartyRole.Carrier_CounterParty, BookingState.CANCEL),
            new Success(BookingState.REPLACE));

        transitions.put(
            new Transition(Optional.empty(), PartyRole.Carrier, BookingState.PENDING),
            new Ignore());
        transitions.put(
            new Transition(Optional.empty(), PartyRole.Carrier, BookingState.DECLINE),
            new Ignore());
        transitions.put(
            new Transition(Optional.empty(), PartyRole.Carrier, BookingState.REPLACE),
            new Ignore());
        transitions.put(
            new Transition(Optional.empty(), PartyRole.Carrier, BookingState.CONFIRM),
            new Success(BookingState.CONFIRM));
        transitions.put(
            new Transition(Optional.of(BookingState.REQUEST), PartyRole.Carrier, BookingState.PENDING),
            new Success(BookingState.PENDING));
        transitions.put(
            new Transition(Optional.of(BookingState.REQUEST), PartyRole.Carrier, BookingState.CONFIRM),
            new Success(BookingState.CONFIRM));
        transitions.put(
            new Transition(Optional.of(BookingState.REQUEST), PartyRole.Carrier, BookingState.DECLINE),
            new Success(BookingState.DECLINE));
        transitions.put(
            new Transition(Optional.of(BookingState.REQUEST), PartyRole.Carrier, BookingState.REPLACE),
            new Success(BookingState.REPLACE));
        transitions.put(
            new Transition(Optional.of(BookingState.AMEND), PartyRole.Carrier, BookingState.PENDING),
            new Success(BookingState.PENDING));
        transitions.put(
            new Transition(Optional.of(BookingState.AMEND), PartyRole.Carrier, BookingState.CONFIRM),
            new Success(BookingState.CONFIRM));
        transitions.put(
            new Transition(Optional.of(BookingState.AMEND), PartyRole.Carrier, BookingState.DECLINE),
            new Success(BookingState.DECLINE));
        transitions.put(
            new Transition(Optional.of(BookingState.AMEND), PartyRole.Carrier, BookingState.REPLACE),
            new Success(BookingState.REPLACE));
        transitions.put(
            new Transition(Optional.of(BookingState.CANCEL), PartyRole.Carrier, BookingState.DECLINE),
            new Success(BookingState.CANCEL));
        transitions.put(
            new Transition(Optional.of(BookingState.PENDING), PartyRole.Carrier, BookingState.PENDING),
            new Success(BookingState.PENDING));
        transitions.put(
            new Transition(Optional.of(BookingState.PENDING), PartyRole.Carrier, BookingState.CONFIRM),
            new Success(BookingState.CONFIRM));
        transitions.put(
            new Transition(Optional.of(BookingState.PENDING), PartyRole.Carrier, BookingState.DECLINE),
            new Success(BookingState.DECLINE));
        transitions.put(
            new Transition(Optional.of(BookingState.PENDING), PartyRole.Carrier, BookingState.REPLACE),
            new Success(BookingState.REPLACE));
        transitions.put(
            new Transition(Optional.of(BookingState.CONFIRM), PartyRole.Carrier, BookingState.CONFIRM),
            new Success(BookingState.CONFIRM));
        transitions.put(
            new Transition(Optional.of(BookingState.CONFIRM), PartyRole.Carrier, BookingState.DECLINE),
            new Success(BookingState.DECLINE));
        transitions.put(
            new Transition(Optional.of(BookingState.CONFIRM), PartyRole.Carrier, BookingState.REPLACE),
            new Success(BookingState.REPLACE));
        transitions.put(
            new Transition(Optional.of(BookingState.DECLINE), PartyRole.Carrier, BookingState.DECLINE),
            new Success(BookingState.DECLINE));
        transitions.put(
        		new Transition(Optional.of(BookingState.CANCEL), PartyRole.Carrier_CounterParty, BookingState.AMEND),
        		new Failure(BookingState.CANCEL, BookingState.AMEND, ERROR_213001));
        transitions.put(
        		new Transition(Optional.of(BookingState.CANCEL), PartyRole.Carrier_CounterParty, BookingState.PENDING),
        		new Failure(BookingState.CANCEL, BookingState.PENDING, ERROR_213001));
        transitions.put(
        		new Transition(Optional.of(BookingState.CANCEL), PartyRole.Carrier_CounterParty, BookingState.CONFIRM),
        		new Failure(BookingState.CANCEL, BookingState.CONFIRM, ERROR_213001));
        transitions.put(
        		new Transition(Optional.of(BookingState.CANCEL), PartyRole.Carrier_CounterParty, BookingState.REPLACE),
        		new Failure(BookingState.CANCEL, BookingState.REPLACE, ERROR_213001));
        transitions.put(
        		new Transition(Optional.of(BookingState.CONFIRM), PartyRole.Carrier, BookingState.PENDING),
        		new Failure(BookingState.CONFIRM, BookingState.PENDING, ERROR_213001));
        transitions.put(
        		new Transition(Optional.of(BookingState.DECLINE), PartyRole.Carrier, BookingState.PENDING),
                new Success(BookingState.PENDING));//ION-9016
        transitions.put(
        		new Transition(Optional.of(BookingState.DECLINE), PartyRole.Carrier, BookingState.CONFIRM),
                new Success(BookingState.CONFIRM));//ION-9016
        transitions.put(
        		new Transition(Optional.of(BookingState.DECLINE), PartyRole.Carrier, BookingState.REPLACE),
                new Success(BookingState.REPLACE));//ION-9016
        transitions.put(
        		new Transition(Optional.of(BookingState.DECLINE), PartyRole.Carrier, BookingState.AMEND),
        		new Failure(BookingState.DECLINE, BookingState.AMEND, ERROR_213001));
        transitions.put(
        		new Transition(Optional.of(BookingState.CANCEL), PartyRole.Carrier, BookingState.PENDING),
                new Success(BookingState.PENDING));//ION-9016
        transitions.put(
        		new Transition(Optional.of(BookingState.CANCEL), PartyRole.Carrier, BookingState.CONFIRM),
                new Success(BookingState.CONFIRM));//ION-9016
        transitions.put(
                new Transition(Optional.of(BookingState.CANCEL), PartyRole.Carrier, BookingState.REPLACE),
                new Success(BookingState.REPLACE));//ION-9016
        transitions.put(
                new Transition(Optional.of(BookingState.REPLACE), PartyRole.Carrier, BookingState.CONFIRM),
                new Failure(BookingState.REPLACE, BookingState.CONFIRM, ERROR_213001));
        transitions.put(
                new Transition(Optional.of(BookingState.REPLACE), PartyRole.Carrier, BookingState.PENDING),
                new Failure(BookingState.REPLACE, BookingState.PENDING, ERROR_213001));
        transitions.put(
                new Transition(Optional.of(BookingState.REPLACE), PartyRole.Carrier, BookingState.DECLINE),
                new Failure(BookingState.REPLACE, BookingState.DECLINE, ERROR_213001));
        transitions.put(
                new Transition(Optional.of(BookingState.REPLACE), PartyRole.Carrier, BookingState.REPLACE),
                new Failure(BookingState.REPLACE, BookingState.REPLACE, ERROR_213001));
        transitions.put(
                new Transition(Optional.of(BookingState.REPLACE), PartyRole.Carrier_CounterParty, BookingState.REQUEST),
                new Failure(BookingState.REPLACE, BookingState.REQUEST, ERROR_213001));
        transitions.put(
                new Transition(Optional.of(BookingState.REPLACE), PartyRole.Carrier_CounterParty, BookingState.AMEND),
                new Failure(BookingState.REPLACE, BookingState.AMEND, ERROR_213001));
        transitions.put(
                new Transition(Optional.of(BookingState.REPLACE), PartyRole.Carrier_CounterParty, BookingState.CANCEL),
                new Failure(BookingState.REPLACE, BookingState.CANCEL, ERROR_213001));
    }

    private boolean active;

    @Getter
    private boolean carrierStatus;

    private String contextCode;

    @Getter
    private String displayCode;

    @Getter
    private String emailSubject;

    @Getter
    private String emailTitle;

    BookingState(boolean active, boolean isCarrierStatus, String contextCode, String displayCode, String emailSubject, String emailTitle) {
        this.active = active;
        this.carrierStatus = isCarrierStatus;
        this.contextCode = contextCode;
        this.displayCode = displayCode;
        this.emailSubject = emailSubject;
        this.emailTitle = emailTitle;
    }

    /**
     * Return the state indicated by the combination of from, role and action or throw an
     * IllegalArgumentException if no transition is defined.
     */
    public static final Optional<BookingState> calcTransition(
        Optional<BookingState> fromState, PartyRole pr, BookingState toState, Contract contract, EnrichedAttributes enrichedAttributes) {
        Transition bst = new Transition(fromState, pr, toState);
        TransitionResult result = transitions.get(bst);
        if (result == null) {
    		throw new StateTransitionException(ERROR_000200, 
    				messages.resolveMessage(ERROR_000200, 
    						MessageSupport.newELContext("fromState", fromState.map(x -> x.getDisplayCode()).orElse(""), 
    								"toState", toState.getDisplayCode())),
    				contract,
    				enrichedAttributes);
        } else {
            return result.calcState(contract, enrichedAttributes);
        }
    }

    public static final Optional<BookingState> calcTransition(
        BookingState fromState, PartyRole pr, BookingState toState, Contract contract, EnrichedAttributes enrichedAttributes) {
        return calcTransition(Optional.of(fromState), pr, toState, contract, enrichedAttributes);
    };

    public boolean isActive() {
        return active;
    }

    public boolean isCarrierStatus() {
        return carrierStatus;
    }

    public String getContextCode() {
        return contextCode;
    }

    public String getDisplayCode() {
        return displayCode;
    }

    @EqualsAndHashCode
    @AllArgsConstructor
    private static final class Transition {

        private Optional<BookingState> fromState;

        private PartyRole role;

        private BookingState toState;
    }
    
    private static abstract class TransitionResult {
    	public abstract Optional<BookingState> calcState(Contract contract, EnrichedAttributes enrichedAttributes);
    };

    private static final class Success extends TransitionResult {
    	private Optional<BookingState> state;
    	public Success(BookingState state) {
    		this.state = Optional.of(state);
    	}
    	@Override
    	public Optional<BookingState> calcState(Contract contract, EnrichedAttributes enrichedAttributes) {
    		return state;
    	}
    }
    
    private static class Failure extends TransitionResult {
    	private BookingState fromState;
    	private BookingState toState;
    	private String message;
    	public Failure(BookingState fromState, BookingState toState, String message) {
    		this.fromState = fromState;
    		this.toState = toState;
    		this.message = message;
    	}
    	@Override
    	public Optional<BookingState> calcState(Contract contract, EnrichedAttributes enrichedAttributes) {
    		throw new StateTransitionException(message,
    				messages.resolveMessage(message,
    						MessageSupport.newELContext("fromState", fromState.getDisplayCode(),
    								"toState", toState.getDisplayCode())),
    				contract,
    				enrichedAttributes);
    	}
    }
    
    public static final class Ignore extends TransitionResult {
    	@Override
    	public Optional<BookingState> calcState(Contract contract, EnrichedAttributes enrichedAttributes) {
    		return Optional.empty();
    	}
    }

    public static BookingState fromValue(String value) {
        for (BookingState state : BookingState.values()) {
            if (state.getDisplayCode().equalsIgnoreCase(value) || state.name().equalsIgnoreCase(value)) {
                return state;
            }
        }
        return null;
    }
}
