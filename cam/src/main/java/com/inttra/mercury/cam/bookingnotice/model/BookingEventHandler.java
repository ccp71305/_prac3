package com.inttra.mercury.cam.bookingnotice.model;

public interface BookingEventHandler {
    void onTerminated(BookingEvent.Terminated terminated);

    void onAllocationMatched(BookingEvent.AllocationMatched allocationMatched);

    void onInttraConfirmed(BookingEvent.InttraConfirmed confirmed);

    void onExternallyConfirmed(BookingEvent.ExternallyConfirmed confirmed);

    void onAmendConfirmed(BookingEvent.AmendConfirmed amendConfirmed);

    void onSupplyMatched(BookingEvent.SupplyMatched supplyMatched);

    void onAllocationMatchConfirmed(BookingEvent.AllocationMatchConfirmed allocationMatchConfirmed);

    void onAllocationMatchReleased(BookingEvent.AllocationMatchReleased allocationMatchReleased);
}
