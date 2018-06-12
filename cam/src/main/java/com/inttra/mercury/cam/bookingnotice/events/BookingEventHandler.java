package com.inttra.mercury.cam.bookingnotice.events;

public interface BookingEventHandler {
    default void onTerminated(BookingEvent.Terminated terminated) {
    }

    default void onAllocationMatched(BookingEvent.AllocationMatched allocationMatched) {
    }

    default void onInttraConfirmed(BookingEvent.InttraConfirmed confirmed) {
    }

    default void onExternallyConfirmed(BookingEvent.ExternallyConfirmed confirmed) {
    }

    default void onAmendConfirmed(BookingEvent.AmendConfirmed amendConfirmed) {
    }

    default void onSupplyMatched(BookingEvent.SupplyMatched supplyMatched) {
    }

    default void onAllocationMatchConfirmed(BookingEvent.AllocationMatchConfirmed allocationMatchConfirmed) {
    }

    default void onAllocationMatchReleased(BookingEvent.AllocationMatchReleased allocationMatchReleased) {
    }

    default void onSupplyMatchConfirmed(BookingEvent.SupplyMatchConfirmed supplyMatchConfirmed) {
    }

    default void onSupplyMatchReleased(BookingEvent.SupplyMatchReleased supplyMatchReleased) {
    }

    default void onRejected(BookingEvent.Rejected rejected) {
    }
}
