package com.inttra.mercury.persistence.impl;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.persistence.INetworkParticipantDao;

import java.io.IOException;
import java.text.ParseException;


@Singleton
public class NetworkParticipantDaoImpl implements INetworkParticipantDao {

  private ITransact<NetworkParticipant> transact = null;

  @Inject
  public NetworkParticipantDaoImpl(ITransact<NetworkParticipant> transact) {
    this.transact = transact;
  }


  /**
   *
   * @param id
   *
   * @return
   */
  public NetworkParticipant getNetworkParticipantById(final String id) throws IOException, ParseException {
    final NetworkParticipant networkParticipant = new NetworkParticipant().setId(id);
    return transact.select(networkParticipant);
  }

  public void addNetworkParticipant(NetworkParticipant networkParticipant) throws IOException {
    transact.insert(networkParticipant);
  }

  @Override
  public NetworkParticipant replaceNetworkParticipant(NetworkParticipant networkParticipant)
      throws IOException {
    transact.insert(networkParticipant);
    return networkParticipant;
  }
}
