package com.inttra.mercury.rates.spot.services;

import com.inttra.mercury.rates.spot.clients.maersk.MaerskSpotRatesClient;
import com.inttra.mercury.rates.spot.model.canonical.Container;
import com.inttra.mercury.rates.spot.model.canonical.SpotRates;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;

@Singleton
@Slf4j
public class SpotRatesService {
    private final MaerskSpotRatesClient maerskSpotRatesClient;

    @Inject
    public SpotRatesService(MaerskSpotRatesClient maerskSpotRatesClient) {
        this.maerskSpotRatesClient = maerskSpotRatesClient;
    }

    //TODO: remove hard coding
    public SpotRates getSpotRateOffersByScac(String carrierScac,
                                             String departureDate,
                                             List<Container> containers,
                                             String originUnloc,
                                             String destinationUnloc) {
        switch(carrierScac.toUpperCase()) {
            case "MAEU":
            case "SAFM":
                return this.maerskSpotRatesClient.getSpotRates(carrierScac, departureDate, containers, originUnloc, destinationUnloc);
            default:
                return null;
        }
    }

}
