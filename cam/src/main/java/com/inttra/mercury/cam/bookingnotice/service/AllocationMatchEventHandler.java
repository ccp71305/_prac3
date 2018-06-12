package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.allocation.service.AllocationService;
import com.inttra.mercury.cam.bookingnotice.model.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.model.BookingEventHandler;
import com.inttra.mercury.cam.contract.service.ContractService;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class AllocationMatchEventHandler implements BookingEventHandler {
    private final AllocationService allocationService;
    private final ContractService contractService;

    @Inject
    public AllocationMatchEventHandler(AllocationService allocationService, ContractService contractService) {
        this.allocationService = allocationService;
        this.contractService = contractService;
    }

    @Override
    public void onAllocationMatched(BookingEvent.AllocationMatched allocationMatched) {
        allocationService.onAllocationMatched(allocationMatched);
    }

    @Override
    public void onAllocationMatchConfirmed(BookingEvent.AllocationMatchConfirmed allocationMatchConfirmed) {
        allocationService.onAllocationMatchConfirmed(allocationMatchConfirmed);
        contractService.onAllocationMatchConfirmed(allocationMatchConfirmed);
    }

    @Override
    public void onAllocationMatchReleased(BookingEvent.AllocationMatchReleased allocationMatchReleased) {
        allocationService.onAllocationMatchReleased(allocationMatchReleased);
        contractService.onAllocationMatchReleased(allocationMatchReleased);
    }
}
