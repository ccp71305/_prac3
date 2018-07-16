package com.inttra.mercury.booking.util;

import java.util.Random;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

public class IdGeneratorTest {

	private static final Random random = new Random();
	
	@Test
	public void testExtractTimestamp() {
		
		Long randomId = random.nextLong();
		
		TaskIdGenerator taskIdGenerator = Mockito.mock(TaskIdGenerator.class);
		
		Mockito.when(taskIdGenerator.getRandomId()).thenReturn(randomId);
		
		IdGenerator idGenerator = new IdGenerator(taskIdGenerator);
		
		long currentTimestamp = System.currentTimeMillis();
		
		String uniqueId = idGenerator.getUniqueId(currentTimestamp);
		
		System.out.println(uniqueId);
		
		long extractedTimestamp = IdGenerator.extractTimestamp(uniqueId);
		
		Assert.assertEquals(extractedTimestamp, currentTimestamp, String.format("Difference is %d", (extractedTimestamp - currentTimestamp)));
	
	}
}
