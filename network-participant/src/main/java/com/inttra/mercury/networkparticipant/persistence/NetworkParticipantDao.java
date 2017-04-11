package com.inttra.mercury.networkparticipant.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.aurora.transact.TransactXMLImpl;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;

import java.io.IOException;

/**
 * {@inheritDoc}
 */
@Singleton
public class NetworkParticipantDao {

    private ITransact<NetworkParticipant> transact = null;

    @Inject
    public NetworkParticipantDao(@TransactXMLImpl ITransact<NetworkParticipant> transact) {
        this.transact = transact;
    }

    /**
     * Getting Network Participant by ID
     * @param id
     * @return NetworkParticipant
     */
    public NetworkParticipant getNetworkParticipantById(final String id) throws IOException {
        final NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setId(id);
        return transact.select(networkParticipant);
    }

    /**
     * Replace {@link NetworkParticipant} for the matching Id
     * @param networkParticipant
     * @return {@link NetworkParticipant}
     */
    public NetworkParticipant addNetworkParticipant(NetworkParticipant networkParticipant) throws IOException {
        //TODO: Need to relook at handling parse exception
        transact.insert(networkParticipant);
        return transact.select(networkParticipant);
    }

    /**
     * Replacing network participant
     * @param networkParticipant
     * @return NetworkParticipant
     * @throws IOException
     */
    public NetworkParticipant replaceNetworkParticipant(NetworkParticipant networkParticipant)
            throws IOException {
        transact.insert(networkParticipant);
        return networkParticipant;
    }
}
