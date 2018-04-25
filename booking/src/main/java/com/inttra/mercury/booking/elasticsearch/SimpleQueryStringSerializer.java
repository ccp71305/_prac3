package com.inttra.mercury.booking.elasticsearch;

import java.io.IOException;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

public class SimpleQueryStringSerializer extends StdSerializer<SimpleQueryString> {

	private static final long serialVersionUID = 1L;

	public SimpleQueryStringSerializer() {
		this(null);
	}
	
	public SimpleQueryStringSerializer(Class<SimpleQueryString> clazz) {
		super(clazz);
	}
	
	@Override
	public void serialize(SimpleQueryString simpleQueryString, JsonGenerator jg, SerializerProvider sp)
	throws IOException, JsonProcessingException {
		jg.writeStartObject();
		jg.writeFieldName("simple_query_string");
		jg.writeStartObject();
		jg.writeStringField("query", simpleQueryString.getQuery());
		jg.writeObjectField("fields", simpleQueryString.getFields());
		jg.writeBooleanField("analyze_wildcard", true);
		jg.writeEndObject();
		jg.writeEndObject();
	}


}
