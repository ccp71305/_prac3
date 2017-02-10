package com.inttra.mercury.persistence.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.persistence.ICountryDao;
import de.undercouch.bson4jackson.BsonFactory;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import org.bson.BsonBinaryReader;
import org.bson.BsonBinaryWriter;
import org.bson.Document;
import org.bson.codecs.Codec;
import org.bson.codecs.DecoderContext;
import org.bson.codecs.DocumentCodec;
import org.bson.codecs.EncoderContext;
import org.bson.io.BasicOutputBuffer;

public class CountryDaoImpl implements ICountryDao {

  private static Codec<Document> DOCUMENT_CODEC = new DocumentCodec();
  private static final String MONGODB_Collection = "Country";

  private ITransact transact = null;

  @Inject
  public CountryDaoImpl(ITransact transact) {
    this.transact = transact;
  }


  /**
   *
   * @param id
   *
   * @return
   */
  public Country getCountryById(final String id) throws IOException {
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
          return mapper.readValue(inputStream, Country.class);
        }
      }
    } else {
      return null;
    }
  }

  public Country addNewCountry(Country country) throws IOException {
    try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
      ObjectMapper mapper = new ObjectMapper(new BsonFactory());
      mapper.writeValue(outputStream, country);

      System.out.println(outputStream.toString());

      try (BsonBinaryReader bsonReader = new BsonBinaryReader(
          ByteBuffer.wrap(outputStream.toByteArray()))) {
        final Document document = DOCUMENT_CODEC
            .decode(bsonReader, DecoderContext.builder().build());

        transact.insertDocument(MONGODB_Collection, document);

        return country;
      }
    }
  }

  @Override
  public Country getCountry(String standardName) throws IOException {
    return null; // TODO: Implement this.
  }
}
