package com.inttra.mercury.booking.carrierspotrates.service;

import com.inttra.mercury.booking.carrierspotrates.model.canonical.Container;
import com.inttra.mercury.booking.carrierspotrates.model.canonical.SpotRates;
import com.inttra.mercury.booking.dynamodb.Audit;

import java.util.List;
import java.util.Map;

public interface ApiClient {

    SpotRates getSpotRates(String inttraCompanyId,
                           String carrierScac,
                           String departureDate,
                           List<Container> containers,
                           String originUnloc,
                           String destinationUnloc,
                           Audit audit,
                           Map<String, String> carrierConfig);
}
