package com.inttra.mercury.persistence.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.persistence.INetworkParticipantDao;
import de.undercouch.bson4jackson.BsonFactory;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import org.bson.BsonBinaryReader;
import org.bson.Document;
import org.bson.codecs.DecoderContext;


@Singleton
public class NetworkParticipantDaoImpl extends AbstractDao<NetworkParticipant> implements INetworkParticipantDao {
  private static final String MONGODB_Collection = "NetworkParticipant";

  @Inject
  public NetworkParticipantDaoImpl(ITransact transact) {
    super(transact);
  }

  @Override
  String getCollection() {
    return MONGODB_Collection;
  }

  /**
   *
   * @param id
   *
   * @return
   */
  public NetworkParticipant getNetworkParticipantById(final String id) throws IOException {
    return getItemById(id, NetworkParticipant.class);
  }

  public int addNetworkParticipant(NetworkParticipant networkParticipant) throws IOException {
    try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
      ObjectMapper mapper = new ObjectMapper(new BsonFactory());
      mapper.writeValue(outputStream, networkParticipant);

    /*
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        NetworkParticipant np = mapper.readValue(bais, NetworkParticipant.class);
        System.out.println(np.getId());
    */

      System.out.println(outputStream.toString());

      try (BsonBinaryReader bsonReader = new BsonBinaryReader(
          ByteBuffer.wrap(outputStream.toByteArray()))) {
        final Document document = DOCUMENT_CODEC
            .decode(bsonReader, DecoderContext.builder().build());

        transact.insertDocument(MONGODB_Collection, document);

        return 0;
      }
    }
  }

  @Override
  public NetworkParticipant replaceNetworkParticipant(NetworkParticipant networkParticipant)
      throws IOException {
    try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
      ObjectMapper mapper = new ObjectMapper(new BsonFactory());
      mapper.writeValue(outputStream, networkParticipant);

      try (BsonBinaryReader bsonReader = new BsonBinaryReader(
          ByteBuffer.wrap(outputStream.toByteArray()))) {
        final Document document = DOCUMENT_CODEC
            .decode(bsonReader, DecoderContext.builder().build());

        transact.insertDocument(MONGODB_Collection, document);

        return networkParticipant;
      }
    }
  }
}
