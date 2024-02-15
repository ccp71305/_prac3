package com.inttra.mercury.vas.networkservices.participant;

import com.google.common.base.Strings;
import com.google.common.cache.CacheLoader;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.vas.common.ServiceCache;
import com.inttra.mercury.vas.networkservices.NetworkClient;
import com.inttra.mercury.vas.networkservices.participant.model.NetworkParticipant;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.util.List;
import java.util.Optional;

/**
 * handles retrieving network participants (customers/carriers data) from network services
 */
@Singleton
@Slf4j
public class NetworkParticipantClient {
    private static final String PARTICIPANT_SERVICE_KEY = "participants";
    private static final GenericType<List<NetworkParticipant>> PARTICIPANT_LIST_TYPE = new GenericType<List<NetworkParticipant>>() {
    };
    private static final String SCAC_CODE = "scacCode";

    private final ServiceDefinition participantServiceDefinition;
    private final NetworkClient networkClient;
    private final ServiceCache<String, Optional<NetworkParticipant>> networkParticipantCache;

    @Inject
    public NetworkParticipantClient(@Named(PARTICIPANT_SERVICE_KEY) final ServiceDefinition participantServiceDefinition,
                                    final NetworkClient networkClient) {
        this.participantServiceDefinition = participantServiceDefinition;
        this.networkClient = networkClient;
        this.networkParticipantCache = new ServiceCache<>(createServiceByNetworkParticipantQuery());
    }

    /**
     * Get Network Participant By SCAC Code
     *
     * @param scacCode Case insensitive Carrier SCAC Code
     * @return NetworkParticipant if found, null if not found
     */
    public NetworkParticipant getByScacCode(String scacCode) {
        if (Strings.isNullOrEmpty(scacCode)) {
            return null;
        }
        Optional<NetworkParticipant> participant = networkParticipantCache.getValue(scacCode);
        return participant.orElse(null);
    }

    /**
     * Verify scac code is valid
     *
     * @param scacCode Carrier SCAC Code
     * @return boolean True - SCAC Code is value. False - SCAC Code is invalid
     */
    public boolean isScacCodeValid(String scacCode) {
        return getByScacCode(scacCode) != null;
    }

    /**
     * Cache Network Participant by Scac Code
     */
    private CacheLoader<String, Optional<NetworkParticipant>> createServiceByNetworkParticipantQuery() {
        return new CacheLoader<String, Optional<NetworkParticipant>>() {
            @Override
            public Optional<NetworkParticipant> load(final String scacCode) throws Exception {
                final MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>();
                params.add(SCAC_CODE, scacCode);
                final List<NetworkParticipant> networkParticipantList = networkClient.get(participantServiceDefinition.getUri(), params, PARTICIPANT_LIST_TYPE);
                if (networkParticipantList == null || networkParticipantList.isEmpty() || networkParticipantList.get(0) == null) {
                    return Optional.empty();
                }
                return Optional.of(networkParticipantList.get(0));
            }
        };
    }
}
