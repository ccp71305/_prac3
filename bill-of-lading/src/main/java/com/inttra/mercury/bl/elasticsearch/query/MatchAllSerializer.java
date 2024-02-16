package com.inttra.mercury.bl.elasticsearch.query;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;

@SuppressWarnings("rawtypes")
public class MatchAllSerializer extends StdSerializer<MatchAll> {

	private static final long serialVersionUID = 1L;

	public MatchAllSerializer() {
		this(null);
	}
	
	public MatchAllSerializer(Class<MatchAll> clazz) {
		super(clazz);
	}
	
	@Override
	public void serialize(MatchAll ma, JsonGenerator jg, SerializerProvider sp) throws IOException, JsonProcessingException {
		
		jg.writeStartObject();
		jg.writeObjectFieldStart("match_all");
		if (ma.getBoost() != null) {
			jg.writeObjectField("boost", ma.getBoost());
		}
		jg.writeEndObject();
		jg.writeEndObject();
	}
}
