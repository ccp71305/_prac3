package com.inttra.mercury.cam.supply;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cam.core.enricher.Enricher;
import com.inttra.mercury.cam.core.enricher.SupplyContractDatesEnricher;
import com.inttra.mercury.cam.core.enricher.SupplyPortOfLoadEnricher;
import com.inttra.mercury.cam.supply.model.Supply;

public class SupplyModule extends AbstractModule {

    @Override
    protected void configure() {
    }

    @Provides
    @Singleton
    @Named("supplyEnricher")
    public Enricher<Supply> getCompositeSupplyEnricher(SupplyPortOfLoadEnricher portOfLoadEnricher,
                                                       SupplyContractDatesEnricher supplyContractDatesEnricher) {
        return (supply) -> {
            portOfLoadEnricher.enrich(supply);
            supplyContractDatesEnricher.enrich(supply);
        };
    }
}
