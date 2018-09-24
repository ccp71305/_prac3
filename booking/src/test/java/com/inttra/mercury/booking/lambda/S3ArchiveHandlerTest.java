package com.inttra.mercury.booking.lambda;

import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent.SQSMessage;
import com.amazonaws.services.s3.AmazonS3;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.JsonSupport;

import java.time.OffsetDateTime;
import java.util.Collections;

import org.mockito.Mockito;
import org.testng.annotations.Test;

public class S3ArchiveHandlerTest {

	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testGetBookingNotFound() {

		BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);

		AmazonS3 s3 = Mockito.mock(AmazonS3.class);

		S3ArchiveHandler handler = new S3ArchiveHandler(bookingDetailDao, "S3ArchiveHandlerTest", s3);

		handler.getBooking("inttraRef");
	}

	@Test
	public void testHandle() throws Exception {
		
		SNS sns = new SNS();
		sns.setMessage(TestSupport.getResourceAsString("dynamo_lambda.json"));
		
		SQSMessage sqsMessage = new SQSMessage();
		sqsMessage.setBody(JsonSupport.toJson(HandlerSupport.newObjectMapper(), sns));
		
		SQSEvent sqsEvent = new SQSEvent();
		sqsEvent.setRecords(CollectionSupport.list(sqsMessage));

		BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);
		AmazonS3 s3 = Mockito.mock(AmazonS3.class);
		BookingDetail bookingDetail = Mockito.mock(BookingDetail.class);
		Mockito.when(bookingDetailDao.findByInttraReferenceNumber("2682894366034433"))
				.thenReturn(Collections.singletonList(bookingDetail));
		Mockito.when(bookingDetail.getSequenceNumber())
				.thenReturn("m_2682894366034433_REQUEST");

		S3ArchiveHandler handler = new S3ArchiveHandler(bookingDetailDao, "S3ArchiveHandlerTest", s3);
		handler.handle(sqsEvent);
		
		Mockito.verify(s3).putObject(Mockito.eq("S3ArchiveHandlerTest"), 
				Mockito.eq("2018/06/01/08/2682894366034433/BOOKING_1naHIlb_m_2682894366034433_REQUEST"),
				Mockito.anyString());
		
		Mockito.verifyNoMoreInteractions(s3);
		
	}
	
	@Test
	public void testDateTimeSerialization() {
		
		OffsetDateTime time = OffsetDateTime.parse("2018-09-24T11:53:00+00:00");
		
		BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);

		AmazonS3 s3 = Mockito.mock(AmazonS3.class);

		S3ArchiveHandler handler = new S3ArchiveHandler(bookingDetailDao, "S3ArchiveHandlerTest", s3);

		BookingDetail bookingDetail = new BookingDetail();
		
		Audit a = new Audit();
		a.setCreatedDateUtc(time);
		bookingDetail.setAudit(a);
		
		handler.writeToS3(bookingDetail);
		
		Mockito.verify(s3).putObject(Mockito.eq("S3ArchiveHandlerTest"), Mockito.anyString(), Mockito.eq("{\"audit\":{\"createdDateUtc\":\"2018-09-24T11:53:00.000+0000\"}}"));
		
		Mockito.verifyNoMoreInteractions(bookingDetailDao, s3);
		

	}

}
