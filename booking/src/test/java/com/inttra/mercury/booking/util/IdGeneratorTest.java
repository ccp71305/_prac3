package com.inttra.mercury.booking.util;

import java.util.Random;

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
	
	@Test(enabled = false)
	public void testExtractTimestampRandomValues() {
		
		long[] randomIds = new long[10000];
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

			IdGenerator idGenerator = new IdGenerator(taskIdGenerator);

			long currentTimestamp = System.currentTimeMillis();

			String uniqueId = idGenerator.getUniqueId(currentTimestamp);

			long extractedTimestamp = IdGenerator.extractTimestamp(uniqueId);

			Assert.assertEquals(extractedTimestamp, currentTimestamp, String.format("randomId is %d", randomId));
			
		}
	}
}
