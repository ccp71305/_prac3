package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.model.BookingEvent;
import com.inttra.mercury.cam.bookingnotice.model.BookingEventHandler;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.supply.service.SupplyService;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class SupplyMatchEventHandler implements BookingEventHandler {
    private final ContractService contractService;
    private final SupplyService supplyService;

    @Inject
    public SupplyMatchEventHandler(ContractService contractService, SupplyService supplyService) {
        this.contractService = contractService;
        this.supplyService = supplyService;
    }

    @Override
    public void onSupplyMatched(BookingEvent.SupplyMatched supplyMatched) {
        supplyService.onSupplyMatched(supplyMatched);
    }

    @Override
    public void onSupplyMatchConfirmed(BookingEvent.SupplyMatchConfirmed supplyMatchConfirmed) {
        supplyService.onSupplyMatchConfirmed(supplyMatchConfirmed);
        contractService.onSupplyMatchConfirmed(supplyMatchConfirmed);
    }

    @Override
    public void onSupplyMatchReleased(BookingEvent.SupplyMatchReleased supplyMatchReleased) {
        supplyService.onSupplyMatchReleased(supplyMatchReleased);
        contractService.onSupplyMatchReleased(supplyMatchReleased);
    }
}
