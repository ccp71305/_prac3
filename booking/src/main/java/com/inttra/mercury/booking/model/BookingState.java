package com.inttra.mercury.booking.model;

import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;

public enum BookingState {
    REQUEST(true, false, "requestBooking", "Requested"),
    PENDING(true, true, "confirmBooking", "Pending"),
    CONFIRM(true, true, "confirmBooking", "Confirmed"),
    AMEND(true, false, "requestBooking", "Amended"),
    DECLINE(false, true, "confirmBooking", "Declined"),
    CANCEL(false, false, "requestBooking", "Cancelled"),
    REPLACE(false, true, "confirmBooking", "Replaced");

    public static final Set<BookingState> ACTIVE =
        Arrays.stream(values()).filter(x -> x.isActive()).collect(Collectors.toSet());
    public static final Set<BookingState> INACTIVE =
        Arrays.stream(values()).filter(x -> !x.isActive()).collect(Collectors.toSet());
    public static final Set<BookingState> CARRIER_STATUSES =
        Arrays.stream(values()).filter(x -> x.carrierStatus).collect(Collectors.toSet());
    private static final Map<Transition, Optional<BookingState>> transitions =
        new HashMap<Transition, Optional<BookingState>>();

    static {
        transitions.put(
            new Transition(Optional.empty(), PartyRole.Carrier_CounterParty, BookingState.REQUEST),
            Optional.of(BookingState.REQUEST));
        transitions.put(
            new Transition(
                Optional.of(BookingState.REQUEST), PartyRole.Carrier_CounterParty, BookingState.CANCEL),
            Optional.of(BookingState.CANCEL));
        transitions.put(
            new Transition(
                Optional.of(BookingState.PENDING), PartyRole.Carrier_CounterParty, BookingState.AMEND),
            Optional.of(BookingState.AMEND));
        transitions.put(
            new Transition(
                Optional.of(BookingState.PENDING), PartyRole.Carrier_CounterParty, BookingState.CANCEL),
            Optional.of(BookingState.CANCEL));
        transitions.put(
            new Transition(
                Optional.of(BookingState.CONFIRM), PartyRole.Carrier_CounterParty, BookingState.AMEND),
            Optional.of(BookingState.AMEND));
        transitions.put(
            new Transition(
                Optional.of(BookingState.CONFIRM), PartyRole.Carrier_CounterParty, BookingState.CANCEL),
            Optional.of(BookingState.CANCEL));
        transitions.put(
            new Transition(
                Optional.of(BookingState.AMEND), PartyRole.Carrier_CounterParty, BookingState.CANCEL),
            Optional.of(BookingState.CANCEL));
        transitions.put(
            new Transition(
                Optional.of(BookingState.CANCEL), PartyRole.Carrier_CounterParty, BookingState.CANCEL),
            Optional.of(BookingState.CANCEL));
        transitions.put(
            new Transition(
                Optional.of(BookingState.DECLINE), PartyRole.Carrier_CounterParty, BookingState.CANCEL),
            Optional.of(BookingState.DECLINE));
        transitions.put(
            new Transition(
                Optional.of(BookingState.REPLACE), PartyRole.Carrier_CounterParty, BookingState.CANCEL),
            Optional.of(BookingState.REPLACE));

        transitions.put(
            new Transition(Optional.empty(), PartyRole.Carrier, BookingState.PENDING),
            Optional.empty());
        transitions.put(
            new Transition(Optional.empty(), PartyRole.Carrier, BookingState.DECLINE),
            Optional.empty());
        transitions.put(
            new Transition(Optional.empty(), PartyRole.Carrier, BookingState.REPLACE),
            Optional.empty());
        transitions.put(
            new Transition(Optional.empty(), PartyRole.Carrier, BookingState.CONFIRM),
            Optional.of(BookingState.CONFIRM));
        transitions.put(
            new Transition(Optional.of(BookingState.REQUEST), PartyRole.Carrier, BookingState.PENDING),
            Optional.of(BookingState.PENDING));
        transitions.put(
            new Transition(Optional.of(BookingState.REQUEST), PartyRole.Carrier, BookingState.CONFIRM),
            Optional.of(BookingState.CONFIRM));
        transitions.put(
            new Transition(Optional.of(BookingState.REQUEST), PartyRole.Carrier, BookingState.DECLINE),
            Optional.of(BookingState.DECLINE));
        transitions.put(
            new Transition(Optional.of(BookingState.REQUEST), PartyRole.Carrier, BookingState.REPLACE),
            Optional.of(BookingState.REPLACE));
        transitions.put(
            new Transition(Optional.of(BookingState.AMEND), PartyRole.Carrier, BookingState.PENDING),
            Optional.of(BookingState.PENDING));
        transitions.put(
            new Transition(Optional.of(BookingState.AMEND), PartyRole.Carrier, BookingState.CONFIRM),
            Optional.of(BookingState.CONFIRM));
        transitions.put(
            new Transition(Optional.of(BookingState.AMEND), PartyRole.Carrier, BookingState.DECLINE),
            Optional.of(BookingState.DECLINE));
        transitions.put(
            new Transition(Optional.of(BookingState.AMEND), PartyRole.Carrier, BookingState.REPLACE),
            Optional.of(BookingState.REPLACE));
        transitions.put(
            new Transition(Optional.of(BookingState.CANCEL), PartyRole.Carrier, BookingState.DECLINE),
            Optional.of(BookingState.CANCEL));
        transitions.put(
            new Transition(Optional.of(BookingState.PENDING), PartyRole.Carrier, BookingState.PENDING),
            Optional.of(BookingState.PENDING));
        transitions.put(
            new Transition(Optional.of(BookingState.PENDING), PartyRole.Carrier, BookingState.CONFIRM),
            Optional.of(BookingState.CONFIRM));
        transitions.put(
            new Transition(Optional.of(BookingState.PENDING), PartyRole.Carrier, BookingState.DECLINE),
            Optional.of(BookingState.DECLINE));
        transitions.put(
            new Transition(Optional.of(BookingState.PENDING), PartyRole.Carrier, BookingState.REPLACE),
            Optional.of(BookingState.REPLACE));
        transitions.put(
            new Transition(Optional.of(BookingState.CONFIRM), PartyRole.Carrier, BookingState.CONFIRM),
            Optional.of(BookingState.CONFIRM));
        transitions.put(
            new Transition(Optional.of(BookingState.CONFIRM), PartyRole.Carrier, BookingState.DECLINE),
            Optional.of(BookingState.DECLINE));
        transitions.put(
            new Transition(Optional.of(BookingState.CONFIRM), PartyRole.Carrier, BookingState.REPLACE),
            Optional.of(BookingState.REPLACE));
        transitions.put(
            new Transition(Optional.of(BookingState.DECLINE), PartyRole.Carrier, BookingState.DECLINE),
            Optional.of(BookingState.DECLINE));
    }

    private boolean active;
    private boolean carrierStatus;
    private String contextCode;

    @Getter
    private String displayCode;

    private BookingState(boolean active, boolean isCarrierStatus, String contextCode, String displayCode) {
        this.active = active;
        this.carrierStatus = isCarrierStatus;
        this.contextCode = contextCode;
        this.displayCode = displayCode;
    }

    /**
     * Return the state indicated by the combination of from, role and action or throw an
     * StateTransitionException if no transition is defined.
     */
    public static final Optional<BookingState> calcTransition(
        Optional<BookingState> fromState, PartyRole pr, BookingState toState) {
        Transition bst = new Transition(fromState, pr, toState);
        Optional<BookingState> to = transitions.get(bst);
        if (to == null) {
            throw new IllegalArgumentException(
                String.format("No transition from %s to %s for (%s)", fromState, toState, pr));
        } else {
            return to;
        }
    }

    public static final Optional<BookingState> calcTransition(
        BookingState fromState, PartyRole pr, BookingState toState) {
        return calcTransition(Optional.of(fromState), pr, toState);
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
}
