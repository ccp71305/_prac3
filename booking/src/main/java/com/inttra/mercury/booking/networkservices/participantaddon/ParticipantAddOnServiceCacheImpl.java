package com.inttra.mercury.booking.networkservices.participantaddon;

import java.util.Collections;
import java.util.List;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.config.LocalCacheModule;
import com.inttra.mercury.booking.networkservices.ServiceCache;
import com.inttra.mercury.booking.networkservices.participantaddon.model.ParticipantAddOn;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class ParticipantAddOnServiceCacheImpl implements ParticipantAddOnService {

    private final ParticipantAddOnServiceImpl participantAddOnService;
    private final ServiceCache<ParticipantAddOnCacheKey, List<ParticipantAddOn>> companyIdToAddOnCache;

    @Inject
    public ParticipantAddOnServiceCacheImpl(
            ParticipantAddOnServiceImpl participantAddOnService,
            @Named(LocalCacheModule.PARTICIPANT_ADDON_CACHE) ServiceCache<ParticipantAddOnCacheKey, List<ParticipantAddOn>> companyIdToAddOnCache){

        this.participantAddOnService = participantAddOnService;
        this.companyIdToAddOnCache = companyIdToAddOnCache;
    }

    @Override
    public List<ParticipantAddOn> getParticipantAddOn(Integer inttraCompanyId, String addOnType) {
        ParticipantAddOnCacheKey key = ParticipantAddOnCacheKey.builder().inttraCompanyId(String.valueOf(inttraCompanyId)).addOnType(addOnType).build();
        log.debug("Cache - before calling the Participant Add-On API {}" , key);
        return companyIdToAddOnCache.getValue(key).orElse(Collections.emptyList());
    }
}
