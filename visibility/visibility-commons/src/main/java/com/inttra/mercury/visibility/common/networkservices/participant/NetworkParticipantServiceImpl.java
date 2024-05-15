package com.inttra.mercury.visibility.common.networkservices.participant;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.participant.model.ModuleType;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.participant.model.SubModuleEntitlement;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class NetworkParticipantServiceImpl implements NetworkParticipantService {

    private static final String NETWORK_SERVICE_KEY = "network-participants";

    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    private final String serviceUrl;

    @Inject
    public NetworkParticipantServiceImpl(@Named(NETWORK_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                                         final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
        this.serviceUrl = (serviceDefinition.getUri().trim().endsWith("/"))
                ? serviceDefinition.getUri().trim()
                :  serviceDefinition.getUri().trim() + "/";
    }

    @Override
    public List<NetworkParticipant> getNetworkParticipants(NetworkParticipantQuery query) {
        final MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>(query.toMap());

        final Optional<List<NetworkParticipant>> participants = client.get(
                serviceDefinition.getUri(),
                params,
                new GenericType<List<NetworkParticipant>>() {
                });
        return participants.orElse(Collections.emptyList());
    }

    @Override
    @WithLocalCache(cacheName = "PARTICIPANT_BY_INTTRA_COMPANY_ID_CACHE", maximumSize = 150000, expireAfterWriteInMinutes = 360, enableMetrics = true)
    public Optional<NetworkParticipant> getByInttraCompanyId(String inttraCompanyId) {
        NetworkParticipantQuery query = NetworkParticipantQuery.builder()
                .inttraCompanyId(inttraCompanyId)
                .build();
        final List<NetworkParticipant> networkParticipants = getNetworkParticipants(query);
        return getSingleResult(networkParticipants);
    }

    @Override
    @WithLocalCache(cacheName = "PARTICIPANT_BY_SCAC_CACHE", maximumSize = 500, expireAfterWriteInMinutes = 360, enableMetrics = true)
    public Optional<NetworkParticipant> getByScacCode(String scacCode) {
        NetworkParticipantQuery query = NetworkParticipantQuery.builder()
                .scacCode(scacCode)
                .build();
        final List<NetworkParticipant> networkParticipants = getNetworkParticipants(query);
        return getSingleResult(networkParticipants);
    }

    @Override
    @WithLocalCache(cacheName = "PARTICIPANT_SUBMODULE_ENTITLEMENT_CACHE", maximumSize = 500, expireAfterWriteInMinutes = 360, enableMetrics = true)
    public List<SubModuleEntitlement> getCompanySubmoduleEntitlements(ModuleType moduleType, int companyId, boolean fromParent) {
        String URI = serviceDefinition.getUri() +"/"+moduleType.name()+"/submoduleentitlement?fromParent="+fromParent+"&inttraCompanyId="+companyId;
        final MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>();

        final Optional<List<SubModuleEntitlement>> subModuleEntitlements = client.get(URI, params,  new GenericType<List<SubModuleEntitlement>>() { });
        return subModuleEntitlements.orElse(Collections.emptyList());
    }

    private Optional<NetworkParticipant> getSingleResult(List<NetworkParticipant> networkParticipants) {
        if (networkParticipants == null || networkParticipants.size() == 0) {
            return Optional.empty();
        } else if (networkParticipants.size() == 1) {
            return Optional.ofNullable(networkParticipants.get(0));
        } else {
            throw new IllegalStateException("Found multiple NetworkParticipant objects");
        }
    }

    @Override
    @WithLocalCache(cacheName = "PARTICIPANT_BY_GLOBAL_ID", maximumSize = 500, expireAfterWriteInMinutes = 360, enableMetrics = true)
    public Optional<NetworkParticipant> getByGlobalId(String globalId) {
        NetworkParticipantQuery query = NetworkParticipantQuery.builder()
                .globalId(globalId)
                .build();
        final List<NetworkParticipant> networkParticipants = getNetworkParticipants(query);
        return getSingleResult(networkParticipants);
    }

    @Override
    @WithLocalCache(cacheName = "PARTICIPANT_BY_ID_CACHE", maximumSize = 150000, expireAfterWriteInMinutes = 360, enableMetrics = true)
    public Optional<NetworkParticipant> getById(int id) {
        String url = serviceUrl + id;
        return client.get(url,null, NetworkParticipant.class);
    }
}
