package com.inttra.mercury.booking.lambda;

import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.s3.AmazonS3;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.dynamodb.ContractTypeConverter;
import com.inttra.mercury.booking.dynamodb.OffsetDateTimeTypeConverter;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Contract;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class S3ReportHandlerTest {

  private static String RESOURCE_FILE_PATH_PATTERN = "lambda/s3Report/%s";
  private static String BK_S3_REPORT_BUCKET_NAME = "bkS3ReportBucket";

  private AmazonS3 s3;

  private BookingDetailDao bookingDetailDao;

  private S3ReportHandler s3ReportHandler;

  @Before
  public void setUp() throws Exception {
      s3 = mock(AmazonS3.class);
      bookingDetailDao = mock(BookingDetailDao.class);
      s3ReportHandler = new S3ReportHandler(bookingDetailDao, BK_S3_REPORT_BUCKET_NAME, s3);
  }

  @Test
  public void handle() throws Exception {
      ArgumentCaptor<String> bucketNameArgCapture = ArgumentCaptor.forClass(String.class);
      ArgumentCaptor<String> keyArgCapture = ArgumentCaptor.forClass(String.class);
      ArgumentCaptor<String> contentArgCapture = ArgumentCaptor.forClass(String.class);
      String expectedKey = "2019/01/01/00/4a4802df5ce848c7b92501562745f9e9_m_1584033016569_REQUEST_2002275006";

      SQSEvent sqsEvent = TestSupport.getJsonResource(String.format(RESOURCE_FILE_PATH_PATTERN, "sqsmessage.json"), SQSEvent.class);
      BookingDetail bookingDetail = getBookingDetail();
      when(bookingDetailDao.findByBookingId(any())).thenReturn(Collections.singletonList(bookingDetail));
      s3ReportHandler.handle(sqsEvent);
      verify(bookingDetailDao).findByBookingId(eq(bookingDetail.getBookingId()));
      verify(s3).putObject(bucketNameArgCapture.capture(), keyArgCapture.capture(), contentArgCapture.capture());

      assertEquals(expectedKey, keyArgCapture.getValue());
      assertEquals(BK_S3_REPORT_BUCKET_NAME, bucketNameArgCapture.getValue());
      assertNotNull(contentArgCapture.getValue());
      verifyNoMoreInteractions(bookingDetailDao, s3);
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

}
