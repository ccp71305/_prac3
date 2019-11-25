package com.inttra.mercury.rates.spot.clients.maersk;

import com.inttra.mercury.rates.spot.model.Audit;
import com.inttra.mercury.rates.spot.model.canonical.Container;
import com.inttra.mercury.rates.spot.model.canonical.SpotRates;

import java.util.List;
import java.util.Map;

public interface ApiClient {

    SpotRates getSpotRates(String carrierScac,
                           Map<String, String> carrierConfig,
                           String departureDate,
                           List<Container> containers,
                           String originUnloc,
                           String destinationUnloc,
                           Audit audit);
}
