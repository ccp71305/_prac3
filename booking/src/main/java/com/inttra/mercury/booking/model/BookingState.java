package com.inttra.mercury.booking.model;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRoleType;
import lombok.EqualsAndHashCode;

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

  public static final Set<BookingState> ACTIVE =
      Arrays.stream(values()).filter(x -> x.isActive()).collect(Collectors.toSet());

  public static final Set<BookingState> INACTIVE =
      Arrays.stream(values()).filter(x -> !x.isActive()).collect(Collectors.toSet());

  private static final Map<Transition, Optional<BookingState>> transitions =
      new HashMap<Transition, Optional<BookingState>>();

  static {
    transitions.put(
        new Transition(Optional.empty(), PartyRoleType.CARRIER_COUNTERPARTY, BookingAction.REQUEST),
        Optional.of(BookingState.REQUESTED));
    transitions.put(
        new Transition(
            Optional.of(BookingState.REQUESTED),
            PartyRoleType.CARRIER_COUNTERPARTY,
            BookingAction.CANCEL),
        Optional.of(BookingState.CANCELLED));
    transitions.put(
        new Transition(
            Optional.of(BookingState.PENDING),
            PartyRoleType.CARRIER_COUNTERPARTY,
            BookingAction.AMEND),
        Optional.of(BookingState.AMENDED));
    transitions.put(
        new Transition(
            Optional.of(BookingState.PENDING),
            PartyRoleType.CARRIER_COUNTERPARTY,
            BookingAction.CANCEL),
        Optional.of(BookingState.CANCELLED));
    transitions.put(
        new Transition(
            Optional.of(BookingState.CONFIRMED),
            PartyRoleType.CARRIER_COUNTERPARTY,
            BookingAction.AMEND),
        Optional.of(BookingState.AMENDED));
    transitions.put(
        new Transition(
            Optional.of(BookingState.CONFIRMED),
            PartyRoleType.CARRIER_COUNTERPARTY,
            BookingAction.CANCEL),
        Optional.of(BookingState.CANCELLED));
    transitions.put(
        new Transition(
            Optional.of(BookingState.AMENDED),
            PartyRoleType.CARRIER_COUNTERPARTY,
            BookingAction.CANCEL),
        Optional.of(BookingState.CANCELLED));
    transitions.put(
        new Transition(
            Optional.of(BookingState.CANCELLED),
            PartyRoleType.CARRIER_COUNTERPARTY,
            BookingAction.CANCEL),
        Optional.of(BookingState.CANCELLED));
    transitions.put(
        new Transition(
            Optional.of(BookingState.DECLINED),
            PartyRoleType.CARRIER_COUNTERPARTY,
            BookingAction.CANCEL),
        Optional.of(BookingState.DECLINED));
    transitions.put(
        new Transition(
            Optional.of(BookingState.REPLACED),
            PartyRoleType.CARRIER_COUNTERPARTY,
            BookingAction.CANCEL),
        Optional.of(BookingState.REPLACED));
    transitions.put(
        new Transition(Optional.empty(), PartyRoleType.CARRIER, BookingAction.ACKNOWLEDGE),
        Optional.empty());
    transitions.put(
        new Transition(Optional.empty(), PartyRoleType.CARRIER, BookingAction.DECLINE),
        Optional.empty());
    transitions.put(
        new Transition(Optional.empty(), PartyRoleType.CARRIER, BookingAction.REPLACE),
        Optional.empty());
    transitions.put(
        new Transition(Optional.empty(), PartyRoleType.CARRIER, BookingAction.CONFIRM),
        Optional.of(BookingState.CONFIRMED));
    transitions.put(
        new Transition(
            Optional.of(BookingState.REQUESTED), PartyRoleType.CARRIER, BookingAction.ACKNOWLEDGE),
        Optional.of(BookingState.PENDING));
    transitions.put(
        new Transition(
            Optional.of(BookingState.REQUESTED), PartyRoleType.CARRIER, BookingAction.CONFIRM),
        Optional.of(BookingState.CONFIRMED));
    transitions.put(
        new Transition(
            Optional.of(BookingState.REQUESTED), PartyRoleType.CARRIER, BookingAction.DECLINE),
        Optional.of(BookingState.DECLINED));
    transitions.put(
        new Transition(
            Optional.of(BookingState.REQUESTED), PartyRoleType.CARRIER, BookingAction.REPLACE),
        Optional.of(BookingState.REPLACED));
    transitions.put(
        new Transition(
            Optional.of(BookingState.AMENDED), PartyRoleType.CARRIER, BookingAction.ACKNOWLEDGE),
        Optional.of(BookingState.PENDING));
    transitions.put(
        new Transition(
            Optional.of(BookingState.AMENDED), PartyRoleType.CARRIER, BookingAction.CONFIRM),
        Optional.of(BookingState.CONFIRMED));
    transitions.put(
        new Transition(
            Optional.of(BookingState.AMENDED), PartyRoleType.CARRIER, BookingAction.DECLINE),
        Optional.of(BookingState.DECLINED));
    transitions.put(
        new Transition(
            Optional.of(BookingState.AMENDED), PartyRoleType.CARRIER, BookingAction.REPLACE),
        Optional.of(BookingState.REPLACED));
    transitions.put(
        new Transition(
            Optional.of(BookingState.CANCELLED), PartyRoleType.CARRIER, BookingAction.DECLINE),
        Optional.of(BookingState.CANCELLED));
    transitions.put(
        new Transition(
            Optional.of(BookingState.PENDING), PartyRoleType.CARRIER, BookingAction.ACKNOWLEDGE),
        Optional.of(BookingState.PENDING));
    transitions.put(
        new Transition(
            Optional.of(BookingState.PENDING), PartyRoleType.CARRIER, BookingAction.CONFIRM),
        Optional.of(BookingState.CONFIRMED));
    transitions.put(
        new Transition(
            Optional.of(BookingState.PENDING), PartyRoleType.CARRIER, BookingAction.DECLINE),
        Optional.of(BookingState.DECLINED));
    transitions.put(
        new Transition(
            Optional.of(BookingState.PENDING), PartyRoleType.CARRIER, BookingAction.REPLACE),
        Optional.of(BookingState.REPLACED));
    transitions.put(
        new Transition(
            Optional.of(BookingState.CONFIRMED), PartyRoleType.CARRIER, BookingAction.CONFIRM),
        Optional.of(BookingState.CONFIRMED));
    transitions.put(
        new Transition(
            Optional.of(BookingState.CONFIRMED), PartyRoleType.CARRIER, BookingAction.DECLINE),
        Optional.of(BookingState.DECLINED));
    transitions.put(
        new Transition(
            Optional.of(BookingState.CONFIRMED), PartyRoleType.CARRIER, BookingAction.REPLACE),
        Optional.of(BookingState.REPLACED));
    transitions.put(
        new Transition(
            Optional.of(BookingState.DECLINED), PartyRoleType.CARRIER, BookingAction.DECLINE),
        Optional.of(BookingState.DECLINED));
  };

  /**
   * Return the state indicated by the combination of from, role and action or throw an
   * StateTransitionException if no transition is defined.
   */
  public static final Optional<BookingState> calcTransition(
      Optional<BookingState> from, PartyRoleType pr, BookingAction action) {
    Transition bst = new Transition(from, pr, action);
    Optional<BookingState> to = transitions.get(bst);
    if (to == null) {
      throw new IllegalArgumentException(
          String.format("No transition from %s for action %s (%s)", from, action, pr));
    } else {
      return to;
    }
  }

  public static final Optional<BookingState> calcTransition(
      BookingState from, PartyRoleType pr, BookingAction action) throws Exception {
    return calcTransition(Optional.of(from), pr, action);
  }

  @EqualsAndHashCode
  private static final class Transition {

    private Optional<BookingState> from;

    private PartyRoleType role;

    private BookingAction action;

    public Transition(Optional<BookingState> from, PartyRoleType role, BookingAction action) {
      this.from = from;
      this.role = role;
      this.action = action;
    }
  }
}
