package com.inttra.mercury.booking.dynamodb;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import com.inttra.mercury.booking.util.QuantitySupport;

import java.io.IOException;

import javax.measure.Quantity;

public class QuantitySerializer extends StdSerializer<Quantity<?>> {

    private static final long serialVersionUID = 1L;

    public QuantitySerializer() {
        this(null);
    }

    public QuantitySerializer(Class<Quantity<?>> clazz) {
        super(clazz);
    }

    @Override
    public void serialize(Quantity<?> quantity, JsonGenerator jg, SerializerProvider sp) throws IOException {
        jg.writeString(QuantitySupport.toString(quantity));
    }


}
