package com.inttra.mercury.booking.reporting;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.google.common.base.Strings;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dynamodb.ContractTypeConverter;
import com.inttra.mercury.booking.dynamodb.OffsetDateTimeTypeConverter;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.util.JsonSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;


public class BookingDetailReportTest {

    private static String RESOURCE_FILE_PATH_PATTERN = "lambda/s3Report/%s";

    private ObjectMapper objectMapper;

    @BeforeEach
    public void setUp() {
        objectMapper = new ObjectMapper();
        SimpleModule simpleModule = new SimpleModule();
        simpleModule.addDeserializer(OffsetDateTime.class, new OffsetDateTimeTypeConverter());
        simpleModule.addDeserializer(Contract.class, new JsonDeserializer<Contract>() {
            @Override
            public Contract deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
                return new ContractTypeConverter().unconvert(p.getText());
            }
        });
        objectMapper.registerModule(simpleModule);
    }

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

      List<String> referenceValues = bookingDetail.getPayload().calcTransactionReferences()
              .stream().map(TransactionReference::getReferenceValue).collect(Collectors.toList());

      if(referenceValues != null && !referenceValues.isEmpty()) {
          assertTrue(referenceValues.contains(bookingDetailReport.getContractNumber()));
          assertTrue(referenceValues.contains(bookingDetailReport.getPurchaseOrderNumbers().get(0)));
          assertTrue(referenceValues.contains(bookingDetailReport.getShipperReferenceNumbers().get(0)));
          assertTrue(referenceValues.contains(bookingDetailReport.getBillOfLadingNumbers().get(0)));
      }

      Booking booking = new Booking(Collections.singletonList(bookingDetail));
      verifyLocation(booking.calcPortOfLoad(), bookingDetailReport.getPortOfLoad());
      verifyLocation(booking.calcPortOfDischarge(), bookingDetailReport.getPortOfDischarge());
      verifyLocation(booking.calcPlaceOfReceipt(), bookingDetailReport.getPlaceOfReceipt());
      verifyLocation(booking.calcPlaceOfDelivery(), bookingDetailReport.getPlaceOfDelivery());
      if(!bookingDetail.getState().isCarrierStatus()) {
        assertEquals(bookingDetail.getBookerId(), bookingDetailReport.getBooker().getInttraCompanyId());
        assertEquals(bookingDetail.getBookerName(), bookingDetailReport.getBooker().getPartyName());
      }

      assertEquals(bookingDetail.getCarrierId(), bookingDetailReport.getCarrier().getInttraCompanyId());
      assertEquals(bookingDetail.getCarrierName(), bookingDetailReport.getCarrier().getPartyName());
      assertEquals(bookingDetail.getChannel().toString(), bookingDetailReport.getChannel());
      assertEquals(bookingDetail.getPayload().calcEquipment(), bookingDetailReport.getEquipments());
      assertEquals(bookingDetail.getPayload().calcPackageDetails(), bookingDetailReport.getPackageDetails());

      String jsonString = JsonSupport.toS3Json(bookingDetailReport);
    }

    void verifyLocation(Location location, LocationReport locationReport) {
        if (location == null && locationReport == null) {
            return;
        }
      assertNotNull(location);
      assertNotNull(locationReport);
      assertEquals(location.getLocationType(), locationReport.getLocationType());
      assertEquals(location.getIdentifierValue(), locationReport.getIdentifierValue());
      assertEquals(location.getIdentifierType(), locationReport.getIdentifierType());
      assertEqualsIfPresent(location.getLocationResolvedAlias(), locationReport.getLocationResolvedAlias());
      assertEqualsIfPresent(location.getLocationSystemLiteral(), locationReport.getLocationSystemLiteral());

      if(location.getCountry() != null) {
          assertEqualsIfPresent(location.getCountry().getCountryCodeValue(), locationReport.getCountryCodeValue());
      }
    }

    void assertEqualsIfPresent(String expected, String actual) {
        if (!Strings.isNullOrEmpty(expected)) {
          assertEquals(expected, actual);
        }
    }

    private BookingDetail getBookingDetail(String fileName) throws IOException {
      String bookingDetailStr = TestSupport.getResourceAsString(String.format(RESOURCE_FILE_PATH_PATTERN, fileName));
      BookingDetail bookingDetail = objectMapper.readValue(bookingDetailStr, BookingDetail.class);
      return prepBookingDetail(bookingDetail);
    }

    private BookingDetail prepBookingDetail(BookingDetail bookingDetail) {
        Contract contract = bookingDetail.getPayload();
        contract.calcTransactionReferences().clear();

        if(contract.getBookingStateValue() == BookingState.REQUEST) {
            BookingRequestContract brContract = (BookingRequestContract) contract;
            brContract.addReference(BRReference.builder()
                    .referenceType(BRReferenceType.PurchaseOrderNumber)
                    .referenceValue(TestSupport.genRandomString("PurchaseOrder_"))
                    .build());
            brContract.addReference(BRReference.builder()
                    .referenceType(BRReferenceType.ShipperReferenceNumber)
                    .referenceValue(TestSupport.genRandomString("ShipperReferenceNumber_"))
                    .build());
            brContract.addReference(BRReference.builder()
                    .referenceType(BRReferenceType.BillOfLadingNumber)
                    .referenceValue(TestSupport.genRandomString("BillOfLadingNumber_"))
                    .build());
            brContract.addReference(BRReference.builder()
                    .referenceType(BRReferenceType.ContractNumber)
                    .referenceValue(TestSupport.genRandomString("ContractNumber_"))
                    .build());
        }

        if(contract.getBookingStateValue() == BookingState.CONFIRM) {
            ConfirmPendingMessage confirmPendingMessage = (ConfirmPendingMessage) contract;
            confirmPendingMessage.addReference(BCReference.builder()
                    .referenceType(BCReferenceType.PurchaseOrderNumber)
                    .referenceValue(TestSupport.genRandomString("PurchaseOrder_"))
                    .build());
            confirmPendingMessage.addReference(BCReference.builder()
                    .referenceType(BCReferenceType.ShipperReferenceNumber)
                    .referenceValue(TestSupport.genRandomString("ShipperReferenceNumber_"))
                    .build());
            confirmPendingMessage.addReference(BCReference.builder()
                    .referenceType(BCReferenceType.BillOfLadingNumber)
                    .referenceValue(TestSupport.genRandomString("BillOfLadingNumber_"))
                    .build());
            confirmPendingMessage.addReference(BCReference.builder()
                    .referenceType(BCReferenceType.ContractNumber)
                    .referenceValue(TestSupport.genRandomString("ContractNumber_"))
                    .build());
        }
        return bookingDetail;
    }
}
