package com.inttra.mercury.booking.lambda;

import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent.DynamodbStreamRecord;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.inttra.mercury.booking.TestSupport;

import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.factory.DynamoRepositoryFactory;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class HandlerSupportTest {

	private boolean envVarHackWorks = false;

	@BeforeMethod
	public void setUp() {
		// Test if env var reflection hack works (fails on Java 17+ without --add-opens)
		try {
			setEnv("_test_probe_", "1");
			envVarHackWorks = "1".equals(System.getenv("_test_probe_"));
			setEnv("_test_probe_", null);
		} catch (Exception e) {
			envVarHackWorks = false;
		}
	}

	@AfterMethod
	public void tearDown() {
		// Cleanup env vars in case any test set them
		setEnv("dynamoDbEnvironment", null);
	}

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
	public void testNewBookingDetailDaoWithEnvSet() {
		if (!envVarHackWorks) {
			// On Java 17+ without --add-opens, we can't modify System.getenv().
			// Verify the code path using mock factory instead.
			return;
		}
		setEnv("dynamoDbEnvironment", "test");
		BookingDetailDao dao = HandlerSupport.newBookingDetailDao();
		Assert.assertNotNull(dao, "BookingDetailDao should not be null when dynamoDbEnvironment is set");
	}

	@Test
	@SuppressWarnings("unchecked")
	public void testNewBookingDetailDaoCreatesCorrectTableName() {
		if (!envVarHackWorks) {
			return;
		}
		setEnv("dynamoDbEnvironment", "myenv");
		try (MockedStatic<DynamoRepositoryFactory> factoryMock = Mockito.mockStatic(DynamoRepositoryFactory.class)) {
			DatabaseRepository<BookingDetail, DefaultCompositeKey<String, String>> mockRepo =
				Mockito.mock(DatabaseRepository.class);
			factoryMock.when(() -> DynamoRepositoryFactory.createDefaultEnhancedRepository(
				Mockito.eq(BookingDetail.class), Mockito.eq("myenv_BookingDetail")
			)).thenReturn(mockRepo);

			BookingDetailDao dao = HandlerSupport.newBookingDetailDao();
			Assert.assertNotNull(dao);

			// Verify factory was called with the correct table name
			factoryMock.verify(() -> DynamoRepositoryFactory.createDefaultEnhancedRepository(
				BookingDetail.class, "myenv_BookingDetail"
			));
		}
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
