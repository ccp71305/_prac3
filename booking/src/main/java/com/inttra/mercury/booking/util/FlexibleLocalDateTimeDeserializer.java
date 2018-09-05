package com.inttra.mercury.booking.util;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;

/**
 * Deserialize date strings in either the ISO_DATE or ISO_DATE_TIME formats to a LocalDateTime. If
 * the time component is missing then 00:00:00 will be used.
 */
public class FlexibleLocalDateTimeDeserializer extends StdDeserializer<LocalDateTime> {

	private static final long serialVersionUID = 1L;

	public FlexibleLocalDateTimeDeserializer() {
		this(null);
	}
	
	public FlexibleLocalDateTimeDeserializer(Class<LocalDateTime> clazz) {
		super(clazz);
	}

	@Override
	public LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt)
			throws IOException, JsonProcessingException {
		try {
			return LocalDateTime.parse(p.getText(), DateTimeFormatter.ISO_DATE_TIME);
		}
		catch (Exception e) {
			return LocalDate.parse(p.getText(), DateTimeFormatter.ISO_DATE).atTime(0, 0);
		}
	}
	
	

}
