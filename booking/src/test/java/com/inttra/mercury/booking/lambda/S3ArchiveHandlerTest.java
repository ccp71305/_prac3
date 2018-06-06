package com.inttra.mercury.booking.lambda;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNSRecord;
import com.amazonaws.services.s3.AmazonS3;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.JsonSupport;

public class S3ArchiveHandlerTest {

	@Test
	public void testHandle() throws Exception {

		SNS sns = Mockito.mock(SNS.class);
		Mockito.when(sns.getMessage()).thenReturn(TestSupport.getResourceAsString("dynamo_lambda.json"));
		
		SNSRecord snsRecord = Mockito.mock(SNSRecord.class);
		Mockito.when(snsRecord.getSNS()).thenReturn(sns);
		
		SNSEvent snsEvent = Mockito.mock(SNSEvent.class);
		Mockito.when(snsEvent.getRecords()).thenReturn(CollectionSupport.list(snsRecord));

		AmazonS3 s3 = Mockito.mock(AmazonS3.class);
		
		S3ArchiveHandler handler = new S3ArchiveHandler("S3ArchiveHandlerTest", s3);
		
		handler.handle(snsEvent);
		
		Mockito.verify(s3).putObject(Mockito.eq("S3ArchiveHandlerTest"), 
				Mockito.eq("INTTRARef_IH7xF/BOOKING_1naHIlb/m_1527854883983_REQUEST"), 
				Mockito.anyString());
		
		Mockito.verifyNoMoreInteractions(s3);
		
	}

}
