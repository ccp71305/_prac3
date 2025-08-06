package com.inttra.mercury.booking.lambda;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent.DynamodbStreamRecord;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.inttra.mercury.booking.TestSupport;

import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.dynamodb.DynamoSupport;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

public class HandlerSupportTest {

	@Test
	public void testExtractEvent() throws Exception {

		SNS sns = Mockito.mock(SNS.class);
		Mockito.when(sns.getMessage()).thenReturn(TestSupport.getResourceAsString("dynamo_lambda.json"));
		
		DynamodbEvent dynamoDbEvent = HandlerSupport.extractDynamoDbEvent(HandlerSupport.newObjectMapper(), sns);
		
		Assert.assertNotNull(dynamoDbEvent);
		Assert.assertNotNull(dynamoDbEvent.getRecords());
		Assert.assertEquals(dynamoDbEvent.getRecords().size(), 1);
		
		DynamodbStreamRecord dynamoDbRecord = dynamoDbEvent.getRecords().get(0);
		
		Assert.assertNotNull(dynamoDbRecord);
		Assert.assertNotNull(dynamoDbRecord.getDynamodb());
		Assert.assertNotNull(dynamoDbRecord.getEventName());
		Assert.assertNotNull(dynamoDbRecord.getDynamodb().getApproximateCreationDateTime());
		Assert.assertNotNull(dynamoDbRecord.getDynamodb().getKeys());
		
	}


	@Test
	public void testGetenvWithMissingValue() {
		String key = "MISSING_ENV";
		Integer result = HandlerSupport.getenv(key, Integer::parseInt, 42);
		Assert.assertEquals(result, Integer.valueOf(42));
	}

	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testGetenvThrowsIfMissing() {
		String key = "MISSING_ENV_2";
		HandlerSupport.getenv(key, Integer::parseInt);
	}

	@Test
	public void testConfigureLogging() {
		// Should not throw
		HandlerSupport.configureLogging();
	}

	@Test
	public void testNewObjectMapper() {
		Assert.assertNotNull(HandlerSupport.newObjectMapper());
	}

	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testNewBookingDetailDaoThrowsIfMissingEnv() {
		setEnv("dynamoDbEnvironment", null);
		HandlerSupport.newBookingDetailDao();
	}



	@Test
	public void testGetSNSClient() {
		Assert.assertNotNull(HandlerSupport.getSNSClient());
	}

	// Helper to set env vars for the test JVM (works with SystemLambda or similar)
	private void setEnv(String key, String value) {
		try {
			java.util.Map<String, String> env = System.getenv();
			java.lang.reflect.Field field = env.getClass().getDeclaredField("m");
			field.setAccessible(true);
			@SuppressWarnings("unchecked")
			java.util.Map<String, String> writableEnv = (java.util.Map<String, String>) field.get(env);
			if (value == null) {
				writableEnv.remove(key);
			} else {
				writableEnv.put(key, value);
			}
		} catch (Exception e) {
			// Ignore for test
		}
	}
	
}
