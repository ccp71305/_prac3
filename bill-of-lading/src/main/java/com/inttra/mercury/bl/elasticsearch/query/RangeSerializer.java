package com.inttra.mercury.bl.elasticsearch.query;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;

@SuppressWarnings("rawtypes")
public class RangeSerializer extends StdSerializer<Range> {

	private static final long serialVersionUID = 1L;

	public RangeSerializer() {
		this(null);
	}
	
	public RangeSerializer(Class<Range> clazz) {
		super(clazz);
	}
	
	@Override
	public void serialize(Range range, JsonGenerator jg, SerializerProvider sp)
	throws IOException, JsonProcessingException {
		jg.writeStartObject();
		jg.writeFieldName("range");
		jg.writeStartObject();
		jg.writeFieldName(range.getName());
		jg.writeStartObject();
		if (range.getGte() != null) {
			jg.writeObjectField("gte", range.getGte());
		}
		if (range.getLte() != null) {
			jg.writeObjectField("lte", range.getLte());
		}
		jg.writeEndObject();
		jg.writeEndObject();
		jg.writeEndObject();
	}


}
