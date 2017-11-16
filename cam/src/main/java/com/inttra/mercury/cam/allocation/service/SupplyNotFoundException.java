package com.inttra.mercury.cam.allocation.service;

public class SupplyNotFoundException extends RuntimeException {
    public SupplyNotFoundException(String supplyId) {
        super("Unable to find supply: " + supplyId);
    }
}
