package com.inttra.mercury.visibility.common.networkservices.participant;

import com.google.inject.Inject;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.visibility.common.networkservices.participant.model.Alias;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

@Slf4j
public class ParticipantService {
    private static final String INTTRA_COMPANY_ID = "1000";
    private final ParticipantAliasService participantAliasService;
    private final NetworkParticipantService networkParticipantService;
    private final NetworkParticipant INTTRA;

    @Inject
    public ParticipantService(ParticipantAliasService participantAliasService,
                              NetworkParticipantService networkParticipantService) {
        this.participantAliasService = participantAliasService;
        this.networkParticipantService = networkParticipantService;
        INTTRA = getInttraCompany();
    }

    private NetworkParticipant getInttraCompany() {
        Optional<NetworkParticipant> optionalNetworkParticipant = networkParticipantService.getByInttraCompanyId(INTTRA_COMPANY_ID);
        if (optionalNetworkParticipant.isEmpty()) {
            throw new IllegalArgumentException("Cannot find INTTRA Company");
        }
        return optionalNetworkParticipant.get();
    }

    public NetworkParticipant resolveInttraOwnedAlias(String aliasValue) {
        return resolveAliasByOwnerId(INTTRA.getId(), aliasValue);
    }

    @WithLocalCache(cacheName = "RESOLVE_ALIAS_BY_COMPANY_CACHE", maximumSize = 1500, expireAfterWriteInMinutes = 30, enableMetrics = true)
    public NetworkParticipant resolveAliasByInttraCompanyId(String ownerInttraCompanyId, String aliasValue) {
        Optional<NetworkParticipant> owner = networkParticipantService.getByInttraCompanyId(ownerInttraCompanyId);
        return owner.map(networkParticipant -> resolveAliasByOwnerId(networkParticipant.getId(), aliasValue)).orElse(null);
    }

    @WithLocalCache(cacheName = "RESOLVE_ALIAS_BY_ID_CACHE", maximumSize = 1500, expireAfterWriteInMinutes = 30, enableMetrics = true)
    public NetworkParticipant resolveAliasByOwnerId(int ownerId, String aliasValue) {
        List<Alias> npAliases = participantAliasService.getByAliasName(aliasValue, ownerId);
        Alias resolvedAlias = npAliases
                .stream()
                .filter(npAlias -> npAlias.isActive() &&
                        (npAlias.isPrime() || npAlias.isDefaultCompany()))
                .findFirst()
                .orElse((npAliases.size() > 0) ? npAliases.get(0) : null);
        if (resolvedAlias != null) {
            return networkParticipantService.getById(resolvedAlias.getRefId()).orElse(null);
        }
        return null;
    }

}
