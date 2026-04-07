package com.inttra.mercury.networkparticipant.service;

import com.google.inject.Inject;
import com.inttra.mercury.integrationprofileformat.model.SubscriptionIPF;
import com.inttra.mercury.model.ParticipantIdentifier;
import com.inttra.mercury.model.ParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantSearchAttributes;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The class is specifically defined to be used by other services for read
 * purposes only.
 * Do not include any NetworkParticipant modifying functionality
 */
@Slf4j
public class NetworkParticipantReadService {

    private NetworkParticipantService networkParticipantService;

    @Inject
    public NetworkParticipantReadService(NetworkParticipantService networkParticipantService) {
        this.networkParticipantService = networkParticipantService;
    }

    public Optional<NetworkParticipant> getNetworkParticipantById(int networkParticipantId) {
        return networkParticipantService.getNetworkParticipantById(networkParticipantId);
    }

    public Optional<NetworkParticipant> getNetworkParticipantByINTTRACompanyId(int inttraCompanyId) {
        ParticipantIdentifier identifier = ParticipantIdentifier.builder()
                .type(ParticipantIdentifierType.INTTRACompanyId)
                .inttraCompanyId(String.valueOf(inttraCompanyId)).build();
        return networkParticipantService.getNetworkParticipant(identifier);
    }

    /**
     * Resolves a network participant for the given INTTRA company id.
     *
     * <p>Used by read flows that should fail fast when the company cannot be resolved.</p>
     *
     * @param inttraCompanyId INTTRA company identifier
     * @return resolved network participant
     * @throws NotFoundException when the input is null or no participant is found
     */
    public NetworkParticipant getNetworkParticipantByInttraCompanyIdOrThrow(Integer inttraCompanyId) {
        if (inttraCompanyId == null) {
            throw new NotFoundException("Company not found");
        }

        return getNetworkParticipantByINTTRACompanyId(inttraCompanyId)
                .orElseThrow(() -> new NotFoundException("Company not found"));
    }

    public Integer getUserPreferredCompanyId(int userId) {
        return networkParticipantService.getUserPreferredCompanyId(userId);
    }

    public Optional<NetworkParticipant> getNetworkParticipant(ParticipantIdentifier identifier) {
        return networkParticipantService.getNetworkParticipant(identifier);
    }

    public List<NetworkParticipant> getNetworkParticipantChildren(int parentNetworkParticipantId) {
        return networkParticipantService.getNetworkParticipantChildren(parentNetworkParticipantId);
    }

    public List<Integer> getChildrenNetworkParticipantIds(int parentNetworkParticipantId) {
        return networkParticipantService.getChildrenNetworkParticipantIds(parentNetworkParticipantId);
    }

    public Map<String, String> getSubModuleEntitlements(ModuleType moduleType, int networkParticipantId) {
        return networkParticipantService.getSubmoduleEntitlements(moduleType, networkParticipantId);
    }

    public List<NetworkParticipant> searchNetworkParticipant(NetworkParticipantSearchAttributes searchAttributes) {
        return networkParticipantService.searchNetworkParticipant(searchAttributes);
    }

    public SubscriptionIPF getSubscriptionIPF(String ipfId) {
        return networkParticipantService.getSubscriptionIPF(ipfId);
    }

    /**
     * Validate carrier network participant ID using network participant read
     * service
     * 
     * @param carrierNetworkParticipantId the ID to validate
     */
    public Optional<NetworkParticipant> validateAndGetCarrierNetworkParticipant(Long carrierNetworkParticipantId) {
        if (carrierNetworkParticipantId == null || carrierNetworkParticipantId <= 0) {
            throw new WebApplicationException("Invalid carrier network participant ID: " + carrierNetworkParticipantId,
                    Response.Status.BAD_REQUEST);
        }

        // Validate that the network participant exists
        Optional<NetworkParticipant> participant = getNetworkParticipantById(carrierNetworkParticipantId.intValue());

        if (participant.isEmpty()) {
            throw new WebApplicationException("Network participant not found with ID: " + carrierNetworkParticipantId,
                    Response.Status.BAD_REQUEST);
        } else if (!participant.get().hasCarrierFunctions()) {
            throw new WebApplicationException("Network participant with ID: " + carrierNetworkParticipantId +
                    " does not have carrier functions", Response.Status.BAD_REQUEST);
        }
        return participant;
    }
}
