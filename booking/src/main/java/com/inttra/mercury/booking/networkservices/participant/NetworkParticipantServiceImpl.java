package com.inttra.mercury.booking.networkservices.participant;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.networkservices.ServiceCache;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;

import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
@Singleton
public class NetworkParticipantServiceImpl implements NetworkParticipantService {

    private static final String NETWORK_SERVICE_KEY = "network-participants";
    private static final String PARTICIPANT_CACHE = "PARTICIPANT_CACHE";
    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    private final ServiceCache<String, NetworkParticipant> companyIdToParticipantCache;

    @Inject
    public NetworkParticipantServiceImpl(@Named(NETWORK_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                                         final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;

        final NetworkParticipantServiceImpl networkParticipantService = this;
        this.companyIdToParticipantCache = new ServiceCache<>(CacheBuilder.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES) // Force to expire after 5 min creation
            .build(new CacheLoader<String, Optional<NetworkParticipant>>() {
                @Override
                public Optional<NetworkParticipant> load(final String inttraCompanyId) throws Exception {
                    NetworkParticipantQuery query = NetworkParticipantQuery.builder()
                            .inttraCompanyId(inttraCompanyId)
                            .build();
                    log.info("Loading {} with key {}", PARTICIPANT_CACHE, inttraCompanyId);
                    final List<NetworkParticipant> networkParticipants = networkParticipantService.getNetworkParticipants(query);
                    return networkParticipantService.getSingleResult(networkParticipants);
                }
            }), PARTICIPANT_CACHE);
    }

    @Override
    @ExternalCall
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
    @ExternalCall
    public Optional<NetworkParticipant> getByNetworkParticipantId(int networkParticipantId) {
        try {
            final Optional<NetworkParticipant> networkParticipant = client.get(serviceDefinition.getUri()
                    + "/" + networkParticipantId, null, NetworkParticipant.class);
            return  networkParticipant;
        } catch (NotFoundException e) {
            log.warn(e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    @ExternalCall
    public Optional<NetworkParticipant> getByScacCode(String scacCode) {
        final NetworkParticipantQuery query = NetworkParticipantQuery.builder()
                .scacCode(scacCode)
                .build();
        final List<NetworkParticipant> networkParticipants = this.getNetworkParticipants(query);

        return getSingleResult(networkParticipants);
    }

    @Override
    @ExternalCall
    public Optional<NetworkParticipant> getByInttraCompanyId(String inttraCompanyId) {
        if (inttraCompanyId == null || inttraCompanyId.length() == 0 || !StringUtils.isNumeric(inttraCompanyId))  {
            return Optional.empty();
        }
        
        // if absent then trigger cache loader to load from network service
        return companyIdToParticipantCache.getValue(inttraCompanyId);
    }

    @Override
    @ExternalCall
    public List<NetworkParticipant> getParticipantsByParentId(Integer networkParticipantId) {
        final NetworkParticipantQuery query = NetworkParticipantQuery.builder()
            .globalParentId(String.valueOf(networkParticipantId))
            .build();
        return getNetworkParticipants(query);
    }

    /**
     * Given an INTTRA ID, return the organization and all children, if any.
     */
    public List<NetworkParticipant> getOrganizations(String inttraId) {
        return getByInttraCompanyId(inttraId)
                .map(org -> {
                    final List<NetworkParticipant> orgs = new ArrayList<NetworkParticipant>() {{
                        add(org);
                        addAll(getParticipantsByParentId(org.getId()));
                    }};
                    return orgs;
                })
                .orElse(Collections.emptyList());
    }

    public Optional<NetworkParticipant> getSingleResult(List<NetworkParticipant> networkParticipants) {
        if (networkParticipants == null || networkParticipants.size() == 0) {
            return Optional.empty();
        } else if (networkParticipants.size() == 1) {
            return Optional.ofNullable(networkParticipants.get(0));
        } else {
            throw new IllegalStateException("Found multiple NetworkParticipant objects");
        }
    }

    @ExternalCall
    public Optional<Alias> findAlias(Integer participantId, Integer ownerId) {

        final MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>();
        params.add("ownerId", ownerId);
        // This is a temp hack untill uri issue is fixed.
        String serviceUri = serviceDefinition.getUri().replace("reference/participants", "");
        serviceUri = serviceUri + "participants/" + String.valueOf(participantId) + "/aliases";
        final Optional<Alias> alias = client.get(serviceUri, params, Alias.class);
        return alias;
    }

}
