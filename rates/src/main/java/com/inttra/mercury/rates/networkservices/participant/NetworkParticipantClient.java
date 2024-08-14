package com.inttra.mercury.rates.networkservices.participant;

import com.google.common.cache.CacheLoader;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rates.common.ServiceCache;
import com.inttra.mercury.rates.common.SharedUtil;
import com.inttra.mercury.rates.networkservices.NetworkClient;
import com.inttra.mercury.rates.networkservices.participant.model.NetworkParticipant;
import io.searchbox.strings.StringUtils;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.ParametersAreNonnullByDefault;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * handles retrieving network participants (customers/carriers data) from network services
 */
@Singleton
@Slf4j
public class NetworkParticipantClient {
    private static final String PARTICIPANT_SERVICE_KEY = "participants";
    private static final GenericType<List<NetworkParticipant>> PARTICIPANT_LIST_TYPE = new GenericType<List<NetworkParticipant>>() {};
    private static final GenericType<NetworkParticipant> PARTICIPANT_TYPE = new GenericType<NetworkParticipant>() {};

    private final ServiceDefinition participantServiceDefinition;
    private final NetworkClient networkClient;
    private final ServiceCache<Map<String, String>, List<NetworkParticipant>> networkParticipantCache;

    @Inject
    public NetworkParticipantClient(@Named(PARTICIPANT_SERVICE_KEY) final ServiceDefinition participantServiceDefinition,
                                    final NetworkClient networkClient) {
        this.participantServiceDefinition = participantServiceDefinition;
        this.networkClient = networkClient;
        this.networkParticipantCache = new ServiceCache<>(createServiceByNetworkParticipantQuery());
    }

    /**
     * Get set of carrier scac codes
     * @return Set<String>
     */
    public Set<String> getAllScacCodes() {
        Set<NetworkParticipant> participants = new HashSet<>();
        participants.addAll(networkParticipantCache.getValue(NetworkParticipantQuery.carrierVO()));
        participants.addAll(networkParticipantCache.getValue(NetworkParticipantQuery.carrierNVO()));
        return participants.stream()
                .map(NetworkParticipant::getScacCode)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    /**
     * Get Network Participant By SCAC Code
     * @param scacCode Case insensitive Carrier SCAC Code
     * @return NetworkParticipant if found, null if not found
     */
    public NetworkParticipant getByScacCode(String scacCode) {
        if (StringUtils.isBlank(scacCode)) {
            return null;
        }
        List<NetworkParticipant> participants = networkParticipantCache.getValue(NetworkParticipantQuery.scacCode(scacCode.toUpperCase()));
        return (participants == null || participants.isEmpty() || participants.get(0) == null) ? null : participants.get(0);
    }

    /**
     * Verify scac code is valid
     * @param scacCode Carrier SCAC Code
     * @return boolean True - SCAC Code is value. False - SCAC Code is invalid
     */
    public boolean isScacCodeValid(String scacCode) {
        return getByScacCode(scacCode) != null;
    }

    /**
     * Get Network Participant by INTTRA Company Id
     * @param inttraCompanyId Integer value representing INTTRA Company Id
     * @return NetworkParticipant
     */
    public NetworkParticipant getByInttraCompanyId(Integer inttraCompanyId) {
        if (inttraCompanyId == null) {
            return null;
        }
        List<NetworkParticipant> participants = networkParticipantCache.getValue(NetworkParticipantQuery.inttraCompanyId(inttraCompanyId.toString()));
        return (participants == null || participants.isEmpty() || participants.get(0) == null) ? null : participants.get(0);
    }

    /**
     * Get Network Participant by Id
     * @param networkParticipantId Integer value representing Network Participant id
     * @return NetworkParticipant
     */
    public NetworkParticipant getById(Integer networkParticipantId) {
        if (networkParticipantId == null) {
            return null;
        }
        List<NetworkParticipant> participants = networkParticipantCache.getValue(NetworkParticipantQuery.networkParticipantId(networkParticipantId));
        return (participants == null || participants.isEmpty() || participants.get(0) == null) ? null : participants.get(0);
    }

    /**
     * Cache List of NetworkParticipants by Function Code
     */
    private CacheLoader<Map<String, String>, List<NetworkParticipant>> createServiceByNetworkParticipantQuery() {
        return new CacheLoader<Map<String, String>, List<NetworkParticipant>>() {
            @Override
            @ParametersAreNonnullByDefault
            public List<NetworkParticipant> load(final Map<String, String> query) throws Exception {
                List<NetworkParticipant> participants = null;
                if (query.containsKey(NetworkParticipantQuery.NETWORK_PARTICIPANT_ID)) {
                    String url = SharedUtil.joinWithSlash(
                            participantServiceDefinition.getUri(),
                            query.get(NetworkParticipantQuery.NETWORK_PARTICIPANT_ID));
                    participants = Arrays.asList(networkClient.get(
                            url,
                            null,
                            PARTICIPANT_TYPE));
                } else {
                    final MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>(query);
                    participants = networkClient.get(
                            participantServiceDefinition.getUri(),
                            params,
                            PARTICIPANT_LIST_TYPE);
                }
                if (participants == null || participants.isEmpty()) {
                    log.warn("Could not find any carriers for given Network Participant Query {}", query);
                    return Collections.emptyList();
                }
                return participants;
            }
        };
    }
}
