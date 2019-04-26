package com.inttra.mercury.cam.forecast.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.enricher.AllocationPreferenceContractDatesEnricher;
import com.inttra.mercury.cam.core.enricher.ContainerTypeEnricher;
import com.inttra.mercury.cam.core.enricher.Enricher;
import com.inttra.mercury.cam.core.enricher.SeaportContinentEnricher;
import com.inttra.mercury.cam.core.enricher.SellingRateMandatoryEnricher;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;

@Singleton
public class ForecastOutboundEnricher implements Enricher<Forecast> {
    private final SeaportContinentEnricher seaportContinentEnricher;
    private final AllocationPreferenceContractDatesEnricher apContractDatesEnricher;
    private final ContainerTypeEnricher containerTypeEnricher;
    private final SellingRateMandatoryEnricher sellingRateMandatoryEnricher;

    @Inject
    public ForecastOutboundEnricher(SeaportContinentEnricher seaportContinentEnricher, AllocationPreferenceContractDatesEnricher apContractDatesEnricher, ContainerTypeEnricher containerTypeEnricher, SellingRateMandatoryEnricher sellingRateMandatoryEnricher) {
        this.seaportContinentEnricher = seaportContinentEnricher;
        this.apContractDatesEnricher = apContractDatesEnricher;
        this.containerTypeEnricher = containerTypeEnricher;
        this.sellingRateMandatoryEnricher = sellingRateMandatoryEnricher;
    }

    @Override
    public void enrich(Forecast forecast) {
        if (forecast == null || forecast.getDetails() == null) {
            return;
        }
        ForecastDetails details = forecast.getDetails();
        seaportContinentEnricher.enrich(details.getPortOfLoad());
        seaportContinentEnricher.enrich(details.getPortOfDischarge());
        containerTypeEnricher.enrich(details);
        sellingRateMandatoryEnricher.enrich(details);
        details.getAllocationPreferences()
                .forEach(apContractDatesEnricher::enrich);
    }
}
