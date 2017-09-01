package com.inttra.mercury.connections.service;

import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.connections.model.Alias;
import com.inttra.mercury.connections.model.ParticipantInvitation;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;

import javax.inject.Inject;
import javax.inject.Singleton;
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
        ImmutableSet.Builder<String> setBuilder = ImmutableSet.builder();

        Optional<NetworkParticipant> participantByCompanyId = getParticipantByInttraCompanyId(inttraCompanyId, setBuilder);

        validateManagingBranch(participantByCompanyId, invitation, setBuilder);

        validateGlobalParent(invitation, setBuilder, accessToken);

        //TODO: validate address here

        return setBuilder.build();
    }

    private void validateGlobalParent(ParticipantInvitation invitation, ImmutableSet.Builder<String> setBuilder, String accessToken) {
        if (invitation.isGlobalParent()) {
            NetworkParticipant globalParticipant = networkParticipantService.getNetworkParticipantById(invitation.getGlobalParticipantId());
            if (globalParticipant == null) {
                setBuilder.add("NetworkParticipant#" + invitation.getGlobalParticipantId() + " does not exist");
            } else {
                if (globalParticipant.getGlobalParentId() != null) {
                    setBuilder.add("NetworkParticipant#" + globalParticipant.getId() + " is not global, it has parent id = " + globalParticipant.getGlobalParentId());
                }
                validateAlias(globalParticipant, invitation, setBuilder, accessToken);
            }
        }
    }

    private void validateAlias(NetworkParticipant globalParticipant, ParticipantInvitation invitation, ImmutableSet.Builder<String> setBuilder, String accessToken) {
        Optional<Alias> optionalAlias = aliasServiceClient.getNetworkParticipantByAlias(globalParticipant.getId(), invitation.getAlias(), accessToken);
        if (optionalAlias.isPresent()) {
            setBuilder.add("Global patricipant#" + globalParticipant.getId() + " has already alias " + invitation.getAlias() + " for participant#" + optionalAlias.get().getRefId());
        }
    }

    private void validateManagingBranch(Optional<NetworkParticipant> participantByCompanyId, ParticipantInvitation invitation, ImmutableSet.Builder<String> setBuilder) {
        if (invitation.getManagingParticipantId() > 0) {
            NetworkParticipant managingBranch = networkParticipantService.getNetworkParticipantById(invitation.getManagingParticipantId());
            if (managingBranch == null) {
                setBuilder.add("NetworkParticipant#" + invitation.getManagingParticipantId() + " does not exist");
            } else if (participantByCompanyId.isPresent() && !areInSameParticipantsTree(participantByCompanyId.get(), managingBranch)) {
                setBuilder.add("Cannot set the managing branch. NetworkParticipant#" + participantByCompanyId.get().getId() + " and #" + managingBranch.getId() + " are in different trees");
            }
        }
    }

    private Optional<NetworkParticipant> getParticipantByInttraCompanyId(int inttraCompanyId, ImmutableSet.Builder<String> setBuilder) {
        Optional<NetworkParticipant> participantByCompanyId = networkParticipantService.findNetworkParticipant(inttraCompanyId);
        if (!participantByCompanyId.isPresent()) {
            setBuilder.add("NetworkParticipant with identifier inttraCompanyId = " + inttraCompanyId + " does not exist");
        }
        return participantByCompanyId;
    }

    private boolean areInSameParticipantsTree(NetworkParticipant participantByCompanyId, NetworkParticipant managingBranch) {
        return getGlobalParentId(participantByCompanyId) == getGlobalParentId(managingBranch);
    }
}
