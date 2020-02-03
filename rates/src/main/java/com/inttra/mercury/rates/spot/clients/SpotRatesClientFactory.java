package com.inttra.mercury.rates.spot.clients;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.rates.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.rates.spot.clients.maersk.MaerskSpotRatesClient;
import lombok.extern.slf4j.Slf4j;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Returns spot rates client for a given scac code
 */
@Singleton
@Slf4j
public class SpotRatesClientFactory {
    private final Map<String, SpotRatesClient> spotRatesClientMap = new ConcurrentHashMap<>();
    private final Map<String, NetworkParticipant> networkParticipantsWithSpotRatesMap = new ConcurrentHashMap<>();
    private final NetworkParticipantClient networkParticipantClient;

    @Inject
    public SpotRatesClientFactory(NetworkParticipantClient networkParticipantClient,
                                  MaerskSpotRatesClient maerskSpotRatesClient) {
        this.networkParticipantClient = networkParticipantClient;
        addToMaps(maerskSpotRatesClient);
    }

    private void addToMaps(SpotRatesClient client) {
        if (client.getScacs() != null) {
            client.getScacs()
                    .stream()
                    .filter(Objects::nonNull)
                    .forEach(scac -> {
                        scac = scac.toUpperCase().trim();
                        NetworkParticipant networkParticipant = networkParticipantClient.getByScacCode(scac);
                        if (networkParticipant != null) {
                            spotRatesClientMap.put(scac, client);
                            networkParticipantsWithSpotRatesMap.put(scac, networkParticipant);
                        } else {
                            log.warn("Invalid scac code {} for client {}", scac, client.getClass().getName());
                        }
                    });
        } else {
            log.warn("No scac codes were given for SpotRatesClient {}", client.getClass().getName());
        }
    }

    public SpotRatesClient getSpotRatesClientFromScac(String scac) {
        return spotRatesClientMap.get(scac.toUpperCase());
    }

    public Collection<NetworkParticipant> getNetworkParticipantsWithSpotRates() {
        return networkParticipantsWithSpotRatesMap.values();
    }

    public NetworkParticipant getNetworkParticipantsWithSpotRatesByScac(String scac) {
        return networkParticipantsWithSpotRatesMap.get(scac.toUpperCase());
    }
}
