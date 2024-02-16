package com.inttra.mercury.bl.elasticsearch.query;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;

public class HasChildSerializer extends StdSerializer<HasChild> {

	private static final long serialVersionUID = 1L;

	public HasChildSerializer() {
		this(null);
	}
	
	public HasChildSerializer(Class<HasChild> clazz) {
		super(clazz);
	}

	@Override
	public void serialize(HasChild hc, JsonGenerator jg, SerializerProvider sp) throws IOException {
		jg.writeStartObject();
		jg.writeObjectField("type", hc.getType());
		jg.writeObjectFieldStart("query");
		jg.writeObjectField("bool", hc.getBool());
		jg.writeEndObject();
		jg.writeEndObject();
	}
	
	

}
