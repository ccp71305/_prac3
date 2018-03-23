package com.inttra.mercury.booking.elasticsearch;

import java.io.IOException;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

public class ExistsSerializer extends StdSerializer<Exists> {

	private static final long serialVersionUID = 1L;

	public ExistsSerializer() {
		this(null);
	}
	
	public ExistsSerializer(Class<Exists> clazz) {
		super(clazz);
	}
	
	@Override
	public void serialize(Exists exists, JsonGenerator jg, SerializerProvider sp)
	throws IOException, JsonProcessingException {
		jg.writeStartObject();
		jg.writeObjectFieldStart("exists");
		jg.writeStringField("field", exists.getField());
		jg.writeEndObject();
		jg.writeEndObject();
	}

}
