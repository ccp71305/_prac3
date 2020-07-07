package com.inttra.mercury.booking.lambda;

import com.amazonaws.services.lambda.runtime.events.SNSEvent.SNS;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.lambda.runtime.events.SQSEvent.SQSMessage;
import com.amazonaws.services.s3.AmazonS3;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.common.messaging.SNSClient;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.dynamodb.ContractTypeConverter;
import com.inttra.mercury.booking.dynamodb.OffsetDateTimeTypeConverter;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.ContractEnum;
import com.inttra.mercury.booking.model.SOBookingRequestContract;
import com.inttra.mercury.booking.model.SOCancelContract;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.JsonSupport;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class S3ArchiveHandlerTest {

	private static String RESOURCE_FILE_PATH_PATTERN = "lambda/s3Report/%s";


	@Test(expectedExceptions = IllegalArgumentException.class, expectedExceptionsMessageRegExp = "Can't find booking .*")
	public void testHandleBookingNotFound() throws Exception {

		SNS sns = new SNS();
		sns.setMessage(TestSupport.getResourceAsString("dynamo_lambda.json"));
		
		SQSMessage sqsMessage = new SQSMessage();
		sqsMessage.setBody(JsonSupport.toJson(HandlerSupport.newObjectMapper(), sns));
		
		SQSEvent sqsEvent = new SQSEvent();
		sqsEvent.setRecords(CollectionSupport.list(sqsMessage));

		BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);

		AmazonS3 s3 = mock(AmazonS3.class);

		S3ArchiveHandler handler = new S3ArchiveHandler(bookingDetailDao, "S3ArchiveHandlerTest", s3);
		handler.handle(sqsEvent);

		Mockito.verify(bookingDetailDao).findByBookingId(eq("BOOKING_1naHIlb"));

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

		BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
		when(bookingDetailDao.findByBookingId(eq("BOOKING_1naHIlb"))).thenReturn(Collections.singletonList(bookingDetail));

		AmazonS3 s3 = mock(AmazonS3.class);

		S3ArchiveHandler handler = new S3ArchiveHandler(bookingDetailDao, "S3ArchiveHandlerTest", s3);
		handler.handle(sqsEvent);

		Mockito.verify(bookingDetailDao).findByBookingId(eq("BOOKING_1naHIlb"));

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
		bookingDetail.setState(BookingState.REQUEST);
		bookingDetail.setChannel(Channel.WEB);

		BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
		when(bookingDetailDao.findByBookingId(eq("BOOKING_1naHIlb"))).thenReturn(Collections.singletonList(bookingDetail));

		AmazonS3 s3 = mock(AmazonS3.class);

		S3ArchiveHandler handler = new S3ArchiveHandler(bookingDetailDao, "S3ArchiveHandlerTest", "SOS3ArchiveHandlerTest", s3, "https://www.alpha.inttra.com/portal/delphi/cloudbk/save", "tntInt", "/inttra/int/booking/config/tntEnabled", "SNSTopicArn", mock(SNSClient.class));
		boolean result = handler.handle(sqsEvent);
		
		Assert.assertTrue(result);
		
		Mockito.verify(bookingDetailDao).findByBookingId(eq("BOOKING_1naHIlb"));
		
		Mockito.verify(s3).putObject(eq("S3ArchiveHandlerTest"),
				eq("2018/06/01/08/BOOKING_1naHIlb_m_2682894366034433_REQUEST"),
				Mockito.anyString());
	}

	@Test
	public void testHandleReportBridge() throws IOException {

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
		bookingDetail.setState(BookingState.REQUEST);
		bookingDetail.setChannel(Channel.WEB);

		BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
		when(bookingDetailDao.findByBookingId(eq("BOOKING_1naHIlb"))).thenReturn(Collections.singletonList(bookingDetail));

		AmazonS3 s3 = mock(AmazonS3.class);
		SNSClient snsClient = mock(SNSClient.class);

		S3ArchiveHandler handler = new S3ArchiveHandler(bookingDetailDao, "S3ArchiveHandlerTest", "SOS3ArchiveHandlerTest", s3, "https://www.alpha.inttra.com/portal/delphi/cloudbk/save", "tntInt", "/inttra/int/booking/config/tntEnabled", "SNSTopicArn", snsClient);
		boolean result = handler.handle(sqsEvent);
		Assert.assertTrue(result);
		Mockito.verify(bookingDetailDao).findByBookingId(eq("BOOKING_1naHIlb"));
		Mockito.verify(s3).putObject(eq("S3ArchiveHandlerTest"),
				eq("2018/06/01/08/BOOKING_1naHIlb_m_2682894366034433_REQUEST"),
				Mockito.anyString());
		Mockito.verify(snsClient).sendMessage(eq("SNSTopicArn"), anyString());

		//without SNS topic
		handler = new S3ArchiveHandler(bookingDetailDao, "S3ArchiveHandlerTest", "SOS3ArchiveHandlerTest", s3, "https://www.alpha.inttra.com/portal/delphi/cloudbk/save", "tntInt", "/inttra/int/booking/config/tntEnabled", null, snsClient);
		result = handler.handle(sqsEvent);
		Assert.assertTrue(result);
		Mockito.verifyNoMoreInteractions(snsClient);

		// filterOut core booking
		bookingDetail.setCoreBooking(true);
		handler = new S3ArchiveHandler(bookingDetailDao, "S3ArchiveHandlerTest", "SOS3ArchiveHandlerTest", s3, "https://www.alpha.inttra.com/portal/delphi/cloudbk/save", "tntInt", "/inttra/int/booking/config/tntEnabled", "SNSTopicArn", snsClient);
		result = handler.handle(sqsEvent);
		Assert.assertTrue(result);
		Mockito.verifyNoMoreInteractions(snsClient);

		// filterOut core booking
		bookingDetail.setCoreBooking(false);
		bookingDetail.setPayloadType(ContractEnum.SORequestAmend);
		handler = new S3ArchiveHandler(bookingDetailDao, "S3ArchiveHandlerTest", "SOS3ArchiveHandlerTest", s3, "https://www.alpha.inttra.com/portal/delphi/cloudbk/save", "tntInt", "/inttra/int/booking/config/tntEnabled", "SNSTopicArn", snsClient);
		result = handler.handle(sqsEvent);
		Assert.assertTrue(result);
		Mockito.verifyNoMoreInteractions(snsClient);
	}

	@Test
	public void testDateTimeSerialization() {
		
		OffsetDateTime time = OffsetDateTime.parse("2018-09-24T11:53:00+00:00");

		BookingDetail bookingDetail = new BookingDetail();
		bookingDetail.setBookingId(TestSupport.genRandomString("BOOKINGID_"));
		bookingDetail.setSequenceNumber(TestSupport.genRandomString("SEQUENCENUMBER_"));
		bookingDetail.setInttraReferenceNumber(TestSupport.genRandomNumericString(100, 1000));
		Contract contract = new BookingRequestContract();
		bookingDetail.setPayload(contract);

		Audit a = new Audit();
		a.setCreatedDateUtc(time);
		bookingDetail.setAudit(a);
		
		BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
		when(bookingDetailDao.findByBookingId(any())).thenReturn(Collections.singletonList(bookingDetail));
		AmazonS3 s3 = mock(AmazonS3.class);
		S3ArchiveHandler handler = new S3ArchiveHandler(bookingDetailDao, "S3ArchiveHandlerTest", s3);
		handler.writeToS3(Collections.singletonList(bookingDetail));
		String key = String.format( "2018/09/24/11/%s_%s", bookingDetail.getBookingId(), bookingDetail.getSequenceNumber());
		
		Mockito.verify(s3).putObject(eq("S3ArchiveHandlerTest"), eq(key), anyString());
		Mockito.verify(bookingDetailDao).findByBookingId(eq(bookingDetail.getBookingId()));
		
		Mockito.verifyNoMoreInteractions(bookingDetailDao, s3);
	}

	private BookingDetail getBookingDetail() throws IOException {
		String bookingDetailStr = TestSupport.getResourceAsString(String.format(RESOURCE_FILE_PATH_PATTERN, "bookingdetail_request.json"));
		ObjectMapper objectMapper = new ObjectMapper();
		SimpleModule simpleModule = new SimpleModule();
		simpleModule.addDeserializer(OffsetDateTime.class, new OffsetDateTimeTypeConverter());
		simpleModule.addDeserializer(Contract.class, new JsonDeserializer<Contract>() {
			@Override
			public Contract deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
				return new ContractTypeConverter().unconvert(p.getText());
			}
		});
		objectMapper.registerModule(simpleModule);
		return objectMapper.readValue(bookingDetailStr, BookingDetail.class);
	}

	@Test
	public void testHandle_SOBookingRequestContract() throws Exception {

		SNS sns = new SNS();
		sns.setMessage(TestSupport.getResourceAsString("dynamo_lambda.json"));

		SQSMessage sqsMessage = new SQSMessage();
		sqsMessage.setBody(JsonSupport.toJson(HandlerSupport.newObjectMapper(), sns));

		SQSEvent sqsEvent = new SQSEvent();
		sqsEvent.setRecords(CollectionSupport.list(sqsMessage));

		SOBookingRequestContract request = new SOBookingRequestContract();
		request.setBookingState(BookingState.REQUEST);
		request.setXmlPayload(TestSupport.getResourceAsString("sobookingrequest-input.xml"));
		BookingDetail bookingDetail = new BookingDetail();
		bookingDetail.setBookingId("BOOKING_1naHIlb");
		bookingDetail.setSequenceNumber("m_2682894366034433_REQUEST");
		bookingDetail.setState(BookingState.REQUEST);
		bookingDetail.setChannel(Channel.WEB);
		bookingDetail.setPayload(request);
		bookingDetail.setInttraReferenceNumber("3150222506864641");
		bookingDetail.setAudit(new Audit(TestSupport.genRandomUser(999999, "BOOKING_RAC"), OffsetDateTime.parse("2018-06-01T08:00:00+00:00")));

		BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);
		when(bookingDetailDao.findByBookingId(eq("BOOKING_1naHIlb"))).thenReturn(Collections.singletonList(bookingDetail));

		AmazonS3 s3 = Mockito.mock(AmazonS3.class);

		S3ArchiveHandler handler = new S3ArchiveHandler(bookingDetailDao, "S3ArchiveHandlerTest", "SOS3ArchiveHandlerTest", s3, "https://www.alpha.inttra.com/portal/delphi/cloudbk/save", "tntInt", "/inttra/int/booking/config/tntEnabled", null,  mock(SNSClient.class));
		boolean result = handler.handle(sqsEvent);

		Assert.assertTrue(result);

		if(bookingDetail.getPayload() instanceof SOBookingRequestContract){
			SOBookingRequestContract contract = (SOBookingRequestContract) bookingDetail.getPayload();
			Assert.assertEquals(contract.getXmlPayload(),TestSupport.getResourceAsString("sobookingrequest-output.json"));
		}
		Mockito.verify(bookingDetailDao).findByBookingId(eq("BOOKING_1naHIlb"));
		Mockito.verify(s3).putObject(eq("SOS3ArchiveHandlerTest"),
				eq("2018/06/01/08/BOOKING_1naHIlb_m_2682894366034433_REQUEST"),
				Mockito.anyString());
	}

	@Test
	public void testHandle_SOCancelContract() throws Exception {

		SNS sns = new SNS();
		sns.setMessage(TestSupport.getResourceAsString("dynamo_lambda.json"));

		SQSMessage sqsMessage = new SQSMessage();
		sqsMessage.setBody(JsonSupport.toJson(HandlerSupport.newObjectMapper(), sns));

		SQSEvent sqsEvent = new SQSEvent();
		sqsEvent.setRecords(CollectionSupport.list(sqsMessage));

		SOCancelContract request = new SOCancelContract();
		request.setXmlPayload(TestSupport.getResourceAsString("sobookingrequest-input.xml"));
		BookingDetail bookingDetail = new BookingDetail();
		bookingDetail.setBookingId("BOOKING_1naHIlb");
		bookingDetail.setSequenceNumber("m_2682894366034433_REQUEST");
		bookingDetail.setState(BookingState.REQUEST);
		bookingDetail.setChannel(Channel.WEB);
		bookingDetail.setPayload(request);
		bookingDetail.setInttraReferenceNumber("3150222506864641");
		bookingDetail.setAudit(new Audit(TestSupport.genRandomUser(999999, "BOOKING_RAC"), OffsetDateTime.parse("2018-06-01T08:00:00+00:00")));

		BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);
		when(bookingDetailDao.findByBookingId(eq("BOOKING_1naHIlb"))).thenReturn(Collections.singletonList(bookingDetail));

		AmazonS3 s3 = Mockito.mock(AmazonS3.class);

		S3ArchiveHandler handler = new S3ArchiveHandler(bookingDetailDao, "S3ArchiveHandlerTest", "SOS3ArchiveHandlerTest", s3, "https://www.alpha.inttra.com/portal/delphi/cloudbk/save", "tntInt", "/inttra/int/booking/config/tntEnabled", null,  mock(SNSClient.class));
		boolean result = handler.handle(sqsEvent);

		Assert.assertTrue(result);

		if(bookingDetail.getPayload() instanceof SOCancelContract){
			SOCancelContract contract = (SOCancelContract) bookingDetail.getPayload();
			Assert.assertEquals(contract.getXmlPayload(),TestSupport.getResourceAsString("sobookingrequest-output.json"));
		}
		Mockito.verify(bookingDetailDao).findByBookingId(eq("BOOKING_1naHIlb"));
		Mockito.verify(s3).putObject(eq("SOS3ArchiveHandlerTest"),
				eq("2018/06/01/08/BOOKING_1naHIlb_m_2682894366034433_REQUEST"),
				Mockito.anyString());
	}
}
