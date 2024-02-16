package com.inttra.mercury.bl.elasticsearch.query;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;

public class FieldSortSpecSerializer extends StdSerializer<FieldSortSpec> {

		private static final long serialVersionUID = 1L;

		public FieldSortSpecSerializer() {
			this(null);
		}
		
		public FieldSortSpecSerializer(Class<FieldSortSpec> clazz) {
			super(clazz);
		}
		
		@Override
		public void serialize(FieldSortSpec sortSpec, JsonGenerator jg, SerializerProvider sp)
		throws IOException, JsonProcessingException {
			if (sortSpec.getSortOrder() == null && sortSpec.getSortMode() == null) {
				// just write the field
				jg.writeString(sortSpec.getField());
			}
			else {
				jg.writeStartObject();
				jg.writeObjectFieldStart(sortSpec.getField());
				if (sortSpec.getSortOrder() != null) {
					jg.writeStringField("order", String.valueOf(sortSpec.getSortOrder()));
				}
				if (sortSpec.getSortMode() != null) {
					jg.writeStringField("mode", String.valueOf(sortSpec.getSortMode()));
				}
				jg.writeEndObject();
				jg.writeEndObject();
			}

		}
}
