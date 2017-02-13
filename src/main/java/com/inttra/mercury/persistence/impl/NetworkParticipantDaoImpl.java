package com.inttra.mercury.persistence.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.persistence.INetworkParticipantDao;
import de.undercouch.bson4jackson.BsonFactory;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.UUID;
import org.bson.BsonBinaryReader;
import org.bson.BsonBinaryWriter;
import org.bson.Document;
import org.bson.codecs.Codec;
import org.bson.codecs.DecoderContext;
import org.bson.codecs.DocumentCodec;
import org.bson.codecs.EncoderContext;
import org.bson.io.BasicOutputBuffer;


@Singleton
public class NetworkParticipantDaoImpl implements INetworkParticipantDao {

  private ITransact transact = null;

  @Inject
  public NetworkParticipantDaoImpl(ITransact transact) {
    this.transact = transact;
  }


  /**
   *
   * @param guid
   *
   * @return
   */
  public NetworkParticipant getNetworkParticipant(final String guid) throws IOException {
    final NetworkParticipant networkParticipant = new NetworkParticipant().setId(guid);
    return (NetworkParticipant) transact.select(networkParticipant);
  }

  public int addNetworkParticipant(NetworkParticipant networkParticipant) throws IOException {
    transact.insert(networkParticipant);
    return 0;
  }

  @Override
  public NetworkParticipant replaceNetworkParticipant(NetworkParticipant networkParticipant)
      throws IOException {
    transact.insert(networkParticipant);
    return networkParticipant;
  }
}
