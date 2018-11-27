package com.inttra.mercury.cam.allocation.exceptions;

public class ForecastSupplyNotFoundException extends RuntimeException {
    public ForecastSupplyNotFoundException(String forecastId, String supplyId) {
        super(String.format("Forecast %s or Supply %s not found", forecastId, supplyId));
    }
}
