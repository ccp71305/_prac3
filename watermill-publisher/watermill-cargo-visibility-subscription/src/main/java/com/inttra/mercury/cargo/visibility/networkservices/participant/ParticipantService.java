package com.inttra.mercury.cargo.visibility.networkservices.participant;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.cargo.visibility.networkservices.participant.model.ModuleType;
import com.inttra.mercury.cargo.visibility.networkservices.participant.model.SubModuleEntitlement;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@Singleton
public class ParticipantService {

    public static final String CARGO_VISIBILITY = "CargoVisibility";
    private final NetworkParticipantService networkParticipantService;

    @Inject
    public ParticipantService(NetworkParticipantService networkParticipantService) {
        this.networkParticipantService = networkParticipantService;
    }

    @WithLocalCache(cacheName = "CARGO_VISIBILITY_CACHE", maximumSize = 500, expireAfterWriteInMinutes = 360, enableMetrics = true)
    public boolean hasCargoVisibility(String companyId) {
        if (companyId == null || companyId.isEmpty() || "0".equals(companyId)) {
            return false;
        }
        List<SubModuleEntitlement> subModuleEntitlements = networkParticipantService.getCompanySubmoduleEntitlements(ModuleType.ContainerEvent, companyId, true);
        if (subModuleEntitlements == null || subModuleEntitlements.isEmpty()) {
            return false;
        }
        return subModuleEntitlements.stream().anyMatch(subModuleEntitlement -> CARGO_VISIBILITY.equals(subModuleEntitlement.getSubModule()));
    }
}
