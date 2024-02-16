package com.inttra.mercury.bl.elasticsearch.query;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;

public class GeoDistanceSerializer extends StdSerializer<GeoDistance> {

		private static final long serialVersionUID = 1L;

		public GeoDistanceSerializer() {
			this(null);
		}
		
		public GeoDistanceSerializer(Class<GeoDistance> clazz) {
			super(clazz);
		}
		
		@Override
		public void serialize(GeoDistance gd, JsonGenerator jg, SerializerProvider sp)
		throws IOException, JsonProcessingException {
			
			jg.writeStartObject();
			jg.writeStringField("distance", gd.getDistance());
			jg.writeObjectField(gd.getField(), gd.getCoordinates());
			jg.writeEndObject();
			
		}
}
