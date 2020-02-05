package com.inttra.mercury.rates.spot.clients;

import com.inttra.mercury.rates.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.rates.spot.model.Audit;
import com.inttra.mercury.rates.spot.model.canonical.Container;
import com.inttra.mercury.rates.spot.model.canonical.SpotRates;

import java.util.Set;

public interface SpotRatesClient {
    Set<String> getScacs();

    SpotRates getSpotRates(NetworkParticipant networkParticipant,
                           Audit audit,
                           String departureDate,
                           Set<Container> containers,
                           String originUnloc,
                           String destinationUnloc,
                           String preferredLanguage);
}
