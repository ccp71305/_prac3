package com.inttra.mercury.booking.elasticsearch;

import java.io.IOException;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

@SuppressWarnings("rawtypes")
public class TermSerializer extends StdSerializer<Term> {

	private static final long serialVersionUID = 1L;

	public TermSerializer() {
		this(null);
	}
	
	public TermSerializer(Class<Term> clazz) {
		super(clazz);
	}
	
	@Override
	public void serialize(Term term, JsonGenerator jg, SerializerProvider sp)
	throws IOException, JsonProcessingException {
		jg.writeStartObject();
		jg.writeFieldName("term");
		jg.writeStartObject();
		jg.writeObjectField(term.getName(), term.getValue());
		jg.writeEndObject();
		jg.writeEndObject();
	}

}
