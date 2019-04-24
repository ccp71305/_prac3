package com.inttra.mercury.cam.forecast.model;

import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.customer.model.Customer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ForecastExternalData {

    private int globalParticipantId;

    private Customer customer;
    
    private Geography portOfLoad;

    private Geography portOfDischarge;

    private Map<String, Contract> contracts;

    /**
     * Tells whether specified carriers (key) have partnership (value) with the customer
     */
    private Map<Integer, Boolean> carriersValidity;

    private ContainerType containerType;
}
