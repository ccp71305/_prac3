package com.inttra.mercury.cargo.visibility.networkservices.participant;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.cargo.visibility.networkservices.NetworkServiceClient;
import com.inttra.mercury.cargo.visibility.networkservices.participant.model.ModuleType;
import com.inttra.mercury.cargo.visibility.networkservices.participant.model.SubModuleEntitlement;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class NetworkParticipantServiceImpl implements NetworkParticipantService {

    private static final String NETWORK_SERVICE_KEY = "network-participants";

    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;

    @Inject
    public NetworkParticipantServiceImpl(@Named(NETWORK_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                                         final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    @Override
    @WithLocalCache(cacheName = "PARTICIPANT_SUBMODULE_ENTITLEMENT_CACHE", maximumSize = 500, expireAfterWriteInMinutes = 360, enableMetrics = true)
    public List<SubModuleEntitlement> getCompanySubmoduleEntitlements(ModuleType moduleType, String companyId, boolean fromParent) {
        String URI = serviceDefinition.getUri() + "/" + moduleType.name() + "/submoduleentitlement?fromParent=true&inttraCompanyId=" + companyId;
        final MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>();
        final Optional<List<SubModuleEntitlement>> subModuleEntitlementsFromParent = client.get(URI, params, new GenericType<List<SubModuleEntitlement>>() {
        });

        URI = serviceDefinition.getUri() + "/" + moduleType.name() + "/submoduleentitlement?fromParent=false&inttraCompanyId=" + companyId;
        final Optional<List<SubModuleEntitlement>> subModuleEntitlements = client.get(URI, params, new GenericType<List<SubModuleEntitlement>>() {
        });

        // Merge both lists
        List<SubModuleEntitlement> mergedList = new java.util.ArrayList<>(subModuleEntitlementsFromParent.orElse(Collections.emptyList()));
        subModuleEntitlements.ifPresent(mergedList::addAll);

        return mergedList;
    }
}
