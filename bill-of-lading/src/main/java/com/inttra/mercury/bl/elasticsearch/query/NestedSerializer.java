package com.inttra.mercury.bl.elasticsearch.query;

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
    public void serialize(Nested nested, JsonGenerator jsonGenerator, SerializerProvider provider) throws IOException, JsonProcessingException {
        jsonGenerator.writeStartObject();
        jsonGenerator.writeFieldName("nested");
        jsonGenerator.writeStartObject();
        jsonGenerator.writeObjectField("path", nested.getPath());
        if (nested.getQuery() != null) {
            jsonGenerator.writeObjectField("query", nested.getQuery());
        }        
        jsonGenerator.writeEndObject();
        jsonGenerator.writeEndObject();
    }
}
