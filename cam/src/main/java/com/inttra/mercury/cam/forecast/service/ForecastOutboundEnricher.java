package com.inttra.mercury.cam.forecast.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.enricher.AllocationPreferenceContractDatesEnricher;
import com.inttra.mercury.cam.core.enricher.Enricher;
import com.inttra.mercury.cam.core.enricher.SeaportContinentEnricher;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;

@Singleton
public class ForecastOutboundEnricher implements Enricher<Forecast> {
    private final SeaportContinentEnricher seaportContinentEnricher;
    private final AllocationPreferenceContractDatesEnricher apContractDatesEnricher;

    @Inject
    public ForecastOutboundEnricher(SeaportContinentEnricher seaportContinentEnricher, AllocationPreferenceContractDatesEnricher apContractDatesEnricher) {
        this.seaportContinentEnricher = seaportContinentEnricher;
        this.apContractDatesEnricher = apContractDatesEnricher;
    }

    @Override
    public void enrich(Forecast forecast) {
        if (forecast == null || forecast.getDetails() == null) {
            return;
        }
        ForecastDetails details = forecast.getDetails();
        seaportContinentEnricher.enrich(details.getPortOfLoad());
        seaportContinentEnricher.enrich(details.getPortOfDischarge());
        details.getAllocationPreferences()
                .forEach(apContractDatesEnricher::enrich);
    }
}
