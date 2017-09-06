package com.inttra.mercury.connections.service;

import com.inttra.mercury.connections.model.Alias;
import com.inttra.mercury.connections.model.ParticipantInvitation;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static com.inttra.mercury.networkparticipant.service.NetworkParticipantService.getGlobalParentId;

@Singleton
public class InvitationValidationService {
    private final NetworkParticipantService networkParticipantService;
    private final AliasServiceClient aliasServiceClient;

    @Inject
    public InvitationValidationService(NetworkParticipantService networkParticipantService, AliasServiceClient aliasServiceClient) {
        this.networkParticipantService = networkParticipantService;
        this.aliasServiceClient = aliasServiceClient;
    }

    /**
     * @param inttraCompanyId - NetworkParticipant identifier
     * @param invitation      - new customer invitation
     * @return list of constraint violation messages
     */
    public Set<String> validate(int inttraCompanyId, ParticipantInvitation invitation, String accessToken) {
        Set<String> violationsSet = new HashSet<>();

        Optional<NetworkParticipant> participantByCompanyId = getParticipantByInttraCompanyId(inttraCompanyId, violationsSet);

        validateManagingBranch(participantByCompanyId, invitation, violationsSet);

        if (invitation.isGlobalParent()) {
            participantByCompanyId.ifPresent(networkParticipant ->
                    validateAlias(networkParticipant, invitation, violationsSet, accessToken));
        } else {
            validateGlobalParent(invitation, violationsSet, accessToken);
        }

        return violationsSet;
    }

    private void validateGlobalParent(ParticipantInvitation invitation, Set<String> violations, String accessToken) {
        NetworkParticipant globalParticipant = networkParticipantService.getNetworkParticipantById(invitation.getGlobalParticipantId());
        if (globalParticipant == null) {
            violations.add("Global Parent is not set or does not exist for non-headquarter customer");
        } else {
            if (globalParticipant.getGlobalParentId() != null) {
                violations.add("Chosen Global Parent is not a headquarter");
            }
            validateAlias(globalParticipant, invitation, violations, accessToken);
        }
    }

    private void validateAlias(NetworkParticipant participant, ParticipantInvitation invitation, Set<String> violations, String accessToken) {
        final int globalParentId = getGlobalParentId(participant);
        Optional<Alias> optionalAlias = aliasServiceClient.getNetworkParticipantByAlias(globalParentId, invitation.getAlias(), accessToken);
        optionalAlias.ifPresent(alias ->
                violations.add("Alias is already in use"));
    }

    private void validateManagingBranch(Optional<NetworkParticipant> participantByCompanyId, ParticipantInvitation invitation, Set<String> violations) {
        if (invitation.getManagingParticipantId() > 0) {
            NetworkParticipant managingBranch = networkParticipantService.getNetworkParticipantById(invitation.getManagingParticipantId());
            if (managingBranch == null) {
                violations.add("Cannot find controlling branch participant");
            } else if (participantByCompanyId.isPresent() && !areInSameParticipantsTree(participantByCompanyId.get(), managingBranch)) {
                violations.add("Controlling branch is not in same organization tree as logged-in participant");
            }
        }
    }

    private Optional<NetworkParticipant> getParticipantByInttraCompanyId(int inttraCompanyId, Set<String> violations) {
        Optional<NetworkParticipant> participantByCompanyId = networkParticipantService.findNetworkParticipant(inttraCompanyId);
        if (!participantByCompanyId.isPresent()) {
            violations.add("Logged-in user cannot be identified as participant");
        }
        return participantByCompanyId;
    }

    private boolean areInSameParticipantsTree(NetworkParticipant participantByCompanyId, NetworkParticipant managingBranch) {
        return getGlobalParentId(participantByCompanyId) == getGlobalParentId(managingBranch);
    }
}
