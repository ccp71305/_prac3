package com.inttra.mercury.booking.networkservices.alias;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.config.LocalCacheModule;
import com.inttra.mercury.booking.networkservices.ServiceCache;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;

import java.util.List;
import java.util.Optional;

@Singleton
public class ParticipantsAliasServiceCacheImpl implements ParticipantsAliasService {

    private ServiceCache<ParticipantAliasCacheKey, Alias> serviceCache;
    private ServiceCache<ParticipantAliasCacheKey, List<Alias>> multipleServiceCache;

    @Inject
    public ParticipantsAliasServiceCacheImpl(
        @Named(LocalCacheModule.ALIAS_CACHE) ServiceCache<ParticipantAliasCacheKey, Alias> serviceCache,
        @Named(LocalCacheModule.MULTIPLE_ALIAS_CACHE) ServiceCache<ParticipantAliasCacheKey, List<Alias>> multipleServiceCache) {
        this.serviceCache = serviceCache;
        this.multipleServiceCache = multipleServiceCache;
    }


    @Override
    public Optional<List<Alias>> getByAliasName(String aliasName, int ownerId) {
        ParticipantAliasCacheKey key = ParticipantAliasCacheKey.builder().aliasName(aliasName).ownerId(ownerId).build();
        return multipleServiceCache.getValue(key);
    }

    @Override
    public Optional<Alias> getByParticipantId(int participantId, int ownerId) {
        ParticipantAliasCacheKey key = ParticipantAliasCacheKey.builder().participantId(participantId).ownerId(ownerId).build();
        return serviceCache.getValue(key);
    }
}
