package com.inttra.mercury.rates.networkservices.participant;

import com.google.common.base.Strings;
import com.google.common.cache.CacheLoader;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rates.common.ServiceCache;
import com.inttra.mercury.rates.networkservices.NetworkClient;
import com.inttra.mercury.rates.networkservices.participant.model.NetworkParticipant;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.ParametersAreNonnullByDefault;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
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
    private static final String NETWORK_FUNCTION_CODE = "networkFunctionCode";
    private static final String CARRIER_VO = "Carrier_VO";
    private static final String CARRIER_NVO = "Carrier_NVO";
    private static final String SCAC_CODE = "scacCode";

    private final ServiceDefinition participantServiceDefinition;
    private final NetworkClient networkClient;
    private final ServiceCache<String, List<NetworkParticipant>> cacheByFunctionCode;
    private final ServiceCache<String, NetworkParticipant> cacheByScac;

    @Inject
    public NetworkParticipantClient(@Named(PARTICIPANT_SERVICE_KEY) final ServiceDefinition participantServiceDefinition,
                                    final NetworkClient networkClient) {
        this.participantServiceDefinition = participantServiceDefinition;
        this.networkClient = networkClient;
        this.cacheByFunctionCode = new ServiceCache<>(createServiceByFunctionCode());
        this.cacheByScac = new ServiceCache<>(createCacheByScac());
    }

    /**
     * Get set of carrier scac codes
     * @return Set<String>
     */
    public Set<String> getAllScacCodes() {
        Set<NetworkParticipant> participants = new HashSet<>();
        participants.addAll(cacheByFunctionCode.getValue(CARRIER_VO));
        participants.addAll(cacheByFunctionCode.getValue(CARRIER_NVO));
        return participants.stream().map(NetworkParticipant::getScacCode).collect(Collectors.toSet());
    }

    /**
     * Verify scac code is valid
     * @param scacCode Carrier SCAC Code
     * @return boolean True - SCAC Code is value. False - SCAC Code is invalid
     */
    public boolean isScacCodeValid(String scacCode) {
        NetworkParticipant networkParticipant = cacheByScac.getValue(scacCode);
        return networkParticipant != null;
    }

    /**
     * Cache List of NetworkParticipants by Function Code
     */
    private CacheLoader<String, List<NetworkParticipant>> createServiceByFunctionCode() {
        return new CacheLoader<String, List<NetworkParticipant>>() {
            @Override
            @ParametersAreNonnullByDefault
            public List<NetworkParticipant> load(final String functionCode) throws Exception {
                final MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>();
                params.add(NETWORK_FUNCTION_CODE, functionCode);
                List<NetworkParticipant> participants = networkClient.get(
                        participantServiceDefinition.getUri(),
                        params,
                        PARTICIPANT_LIST_TYPE);
                if (participants == null || participants.isEmpty()) {
                    log.warn("Could not find any carriers for given Network Function Code {}", functionCode);
                    return Collections.emptyList();
                }
                participants.removeIf(participant -> Strings.isNullOrEmpty(participant.getScacCode()));
                return participants;
            }
        };
    }

    /**
     * Cache NetworkParticipant by SCAC Code
     */
    private CacheLoader<String, NetworkParticipant> createCacheByScac() {
        return new CacheLoader<String, NetworkParticipant>() {
            @Override
            public NetworkParticipant load(final String scacCode) throws Exception {
                final MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>();
                params.add(SCAC_CODE, scacCode);
                final List<NetworkParticipant> participantList = networkClient.get(
                        participantServiceDefinition.getUri(), params, PARTICIPANT_LIST_TYPE);
                if (participantList == null || participantList.isEmpty() || participantList.get(0) == null) {
                    return null;
                }
                return participantList.get(0);
            }
        };
    }
}
