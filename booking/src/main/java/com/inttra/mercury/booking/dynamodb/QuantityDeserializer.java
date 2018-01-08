package com.inttra.mercury.booking.dynamodb;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.inttra.mercury.booking.util.QuantitySupport;

import java.io.IOException;

import javax.measure.Quantity;


public class QuantityDeserializer extends StdDeserializer<Quantity<?>> {

    private static final long serialVersionUID = 1L;

    public QuantityDeserializer() {
        this(null);
    }

    public QuantityDeserializer(Class<Quantity<?>> clazz) {
        super(clazz);
    }

    @Override
    public Quantity<?> deserialize(JsonParser jp, DeserializationContext dc) throws IOException, JsonProcessingException {
        return QuantitySupport.fromString(jp.getText());
    }

}
