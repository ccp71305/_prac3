package com.inttra.mercury.bkfeed.transform;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.inttra.mercury.bkfeed.TestSupport;
import com.inttra.mercury.bkfeed.dao.BookingLocator;
import com.inttra.mercury.bkfeed.dao.BookingSupplementDao;
import com.inttra.mercury.bkfeed.vo.BookingSupplementDetails;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.SOBookingRequestContract;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.validate.v1.ValidateAdditionalSync;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBRPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrCommentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrCommentTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPropertiesType;
import com.inttra.mercury.common.util.XmlSupport;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class RequestAmendTransformerTest {

    public static ObjectMapper objectMapper;
    private EnrichmentService enrichmentService;
    private BookingLocator bookingLocator;
    private BookingSupplementDao bookingSupplementDao;

    @Before
    public void setUp() {
        objectMapper = new ObjectMapper();
        enrichmentService = mock(EnrichmentService.class);
        bookingLocator = mock(BookingLocator.class);
        bookingSupplementDao = mock(BookingSupplementDao.class);
    }

    @Test
    public void requestAmendTransformerTest() throws Exception {

        ExportBRPartInt exportBRPartInt = XmlSupport.getAsObject(TestSupport.getResourceAsString("booking_request_partner_message.xml"), ExportBRPartInt.class);
        ValidateAdditionalSync harmObj = mock(ValidateAdditionalSync.class);
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartnerObj(exportBRPartInt);
        bookingVO.setHarmObj(harmObj);
        BookingSupplementDetails supplementDetails = BookingSupplementDetails.builder()
                .carrierReferenceNumber("TestCarrierReferenceId")
                .shipmentId("TestShipmentId")
                .build();
        when(bookingSupplementDao.getBookingSupplementDetails(any())).thenReturn(supplementDetails);
        exportBRPartInt.getTransactions().getTransaction().getContent().getProperties().setComments(new PIBRPropertiesType.Comments());
        PIBRPropertiesType.Comments comments = exportBRPartInt.getTransactions().getTransaction().getContent().getProperties().getComments();
        List<PIBRHdrCommentType> pibrHdrCommentTypeList = comments.getComment();
        PIBRHdrCommentType commentType = new PIBRHdrCommentType();
        commentType.setType(PIBRHdrCommentTypeValues.CUSTOMER_CHANGE_SUMMARY);
        commentType.setValue("Test Customer Change Summary");
        pibrHdrCommentTypeList.add(commentType);

        RequestAmendContractTransformer transformer = new RequestAmendContractTransformer(enrichmentService, bookingLocator, bookingSupplementDao);
        BookingDetail bookingDetail = transformer.getBookingMessage(bookingVO);
        Assert.assertNotNull(bookingDetail);
        Contract contract = bookingDetail.getPayload();

        Assert.assertNotNull(contract);
        Assert.assertEquals(contract.getClass(), BookingRequestContract.class);
        Assert.assertEquals(contract.getBookingStateValue(), BookingState.REQUEST);
        Assert.assertEquals(contract.getCarrierReferenceNumber(), "TestCarrierReferenceId");
        Assert.assertEquals(contract.getShipmentId(), "TestShipmentId");
        Assert.assertEquals(((BookingRequestContract) contract).getCustomerChangeSummary().get(0), "Test Customer Change Summary");
        verify(bookingSupplementDao, times(1)).getBookingSupplementDetails(any());
        verify(enrichmentService, times(1)).getEnrichedAttributes(any());
        verifyNoMoreInteractions(bookingSupplementDao, bookingLocator, enrichmentService);
    }

    @Test
    public void requestAmendTransformerTestForAmend() throws Exception {

        ExportBRPartInt exportBRPartInt = XmlSupport.getAsObject(TestSupport.getResourceAsString("booking_amend_partner_message.xml"), ExportBRPartInt.class);
        ValidateAdditionalSync harmObj = mock(ValidateAdditionalSync.class);
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartnerObj(exportBRPartInt);
        bookingVO.setHarmObj(harmObj);
        BookingSupplementDetails supplementDetails = BookingSupplementDetails.builder()
                .carrierReferenceNumber("TestCarrierReferenceId")
                .shipmentId("TestShipmentId")
                .build();
        when(bookingSupplementDao.getBookingSupplementDetails(any())).thenReturn(supplementDetails);

        RequestAmendContractTransformer transformer = new RequestAmendContractTransformer(enrichmentService, bookingLocator, bookingSupplementDao);
        BookingDetail bookingDetail = transformer.getBookingMessage(bookingVO);
        Assert.assertNotNull(bookingDetail);
        Contract contract = bookingDetail.getPayload();

        Assert.assertNotNull(contract);
        Assert.assertEquals(contract.getClass(), BookingRequestContract.class);
        Assert.assertTrue(!Strings.isNullOrEmpty(contract.getCarrierReferenceNumber()));
        Assert.assertEquals(contract.getCarrierReferenceNumber(), "BookingNumberTest");

        verify(bookingSupplementDao, times(1)).getBookingSupplementDetails(any());
        verify(enrichmentService, times(1)).getEnrichedAttributes(any());
        verifyNoMoreInteractions(bookingSupplementDao, bookingLocator, enrichmentService);
    }

    @Test
    public void requestAmendTransformerTestForSO() throws Exception {

        ExportBRPartInt exportBRPartInt = XmlSupport.getAsObject(TestSupport.getResourceAsString("booking_request_partner_message.xml"), ExportBRPartInt.class);
        ValidateAdditionalSync harmObj = mock(ValidateAdditionalSync.class);
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.SO_CUSTOMER);
        bookingVO.setPartnerObj(exportBRPartInt);
        bookingVO.setHarmObj(harmObj);
        BookingSupplementDetails supplementDetails = BookingSupplementDetails.builder()
                .carrierReferenceNumber("TestCarrierReferenceId")
                .shipmentId("TestShipmentId")
                .build();
        when(bookingSupplementDao.getBookingSupplementDetails(any())).thenReturn(supplementDetails);
        exportBRPartInt.getTransactions().getTransaction().getContent().getProperties().setComments(new PIBRPropertiesType.Comments());
        PIBRPropertiesType.Comments comments = exportBRPartInt.getTransactions().getTransaction().getContent().getProperties().getComments();
        List<PIBRHdrCommentType> pibrHdrCommentTypeList = comments.getComment();
        PIBRHdrCommentType commentType = new PIBRHdrCommentType();
        commentType.setType(PIBRHdrCommentTypeValues.CUSTOMER_CHANGE_SUMMARY);
        commentType.setValue("Test Customer Change Summary");
        pibrHdrCommentTypeList.add(commentType);

        RequestAmendContractTransformer transformer = new RequestAmendContractTransformer(enrichmentService, bookingLocator, bookingSupplementDao);
        BookingDetail bookingDetail = transformer.getBookingMessage(bookingVO);
        Assert.assertNotNull(bookingDetail);
        Contract contract = bookingDetail.getPayload();

        Assert.assertNotNull(contract);
        Assert.assertEquals(contract.getClass(), SOBookingRequestContract.class);
        Assert.assertEquals(contract.getBookingStateValue(), BookingState.REQUEST);
        Assert.assertEquals(contract.getCarrierReferenceNumber(), "TestCarrierReferenceId");
        Assert.assertEquals(contract.getShipmentId(), "TestShipmentId");
        Assert.assertEquals(((BookingRequestContract) contract).getCustomerChangeSummary().get(0), "Test Customer Change Summary");
        verify(bookingSupplementDao, times(1)).getBookingSupplementDetails(any());
        verify(enrichmentService, times(1)).getEnrichedAttributes(any());
        verifyNoMoreInteractions(bookingSupplementDao, bookingLocator, enrichmentService);
    }

    @Test
    public void testSORequest() throws Exception {

        ExportBRPartInt exportBRPartInt = XmlSupport.getAsObject(TestSupport.getResourceAsString("so_request_message.xml"), ExportBRPartInt.class);
        ValidateAdditionalSync harmObj = mock(ValidateAdditionalSync.class);
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.SO_CUSTOMER);
        bookingVO.setPartnerObj(exportBRPartInt);
        bookingVO.setHarmObj(harmObj);

        RequestAmendContractTransformer transformer = new RequestAmendContractTransformer(enrichmentService, bookingLocator, bookingSupplementDao);
        BookingDetail bookingDetail = transformer.getBookingMessage(bookingVO);
        Assert.assertNotNull(bookingDetail);
        Contract contract = bookingDetail.getPayload();

        BookingSupplementDetails supplementDetails = BookingSupplementDetails.builder()
                .carrierReferenceNumber("SObn_ananya_CRN4")
                .shipmentId("TestShipmentId")
                .build();
        when(bookingSupplementDao.getBookingSupplementDetails(any())).thenReturn(supplementDetails);

        Assert.assertNotNull(contract);
        Assert.assertEquals(contract.getClass(), SOBookingRequestContract.class);
        Assert.assertEquals(contract.getBookingStateValue(), BookingState.REQUEST);
        Assert.assertEquals(contract.getCarrierReferenceNumber(), "SObn_ananya_CRN4");
        Assert.assertEquals(((BookingRequestContract) contract).getRoutingInstructions().get(0), "ROUTING INSTRUCTIONS");
        verify(bookingSupplementDao, times(1)).getBookingSupplementDetails(any());
        verify(enrichmentService, times(1)).getEnrichedAttributes(any());
        verifyNoMoreInteractions(bookingSupplementDao, bookingLocator, enrichmentService);
    }
}
