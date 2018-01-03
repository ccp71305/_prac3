package com.inttra.mercury.connections.service;

import com.google.inject.Inject;
import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.service.ParticipantAliasService;
import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.model.ConnectionDetails;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.ParticipantInvitation;
import com.inttra.mercury.connections.persistence.ConnectionsDao;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import org.apache.commons.lang3.StringUtils;
import org.mybatis.guice.transactional.Transactional;

import java.util.Collections;
import java.util.Optional;

public class ConnectionInvitationService {
    public static final String MODULE = ModuleType.ContainerAllocationManagement.toString();

    private final ConnectionsDao connectionsDao;
    private final NetworkParticipantService networkParticipantService;
    private final ParticipantAliasService aliasService;

    @Inject
    public ConnectionInvitationService(final ConnectionsDao connectionsDao,
                                       final NetworkParticipantService networkParticipantDao,
                                       final ParticipantAliasService aliasService) {
        this.connectionsDao = connectionsDao;
        this.networkParticipantService = networkParticipantDao;
        this.aliasService = aliasService;
    }

    @Transactional
    public Optional<Connection> invite(Integer inttraCompanyId, ParticipantInvitation invitation) throws ClientNotFoundException {
        Optional<NetworkParticipant> clientByInttraCompanyId = networkParticipantService.findNetworkParticipant(inttraCompanyId);
        if (clientByInttraCompanyId.isPresent()) {
            final NetworkParticipant client = clientByInttraCompanyId.get();
            final int clientParentId = NetworkParticipantService.getGlobalParentId(client);

            final NetworkParticipant newParticipant = createParticipant(invitation);
            Optional<NetworkParticipant> newParticipantsGlobalParent = getNewParticipantsGlobalParent(invitation);
            newParticipantsGlobalParent.ifPresent(parent -> newParticipant.setGlobalParentId(parent.getId()));
            NetworkParticipant invitedParticipant = networkParticipantService.addNetworkParticipant(newParticipant);
            final int invitedParticipantId = invitedParticipant.getId();

            NetworkParticipant managingParticipant = getManagingParticipant(invitation, client);
            final int managingParticipantId = managingParticipant.getId();

            saveConnectionDetails(clientParentId, managingParticipantId, invitedParticipantId);

            Optional<Alias> newAlias = Optional.empty();
            if (StringUtils.isNotBlank(invitation.getAlias())) {
                final Alias alias = new Alias(OwnerEntityType.PARTICIPANT, clientParentId, invitedParticipantId, invitation.getAlias(), true, true);
                newAlias = aliasService.create(alias);
            }

            String alias = newAlias.map(Alias::getAlias).orElse(null);
            return Optional.of(new Connection(managingParticipant, alias, invitedParticipant, newParticipantsGlobalParent.orElse(null)));
        }
        return Optional.empty();
    }

    private NetworkParticipant getManagingParticipant(ParticipantInvitation invitation, NetworkParticipant client) {
        NetworkParticipant managingParticipant;
        if (invitation.getManagingParticipantId() == 0 || client.getId() == invitation.getManagingParticipantId()) {
            managingParticipant = client;
        } else {
            managingParticipant = networkParticipantService.getNetworkParticipantById(invitation.getManagingParticipantId())
            .orElse(client);
        }
        return managingParticipant;
    }

    private void saveConnectionDetails(Integer globalParentId, int managingParticipantId, int invitedParticipantId) {
        ConnectionDetails connectionDetails = new ConnectionDetails();
        connectionDetails.setSourceNetworkParticipantId(managingParticipantId);
        connectionDetails.setGlobalNetworkParticipantId(globalParentId);
        connectionDetails.setTargetNetworkParticipantId(invitedParticipantId);
        connectionDetails.setActive(true);
        connectionDetails.setType(ConnectionType.CUSTOMER);
        connectionDetails.setModule(MODULE);

        connectionsDao.insert(connectionDetails);
    }

    private NetworkParticipant createParticipant(ParticipantInvitation invitation) {
        NetworkParticipant invitedParticipant = new NetworkParticipant();
        invitedParticipant.setAddress(Collections.singletonList(invitation.getAddress()));
        invitedParticipant.setName(invitation.getName());
        invitedParticipant.setRegistered(false);
        invitedParticipant.setHeadquarter(invitation.isGlobalParent());
        return invitedParticipant;
    }

    private Optional<NetworkParticipant> getNewParticipantsGlobalParent(ParticipantInvitation invitation) {
        if (!invitation.isGlobalParent() && invitation.getGlobalParticipantId() > 0) {
            return networkParticipantService.getNetworkParticipantById(invitation.getGlobalParticipantId());
        }
        return Optional.empty();
    }
}
