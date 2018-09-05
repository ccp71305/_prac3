package com.inttra.mercury.cam.supply.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.enricher.Enricher;
import com.inttra.mercury.cam.core.enricher.SupplyContractDatesEnricher;
import com.inttra.mercury.cam.core.enricher.SupplyPortOfLoadEnricher;
import com.inttra.mercury.cam.supply.model.Supply;

@Singleton
public class SupplyOutboundEnricher implements Enricher<Supply> {
    private final SupplyPortOfLoadEnricher portOfLoadEnricher;
    private final SupplyContractDatesEnricher supplyContractDatesEnricher;

    @Inject
    public SupplyOutboundEnricher(SupplyPortOfLoadEnricher portOfLoadEnricher, SupplyContractDatesEnricher supplyContractDatesEnricher) {
        this.portOfLoadEnricher = portOfLoadEnricher;
        this.supplyContractDatesEnricher = supplyContractDatesEnricher;
    }

    @Override
    public void enrich(Supply supply) {
        if (supply == null || supply.getDetails() == null) {
            return;
        }
        portOfLoadEnricher.enrich(supply);
        supplyContractDatesEnricher.enrich(supply);
    }
}
