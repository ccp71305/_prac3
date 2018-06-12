package com.inttra.mercury.booking.lambda;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.amazonaws.services.lambda.runtime.events.DynamodbEvent;
import com.amazonaws.services.lambda.runtime.events.DynamodbEvent.DynamodbStreamRecord;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNSRecord;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dynamodb.ContractTypeConverter;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.util.JsonSupport;

public class HandlerSupportTest {

	@Test
	public void testExtractEvent() throws Exception {

		SNS sns = Mockito.mock(SNS.class);
		Mockito.when(sns.getMessage()).thenReturn(TestSupport.getResourceAsString("dynamo_lambda.json"));
		
		SNSRecord snsRecord = Mockito.mock(SNSRecord.class);
		Mockito.when(snsRecord.getSNS()).thenReturn(sns);
		
		DynamodbEvent dynamoDbEvent = HandlerSupport.extractEvent(HandlerSupport.newObjectMapper(), snsRecord);
		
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
	public void testExtractPayload() throws Exception {
		
		SNS sns = Mockito.mock(SNS.class);
		Mockito.when(sns.getMessage()).thenReturn(TestSupport.getResourceAsString("dynamo_lambda.json"));
		
		SNSRecord snsRecord = Mockito.mock(SNSRecord.class);
		Mockito.when(snsRecord.getSNS()).thenReturn(sns);
		
		DynamodbEvent dynamoDbEvent = HandlerSupport.extractEvent(HandlerSupport.newObjectMapper(), snsRecord);
		
		Assert.assertNotNull(dynamoDbEvent);
		Assert.assertNotNull(dynamoDbEvent.getRecords());
		Assert.assertEquals(dynamoDbEvent.getRecords().size(), 1);
		
		DynamodbStreamRecord dynamoDbRecord = dynamoDbEvent.getRecords().get(0);
		
		Assert.assertNotNull(dynamoDbRecord);
		
		String payload = HandlerSupport.extractPayload(JsonSupport.OBJECT_MAPPER, dynamoDbRecord);
		
		Assert.assertNotNull(payload);
		Assert.assertEquals(new ContractTypeConverter()
				.unconvert(dynamoDbRecord.getDynamodb()
						.getNewImage()
						.get("payload")
						.getS()), 
				JsonSupport.fromJson(payload, BookingRequestContract.class));
	}
	
}
