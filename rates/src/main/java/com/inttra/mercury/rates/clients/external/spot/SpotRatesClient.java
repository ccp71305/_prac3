package com.inttra.mercury.rates.clients.external.spot;

import com.inttra.mercury.rates.model.spot.canonical.SpotRates;
import com.inttra.mercury.rates.model.spot.canonical.Container;
import com.inttra.mercury.rates.dynamodb.Audit;

import java.util.List;

public interface SpotRatesClient {
    SpotRates getSpotRates(String inttraCompanyId,
                           String carrierScac,
                           String departureDate,
                           List<Container> containers,
                           String originUnloc,
                           String destinationUnloc,
                           Audit audit);
}
