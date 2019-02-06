package com.inttra.mercury.booking.util;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.inttra.mercury.booking.config.BookingConfig;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

public class IdGeneratorTest {
	
	private static final Random random = new Random();

	@Test(enabled = false)
	public void testExtractTimestampFixedValues() {
		
		long[] randomIds = { 
				7900220534515753325L, // bit 45/44/43 set
				7900202942329708909L, // bit 45/43 set
				7900194146236686701L, // bit 45 set
				7900185350143664493L, // bit 44/43 set
				7900167757957620077L, // bit 43 set
				7900172156004131181L, // bit 43/42 set
				7900175746596790637L, // bits 43-32 set
				7900193338782835053L  // bits 44-32 set
		};
		
		testExtractTimestamp(randomIds);
		
	}
	
	@Test (enabled = false)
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

			IdGenerator idGenerator = new IdGenerator(taskIdGenerator, null);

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
		IdGenerator idGenerator = new IdGenerator(taskIdGenerator, bookingConfig);

		long currentTimeStamp = System.currentTimeMillis();
		String uniqueIdSmall = idGenerator.getUniqueId(currentTimeStamp, "888999");
		String uniqueIdLarge = idGenerator.getUniqueId(currentTimeStamp, null);
		Assert.assertEquals(uniqueIdLarge.length() - uniqueIdSmall.length(), 3);
	}
}
