package com.inttra.mercury.networkparticipant.service;

import com.amazonaws.util.CollectionUtils;
import com.google.common.collect.ImmutableList;
import com.google.inject.Inject;
import com.inttra.mercury.connections.exceptions.ClientNotFoundException;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;

import java.util.List;

public class NetworkParticipantService {
    private final NetworkParticipantDao networkParticipantDao;

    @Inject
    public NetworkParticipantService(NetworkParticipantDao networkParticipantDao) {
        this.networkParticipantDao = networkParticipantDao;
    }

    public NetworkParticipant findNetworkParticipant(final int inttraCompanyId) throws ClientNotFoundException {
        final NetworkParticipant modelParticipant = createNetworkParticipantWithInttraCompanyId(inttraCompanyId);
        final List<NetworkParticipant> results = networkParticipantDao.getNetworkParticipant(modelParticipant);
        if (CollectionUtils.isNullOrEmpty(results)) {
            throw new ClientNotFoundException(inttraCompanyId);
        }
        return results.get(0);
    }

    private NetworkParticipant createNetworkParticipantWithInttraCompanyId(final Integer inttraCompanyId) {
        final NetworkParticipant modelParticipant = new NetworkParticipant();
        final Identifier<NetworkParticipantIdentifierType> tIdentifier = new Identifier<>();
        tIdentifier.setType(NetworkParticipantIdentifierType.inttraCompanyId);
        tIdentifier.setValue(String.valueOf(inttraCompanyId));
        modelParticipant.setIdentifier(ImmutableList.of(tIdentifier));
        return modelParticipant;
    }

    public NetworkParticipant getNetworkParticipantById(Integer networkParticipantId) {
        return networkParticipantDao.getNetworkParticipantById(networkParticipantId);
    }

    public NetworkParticipant addNetworkParticipant(NetworkParticipant invitedParticipant) {
        return networkParticipantDao.addNetworkParticipant(invitedParticipant);
    }

    public static int getGlobalParentId(NetworkParticipant participant) {
        return participant.getGlobalParentId() == null ? participant.getId() : participant.getGlobalParentId();
    }
}
