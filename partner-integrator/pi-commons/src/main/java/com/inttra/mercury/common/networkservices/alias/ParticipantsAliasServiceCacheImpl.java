package com.inttra.mercury.common.networkservices.alias;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.common.networkservices.LocalCacheModule;
import com.inttra.mercury.common.networkservices.ServiceCache;
import com.inttra.mercury.common.networkservices.alias.model.Alias;

import java.util.Optional;

@Singleton
public class ParticipantsAliasServiceCacheImpl implements ParticipantsAliasService {

    private ServiceCache<ParticipantAliasCacheKey, Alias> serviceCache;

    @Inject
    public ParticipantsAliasServiceCacheImpl(
        @Named(LocalCacheModule.ALIAS_CACHE) ServiceCache<ParticipantAliasCacheKey, Alias> serviceCache) {
        this.serviceCache = serviceCache;
    }


    @Override
    public Optional<Alias> getByAliasName(String aliasName, int ownerId) {
        ParticipantAliasCacheKey key = ParticipantAliasCacheKey.builder().aliasName(aliasName).ownerId(ownerId).build();
        return serviceCache.getValue(key);
    }

    @Override
    public Optional<Alias> getByParticipantId(int participantId, int ownerId) {
        ParticipantAliasCacheKey key = ParticipantAliasCacheKey.builder().participantId(participantId).ownerId(ownerId).build();
        return serviceCache.getValue(key);
    }
}
