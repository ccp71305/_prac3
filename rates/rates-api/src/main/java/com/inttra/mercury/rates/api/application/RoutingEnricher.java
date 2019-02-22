package com.inttra.mercury.rates.api.application;

import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.domain.model.CanonicalLocation;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;

import java.util.ArrayList;
import java.util.List;

@Singleton
public class RoutingEnricher {
    public void enrich(CanonicalRate rate) {
        if (rate.getRouting() == null) {
            rate.setRouting(new ArrayList<>());
        }

        List<CanonicalLocation> routing = rate.getRouting();

        CanonicalLocation origin = rate.getOrigin();
        CanonicalLocation portOfLoad = rate.getPortOfLoad();
        if (origin != null && portOfLoad != null
                && !origin.equals(portOfLoad) && !routing.contains(portOfLoad)) {
            routing.add(portOfLoad);
        }
        CanonicalLocation destination = rate.getDestination();
        CanonicalLocation portOfDischarge = rate.getPortOfDischarge();
        if (destination != null && portOfDischarge != null
                && !destination.equals(portOfDischarge) && !routing.contains(portOfDischarge)) {
            routing.add(portOfDischarge);
        }
    }
}
