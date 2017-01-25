package com.inttra.mercury.persistence.impl;

import com.google.inject.Singleton;
import com.inttra.mercury.model.networkparticipant.INetworkParticipant;
import com.inttra.mercury.model.networkparticipant.impl.Address;
import com.inttra.mercury.model.networkparticipant.impl.Identifier;
import com.inttra.mercury.model.networkparticipant.impl.NetworkParticipant;
import com.inttra.mercury.persistence.INetworkParticipantDao;
import java.util.UUID;


@Singleton
public class NetworkParticipantDaoImpl implements INetworkParticipantDao {

  /**
   *
   * @param guid
   *
   * @return
   */
  public INetworkParticipant getNetworkParticipant(final UUID guid) {
    return new NetworkParticipant.Builder()
        .setId(guid)
        .setName("Jeff Corporation")
        .setIdentifier(new Identifier.Builder()
            .setType("A")
            .setCreatedBy("Jeffrey Getzin")
            .setValue("Fred")
            .build())
        .setAddress(new Address.Builder()
            .setCity("Parsippany")
            .setSubdivision("New Jersey")
            .setCountry("United States")
            .build())
        .build();
  }
}
