package com.inttra.mercury.externalservice.divisions.service;

import com.google.inject.Inject;
import com.inttra.mercury.externalservice.divisions.model.Division;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Read-only service for resolving external divisions for a user within a global parent boundary.
 */
@Slf4j
public class DivisionsService {

    private final NetworkParticipantReadService networkParticipantReadService;

    /**
     * Creates the service with read-only network participant access.
     *
     * @param networkParticipantReadService read service used for participant lookups
     */
    @Inject
    public DivisionsService(NetworkParticipantReadService networkParticipantReadService) {
        this.networkParticipantReadService = networkParticipantReadService;
    }

    /**
     * Resolves divisions for a user under the provided global parent company.
     *
      * <p>Returns unique division companies. Result ordering is not guaranteed.</p>
     *
     * @param inttraUserId INTTRA user identifier
     * @param globalParentCompanyId global parent INTTRA company identifier
      * @return unique list of resolved division companies
     * @throws BadRequestException when input validation fails or hierarchy validation fails
     * @throws NotFoundException when the user preferred company cannot be resolved
     */
    public List<Division> getDivisions(Integer inttraUserId, Integer globalParentCompanyId) {
        log.info("Resolving external divisions for inttraUserId={} and globalParentCompanyId={}",
                inttraUserId, globalParentCompanyId);

        validatePositiveInput(inttraUserId, "inttraUserId");
        validatePositiveInput(globalParentCompanyId, "globalParentCompanyId");

        Integer userPrimaryInttraCompanyId = networkParticipantReadService.getUserPreferredCompanyId(inttraUserId);
        if (userPrimaryInttraCompanyId == null) {
            log.warn("No preferred company found for inttraUserId={}", inttraUserId);
            throw new NotFoundException("User not found");
        }

        NetworkParticipant userPrimaryNetworkParticipant = networkParticipantReadService
                .getNetworkParticipantByInttraCompanyIdOrThrow(userPrimaryInttraCompanyId);
        validatePrimaryCompanyBelongsToGlobalParent(userPrimaryNetworkParticipant, globalParentCompanyId);

        List<NetworkParticipant> childNetworkParticipants = Optional
                .ofNullable(networkParticipantReadService.getNetworkParticipantChildren(userPrimaryNetworkParticipant.getId()))
                .orElse(Collections.emptyList());

        Map<Integer, Division> uniqueDivisionsByCompanyId = new HashMap<>();
        uniqueDivisionsByCompanyId.put(
            userPrimaryNetworkParticipant.getInttraCompanyId(),
            Division.builder()
                .inttraCompanyId(userPrimaryNetworkParticipant.getInttraCompanyId())
                .name(userPrimaryNetworkParticipant.getName())
                .build());

        childNetworkParticipants.stream()
                .filter(Objects::nonNull)
            .forEach(childNetworkParticipant -> uniqueDivisionsByCompanyId.putIfAbsent(
                childNetworkParticipant.getInttraCompanyId(),
                Division.builder()
                    .inttraCompanyId(childNetworkParticipant.getInttraCompanyId())
                    .name(childNetworkParticipant.getName())
                    .build()));

        List<Division> uniqueDivisions = new ArrayList<>(uniqueDivisionsByCompanyId.values());

        log.info("Resolved {} external divisions for inttraUserId={} under globalParentCompanyId={}",
            uniqueDivisions.size(), inttraUserId, globalParentCompanyId);
        return uniqueDivisions;
    }

    /**
     * Validates that an input field is present and greater than zero.
     */
    private void validatePositiveInput(Integer inputValue, String fieldName) {
        if (inputValue == null || inputValue <= 0) {
            log.warn("Invalid input {}={} for external divisions lookup", fieldName, inputValue);
            throw new BadRequestException(fieldName + " has to be greater than 0");
        }
    }

    /**
     * Ensures the primary company belongs to the requested global parent company.
     */
    private void validatePrimaryCompanyBelongsToGlobalParent(NetworkParticipant primaryNetworkParticipant,
                                                             int globalParentCompanyId) {
        
        Integer globalNetworkParticipantId = networkParticipantReadService
                .getNetworkParticipantByInttraCompanyIdOrThrow(globalParentCompanyId)
                .getId();

        // If the primary company does not have a global parent, its own id is considered as global parent id.
        Integer primaryCompanyGlobalParentId = primaryNetworkParticipant.getGlobalParentId() != null
                ? primaryNetworkParticipant.getGlobalParentId()
                : primaryNetworkParticipant.getId();

        if (!Objects.equals(primaryCompanyGlobalParentId, globalNetworkParticipantId)) {
            log.warn("Primary company {} does not belong to global parent {} (resolved global NP id={})",
                    primaryNetworkParticipant.getInttraCompanyId(),
                    globalParentCompanyId,
                    globalNetworkParticipantId);
            throw new BadRequestException("User does not belong to specified global parent company");
        }
    }

}
