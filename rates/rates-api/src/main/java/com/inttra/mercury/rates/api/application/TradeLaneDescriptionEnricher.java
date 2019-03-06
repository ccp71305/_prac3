package com.inttra.mercury.rates.api.application;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.application.aliasing.TradeLaneToDescriptionLookup;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.infrastructure.CarrierBindings;

import java.util.Optional;

@Singleton
class TradeLaneDescriptionEnricher {
    private static final String EVERGREEN_SCAC = "EGLV";
    private static final String MAERSK_SCAC = "MAEU";
    private static final String SAFMARINE_SCAC = "SAFM";

    private final TradeLaneToDescriptionLookup maerskLookup;
    private final TradeLaneToDescriptionLookup evergreenLookup;

    @Inject
    public TradeLaneDescriptionEnricher(@CarrierBindings.MaerskSpecific TradeLaneToDescriptionLookup maerskLookup,
                                        @CarrierBindings.EvergreenSpecific TradeLaneToDescriptionLookup evergreenLookup) {
        this.maerskLookup = maerskLookup;
        this.evergreenLookup = evergreenLookup;
    }

    public void enrichWithTradeLaneDesription(CanonicalRate rate) {
        String scac = rate.getCarrier().getScac();
        Optional<String> tradeLaneDescription;

        if (SAFMARINE_SCAC.equals(scac) || MAERSK_SCAC.equals(scac)) {
            tradeLaneDescription = maerskLookup.lookupTradeLaneDescription(rate.getTradeLane());
        } else if (EVERGREEN_SCAC.equals(scac)) {
            tradeLaneDescription = evergreenLookup.lookupTradeLaneDescription(rate.getTradeLane());
        } else {
            tradeLaneDescription = Optional.empty();
        }

        rate.setTradeLaneDescription(tradeLaneDescription.orElse(rate.getTradeLane()));
    }

    public void enrichWithTradeLaneDesription(CanonicalAddon addon) {
        Optional<String> tradeLaneDescription = evergreenLookup.lookupTradeLaneDescription(addon.getTradeLane());

        addon.setTradeLaneDescription(tradeLaneDescription.orElse(addon.getTradeLane()));
    }
}
