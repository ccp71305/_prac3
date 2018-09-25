package com.inttra.mercury.booking.lambda;

import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent.DynamodbStreamRecord;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.inttra.mercury.booking.TestSupport;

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
	
}
