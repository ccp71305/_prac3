package com.inttra.mercury.networkparticipant.service;

import com.google.inject.Inject;
import com.inttra.mercury.networkparticipant.model.external.Division;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Read-only service for resolving external divisions for a user within a global parent boundary.
 */
@Slf4j
public class ExternalDivisionsService {

    private final NetworkParticipantReadService networkParticipantReadService;

    @Inject
    /**
     * Creates the service with read-only network participant access.
     *
     * @param networkParticipantReadService read service used for participant lookups
     */
    public ExternalDivisionsService(NetworkParticipantReadService networkParticipantReadService) {
        this.networkParticipantReadService = networkParticipantReadService;
    }

    /**
     * Resolves divisions for a user under the provided global parent company.
     *
     * <p>Returns primary company first, followed by distinct child companies.</p>
     *
     * @param inttraUserId INTTRA user identifier
     * @param globalParentCompanyId global parent INTTRA company identifier
     * @return ordered list of resolved divisions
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

        NetworkParticipant userPrimaryNetworkParticipant = networkParticipantReadService.getNetworkParticipantByInttraCompanyIdOrThrow(userPrimaryInttraCompanyId);
        validatePrimaryCompanyBelongsToGlobalParent(userPrimaryNetworkParticipant, globalParentCompanyId);

        List<NetworkParticipant> childNetworkParticipants = Optional.ofNullable(networkParticipantReadService.getNetworkParticipantChildren(userPrimaryNetworkParticipant.getId()))
                .orElse(Collections.emptyList());

        // Preserve primary-first order and deduplicate strictly by inttraCompanyId.
        List<Division> divisions = new ArrayList<>();
        Set<Integer> seenDivisionCompanyIds = new LinkedHashSet<>();

        addDivisionIfAbsent(divisions, seenDivisionCompanyIds, userPrimaryNetworkParticipant);
        childNetworkParticipants.stream()
            .filter(Objects::nonNull)
            .forEach(childNetworkParticipant -> addDivisionIfAbsent(
                divisions,
                seenDivisionCompanyIds,
                childNetworkParticipant));

        log.info("Resolved {} external divisions for inttraUserId={} under globalParentCompanyId={}",
            divisions.size(), inttraUserId, globalParentCompanyId);
        return divisions;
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
    private void validatePrimaryCompanyBelongsToGlobalParent(NetworkParticipant primaryNetworkParticipant, int globalParentCompanyId) {
        if (Objects.equals(primaryNetworkParticipant.getInttraCompanyId(), globalParentCompanyId)) {
            return;
        }

        Integer globalNetworkParticipantId = networkParticipantReadService
                .getNetworkParticipantByInttraCompanyIdOrThrow(globalParentCompanyId)
                .getId();

        if (!Objects.equals(primaryNetworkParticipant.getGlobalParentId(), globalNetworkParticipantId)) {
            log.warn("Primary company {} does not belong to global parent {} (resolved global NP id={})",
                    primaryNetworkParticipant.getInttraCompanyId(),
                    globalParentCompanyId,
                    globalNetworkParticipantId);
            throw new BadRequestException("User does not belong to specified global parent company");
        }
    }

    /**
     * Adds a division entry only if its INTTRA company id has not been added yet.
     */
    private void addDivisionIfAbsent(List<Division> divisions,
                                     Set<Integer> seenDivisionCompanyIds,
                                     NetworkParticipant divisionNetworkParticipant) {
        Integer divisionInttraCompanyId = divisionNetworkParticipant.getInttraCompanyId();
        if (seenDivisionCompanyIds.add(divisionInttraCompanyId)) {
            divisions.add(Division.builder()
                    .inttraCompanyId(divisionInttraCompanyId)
                    .name(divisionNetworkParticipant.getName())
                    .build());
        }
    }

}
