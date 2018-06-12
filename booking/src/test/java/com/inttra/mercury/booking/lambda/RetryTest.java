package com.inttra.mercury.booking.lambda;

import java.util.function.Function;

import org.mockito.Mockito;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;

public class RetryTest {

	@Test(expectedExceptions = IllegalStateException.class, expectedExceptionsMessageRegExp = "Failed to execute after 3 .*")
	public void testFail() {
		
		try {
			Logger logger = Mockito.mock(Logger.class);
			Retry.logger = logger;
		
			Function<String, String> func = x -> { throw new RuntimeException("fail"); };
			Retry<String, String> retry = new Retry<String, String>(3, func);
			retry.apply("test");
		
			Mockito.verify(logger, Mockito.times(3)).error(Mockito.anyString(), Mockito.any(RuntimeException.class));
			Mockito.verifyNoMoreInteractions(logger);
		}
		finally {
			Retry.logger = LoggerFactory.getLogger(Retry.class);
		}
	}

}
