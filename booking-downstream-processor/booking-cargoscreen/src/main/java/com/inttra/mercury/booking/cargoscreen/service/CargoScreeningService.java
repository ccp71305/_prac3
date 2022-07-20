package com.inttra.mercury.booking.cargoscreen.service;


import com.google.inject.Inject;
import com.inttra.mercury.booking.cargoscreen.elasticsearch.Indexer;

import lombok.extern.slf4j.Slf4j;



@Slf4j
public class CargoScreeningService {

    public static final String STATUS_HOLD = "HOLD";

    private Indexer indexer;

    @Inject
    public CargoScreeningService(Indexer indexer) {

        this.indexer = indexer;
    }


    public void process(String inttraReferenceNumber, String cargoScreenStatus) {
                boolean complianceRisk = evaluateComplianceRisk(cargoScreenStatus);
                log.info(String.format("Compliance Risk for INTTRARef:%s  is %s", inttraReferenceNumber,
                        complianceRisk));
                indexer.updateCargoScreenStatus(inttraReferenceNumber, complianceRisk);


    }

    private boolean evaluateComplianceRisk(String cargoScreenStatus) {
               return STATUS_HOLD.equalsIgnoreCase(cargoScreenStatus);

    }
}
