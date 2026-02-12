package com.inttra.mercury.visibility.common.networkservices.participant;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.visibility.common.networkservices.participant.model.Alias;
import com.inttra.mercury.visibility.common.networkservices.participant.model.ModuleType;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.participant.model.SubModuleEntitlement;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.WebApplicationException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class ParticipantService {

    public static final String CARGO_VISIBILITY = "CargoVisibility";
    public static final String PREMIUM_VISIBILITY = "PremiumVisibility";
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
        Optional<NetworkParticipant> optionalNetworkParticipant = getByInttraCompanyId(INTTRA_COMPANY_ID);
        return optionalNetworkParticipant.orElseThrow(() -> new IllegalArgumentException("Cannot find INTTRA Company"));
    }

    public Optional<NetworkParticipant> getByInttraCompanyId(String inttraCompanyId) {
        try {
            // check for integer value
            Integer.parseInt(inttraCompanyId);
            return networkParticipantService.getByInttraCompanyId(inttraCompanyId);
        } catch (NumberFormatException nfe) {
            return Optional.empty();
        } catch (WebApplicationException wae) {
            log.warn("Network Participant API Error: {}", wae.getMessage(), wae);
            return Optional.empty();
        }
    }

    public Optional<NetworkParticipant> getByScacCode(String scacCode) {
        try {
            return networkParticipantService.getByScacCode(scacCode);
        } catch (WebApplicationException wae) {
            log.warn("Network Participant API Error: {}", wae.getMessage(), wae);
            return Optional.empty();
        }
    }

    public Optional<NetworkParticipant> getByGlobalId(String globalId) {
        try {
            return networkParticipantService.getByGlobalId(globalId);
        } catch (WebApplicationException wae) {
            log.warn("Network Participant API Error: {}", wae.getMessage(), wae);
            return Optional.empty();
        }
    }

    public Optional<NetworkParticipant> getById(int id) {
        try {
            return networkParticipantService.getById(id);
        } catch (WebApplicationException wae) {
            log.warn("Network Participant API Error: {}", wae.getMessage(), wae);
            return Optional.empty();
        }
    }

    public Optional<NetworkParticipant> resolveInttraOwnedAlias(String aliasValue) {
        return resolveAliasByOwnerId(INTTRA.getId(), aliasValue);
    }

    public Alias getAliasForParticipant(int ownerId, int participantId) {
        try {
            return participantAliasService.getByParticipantId(participantId, ownerId);
        } catch (WebApplicationException wae) {
            log.warn("Network Participant API Error: {}", wae.getMessage(), wae);
            return null;
        }
    }

    public Optional<NetworkParticipant> resolveAliasByInttraCompanyId(String ownerInttraCompanyId, String aliasValue) {
        Optional<NetworkParticipant> owner = getByInttraCompanyId(ownerInttraCompanyId);
        return owner.flatMap(networkParticipant -> resolveAliasByOwnerId(networkParticipant.getId(), aliasValue));
    }

    @WithLocalCache(cacheName = "RESOLVE_COMPANY_ALIAS_BY_ID_CACHE", maximumSize = 150000, expireAfterWriteInMinutes = 360, enableMetrics = true)
    public Optional<NetworkParticipant> resolveAliasByOwnerId(int ownerId, String aliasValue) {
        // Get alises by alias name
        // Removed sorting. May need to add it back if results are not as expected
        List<Alias> npAliases = new ArrayList<>();
        try {
            npAliases.addAll(participantAliasService.getByAliasName(aliasValue, ownerId)
                    .stream()
                    .filter(Alias::isActive)
                    .toList());
        } catch (WebApplicationException wae) {
            log.warn("Network Participant API Error: {}", wae.getMessage(), wae);
        }

        // Find first alias with default company set, then by first alias with prime set
        // If nothing is found, then get first entry in the list or null if list is null
        Optional<Alias> optionalAlias = npAliases
                .stream()
                .filter(Alias::isDefaultCompany)
                .findFirst()
                .or(() -> {
                    return Optional.ofNullable(!npAliases.isEmpty() ? npAliases.get(0) : null);
                });
        return optionalAlias.flatMap(alias -> getById(alias.getRefId()));
    }

    @WithLocalCache(cacheName = "RESOLVE_COMPANY_IB_ALIAS_BY_ID_CACHE", maximumSize = 150000, expireAfterWriteInMinutes = 360, enableMetrics = true)
    public Optional<NetworkParticipant> resolveInboundAliasByOwnerId(int ownerId, String aliasValue) {
        Optional<Alias> optionalAlias = Optional.empty();
        try {
            optionalAlias =  participantAliasService.getByAliasName(aliasValue, ownerId)
                    .stream()
                    .filter(Alias::isActive)
                    .filter(Alias::isDefaultCompany)
                    .findFirst();
        } catch (WebApplicationException wae) {
            log.warn("Network Participant API Error: {}", wae.getMessage(), wae);
        }

        return optionalAlias.flatMap(alias -> getById(alias.getRefId()));
    }

    public NetworkParticipant resolveCustomerRecipient(int ownerId, String aliasValue) {
        return resolveAliasByOwnerId(ownerId, aliasValue)
                .orElse(getByInttraCompanyId(aliasValue).orElse(null));
    }

    @WithLocalCache(cacheName = "PREMIUM_VISIBILITY_CACHE", maximumSize = 500, expireAfterWriteInMinutes = 360, enableMetrics = true)
    public boolean hasPremiumVisibility(Integer companyId) {
        if (companyId == null || companyId <= 0) {
            return false;
        }
        List<SubModuleEntitlement> subModuleEntitlements = networkParticipantService.getCompanySubmoduleEntitlements(ModuleType.ContainerEvent, companyId, true);
        if (subModuleEntitlements == null || subModuleEntitlements.isEmpty()) {
            return false;
        }
        return subModuleEntitlements.stream().anyMatch(subModuleEntitlement -> PREMIUM_VISIBILITY.equals(subModuleEntitlement.getSubModule()));
    }

    @WithLocalCache(cacheName = "CARGO_VISIBILITY_CACHE", maximumSize = 500, expireAfterWriteInMinutes = 360, enableMetrics = true)
    public boolean hasCargoVisibility(Integer companyId) {
        if (companyId == null || companyId <= 0 ) {
            return false;
        }
        if (companyId == 1000) {
            return true;
        }
        List<SubModuleEntitlement> subModuleEntitlements = networkParticipantService.getCompanySubmoduleEntitlements(ModuleType.ContainerEvent, companyId, true);
        if (subModuleEntitlements == null || subModuleEntitlements.isEmpty()) {
            return false;
        }
        return subModuleEntitlements.stream().anyMatch(subModuleEntitlement -> CARGO_VISIBILITY.equals(subModuleEntitlement.getSubModule()));
    }
}