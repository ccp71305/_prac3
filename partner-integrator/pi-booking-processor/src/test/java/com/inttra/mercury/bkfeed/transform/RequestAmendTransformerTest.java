package com.inttra.mercury.bkfeed.transform;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.inttra.mercury.bkfeed.TestSupport;
import com.inttra.mercury.bkfeed.dao.BookingFeedDao;
import com.inttra.mercury.bkfeed.dao.BookingLocator;
import com.inttra.mercury.bkfeed.dao.BookingSupplementDao;
import com.inttra.mercury.bkfeed.handler.impl.BookingFeedHandler;
import com.inttra.mercury.bkfeed.service.BookingFeedService;
import com.inttra.mercury.bkfeed.service.BookingPersistanceService;
import com.inttra.mercury.bkfeed.service.BookingService;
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
import com.inttra.mercury.common.util.CMessageContext;
import com.inttra.mercury.common.util.XmlSupport;

public class RequestAmendTransformerTest {

    public static ObjectMapper objectMapper;
    private EnrichmentService enrichmentService;
    private BookingLocator bookingLocator;
    private BookingSupplementDao bookingSupplementDao;

    private BookingFeedDao bookingFeedDao;

    private BookingService bookingService;

    private BookingFeedService bookingFeedService;

    private BookingPersistanceService bookingPersistanceService;

    RequestAmendContractTransformer requestAmendTransformer ;


    @BeforeEach
    public void setUp() throws Exception {
        objectMapper = new ObjectMapper();
        enrichmentService = mock(EnrichmentService.class);
        bookingLocator = mock(BookingLocator.class);
        bookingSupplementDao = mock(BookingSupplementDao.class);
        bookingFeedDao = mock(BookingFeedDao.class);
        bookingPersistanceService  = mock(BookingPersistanceService.class);
        //requestAmendTransformer = mock(RequestAmendContractTransformer.class);
        requestAmendTransformer = new RequestAmendContractTransformer(enrichmentService,bookingLocator,bookingSupplementDao);
        bookingFeedService = mock(BookingFeedService.class);
        bookingService = new BookingService(requestAmendTransformer,null, null,null,bookingPersistanceService);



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
        Assertions.assertNotNull(bookingDetail);
        Contract contract = bookingDetail.getPayload();

        Assertions.assertNotNull(contract);
        Assertions.assertEquals(contract.getClass(), BookingRequestContract.class);
        Assertions.assertEquals(contract.getBookingStateValue(), BookingState.REQUEST);
        Assertions.assertEquals(contract.getCarrierReferenceNumber(), "TestCarrierReferenceId");
        Assertions.assertEquals(contract.getShipmentId(), "TestShipmentId");
        Assertions.assertEquals(((BookingRequestContract) contract).getCustomerChangeSummary().get(0), "Test Customer Change Summary");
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
        Assertions.assertNotNull(bookingDetail);
        Contract contract = bookingDetail.getPayload();

        Assertions.assertNotNull(contract);
        Assertions.assertEquals(contract.getClass(), BookingRequestContract.class);
        Assertions.assertTrue(!Strings.isNullOrEmpty(contract.getCarrierReferenceNumber()));
        Assertions.assertEquals(contract.getCarrierReferenceNumber(), "BookingNumberTest");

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
        Assertions.assertNotNull(bookingDetail);
        Contract contract = bookingDetail.getPayload();

        Assertions.assertNotNull(contract);
        Assertions.assertEquals(contract.getClass(), SOBookingRequestContract.class);
        Assertions.assertEquals(contract.getBookingStateValue(), BookingState.REQUEST);
        Assertions.assertEquals(contract.getCarrierReferenceNumber(), "TestCarrierReferenceId");
        Assertions.assertEquals(contract.getShipmentId(), "TestShipmentId");
        Assertions.assertEquals(((BookingRequestContract) contract).getCustomerChangeSummary().get(0), "Test Customer Change Summary");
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
        Assertions.assertNotNull(bookingDetail);
        Contract contract = bookingDetail.getPayload();

        BookingSupplementDetails supplementDetails = BookingSupplementDetails.builder()
                .carrierReferenceNumber("SObn_ananya_CRN4")
                .shipmentId("TestShipmentId")
                .build();
        when(bookingSupplementDao.getBookingSupplementDetails(any())).thenReturn(supplementDetails);

        Assertions.assertNotNull(contract);
        Assertions.assertEquals(contract.getClass(), SOBookingRequestContract.class);
        Assertions.assertEquals(contract.getBookingStateValue(), BookingState.REQUEST);
        Assertions.assertEquals(contract.getCarrierReferenceNumber(), "SObn_ananya_CRN4");
        Assertions.assertEquals(((BookingRequestContract) contract).getRoutingInstructions().get(0), "ROUTING INSTRUCTIONS");
        verify(bookingSupplementDao, times(1)).getBookingSupplementDetails(any());
        verify(enrichmentService, times(1)).getEnrichedAttributes(any());
        verifyNoMoreInteractions(bookingSupplementDao, bookingLocator, enrichmentService);
    }


    @Test
    public void testSORequestFull() throws Exception {

        String harmPayload = TestSupport.getResourceAsString("so_harm_payload.xml");

        CMessageContext context = new CMessageContext();
        context.setDataFeedSubType(NDataFeedSubType.SO_CUSTOMER);
        context.setTransactionId(new BigDecimal(12345881));
        context.setPayload(harmPayload);


        BookingSupplementDetails supplementDetails = BookingSupplementDetails.builder()
                .carrierReferenceNumber("SObn_ananya_CRN4")
                .shipmentId("TestShipmentId")
                .build();
        //when(requestAmendTransformer.getBookingMessage(any())).thenCallRealMethod();book
        when(bookingSupplementDao.getBookingSupplementDetails(any())).thenReturn(supplementDetails);
        when(bookingFeedDao.getBookingDetailsForPartnerPayLoad(any())).thenReturn(new CBookingVO(NDataFeedSubType.SO_CUSTOMER));
        //doCallRealMethod().when(bookingService).processBookingMessage(any());

        BookingFeedHandler bkfh = new BookingFeedHandler(bookingFeedService,bookingService);

        bkfh.processMessage(context);

        /*Assertions.assertNotNull(contract);
        Assertions.assertEquals(contract.getClass(), SOBookingRequestContract.class);
        Assertions.assertEquals(contract.getBookingStateValue(), BookingState.REQUEST);
        Assertions.assertEquals(contract.getCarrierReferenceNumber(), "SObn_ananya_CRN4");
        Assertions.assertEquals(((BookingRequestContract) contract).getRoutingInstructions().get(0), "ROUTING INSTRUCTIONS");
       */ verify(bookingSupplementDao, times(1)).getBookingSupplementDetails(any());
        verify(enrichmentService, times(1)).getEnrichedAttributes(any());
        verifyNoMoreInteractions(bookingSupplementDao, bookingLocator, enrichmentService);
    }



}
