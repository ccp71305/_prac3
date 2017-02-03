package com.inttra.mercury.persistence.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.connectors.db.mongo.ITransact;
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

  private static Codec<Document> DOCUMENT_CODEC = new DocumentCodec();
  private static final String MONGODB_Collection = "NetworkParticipant";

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
  public NetworkParticipant getNetworkParticipant(final UUID guid) throws IOException {
    final Document document = transact.getDocumentById(MONGODB_Collection, guid.toString());
    if (document != null) {
      final ObjectMapper mapper = new ObjectMapper(new BsonFactory());

      try (BasicOutputBuffer outputBuffer = new BasicOutputBuffer()) {
        try (BsonBinaryWriter writer = new BsonBinaryWriter(outputBuffer)) {
          final EncoderContext encoderContext = EncoderContext.builder()
              .isEncodingCollectibleDocument(true)
              .build();
          DOCUMENT_CODEC.encode(writer, document, encoderContext);
        }

        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(
            outputBuffer.toByteArray())) {
          return mapper.readValue(inputStream, NetworkParticipant.class);
        }
      }
    } else {
      return null;
    }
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
