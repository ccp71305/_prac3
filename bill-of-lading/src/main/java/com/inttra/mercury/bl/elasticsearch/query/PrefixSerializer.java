package com.inttra.mercury.bl.elasticsearch.query;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;

public class PrefixSerializer extends StdSerializer<Prefix> {

	private static final long serialVersionUID = 1L;

	public PrefixSerializer() {
		this(null);
	}
	
	public PrefixSerializer(Class<Prefix> clazz) {
		super(clazz);
	}
	
	@Override
	public void serialize(Prefix prefix, JsonGenerator jg, SerializerProvider sp)
	throws IOException, JsonProcessingException {
		jg.writeStartObject();
		jg.writeFieldName("prefix");
		jg.writeStartObject();
		jg.writeObjectField(prefix.getName(), prefix.getValue());
		jg.writeEndObject();
		jg.writeEndObject();
	}

}
