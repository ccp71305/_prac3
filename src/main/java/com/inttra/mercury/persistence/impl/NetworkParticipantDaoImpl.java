package com.inttra.mercury.persistence.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Singleton;
import com.inttra.mercury.connectors.db.mongo.Transact;
import com.inttra.mercury.model.networkparticipant.Address;
import com.inttra.mercury.model.networkparticipant.Identifier;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.persistence.INetworkParticipantDao;
import de.undercouch.bson4jackson.BsonFactory;
import org.bson.*;
import org.bson.codecs.Codec;
import org.bson.codecs.DecoderContext;
import org.bson.codecs.DocumentCodec;
import org.bson.codecs.EncoderContext;
import org.bson.io.BasicOutputBuffer;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.UUID;


@Singleton
public class NetworkParticipantDaoImpl implements INetworkParticipantDao {

  private static Codec<Document> DOCUMENT_CODEC = new DocumentCodec();

  private static final String MONGODB_Collection="NetworkParticipant";
  private static Transact transact = null;

  private static void initialize() {
    transact = new Transact();
  }

  static {
      initialize();
  }

  /**
   *
   * @param guid
   *
   * @return
   */
  public NetworkParticipant getNetworkParticipant(final UUID guid) {
    /*return new NetworkParticipant.Builder()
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
        .build();*/
    Document document = transact.getDocumentById(MONGODB_Collection, guid.toString());

    ObjectMapper mapper = new ObjectMapper(new BsonFactory());

      BasicOutputBuffer outputBuffer = new BasicOutputBuffer();
      BsonBinaryWriter writer = new BsonBinaryWriter(outputBuffer);
      DOCUMENT_CODEC.encode(writer, document, EncoderContext.builder().isEncodingCollectibleDocument(true).build());
      ByteArrayInputStream bais =  new ByteArrayInputStream(outputBuffer.toByteArray());

      NetworkParticipant np = null;
      try {
          np = mapper.readValue(bais, NetworkParticipant.class);
      } catch (IOException e) {
          e.printStackTrace();
      }
      System.out.println(np.getId());

      return np;

  }

  public int addNetworkParticipant(NetworkParticipant networkParticipant) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectMapper mapper = new ObjectMapper(new BsonFactory());
        mapper.writeValue(baos, networkParticipant);

    /*
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        NetworkParticipant np = mapper.readValue(bais, NetworkParticipant.class);
        System.out.println(np.getId());
    */

      System.out.println(baos.toString());

      BsonBinaryReader bsonReader = new BsonBinaryReader(ByteBuffer.wrap(baos.toByteArray()));
      Document document = DOCUMENT_CODEC.decode(bsonReader, DecoderContext.builder().build());

      transact.insertDocument(MONGODB_Collection, document);

      return 0;
  }
}
