package com.inttra.mercury.rates.spot.clients;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.rates.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.rates.spot.clients.maersk.MaerskSpotRatesClient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Returns spot rates client for a given scac code
 */
@Singleton
@Slf4j
public class SpotRatesClientFactory {
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    private static class NetworkParticipantsWithSpotRates {
        private SpotRatesClient spotRatesClient;
        private NetworkParticipant networkParticipant;
    }

    private final Map<String, NetworkParticipantsWithSpotRates> scacToNetworkParticipantsWithSpotRatesMap = new ConcurrentHashMap<>();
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
                            NetworkParticipantsWithSpotRates networkParticipantsWithSpotRates = new NetworkParticipantsWithSpotRates(client, networkParticipant);
                            scacToNetworkParticipantsWithSpotRatesMap.put(scac, networkParticipantsWithSpotRates);
                        } else {
                            log.warn("Invalid scac code {} for client {}", scac, client.getClass().getName());
                        }
                    });
        } else {
            log.warn("No scac codes were given for SpotRatesClient {}", client.getClass().getName());
        }
    }

    public SpotRatesClient getSpotRatesClientFromScac(String scac) {
        NetworkParticipantsWithSpotRates networkParticipantsWithSpotRates = scacToNetworkParticipantsWithSpotRatesMap.get(scac.toUpperCase());
        return (networkParticipantsWithSpotRates == null) ? null : networkParticipantsWithSpotRates.getSpotRatesClient();
    }

    public Set<NetworkParticipant> getNetworkParticipantsWithSpotRates() {
        return scacToNetworkParticipantsWithSpotRatesMap.values()
                .stream()
                .map(NetworkParticipantsWithSpotRates::getNetworkParticipant)
                .collect(Collectors.toSet());
    }

    public NetworkParticipant getNetworkParticipantsWithSpotRatesByInttraCompanyId(Integer inttraCompanyId) {
        return scacToNetworkParticipantsWithSpotRatesMap
                .values()
                .parallelStream()
                .filter(networkParticipantsWithSpotRates -> networkParticipantsWithSpotRates.getNetworkParticipant().getInttraCompanyId().equals(inttraCompanyId))
                .map(NetworkParticipantsWithSpotRates::getNetworkParticipant)
                .findFirst()
                .orElse(null);
    }

    public NetworkParticipant getNetworkParticipantsWithSpotRatesByScac(String scac) {
        NetworkParticipantsWithSpotRates networkParticipantsWithSpotRates = scacToNetworkParticipantsWithSpotRatesMap.get(scac.toUpperCase());
        return (networkParticipantsWithSpotRates == null) ? null : networkParticipantsWithSpotRates.getNetworkParticipant();
    }
}
