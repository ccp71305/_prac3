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
        Optional<NetworkParticipant> optionalNetworkParticipant = getByInntraCompanyId(INTTRA_COMPANY_ID);
        return optionalNetworkParticipant.orElseThrow(() -> new IllegalArgumentException("Cannot find INTTRA Company"));
    }

    public Optional<NetworkParticipant> getByInntraCompanyId(String inttraCompanyId) {
        return networkParticipantService.getByInttraCompanyId(inttraCompanyId);
    }

    public Optional<NetworkParticipant> getByScacCode(String scacCode) {
        return networkParticipantService.getByScacCode(scacCode);
    }

    public Optional<NetworkParticipant> getByGlobalId(String globalId) {
        return networkParticipantService.getByGlobalId(globalId);
    }

    public Optional<NetworkParticipant> getById(int id) {
        return networkParticipantService.getById(id);
    }

    public Optional<NetworkParticipant> resolveInttraOwnedAlias(String aliasValue) {
        return resolveAliasByOwnerId(INTTRA.getId(), aliasValue);
    }

    @WithLocalCache(cacheName = "RESOLVE_ALIAS_BY_COMPANY_CACHE", maximumSize = 1500, expireAfterWriteInMinutes = 30, enableMetrics = true)
    public Optional<NetworkParticipant> resolveAliasByInttraCompanyId(String ownerInttraCompanyId, String aliasValue) {
        Optional<NetworkParticipant> owner = getByInntraCompanyId(ownerInttraCompanyId);
        return owner.flatMap(networkParticipant -> resolveAliasByOwnerId(networkParticipant.getId(), aliasValue));
    }

    @WithLocalCache(cacheName = "RESOLVE_ALIAS_BY_ID_CACHE", maximumSize = 1500, expireAfterWriteInMinutes = 30, enableMetrics = true)
    public Optional<NetworkParticipant> resolveAliasByOwnerId(int ownerId, String aliasValue) {
        List<Alias> npAliases = participantAliasService.getByAliasName(aliasValue, ownerId);
        Optional<Alias> optionalAlias = npAliases
                .stream()
                .filter(npAlias -> npAlias.isActive() && (npAlias.isPrime() || npAlias.isDefaultCompany()))
                .findFirst();
        if (optionalAlias.isEmpty()) {
            optionalAlias = npAliases
                    .stream()
                    .filter(Alias::isActive)
                    .findFirst();
        }
        return optionalAlias.flatMap(alias -> getById(alias.getRefId()));
    }

}
