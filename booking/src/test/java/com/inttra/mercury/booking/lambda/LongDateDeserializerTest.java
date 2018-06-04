package com.inttra.mercury.booking.lambda;

import java.util.Date;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.inttra.mercury.util.JsonSupport;

import lombok.Data;

public class LongDateDeserializerTest {

	@Data
	private static final class TestClass {
		@JsonProperty
		private Date dateField;
	}
	
	private ObjectMapper newObjectMapper() {
		ObjectMapper objectMapper = new ObjectMapper();
		objectMapper.configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES, true);
		SimpleModule module = new SimpleModule();
		module.addDeserializer(Date.class, new LongDateDeserializer());
		objectMapper.registerModule(module);
		return objectMapper;
	}
	
	@Test
	public void testDeserializeLong() {
		String json = "{\"dateField\":1000000}";
		TestClass deserialized = JsonSupport.fromJson(newObjectMapper(), json, TestClass.class);
		Assert.assertNotNull(deserialized);
		Assert.assertNotNull(deserialized.getDateField());
		Assert.assertEquals(deserialized.getDateField(), new Date(1000000));
	}
	
	@Test
	public void testDeserializeFloat() {
		String json = "{\"dateField\":1000000.0}";
		TestClass deserialized = JsonSupport.fromJson(newObjectMapper(), json, TestClass.class);
		Assert.assertNotNull(deserialized);
		Assert.assertNotNull(deserialized.getDateField());
		Assert.assertEquals(deserialized.getDateField(), new Date(1000000));
	}

}
