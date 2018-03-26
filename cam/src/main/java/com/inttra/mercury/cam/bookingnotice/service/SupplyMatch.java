package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.core.model.CarrierService;
import com.inttra.mercury.cam.supply.model.Supply;
import lombok.Value;

@Value
public class SupplyMatch {
    private Supply supply;
    private CarrierService service;
    private String contractNumber;
}