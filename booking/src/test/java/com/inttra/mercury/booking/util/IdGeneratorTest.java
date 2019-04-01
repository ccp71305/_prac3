package com.inttra.mercury.booking.util;

import com.inttra.mercury.booking.config.BookingConfig;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class IdGeneratorTest {
	
	private static final Random random = new Random();

	@Test
	public void testExtractTimestampFixedValues() {
		// Random task Ids range from 1 to 256 as that is upper bound limit for number of tasks
		long[] randomIds = {
				1L,
				23L,
				255L,
				43L,
				201L,
				17L
		};
		
		testExtractTimestamp(randomIds);
		
	}
	
	@Test
	public void testExtractTimestampRandomValues() {
		
		long[] randomIds = new long[100000];
		for (int i = 0, len = randomIds.length; i < len; i++) {
			randomIds[i] = random.nextLong();
		}
		
		testExtractTimestamp(randomIds);
		
	}
	
	private void testExtractTimestamp(long[] randomIds) {
		
		for (int i = 0, len = randomIds.length; i < len; i++) {

			Long randomId = randomIds[i];

			TaskIdGenerator taskIdGenerator = Mockito.mock(TaskIdGenerator.class);

			Mockito.when(taskIdGenerator.getRandomId()).thenReturn(randomId);

			IdGenerator idGenerator = new IdGenerator(taskIdGenerator, null, null);

			long currentTimestamp = System.currentTimeMillis();

			String uniqueId = idGenerator.getUniqueId(currentTimestamp, null);

			long extractedTimestamp = IdGenerator.extractTimestamp(uniqueId);

			Assert.assertEquals(extractedTimestamp, currentTimestamp, String.format("randomId is %d", randomId));
			
		}
	}

	@Test
	public void testSmallInttraRef() {
		TaskIdGenerator taskIdGenerator = Mockito.mock(TaskIdGenerator.class);

		Map<String, List<String>> inttraRefConfig = new HashMap<>();
		inttraRefConfig.put("carrierCompanyIds", Collections.singletonList("888999"));
		BookingConfig bookingConfig = Mockito.mock(BookingConfig.class);
		Mockito.when(bookingConfig.getInttraRefConfig()).thenReturn(inttraRefConfig);
		IdGenerator idGenerator = new IdGenerator(taskIdGenerator, bookingConfig, null);

		long currentTimeStamp = System.currentTimeMillis();
		String uniqueIdSmall = idGenerator.getUniqueId(currentTimeStamp, "888999");
		String uniqueIdLarge = idGenerator.getUniqueId(currentTimeStamp, null);
		Assert.assertTrue(uniqueIdLarge.length() - uniqueIdSmall.length() < 4);
	}
}
