package com.inttra.mercury.util;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public final class JsonSupport {

	public static final ObjectMapper newObjectMapper() {
		ObjectMapper om = new ObjectMapper();
		configureObjectMapper(om);
		return om;
	}
	
	public static final void configureObjectMapper(ObjectMapper om) {
		om.registerModule(new Jdk8Module());
		om.registerModule(new JavaTimeModule());
		om.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
		om.configure(DeserializationFeature.ADJUST_DATES_TO_CONTEXT_TIME_ZONE, false);
		om.setSerializationInclusion(Include.NON_NULL);
	}
	
	public static final String toJson(ObjectMapper om, Object o) throws Exception {
		return om.writeValueAsString(o);
	}

}