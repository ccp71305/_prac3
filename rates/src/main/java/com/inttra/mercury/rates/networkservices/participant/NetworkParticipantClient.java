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
import lombok.extern.slf4j.Slf4j;

import javax.annotation.ParametersAreNonnullByDefault;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.List;
import java.util.Set;

/**
 * handles retrieving network participants (customers/carriers data) from network services
 */
@Singleton
@Slf4j
public class NetworkParticipantClient {
    private static final String PARTICIPANT_SERVICE_KEY = "participants";
    private static final GenericType<List<NetworkParticipant>> PARTICIPANT_LIST_TYPE = new GenericType<List<NetworkParticipant>>() {};
    private static final String INTTRA_COMPANY_ID = "inttraCompanyId";
    private static final String SCAC_CODE = "scacCode";

    private final ServiceDefinition participantServiceDefinition;
    private final NetworkClient networkClient;
    private final ServiceCache<String, NetworkParticipant> cacheByInttraCompanyId;
    private final ServiceCache<String, NetworkParticipant> cacheById;
    private final ServiceCache<String, NetworkParticipant> cacheByScac;

    @Inject
    public NetworkParticipantClient(@Named(PARTICIPANT_SERVICE_KEY) final ServiceDefinition participantServiceDefinition,
                                    final NetworkClient networkClient) {
        this.participantServiceDefinition = participantServiceDefinition;
        this.networkClient = networkClient;
        this.cacheByInttraCompanyId = new ServiceCache<>(createCacheByInttraCompanyId());
        this.cacheById = new ServiceCache<>(createCacheById());
        this.cacheByScac = new ServiceCache<>(createCacheByScac());
    }

    /**
     * Find NetworkParticipant object for the given inttraCompanyId
     * @param inttraCompanyId Company identifier
     * @return NetworkParticipant Object with matching inttraCompanyId
     */
    public NetworkParticipant getParticipantByInttraCompanyId(Integer inttraCompanyId) {
        return cacheByInttraCompanyId.getValue(inttraCompanyId.toString());
    }

    /**
     * Find NetworkParticipant object for the given Network Participant Id
     * @param networkParticipantId Network Participant Id
     * @return NetworkParticipant Object with matching Network Participant Id
     */
    public NetworkParticipant getParticipantById(Integer networkParticipantId) {
        return cacheById.getValue(networkParticipantId.toString());
    }

    /**
     * Find NetworkParticipant object for the given Scac Code
     * @param scacCode Carrier SCAC Code
     * @return NetworkParticipant Object with matching Network Participant Id
     */
    public NetworkParticipant getParticipantByScacCode(String scacCode) {
        return cacheByScac.getValue(scacCode);
    }

    /**
     * Get list of all carrier scac codes
     * @return List<String>
     */
    public Set<String> getAllScacCodes() {
        return cacheByScac.getKeySet();
    }

    /**
     * Verify scac code is valid
     * @param scacCode Carrier SCAC Code
     * @return boolean True - SCAC Code is value. False - SCAC Code is invalid
     */
    public boolean isScacCodeValid(String scacCode) {
        NetworkParticipant networkParticipant = cacheByScac.getValue(scacCode);
        if (networkParticipant == null) {
            return false;
        }
        return true;
    }

    /**
     * Cache NetworkParticipant by INTTRA Company Id
     */
    private CacheLoader<String, NetworkParticipant> createCacheByInttraCompanyId() {
        return new CacheLoader<String, NetworkParticipant>() {
            @Override
            @ParametersAreNonnullByDefault
            public NetworkParticipant load(final String inttraCompanyId) throws Exception {
                final MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>();
                params.add(INTTRA_COMPANY_ID, inttraCompanyId);
                final List<NetworkParticipant> participantList = networkClient.get(
                        participantServiceDefinition.getUri(), params, PARTICIPANT_LIST_TYPE);
                if (participantList == null || participantList.isEmpty() || participantList.get(0) == null) {
                    return null;
                }
                return participantList.get(0);
            }
        };
    }

    /**
     * Cache NetworkParticipant by Network Participant Id
     */
    private CacheLoader<String, NetworkParticipant> createCacheById() {
        return new CacheLoader<String, NetworkParticipant>() {
            @Override
            public NetworkParticipant load(final String id) throws Exception {
                String url =  SharedUtil.joinWithSlash(participantServiceDefinition.getUri(), id);
                final List<NetworkParticipant> participantList = networkClient.get(
                        url, null, PARTICIPANT_LIST_TYPE);
                if (participantList == null || participantList.isEmpty() || participantList.get(0) == null) {
                    return null;
                }
                return participantList.get(0);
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
