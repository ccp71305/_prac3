package com.inttra.mercury.connections.service;

import com.google.inject.Inject;
import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
import com.inttra.mercury.connections.model.Alias;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.model.ConnectionDetails;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.ParticipantInvitation;
import com.inttra.mercury.connections.persistence.ConnectionsDao;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;

import java.util.Collections;
import java.util.Optional;

public class ConnectionInvitationService {
    public static final String MODULE = "CAM";

    private final ConnectionsDao connectionsDao;
    private final NetworkParticipantService networkParticipantService;
    private final AliasServiceClient aliasServiceClient;

    @Inject
    public ConnectionInvitationService(final ConnectionsDao connectionsDao,
                                   final NetworkParticipantService networkParticipantDao,
                                   final AliasServiceClient aliasServiceClient) {
        this.connectionsDao = connectionsDao;
        this.networkParticipantService = networkParticipantDao;
        this.aliasServiceClient = aliasServiceClient;
    }

    public Connection invite(Integer inttraCompanyId, ParticipantInvitation invitation, final String auth_token) throws ClientNotFoundException {
        NetworkParticipant client = networkParticipantService.findNetworkParticipant(inttraCompanyId);
        final int globalParentId = NetworkParticipantService.getGlobalParentId(client);

        NetworkParticipant invitedParticipant = networkParticipantService.addNetworkParticipant(createParticipant(invitation));
        final int invitedParticipantId = invitedParticipant.getId();

        NetworkParticipant managingParticipant;
        if (client.getId() == invitation.getManagingParticipantId()) {
            managingParticipant = client;
        } else {
            managingParticipant = networkParticipantService.getNetworkParticipantById(invitation.getManagingParticipantId());
        }
        final int managingParticipantId = managingParticipant.getId();

        ConnectionDetails connectionDetails = saveConnectionDetails(globalParentId,  managingParticipantId, invitedParticipantId);

        // TODO: put new alias
        Optional<Alias> optionalAlias = aliasServiceClient.getAliasBetweenNetworkParticipants(connectionDetails.getSourceNetworkParticipantId(),
                connectionDetails.getTargetNetworkParticipantId(), auth_token);

        String alias = optionalAlias.map(Alias::getAlias).orElse(null);
        return new Connection(managingParticipant, alias, invitedParticipant);
    }

    private ConnectionDetails saveConnectionDetails(Integer globalParentId, int managingParticipantId, int invitedParticipantId) {
        ConnectionDetails connectionDetails = new ConnectionDetails();
        connectionDetails.setSourceNetworkParticipantId(managingParticipantId);
        connectionDetails.setGlobalNetworkParticipantId(globalParentId);
        connectionDetails.setTargetNetworkParticipantId(invitedParticipantId);
        connectionDetails.setActive(true);
        connectionDetails.setType(ConnectionType.CUSTOMER);
        connectionDetails.setModule(MODULE);

        connectionsDao.insert(connectionDetails);
        return connectionDetails;
    }

    private NetworkParticipant createParticipant(ParticipantInvitation invitation) {
        NetworkParticipant invitedParticipant = new NetworkParticipant();
        if (!invitation.isGlobalParent()) {
            invitedParticipant.setGlobalParentId(invitation.getGlobalParticipantId());
        }
        invitedParticipant.setAddress(Collections.singletonList(invitation.getAddress()));
        invitedParticipant.setName(invitation.getName());
        invitedParticipant.setRegistered(true);
        return invitedParticipant;
    }
}
