package com.inttra.mercury.bl.elasticsearch.query;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;
import java.util.Map;

public class QuerySerializer extends StdSerializer<Query> {

	private static final long serialVersionUID = 1L;

	public QuerySerializer() {
		this(null);
	}
	
	public QuerySerializer(Class<Query> clazz) {
		super(clazz);
	}
	
	@Override
	public void serialize(Query query, JsonGenerator jg, SerializerProvider sp)
	throws IOException, JsonProcessingException {
		jg.writeStartObject();
		jg.writeBooleanField("_source", true);
		jg.writeNumberField("from", query.getFrom());
		jg.writeNumberField("size", query.getSize());
		if (query.getScriptFields() != null && query.getScriptFields().size() > 0) {
			jg.writeFieldName("script_fields");
			jg.writeStartObject();
			for (Map.Entry<String, Script> me : query.getScriptFields().entrySet()) {
				jg.writeFieldName(me.getKey());
				jg.writeStartObject();
				jg.writeObjectField("script", me.getValue());
				jg.writeEndObject();
			}
			jg.writeEndObject();
		}
		if (query.getSort() != null) {
			jg.writeObjectField("sort", query.getSort());
		}
		if (query.getAggs() != null && query.getAggs().size() > 0) {
			jg.writeFieldName("aggs");
			jg.writeStartObject();
			for (Map.Entry<String, Aggregation> me : query.getAggs().entrySet()) {
				jg.writeFieldName(me.getKey());
				jg.writeStartObject();
				jg.writeObjectField(me.getValue().getAggregationType(), me.getValue());
				jg.writeEndObject();
			}
			jg.writeEndObject();
		}
		jg.writeFieldName("query");
		jg.writeStartObject();
		if (query.getBool() != null) {
			jg.writeObjectField("bool", query.getBool());
		}
		if (query.getMultiMatch() != null) {
			jg.writeObjectField("multi_match", query.getMultiMatch());
		}
		if (query.getNested() != null) {
			jg.writeObjectField("nested", query.getNested());
		}
		if (query.getHasChild() != null) {
			jg.writeObjectField("has_child", query.getHasChild());
		}
		if (query.getSimpleQueryString() != null) {
			jg.writeObjectField("simple_query_string", query.getHasChild());
		}
		jg.writeEndObject();
	}

}
