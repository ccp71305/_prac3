package com.inttra.mercury.persistence.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.model.location.Location;
import com.inttra.mercury.persistence.ILocationDao;
import de.undercouch.bson4jackson.BsonFactory;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Set;
import org.bson.BsonBinaryReader;
import org.bson.BsonBinaryWriter;
import org.bson.Document;
import org.bson.codecs.Codec;
import org.bson.codecs.DecoderContext;
import org.bson.codecs.DocumentCodec;
import org.bson.codecs.EncoderContext;
import org.bson.io.BasicOutputBuffer;


@Singleton
public class LocationDaoImpl implements ILocationDao {

  private static Codec<Document> DOCUMENT_CODEC = new DocumentCodec();
  private static final String MONGODB_Collection = "Location";

  private ITransact transact = null;

  @Inject
  public LocationDaoImpl(ITransact transact) {
    this.transact = transact;
  }


  /**
   *
   * @param id
   *
   * @return
   */
  public Location getLocationById(final String id) throws IOException {
    final Document document = transact.getDocumentById(MONGODB_Collection, id.toString());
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
          return mapper.readValue(inputStream, Location.class);
        }
      }
    } else {
      return null;
    }
  }

  @Override
  public Set<Location> getLocations(String standardName, Integer perPage, String sort,
      String countryReference) throws IOException {
    return null; // TODO: Implement this.
  }

  public Location addNewLocation(Location location) throws IOException {
    try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
      ObjectMapper mapper = new ObjectMapper(new BsonFactory());
      mapper.writeValue(outputStream, location);

      System.out.println(outputStream.toString());

      try (BsonBinaryReader bsonReader = new BsonBinaryReader(
          ByteBuffer.wrap(outputStream.toByteArray()))) {
        final Document document = DOCUMENT_CODEC
            .decode(bsonReader, DecoderContext.builder().build());

        transact.insertDocument(MONGODB_Collection, document);

        return location;
      }
    }
  }

  @Override
  public Location updateExistingLocation(String id, Location location) throws IOException {
    return null; // TODO: Implement thos.
  }
}