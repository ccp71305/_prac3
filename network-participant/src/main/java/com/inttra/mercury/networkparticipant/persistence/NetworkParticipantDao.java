package com.inttra.mercury.networkparticipant.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.aurora.transact.TransactXMLImpl;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;

import java.io.IOException;

/**
 * {@inheritDoc}
 */
@Singleton
public class NetworkParticipantDao {

    @Inject
    private NetworkParticipantMapper mapper;

    /**
     * Getting Network Participant by ID
     * @param id
     * @return NetworkParticipant
     */
    public NetworkParticipant getNetworkParticipantById(final int id) throws IOException {
        return mapper.selectById(id);
    }

    /**
     * Replace {@link NetworkParticipant} for the matching Id
     * @param networkParticipant
     * @return {@link NetworkParticipant}
     */
    public NetworkParticipant addNetworkParticipant(NetworkParticipant networkParticipant) throws IOException {

        mapper.insert(networkParticipant);

        networkParticipant.getAddress().setNetworkParticipantId(networkParticipant.getId());
        mapper.insertAddress(networkParticipant.getAddress());

        networkParticipant.getIdentifier().setParentId(networkParticipant.getId());
//        mapper.insertIdentifiers(networkParticipant.getIdentifier());

        return networkParticipant;
    }

    /**
     * Replacing network participant
     * @param networkParticipant
     * @return NetworkParticipant
     * @throws IOException
     */
    public NetworkParticipant replaceNetworkParticipant(NetworkParticipant networkParticipant) throws IOException {
//        transact.insert(networkParticipant);
        return networkParticipant;
    }
}
