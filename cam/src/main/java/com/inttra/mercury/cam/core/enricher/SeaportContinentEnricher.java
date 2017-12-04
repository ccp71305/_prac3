package com.inttra.mercury.cam.core.enricher;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.service.external.CachingCountryToContinentService;

@Singleton
public class SeaportContinentEnricher implements Enricher<Seaport> {
    private final CachingCountryToContinentService countryToContinentService;

    @Inject
    public SeaportContinentEnricher(CachingCountryToContinentService countryToContinentService) {
        this.countryToContinentService = countryToContinentService;
    }

    @Override
    public void enrich(Seaport seaport) {
        if (seaport != null) {
            String continentByCountry = countryToContinentService.getContinentByCountry(seaport.getCountryId());
            seaport.setContinent(continentByCountry);
        }
    }
}
