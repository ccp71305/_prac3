package com.inttra.mercury.cam.forecast.model;

import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.model.Location;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import lombok.Builder;
import lombok.Data;

import java.util.Map;


@Data
@Builder
public class ForecastExternalData {

    private final int globalParticipantId;

    private final NetworkParticipant customer;
    
    private final boolean isCustomerValid;

    private final Location portOfLoad;

    private final Location portOfDischarge;

    private final Map<String, Contract> contracts;

    /**
     * Tells whether specified carriers (key) have partnership (value) with the customer
     */
    private final Map<Integer, Boolean> carriersValidity;

    private final ContainerType containerType;
}
