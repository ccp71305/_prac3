package com.inttra.mercury.bkfeed.transform;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.net.URI;
import java.nio.file.Paths;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import com.inttra.mercury.bkfeed.dao.BookingFeedDao;
import com.inttra.mercury.bkfeed.dao.BookingLocator;
import com.inttra.mercury.bkfeed.dao.BookingSupplementDao;
import com.inttra.mercury.bkfeed.handler.impl.BookingFeedHandler;
import com.inttra.mercury.bkfeed.service.BookingFeedService;
import com.inttra.mercury.bkfeed.service.BookingService;
import com.inttra.mercury.bkfeed.vo.BookingSupplementDetails;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.validate.v1.ValidateAdditionalSync;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBCPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCSplitDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCSplitReasonTypeValues;
import com.inttra.mercury.common.util.CMessageContext;

public class ConfirmPendingTransformerTest {

    private EnrichmentService enrichmentService;
    private BookingLocator bookingLocator;
    private BookingSupplementDao bookingSupplementDao;
    @Mock
    private BookingFeedDao dao;

    @Mock
    private BookingService bookingService;

    @BeforeEach
    public void setUp() {
        enrichmentService = mock(EnrichmentService.class);
        bookingLocator = mock(BookingLocator.class);
        bookingSupplementDao = mock(BookingSupplementDao.class);
        bookingService = mock(BookingService.class);
        dao = mock(BookingFeedDao.class);
    }

    @Test
    public void confirmPendingTransformerTest() throws Exception {
        CMessageContext messageContext = new CMessageContext();
        messageContext.setPayload(getFileContents("Confirm.xml"));
        messageContext.setTransactionId(new BigDecimal("1"));
        messageContext.setDataFeedSubType(NDataFeedSubType.resolve("BOOKING_CARRIER"));
        (new BookingFeedHandler(new BookingFeedService(dao), bookingService)).processMessage(messageContext);
        ExportBCPartInt exportBCPartInt = (ExportBCPartInt) messageContext.getPartnerObject();

        PIBCSplitDetailsType splitDetailsType = new PIBCSplitDetailsType();
        splitDetailsType.setSplitDescription("Test Split Description");
        splitDetailsType.setSplitSpecifics("Test Split Specifics");
        splitDetailsType.setSplitIndicator(IndicatorTypeValues.TRUE);
        splitDetailsType.setParentInttraReference("12345");
        PIBCSplitReasonTypeValues splitReasonTypeValues = PIBCSplitReasonTypeValues.CONTAINERS_ROLLED;
        splitDetailsType.getSplitReason().add(splitReasonTypeValues);
        exportBCPartInt.getTransactions().getTransaction().getContent().getProperties().setBCSplitDetails(splitDetailsType);

        ValidateAdditionalSync harmObj = mock(ValidateAdditionalSync.class);
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartnerObj(exportBCPartInt);
        bookingVO.setHarmObj(harmObj);
        BookingSupplementDetails supplementDetails = BookingSupplementDetails.builder()
                .carrierReferenceNumber("TestCarrierReferenceId")
                .shipmentId("TestShipmentId")
                .build();
        when(bookingSupplementDao.getBookingSupplementDetails(any())).thenReturn(supplementDetails);

        ConfirmPendingContractTransformer transformer = new ConfirmPendingContractTransformer(enrichmentService, bookingLocator, bookingSupplementDao);
        BookingDetail bookingDetail = transformer.getBookingMessage(bookingVO);
        Assertions.assertNotNull(bookingDetail);
        Assertions.assertEquals("12345", bookingDetail.getOriginalInttraReferenceNumber());
        Contract contract = bookingDetail.getPayload();

        Assertions.assertNotNull(contract);
        Assertions.assertEquals(contract.getClass(), ConfirmPendingMessage.class);
        Assertions.assertEquals(contract.getBookingStateValue(), BookingState.CONFIRM);
        Assertions.assertTrue(((ConfirmPendingMessage) contract).getGeneralComments().get(0).length()==2877);
        Assertions.assertEquals(((ConfirmPendingMessage) contract).getSplitDetails().getComments(), "Test Split Specifics");
        Assertions.assertTrue(((ConfirmPendingMessage) contract).getSplitDetails().getSplitReason().size()==1);
        Assertions.assertEquals(((ConfirmPendingMessage) contract).getSplitDetails().getDescription(), "Test Split Description");
        Assertions.assertEquals(contract.getCarrierReferenceNumber(), "BCTESTCUTOFF");
        Assertions.assertEquals(contract.getShipmentId(), "TestShipmentId");
        verify(bookingSupplementDao, times(1)).getBookingSupplementDetails(any());
        verify(enrichmentService, times(1)).getEnrichedAttributes(any());
    }

    private String getFileContents(String fileName) throws Exception {
        URI fileLocation = this.getClass().getClassLoader().getResource(fileName).toURI();
        return java.nio.file.Files.lines(Paths.get(fileLocation)).collect(
                Collectors.joining());
    }
}
