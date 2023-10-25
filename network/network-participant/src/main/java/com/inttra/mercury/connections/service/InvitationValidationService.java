package com.inttra.mercury.connections.service;

import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.service.ParticipantAliasMercuryService;
import com.inttra.mercury.connections.model.ParticipantInvitation;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.inttra.mercury.networkparticipant.service.NetworkParticipantService.getGlobalParentId;

@Singleton
public class InvitationValidationService {
    private final NetworkParticipantService networkParticipantService;
    private final ParticipantAliasMercuryService aliasService;

    @Inject
    public InvitationValidationService(NetworkParticipantService networkParticipantService, ParticipantAliasMercuryService aliasService) {
        this.networkParticipantService = networkParticipantService;
        this.aliasService = aliasService;
    }

    /**
     * @param inttraCompanyId - NetworkParticipant identifier
     * @param invitation      - new customer invitation
     * @return list of constraint violation messages
     */
    public Set<String> validate(int inttraCompanyId, ParticipantInvitation invitation) {
        Set<String> violationsSet = new HashSet<>();

        Optional<NetworkParticipant> participantByCompanyId = getParticipantByInttraCompanyId(inttraCompanyId, violationsSet);

        participantByCompanyId.ifPresent(networkParticipant ->
                validateAlias(networkParticipant, invitation, violationsSet));

        validateManagingBranch(participantByCompanyId, invitation, violationsSet);

        if (!invitation.isGlobalParent() && invitation.getGlobalParticipantId() != 0) {
            validateGlobalParent(invitation, violationsSet);
        }

        return violationsSet;
    }

    private void validateGlobalParent(ParticipantInvitation invitation, final Set<String> violations) {
        networkParticipantService.getNetworkParticipantById(invitation.getGlobalParticipantId())
        .ifPresent(np -> {
            if (!np.isHeadquarter()) {
                violations.add("Chosen Global Parent is not a headquarter");
            }
        });
    }

    //Todo: Need review.
    private void validateAlias(NetworkParticipant participant, ParticipantInvitation invitation, Set<String> violations) {
        final int globalParentId = getGlobalParentId(participant);
        List<Alias> aliases = aliasService.getAlias(OwnerEntityType.PARTICIPANT, globalParentId, invitation.getAlias());
        if (aliases != null && !aliases.isEmpty()) {
            violations.add("Alias is already in use");
        }
    }

    private void validateManagingBranch(Optional<NetworkParticipant> participantByCompanyId, ParticipantInvitation invitation, Set<String> violations) {
        if (invitation.getManagingParticipantId() > 0) {
            Optional<NetworkParticipant> managingBranch = networkParticipantService.getNetworkParticipantById(invitation.getManagingParticipantId());
            if (!managingBranch.isPresent()) {
                violations.add("Cannot find controlling branch participant");
            } else if (participantByCompanyId.isPresent() && !areInSameParticipantsTree(participantByCompanyId.get(), managingBranch.get())) {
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
