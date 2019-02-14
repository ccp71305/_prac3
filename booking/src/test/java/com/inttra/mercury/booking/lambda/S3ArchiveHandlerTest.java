package com.inttra.mercury.booking.lambda;

import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent.SQSMessage;
import com.amazonaws.services.s3.AmazonS3;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.inbound.MigrationLogic;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.ParticipantModule;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.service.PartyLocator;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.JsonSupport;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;
import sun.tools.tree.NewArrayExpression;

import java.sql.Date;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class S3ArchiveHandlerTest {

	@Test(expectedExceptions = IllegalArgumentException.class, expectedExceptionsMessageRegExp = "Can't find booking .*")
	public void testHandleBookingNotFound() throws Exception {

		SNS sns = new SNS();
		sns.setMessage(TestSupport.getResourceAsString("dynamo_lambda.json"));
		
		SQSMessage sqsMessage = new SQSMessage();
		sqsMessage.setBody(JsonSupport.toJson(HandlerSupport.newObjectMapper(), sns));
		
		SQSEvent sqsEvent = new SQSEvent();
		sqsEvent.setRecords(CollectionSupport.list(sqsMessage));

		BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);

		AmazonS3 s3 = Mockito.mock(AmazonS3.class);

		S3ArchiveHandler handler = new S3ArchiveHandler(bookingDetailDao, "S3ArchiveHandlerTest", s3, "", "");
		handler.handle(sqsEvent);

		Mockito.verify(bookingDetailDao).findByBookingId(Mockito.eq("BOOKING_1naHIlb"));

		Mockito.verifyNoMoreInteractions(bookingDetailDao, s3);

	}
	
	@Test(expectedExceptions = IllegalArgumentException.class, expectedExceptionsMessageRegExp = "Can't find detail .*")
	public void testHandleBookingDetailNotFound() throws Exception {
		
		SNS sns = new SNS();
		sns.setMessage(TestSupport.getResourceAsString("dynamo_lambda.json"));
		
		SQSMessage sqsMessage = new SQSMessage();
		sqsMessage.setBody(JsonSupport.toJson(HandlerSupport.newObjectMapper(), sns));
		
		SQSEvent sqsEvent = new SQSEvent();
		sqsEvent.setRecords(CollectionSupport.list(sqsMessage));

		BookingRequestContract request = new BookingRequestContract();
		request.setBookingState(BookingState.REQUEST);
		
		BookingDetail bookingDetail = new BookingDetail();
		bookingDetail.setBookingId("BOOKING_1naHIlb");
		bookingDetail.setSequenceNumber(TestSupport.genRandomString("m_"));
		bookingDetail.setPayload(request);
		bookingDetail.setInttraReferenceNumber("3150222506864641");
		bookingDetail.setAudit(new Audit(TestSupport.genRandomUser(999999, "BOOKING_RAC"), OffsetDateTime.parse("2018-06-01T08:00:00+00:00")));

		BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);
		Mockito.when(bookingDetailDao.findByBookingId(Mockito.eq("BOOKING_1naHIlb"))).thenReturn(Collections.singletonList(bookingDetail));

		AmazonS3 s3 = Mockito.mock(AmazonS3.class);

		S3ArchiveHandler handler = new S3ArchiveHandler(bookingDetailDao, "S3ArchiveHandlerTest", s3, "", "");
		handler.handle(sqsEvent);

		Mockito.verify(bookingDetailDao).findByBookingId(Mockito.eq("BOOKING_1naHIlb"));

		Mockito.verifyNoMoreInteractions(bookingDetailDao, s3);

	}

	@Test
	public void testHandle() throws Exception {
		
		SNS sns = new SNS();
		sns.setMessage(TestSupport.getResourceAsString("dynamo_lambda.json"));
		
		SQSMessage sqsMessage = new SQSMessage();
		sqsMessage.setBody(JsonSupport.toJson(HandlerSupport.newObjectMapper(), sns));
		
		SQSEvent sqsEvent = new SQSEvent();
		sqsEvent.setRecords(CollectionSupport.list(sqsMessage));

		BookingRequestContract request = new BookingRequestContract();
		request.setBookingState(BookingState.REQUEST);
		
		BookingDetail bookingDetail = new BookingDetail();
		bookingDetail.setBookingId("BOOKING_1naHIlb");
		bookingDetail.setSequenceNumber("m_2682894366034433_REQUEST");
		bookingDetail.setPayload(request);
		bookingDetail.setInttraReferenceNumber("3150222506864641");
		bookingDetail.setAudit(new Audit(TestSupport.genRandomUser(999999, "BOOKING_RAC"), OffsetDateTime.parse("2018-06-01T08:00:00+00:00")));

		BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);
		Mockito.when(bookingDetailDao.findByBookingId(Mockito.eq("BOOKING_1naHIlb"))).thenReturn(Collections.singletonList(bookingDetail));

		AmazonS3 s3 = Mockito.mock(AmazonS3.class);

		S3ArchiveHandler handler = new S3ArchiveHandler(bookingDetailDao, "S3ArchiveHandlerTest", s3, "https://www.alpha.inttra.com/portal/delphi/cloudbk/save", "tntInt");
		boolean result = handler.handle(sqsEvent);
		
		Assert.assertTrue(result);
		
		Mockito.verify(bookingDetailDao).findByBookingId(Mockito.eq("BOOKING_1naHIlb"));
		
		Mockito.verify(s3).putObject(Mockito.eq("S3ArchiveHandlerTest"), 
				Mockito.eq("2018/06/01/08/BOOKING_1naHIlb_m_2682894366034433_REQUEST"),
				Mockito.anyString());
		
		Mockito.verifyNoMoreInteractions(bookingDetailDao, s3);
		
	}
	
	@Test
	public void testDateTimeSerialization() {
		
		OffsetDateTime time = OffsetDateTime.parse("2018-09-24T11:53:00+00:00");
		
		BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);

		AmazonS3 s3 = Mockito.mock(AmazonS3.class);

		S3ArchiveHandler handler = new S3ArchiveHandler(bookingDetailDao, "S3ArchiveHandlerTest", s3, "", "");

		BookingDetail bookingDetail = new BookingDetail();
		
		Audit a = new Audit();
		a.setCreatedDateUtc(time);
		bookingDetail.setAudit(a);
		
		handler.writeToS3(bookingDetail);
		
		Mockito.verify(s3).putObject(Mockito.eq("S3ArchiveHandlerTest"), Mockito.anyString(), Mockito.eq("{\"audit\":{\"createdDateUtc\":\"2018-09-24T11:53:00.000+0000\"},\"nonInttraBooking\":false,\"splitCopy\":false}"));
		
		Mockito.verifyNoMoreInteractions(bookingDetailDao, s3);
		

	}

	@Test
	public void testIsNonInttraWithoutMigratedParty() throws Exception {
		BookingDetail bookingDetail = new BookingDetail();
		bookingDetail.setNonInttraBooking(true);
		TransactionParty booker = TransactionParty.builder().partyRole(PartyRole.Booker.name()).partyINTTRACompanyId("909093").build();
		TransactionParty carrier = TransactionParty.builder().partyRole(PartyRole.Booker.name()).partyINTTRACompanyId("800541").build();
		List<TransactionParty> transactionPartyList = new ArrayList<>();
		transactionPartyList.add(booker);
		transactionPartyList.add(carrier);

		EnrichedAttributes enrichedAttributes = Mockito.mock(EnrichedAttributes.class);
		Mockito.when(enrichedAttributes.getTransactionPartyList()).thenReturn(transactionPartyList);

		NetworkParticipant networkParticipant = Mockito.mock(NetworkParticipant.class);
		Mockito.when(networkParticipant.getModuleStatus())
				.thenReturn(Collections.singletonList(ParticipantModule.builder()
						.migrated(true)
						.migratedDate(Date.valueOf(LocalDate.now().minusDays(10)))
						.module("Booking")
						.build()));

		Assert.assertTrue(bookingDetail.isNonInttraBooking() && bookingDetail.hasMigratedParty(enrichedAttributes));

	}

}
