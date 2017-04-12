package com.inttra.mercury.networkparticipant.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.aurora.transact.TransactXMLImpl;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;

import java.io.IOException;
import java.util.List;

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

    public List<NetworkParticipant> getAllNetworkParticipants() throws IOException {
        return mapper.selectAll();
    }

    /**
     * Replace {@link NetworkParticipant} for the matching Id
     * @param networkParticipant
     * @return {@link NetworkParticipant}
     */
    public NetworkParticipant addNetworkParticipant(NetworkParticipant networkParticipant) throws IOException {

        mapper.insert(networkParticipant);

        for (Address address : networkParticipant.getAddress()) {
            address.setNetworkParticipantId(networkParticipant.getId());
            mapper.insertAddress(address);
        }

        for (Identifier<NetworkParticipantIdentifierType> identifier : networkParticipant.getIdentifier()) {
            identifier.setParentId(networkParticipant.getId());
            mapper.insertIdentifiers(identifier);
        }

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
