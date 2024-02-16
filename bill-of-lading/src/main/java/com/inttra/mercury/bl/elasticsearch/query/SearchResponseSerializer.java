package com.inttra.mercury.bl.elasticsearch.query;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;

public class SearchResponseSerializer extends StdSerializer<SearchResponse> {

	private static final long serialVersionUID = 1L;

	public SearchResponseSerializer() {
		this(null);
	}
	
	public SearchResponseSerializer(Class<SearchResponse> clazz) {
		super(clazz);
	}

	@Override
	public void serialize(SearchResponse value, JsonGenerator gen, SerializerProvider provider) throws IOException {
		gen.writeStartObject();
		gen.writeNumberField("total", value.getTotal());
		gen.writeNumberField("size", value.getSize());
		gen.writeNumberField("from", value.getFrom());
		if (value.getSummary() != null) {
			gen.writeObjectField("summary", value.getSummary());
		}
		gen.writeFieldName("results");
		gen.writeStartArray();
		if (value.getResults() != null) {
			gen.writeRaw(value.getResults());
		}
		gen.writeEndArray();
		gen.writeEndObject();
		
	}
	
	

}
