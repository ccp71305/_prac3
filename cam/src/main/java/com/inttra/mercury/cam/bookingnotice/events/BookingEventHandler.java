package com.inttra.mercury.cam.bookingnotice.events;

public interface BookingEventHandler extends OnAllocationMatched, OnAllocationMatchConfirmed, OnAllocationMatchReleased,
        OnSupplyMatched, OnSupplyMatchConfirmed, OnSupplyMatchReleased {
    default void onTerminated(BookingEvent.Terminated terminated) {
    }

    default void onInttraConfirmed(BookingEvent.InttraConfirmed confirmed) {
    }

    default void onExternallyConfirmed(BookingEvent.ExternallyConfirmed confirmed) {
    }

    default void onAmendConfirmed(BookingEvent.AmendConfirmed amendConfirmed) {
    }

    default void onAllocationMatched(BookingEvent.AllocationMatched allocationMatched) {
    }

    default void onAllocationMatchConfirmed(BookingEvent.AllocationMatchConfirmed allocationMatchConfirmed) {
    }

    default void onAllocationMatchReleased(BookingEvent.AllocationMatchReleased allocationMatchReleased) {
    }

    default void onSupplyMatched(BookingEvent.SupplyMatched supplyMatched) {
    }

    default void onSupplyMatchConfirmed(BookingEvent.SupplyMatchConfirmed supplyMatchConfirmed) {
    }

    default void onSupplyMatchReleased(BookingEvent.SupplyMatchReleased supplyMatchReleased) {
    }

    default void onRequestAccepted(BookingEvent.RequestAccepted requestAccepted) {
    }

    default void onRequestRejected(BookingEvent.RequestRejected requestRejected) {
    }

    default void onConfirmAccepted(BookingEvent.ConfirmAccepted confirmAccepted) {
    }

    default void onConfirmRejected(BookingEvent.ConfirmRejected confirmRejected) {
    }

    default void onCancelAccepted(BookingEvent.CancelAccepted cancelAccepted) {
    }

    default void onCancelRejected(BookingEvent.CancelRejected cancelRejected) {
    }

    default void onAmendAccepted(BookingEvent.AmendAccepted amendAccepted) {
    }

    default void onAmendRejected(BookingEvent.AmendRejected amendRejected) {
    }

    default void onNoAllocationMatched(BookingEvent.NoAllocationsMatched noAllocationsMatched) {
    }

    default void onAllocationMatchCriteriaResolved(BookingEvent.AllocationMatchPredicateResolved allocationMatchPredicateResolved) {
    }

    default void onNoSupplyMatched(BookingEvent.NoSupplyMatched noSupplyMatched) {
    }

    default void onSupplyMatchCriteriaResolved(BookingEvent.SupplyMatchPredicateResolved supplyMatchPredicateResolved) {
    }
}
