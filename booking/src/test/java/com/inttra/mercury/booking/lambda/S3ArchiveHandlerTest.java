package com.inttra.mercury.booking.lambda;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent.SQSMessage;
import com.amazonaws.services.s3.AmazonS3;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.JsonSupport;

public class S3ArchiveHandlerTest {

	@Test
	public void testHandle() throws Exception {
		
		SNS sns = new SNS();
		sns.setMessage(TestSupport.getResourceAsString("dynamo_lambda.json"));
		
		SQSMessage sqsMessage = new SQSMessage();
		sqsMessage.setBody(JsonSupport.toJson(HandlerSupport.newObjectMapper(), sns));
		
		SQSEvent sqsEvent = new SQSEvent();
		sqsEvent.setRecords(CollectionSupport.list(sqsMessage));
		
		AmazonS3 s3 = Mockito.mock(AmazonS3.class);
		
		S3ArchiveHandler handler = new S3ArchiveHandler("S3ArchiveHandlerTest", s3);
		
		handler.handle(sqsEvent);
		
		Mockito.verify(s3).putObject(Mockito.eq("S3ArchiveHandlerTest"), 
				Mockito.eq("2018/06/01/08/2682894366034433/BOOKING_1naHIlb_m_2682894366034433_REQUEST"),
				Mockito.anyString());
		
		Mockito.verifyNoMoreInteractions(s3);
		
	}

}
