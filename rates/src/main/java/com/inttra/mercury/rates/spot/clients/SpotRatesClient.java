package com.inttra.mercury.rates.spot.clients;

import com.inttra.mercury.rates.spot.model.canonical.Container;
import com.inttra.mercury.rates.spot.model.canonical.SpotRates;

import java.util.List;

public interface SpotRatesClient {

    SpotRates getSpotRates(String carrierScac,
                           String departureDate,
                           List<Container> containers,
                           String originUnloc,
                           String destinationUnloc);
}
