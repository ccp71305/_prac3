package com.inttra.mercury.persistence.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.connectors.db.mongo.ITransact;
import de.undercouch.bson4jackson.BsonFactory;
import org.bson.BsonBinaryReader;
import org.bson.BsonBinaryWriter;
import org.bson.Document;
import org.bson.codecs.Codec;
import org.bson.codecs.DecoderContext;
import org.bson.codecs.DocumentCodec;
import org.bson.codecs.EncoderContext;
import org.bson.io.BasicOutputBuffer;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;


abstract class AbstractDao<T> {
    protected Codec<Document> DOCUMENT_CODEC = new DocumentCodec();

    protected ITransact transact = null;

    @Inject
    AbstractDao(ITransact transact) {
        this.transact = transact;
    }

    abstract String getCollection();

    protected T getItemById(final String id, final Class<T> clasz) throws IOException {
        final Document document = transact.getDocumentById(getCollection(), id);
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
                    return mapper.readValue(inputStream, clasz);
                }
            }
        } else {
            return null;
        }
    }


    protected T addNewItem(T item) throws IOException {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            ObjectMapper mapper = new ObjectMapper(new BsonFactory());
            mapper.writeValue(outputStream, item);

            System.out.println(outputStream.toString());

            try (BsonBinaryReader bsonReader = new BsonBinaryReader(
                    ByteBuffer.wrap(outputStream.toByteArray()))) {
                final Document document = DOCUMENT_CODEC
                        .decode(bsonReader, DecoderContext.builder().build());

                transact.insertDocument(getCollection(), document);

                return item;
            }
        }
    }
}
