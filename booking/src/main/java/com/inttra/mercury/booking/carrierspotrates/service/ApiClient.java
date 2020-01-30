package com.inttra.mercury.booking.carrierspotrates.service;

import com.inttra.mercury.booking.carrierspotrates.model.canonical.Container;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRates;
import com.inttra.mercury.booking.config.SpotRateCarrierConfig;
import com.inttra.mercury.booking.dynamodb.Audit;

import java.util.List;

public interface ApiClient {

    SpotRates getSpotRates(String inttraCompanyId,
                           String carrierScac,
                           SpotRateCarrierConfig carrierConfig,
                           String departureDate,
                           List<Container> containers,
                           String originUnloc,
                           String destinationUnloc,
                           String preferredLanguage,
                           Audit audit);
}
