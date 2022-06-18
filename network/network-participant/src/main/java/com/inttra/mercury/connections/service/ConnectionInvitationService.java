package com.inttra.mercury.connections.service;

import com.google.common.base.Strings;
import com.google.common.collect.Sets;
import com.google.inject.Inject;
import com.inttra.mercury.alias.model.Alias;
import com.inttra.mercury.alias.model.OwnerEntityType;
import com.inttra.mercury.alias.service.ParticipantAliasMercuryService;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.connections.exceptions.InputValidationException;
import com.inttra.mercury.connections.exceptions.ParticipantNotFoundException;
import com.inttra.mercury.connections.model.Connection;
import com.inttra.mercury.connections.model.ConnectionDetails;
import com.inttra.mercury.connections.model.ConnectionType;
import com.inttra.mercury.connections.model.ConnectionsSearchCriteria;
import com.inttra.mercury.connections.model.ParticipantConnection;
import com.inttra.mercury.connections.model.ParticipantInvitation;
import com.inttra.mercury.connections.persistence.ConnectionsDao;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
public class ConnectionInvitationService {
    private final ConnectionsDao connectionsDao;
    private final NetworkParticipantService networkParticipantService;
    private final ParticipantAliasMercuryService aliasService;

    @Inject
    public ConnectionInvitationService(final ConnectionsDao connectionsDao,
                                       final NetworkParticipantService networkParticipantDao,
                                       final ParticipantAliasMercuryService aliasService) {
        this.connectionsDao = connectionsDao;
        this.networkParticipantService = networkParticipantDao;
        this.aliasService = aliasService;
    }

    @Transactional
    public Optional<Connection> connect(InttraPrincipal loggedInUser, ParticipantConnection participantConnection) {
        return addConnection(loggedInUser, participantConnection);
    }

    public Optional<Connection> addConnection(InttraPrincipal loggedInUser, ParticipantConnection participantConnection) {
        Optional<NetworkParticipant> sourceNetworkParticipant = getNetworkParticipant(participantConnection.getSourceNetworkParticipantId(),
                participantConnection.getSourceINTTRACompanyId());
        Optional<NetworkParticipant> targetNetworkParticipant = getNetworkParticipant(participantConnection.getTargetNetworkParticipantId(),
                participantConnection.getTargetINTTRACompanyId());

        final NetworkParticipant client = sourceNetworkParticipant.orElseThrow(() -> new ParticipantNotFoundException(participantConnection.getSourceINTTRACompanyId() != null
                ? participantConnection.getSourceINTTRACompanyId() : participantConnection.getSourceNetworkParticipantId()));
        final NetworkParticipant invitedParticipant = targetNetworkParticipant.orElseThrow(() ->  new ParticipantNotFoundException(participantConnection.getTargetINTTRACompanyId() != null
                ? participantConnection.getTargetINTTRACompanyId() : participantConnection.getTargetNetworkParticipantId()));

        final int sourceNetworkparticipantId = client.getId();
        final int clientParentId = NetworkParticipantService.getGlobalParentId(client);

        validateConnection(client.getId(), invitedParticipant.getId(), participantConnection.getType(), participantConnection.getModule());

        saveConnectionDetails(clientParentId, sourceNetworkparticipantId, invitedParticipant.getId(), participantConnection.getType(), participantConnection.getModule(), loggedInUser.getId());

        Optional<Alias> newAlias = Optional.empty();
        if (!Strings.isNullOrEmpty(participantConnection.getAlias())) {
            newAlias = createAlias(participantConnection.getAlias(), participantConnection.getType(), client.getId(), invitedParticipant.getId());
        }

        String alias = newAlias.map(Alias::getAlias).orElse(null);
        return Optional.of(new Connection(client, alias, invitedParticipant, null));
    }

    private  Optional<Alias> createAlias(String aliasValue, ConnectionType connectionType, int sourceNpId, int targetNpId) {
         /*
                When Connection Type is CARRIER, SourceNp is Customer & TargetNp is Carrier
                This connection was initiated by Carrier and the Alias provided is owned by the Carrier

                // Todo: Review Customer Connections flow.
          */

        try {

            Integer ownerId = 0;
            Integer refId = 0;

            if(ConnectionType.CARRIER.equals(connectionType)) {
                ownerId = targetNpId;
                refId = sourceNpId;
            } else {

                // Default
                ownerId = sourceNpId;
                refId = targetNpId;
            }

            if(ownerId <= 0 || refId <= 0) {
                throw new IllegalArgumentException("OwnerId Or RefId cannot be zero");
            }

            validateAlias(aliasValue, ownerId);
            final Alias alias = new Alias(OwnerEntityType.PARTICIPANT, ownerId, refId, aliasValue, true, true, false);
            return aliasService.create(alias);
        } catch (InputValidationException ive) {
            log.info(aliasValue + " Already Exists");
        }

        return Optional.empty();
    }

