package com.inttra.mercury.booking.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.amazonaws.util.StringInputStream;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.util.JsonSupport;


public class FlexibleLocalDateTimeDeserializerTest {

	@Test
	public void testWithTimeComponent() throws Exception {

		LocalDateTime localDateTime = LocalDateTime.parse("2018-01-01T12:34:00");
		String asString = String.format("\"%s\"", localDateTime.format(DateTimeFormatter.ISO_DATE_TIME));
		
		ObjectMapper om = JsonSupport.OBJECT_MAPPER;
		JsonParser jp = om.getFactory().createParser(new StringInputStream(asString));
		DeserializationContext ctx = om.getDeserializationContext();
		jp.nextToken();
		
		FlexibleLocalDateTimeDeserializer deserializer = new FlexibleLocalDateTimeDeserializer(LocalDateTime.class);
		LocalDateTime localDateTime1 = deserializer.deserialize(jp, ctx);
		
		Assert.assertNotNull(localDateTime1);
		Assert.assertEquals(localDateTime1, localDateTime);
	}
	
	@Test
	public void testWithoutTimeComponent() throws Exception {
		
		LocalDateTime localDateTime = LocalDateTime.parse("2018-01-01T00:00:00");
		String asString = String.format("\"2018-01-01\"", localDateTime.format(DateTimeFormatter.ISO_DATE));

		ObjectMapper om = JsonSupport.OBJECT_MAPPER;
		JsonParser jp = om.getFactory().createParser(new StringInputStream(asString));
		DeserializationContext ctx = om.getDeserializationContext();
		jp.nextToken();
		
		FlexibleLocalDateTimeDeserializer deserializer = new FlexibleLocalDateTimeDeserializer(LocalDateTime.class);
		LocalDateTime localDateTime1 = deserializer.deserialize(jp, ctx);
		
		Assert.assertNotNull(localDateTime1);
		Assert.assertEquals(localDateTime1, localDateTime);
}

}
