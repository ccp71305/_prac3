package com.inttra.mercury.visibility.common.networkservices.participant;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.participant.model.Alias;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.Collections;
import java.util.List;

@Slf4j
@Singleton
public class ParticipantAliasServiceImpl implements ParticipantAliasService {
    private static final String PARTICIPANT_ALIS_SERVICE_KEY = "participants-alias";
    private static final String ALIASES = "aliases";

    private final NetworkServiceClient client;
    private final String aliasNameUrl;
    private final String aliasUrl;

    @Inject
    public ParticipantAliasServiceImpl(@Named(PARTICIPANT_ALIS_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                                       final NetworkServiceClient client) {
        this.client = client;
        String url = serviceDefinition.getUri();
        if (url.contains(ALIASES)) {
            url = url.replaceAll(ALIASES, "").trim();
        }
        aliasUrl = url.replaceAll("/+$", "") + "/";
        aliasNameUrl = aliasUrl + ALIASES + "/";
    }

    @Override
    @WithLocalCache(cacheName = "PARTICIPANT_ALIAS_BY_ALIAS_CACHE", maximumSize = 150000, expireAfterWriteInMinutes = 360, enableMetrics = true)
    public List<Alias> getByAliasName(String aliasName, int aliasOwnerParticipantId) {
        log.info("CACHE: {} - aliasOwnerParticipantId: {}, aliasName: {}", "PARTICIPANT_ALIAS_BY_ALIAS_CACHE", aliasOwnerParticipantId, aliasName);
        final MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>(1);
        params.putSingle("participantId", aliasOwnerParticipantId);
        return client.get(aliasNameUrl + aliasName, params, new GenericType<List<Alias>>(){}).orElse(Collections.emptyList());
    }

    @Override
    @WithLocalCache(cacheName = "PARTICIPANT_ALIAS_BY_ID_CACHE", maximumSize = 150000, expireAfterWriteInMinutes = 360, enableMetrics = true)
    public Alias getByParticipantId(int participantId, int aliasOwnerParticipantId) {
        log.info("CACHE: {} - aliasOwnerParticipantId: {}, participantId: {}", "PARTICIPANT_ALIAS_BY_ID_CACHE", aliasOwnerParticipantId, participantId);
        MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>(1);
        params.add("ownerId", aliasOwnerParticipantId);
        String serviceUri = aliasUrl + participantId + "/" + ALIASES;
        return client.get(serviceUri, params, Alias.class).orElse(null);
    }
}
