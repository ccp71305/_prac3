package com.inttra.mercury.booking.elasticsearch;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;

public class NestedSerializer extends StdSerializer<Nested> {
    
    private static final long serialVersionUID = 1L;
    
    public NestedSerializer(){
        this(null);        
    }
    
    public NestedSerializer(Class<Nested> clazz){
        super(clazz);
    }
    
    @Override
    public void serialize(Nested nested, JsonGenerator jg, SerializerProvider sp) throws IOException, JsonProcessingException {
        jg.writeStartObject();
        jg.writeFieldName("nested");
        jg.writeStartObject();
        jg.writeObjectField("path", nested.getPath());
        if (nested.getQuery() != null) {
            jg.writeObjectField("query", nested.getQuery());
        }        
        jg.writeEndObject();
        jg.writeEndObject();
    }
}
