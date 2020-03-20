package com.inttra.mercury.booking.reporting;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dynamodb.ContractTypeConverter;
import com.inttra.mercury.booking.dynamodb.OffsetDateTimeTypeConverter;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Contract;
import org.junit.Test;

import java.io.IOException;
import java.time.OffsetDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class BookingDetailReportTest {

    private static String RESOURCE_FILE_PATH_PATTERN = "lambda/s3Report/%s";

    @Test
    public void testReportBooking_Request() throws IOException {
      verifyReportBookingDetail("bookingdetail_request.json");
    }

  @Test
  public void testReportBooking_Confirm() throws IOException {
    verifyReportBookingDetail("bookingdetail_confirm.json");
  }

  @Test
  public void testReportBooking_Decline() throws IOException {
    verifyReportBookingDetail("bookingdetail_decline.json");
  }

    void verifyReportBookingDetail(String fileName) throws IOException {
      BookingDetail bookingDetail = getBookingDetail(fileName);
      BookingDetailReport bookingDetailReport = new BookingDetailReport(bookingDetail);
      assertNotNull(bookingDetailReport);
      assertNotNull(bookingDetail);
      assertEquals(bookingDetail.getBookingId(), bookingDetailReport.getBookingId());
      assertEquals(bookingDetail.getAudit(), bookingDetailReport.getAudit());
      assertEquals(bookingDetail.getState(), bookingDetailReport.getState());
      assertEquals(bookingDetail.getInttraReferenceNumber(), bookingDetailReport.getInttraReferenceNumber());
      assertEquals(bookingDetail.getCarrierReferenceNumber(), bookingDetailReport.getCarrierReferenceNumber());
      if(!bookingDetail.getState().isCarrierStatus()) {
        assertEquals(bookingDetail.getBookerId(), bookingDetailReport.getBooker().getInttraCompanyId());
        assertEquals(bookingDetail.getBookerName(), bookingDetailReport.getBooker().getPartyName());
      }

      assertEquals(bookingDetail.getCarrierId(), bookingDetailReport.getCarrier().getInttraCompanyId());
      assertEquals(bookingDetail.getCarrierName(), bookingDetailReport.getCarrier().getPartyName());
      assertEquals(bookingDetail.getChannel().toString(), bookingDetailReport.getChannel());
      assertEquals(bookingDetail.getPayload().calcEquipment(), bookingDetailReport.getEquipments());
      assertEquals(bookingDetail.getPayload().calcPackageDetails(), bookingDetailReport.getPackageDetails());
    }

    private BookingDetail getBookingDetail(String fileName) throws IOException {
      String bookingDetailStr = TestSupport.getResourceAsString(String.format(RESOURCE_FILE_PATH_PATTERN, fileName));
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
