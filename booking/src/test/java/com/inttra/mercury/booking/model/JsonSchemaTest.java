package com.inttra.mercury.booking.model;

import com.fasterxml.jackson.module.jsonSchema.JsonSchema;
import com.fasterxml.jackson.module.jsonSchema.JsonSchemaGenerator;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineMessage;
import com.inttra.mercury.util.JsonSupport;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.testng.Assert;
import org.testng.annotations.Test;

public class JsonSchemaTest {

	public static final String LATEST_SCHEMA = "canary/20180829/schema.json";

	public static final String[] ALL_VERSIONS = { "20180829" };
	
	private static final List<JsonSchema> generateSchema() throws Exception {

		Class<?>[] clazzes = new Class[] {
				BookingRequestContract.class,
				ConfirmPendingMessage.class,
				DeclineMessage.class,
				CancelMessage.class
		};
		
		JsonSchemaGenerator schemaGenerator = new JsonSchemaGenerator(JsonSupport.OBJECT_MAPPER);
		
		List<JsonSchema> schemas = new ArrayList<JsonSchema>();
		for (Class<?> clazz : clazzes) {
			schemas.add(schemaGenerator.generateSchema(clazz));
		}
		
		return schemas;
	}
	
	private static final String format(List<JsonSchema> jsonSchemas) throws Exception {
		return JsonSupport.OBJECT_MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(jsonSchemas);
	}
	
	@Test(groups = { "canary" })
	public void testCurrentSchemaVsLatest() throws Exception {		
		
		String actualSchemas = format(generateSchema());
		
		String expectedSchemas = TestSupport.getResourceAsString(LATEST_SCHEMA).trim();
		
		Assert.assertEquals(actualSchemas, expectedSchemas, StringUtils.difference(actualSchemas, expectedSchemas));
		
	}

	@Test(groups = { "canary" })
	public void testDeserializeRequest() throws Exception {
		for (String version : ALL_VERSIONS) {
			TestSupport.getJsonResource(String.format("canary/%s/Request.json", version), BookingRequestContract.class);
		}
	}

	@Test(groups = { "canary" })
	public void testDeserializeConfirm() throws Exception {
		for (String version : ALL_VERSIONS) {
			TestSupport.getJsonResource(String.format("canary/%s/Confirm.json", version), ConfirmPendingMessage.class);
		}
	}

	@Test(groups = { "canary" })
	public void testDeserializePending() throws Exception {
		for (String version : ALL_VERSIONS) {
			TestSupport.getJsonResource(String.format("canary/%s/Pending.json", version), ConfirmPendingMessage.class);
		}
	}

	@Test(groups = { "canary" })
	public void testDeserializeDecline() throws Exception {
		for (String version : ALL_VERSIONS) {
			TestSupport.getJsonResource(String.format("canary/%s/Decline.json", version), ConfirmPendingMessage.class);
		}
	}

	public static void main(String[] args) throws Exception {
		System.out.println(format(generateSchema()));
	}
	
}
