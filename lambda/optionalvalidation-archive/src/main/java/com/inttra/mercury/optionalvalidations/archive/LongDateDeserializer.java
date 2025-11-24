package com.inttra.mercury.optionalvalidations.archive;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.JsonTokenId;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;

import java.io.IOException;
import java.util.Date;

public class LongDateDeserializer extends StdDeserializer<Date> {

    private static final long serialVersionUID = 1L;

    public LongDateDeserializer() {
        this(null);
    }

    public LongDateDeserializer(Class<Date> clazz) {
        super(clazz);
    }

    @Override
    public Date deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
        int currentTokenId = p.getCurrentTokenId();
        switch (currentTokenId) {
            case JsonTokenId.ID_NUMBER_INT:
                return new Date(Long.parseLong(p.getText()));
            case JsonTokenId.ID_NUMBER_FLOAT:
                return new Date(new Double(p.getText()).longValue());
            default:
                return null;
        }
    }


}