    private Optional<NetworkParticipant> getNetworkParticipant(Integer networkParticipantId, Integer inttraCompanyId) {
        if(networkParticipantId != null && networkParticipantId > 0) {
            return networkParticipantService.getNetworkParticipantById(networkParticipantId);
        } else if(inttraCompanyId != null && inttraCompanyId > 0) {
            return Optional.ofNullable(networkParticipantService.getNetworkParticipant(inttraCompanyId.toString()));
        }
        return Optional.empty();
    }

    @Transactional
    public void delete(ParticipantConnection participantConnection) {
        Optional<NetworkParticipant> clientByInttraCompanyId;
        if (participantConnection.getSourceINTTRACompanyId() != null) {
            clientByInttraCompanyId = networkParticipantService.findNetworkParticipant(participantConnection.getSourceINTTRACompanyId());
        } else {
            clientByInttraCompanyId = networkParticipantService.getNetworkParticipantById(participantConnection.getSourceNetworkParticipantId());
        }
        
        if (clientByInttraCompanyId.isPresent()) {
            final NetworkParticipant client = clientByInttraCompanyId.get();
            final int clientParentId = NetworkParticipantService.getGlobalParentId(client);

            
            List<ConnectionDetails> connectionDetailsList = connectionsDao.searchConnectionDetails(
                    new ConnectionsSearchCriteria(participantConnection.getType(), participantConnection.getModule(), null, client.getId(),null, false));

            if (connectionDetailsList.size() == 0) {
                throw new InputValidationException(Sets.newHashSet("Connection Not Found"));
            }
            
            if (participantConnection.getTargetINTTRACompanyId() != null) {
                Optional<NetworkParticipant> targetParticipant;
                targetParticipant = networkParticipantService.findNetworkParticipant(participantConnection.getTargetINTTRACompanyId()); 
                
                NetworkParticipant target = targetParticipant.orElseThrow(() ->
                        new ParticipantNotFoundException(participantConnection.getSourceINTTRACompanyId() != null ? 
                                participantConnection.getSourceINTTRACompanyId() : participantConnection.getSourceNetworkParticipantId())
                );
                
                participantConnection.setTargetNetworkParticipantId(target.getId());
            }
            

            final int[] deleteCounter = {0};

            connectionDetailsList.forEach(connectionDetails ->
                            {if (connectionDetails.getTargetNetworkParticipantId().equals(participantConnection.getTargetNetworkParticipantId())) {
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
            throw new ParticipantNotFoundException(participantConnection.getSourceINTTRACompanyId() != null ? 
                    participantConnection.getSourceINTTRACompanyId() : participantConnection.getSourceNetworkParticipantId());
        }
    }

    //Todo: Need review.
    private void validateAlias(String alias, int ownerId) {
        List<Alias> aliases = aliasService.getAlias(OwnerEntityType.PARTICIPANT, ownerId, alias, true);
        if (aliases != null && !aliases.isEmpty()) {
            throw new InputValidationException(Sets.newHashSet("Alias Already Exists"));
        }
    }

    private void validateConnection(int sourceParticipantid, int invitedParticipantId, ConnectionType connectionType, ModuleType moduleType) {
        List<ConnectionDetails> connectionDetailsList = connectionsDao.searchConnectionDetails(
                new ConnectionsSearchCriteria(connectionType, moduleType, null, sourceParticipantid,null, false));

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

    private void saveConnectionDetails(Integer globalParentId, int sourceParticipantId, int invitedParticipantId, ConnectionType type, ModuleType moduleType, String lastModifiedBy) {
        ConnectionDetails connectionDetails = new ConnectionDetails();
        connectionDetails.setSourceNetworkParticipantId(sourceParticipantId);
        connectionDetails.setGlobalNetworkParticipantId(globalParentId);
        connectionDetails.setTargetNetworkParticipantId(invitedParticipantId);
        connectionDetails.setActive(true);
        connectionDetails.setType(type);
        connectionDetails.setModule(moduleType.toString());
        connectionDetails.setLastModifiedBy(lastModifiedBy);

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
