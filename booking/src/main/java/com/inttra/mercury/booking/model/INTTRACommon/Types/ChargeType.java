package com.inttra.mercury.booking.model.INTTRACommon.Types;

import java.util.Arrays;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import lombok.Getter;

public enum ChargeType {
    Additional("Additional Charges"),
    OceanFreight("Basic Freight"),
    DestinationHaulage("Destination Haulage Charges"),
    DestinationTerminalHandling("Destination Port Charges"),
    OriginHaulage("Origin Haulage Charges"),
    OriginTerminalHandling("Origin Port Charges"),
    AllCharges("All Charges");

    @Getter
    private String description;

    ChargeType(String description) {
        this.description = description;
    }
    
    public static final Set<ChargeType> ALL;
    static {
    	ALL = Arrays.stream(values())
    			.filter(x -> x != AllCharges)
    			.collect(Collectors.toCollection(TreeSet::new));
    }
    
}
