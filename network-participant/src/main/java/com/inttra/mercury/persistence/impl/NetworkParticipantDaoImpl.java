package com.inttra.mercury.persistence.impl;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.aurora.transact.TransactXMLImpl;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.persistence.INetworkParticipantDao;

import java.io.IOException;
import java.text.ParseException;

/**
 * {@inheritDoc}
 */
@Singleton
public class NetworkParticipantDaoImpl implements INetworkParticipantDao {

    private ITransact<NetworkParticipant> transact = null;

    @Inject
    public NetworkParticipantDaoImpl(@TransactXMLImpl ITransact<NetworkParticipant> transact) {
        this.transact = transact;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public NetworkParticipant getNetworkParticipantById(final String id) throws IOException {
        final NetworkParticipant networkParticipant = new NetworkParticipant().setId(id);
        return transact.select(networkParticipant);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public NetworkParticipant addNetworkParticipant(NetworkParticipant networkParticipant) throws IOException {
        //TODO: Need to relook at handling parse exception
        transact.insert(networkParticipant);
        return transact.select(networkParticipant);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public NetworkParticipant replaceNetworkParticipant(NetworkParticipant networkParticipant)
            throws IOException {
        transact.insert(networkParticipant);
        return networkParticipant;
    }
}
