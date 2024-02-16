package com.inttra.mercury.bl.elasticsearch.query;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;

public class SortSerializer extends StdSerializer<Sort> {

	private static final long serialVersionUID = 1L;

	public SortSerializer() {
		this(null);
	}
	
	public SortSerializer(Class<Sort> clazz) {
		super(clazz);
	}
	
	@Override
	public void serialize(Sort sort, JsonGenerator jg, SerializerProvider sp)
	throws IOException, JsonProcessingException {
		if (sort.getScriptSortSpec() != null) {
			jg.writeStartObject();
			jg.writeObjectField("_script", sort.getScriptSortSpec());
			jg.writeEndObject();
		}
		else {
			jg.writeObject(sort.getFieldSortSpecs());
		}
	}

}
