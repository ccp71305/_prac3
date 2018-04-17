package com.inttra.mercury.connections.service;

import com.google.common.collect.Sets;
import com.google.inject.Inject;
import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.service.ParticipantAliasService;
import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
import com.inttra.mercury.connections.exceptions.InputValidationException;
import com.inttra.mercury.connections.exceptions.ParticipantNotFoundException;
import com.inttra.mercury.connections.model.*;
import com.inttra.mercury.connections.persistence.ConnectionsDao;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.mybatis.guice.transactional.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
public class ConnectionInvitationService {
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

            saveConnectionDetails(clientParentId, managingParticipantId, invitedParticipantId, ConnectionType.CUSTOMER, ModuleType.ContainerAllocationManagement);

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

    @Transactional
    public Optional<Connection> connect(ParticipantConnection participantConnection) throws ClientNotFoundException, ParticipantNotFoundException {
        Optional<NetworkParticipant> sourceNetworkParticipant = networkParticipantService.getNetworkParticipantById(participantConnection.getSourceNetworkParticipantId());
        if (sourceNetworkParticipant.isPresent()) {
            final NetworkParticipant client = sourceNetworkParticipant.get();
            final int clientParentId = NetworkParticipantService.getGlobalParentId(client);

            Optional<NetworkParticipant> invitedParticipant = networkParticipantService.getNetworkParticipantById(participantConnection.getTargetNetworkParticipantId());
            final int invitedParticipantId = invitedParticipant.orElseThrow(ParticipantNotFoundException::new).getId();

            Optional<NetworkParticipant> managingParticipant = networkParticipantService.getNetworkParticipantById(participantConnection.getManagingParticipantId());
            final int managingParticipantId = managingParticipant.orElseThrow(ClientNotFoundException::new).getId();

            Optional<NetworkParticipant> newParticipantsGlobalParent = Optional.empty();

            validateConnection(clientParentId, invitedParticipantId, participantConnection.getType(), participantConnection.getModule());

            if (invitedParticipant.get().getGlobalParentId() != null) {
                newParticipantsGlobalParent = networkParticipantService.getNetworkParticipantById(invitedParticipant.get().getGlobalParentId());
            }

            saveConnectionDetails(clientParentId, managingParticipantId, invitedParticipantId, participantConnection.getType(), participantConnection.getModule());

            Optional<Alias> newAlias = Optional.empty();
            if (StringUtils.isNotBlank(participantConnection.getAlias())) {
                try {
                    validateAlias(participantConnection, clientParentId);
                    final Alias alias = new Alias(OwnerEntityType.PARTICIPANT, clientParentId, invitedParticipantId, participantConnection.getAlias(), true, true);
                    newAlias = aliasService.create(alias);
                } catch (InputValidationException ive) {
                    log.info(participantConnection.getAlias() + " Already Exists");
                }
            }

            String alias = newAlias.map(Alias::getAlias).orElse(null);
            return Optional.of(new Connection(managingParticipant.get(), alias, invitedParticipant.get(), newParticipantsGlobalParent.orElse(null)));
        } else {
            throw new ClientNotFoundException();
        }
    }

    @Transactional
    public void delete(ParticipantConnection participantConnection) throws ClientNotFoundException {
        Optional<NetworkParticipant> clientByInttraCompanyId = networkParticipantService.getNetworkParticipantById(participantConnection.getSourceNetworkParticipantId());
        if (clientByInttraCompanyId.isPresent()) {
            final NetworkParticipant client = clientByInttraCompanyId.get();
            final int clientParentId = NetworkParticipantService.getGlobalParentId(client);

            List<ConnectionDetails> connectionDetailsList = connectionsDao.searchConnectionDetails(
                    new ConnectionsSearchCriteria(participantConnection.getType(), participantConnection.getModule(), clientParentId, null,null, false));

            if (connectionDetailsList.size() == 0) {
                throw new InputValidationException(Sets.newHashSet("Connection Not Found"));
            }

            final int[] deleteCounter = {0};

            connectionDetailsList.forEach(connectionDetails ->
                            {if (connectionDetails.getSourceNetworkParticipantId() == participantConnection.getManagingParticipantId() &&
                                    connectionDetails.getTargetNetworkParticipantId() == participantConnection.getTargetNetworkParticipantId()) {
                                        connectionDetails.setModule(participantConnection.getModule().toString());
                                        connectionDetails.setType(participantConnection.getType());
                                        connectionDetails.setGlobalNetworkParticipantId(clientParentId);
                                        connectionsDao.delete(connectionDetails);
                                        deleteCounter[0]++;
                                    }});

            if (deleteCounter[0] == 0 ) {
                throw new InputValidationException(Sets.newHashSet("Connection Not Found"));
            }

        } else {
            throw new ClientNotFoundException();
        }
    }

    private void validateAlias(ParticipantConnection participantConnection, int clientParentId) {
        Optional<Alias> optionalAlias = aliasService.getAlias(OwnerEntityType.PARTICIPANT, clientParentId, participantConnection.getAlias());
        optionalAlias.ifPresent(alias -> {throw new InputValidationException(Sets.newHashSet("Alias Already Exists"));});
    }

    private void validateConnection(int clientParentId, int invitedParticipantId, ConnectionType connectionType, ModuleType moduleType) {
        List<ConnectionDetails> connectionDetailsList = connectionsDao.searchConnectionDetails(
                new ConnectionsSearchCriteria(connectionType, moduleType, clientParentId, null,null, false));

        connectionDetailsList.forEach(connectionDetails ->
                            {if (connectionDetails.getTargetNetworkParticipantId() == invitedParticipantId)
                                {throw new InputValidationException(Sets.newHashSet("Connection Already Exists"));}});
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

    private void saveConnectionDetails(Integer globalParentId, int managingParticipantId, int invitedParticipantId, ConnectionType type, ModuleType moduleType) {
        ConnectionDetails connectionDetails = new ConnectionDetails();
        connectionDetails.setSourceNetworkParticipantId(managingParticipantId);
        connectionDetails.setGlobalNetworkParticipantId(globalParentId);
        connectionDetails.setTargetNetworkParticipantId(invitedParticipantId);
        connectionDetails.setActive(true);
        connectionDetails.setType(type);
        connectionDetails.setModule(moduleType.toString());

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
