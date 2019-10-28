package com.inttra.mercury.bkfeed.transform;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.bkfeed.TestSupport;
import com.inttra.mercury.bkfeed.dao.BookingLocator;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.bkws.validate.v1.ValidateAdditionalSync;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBRPartInt;
import com.inttra.mercury.common.util.XmlSupport;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class RequestAmendTransformerTest {

    public static ObjectMapper objectMapper;
    private EnrichmentService enrichmentService;
    private BookingLocator bookingLocator;

    @Before
    public void setUp() {
        objectMapper = new ObjectMapper();
        enrichmentService = mock(EnrichmentService.class);
        bookingLocator = mock(BookingLocator.class);
    }

    @Test
    public void requestAmendTransformerTest() throws Exception {

        ExportBRPartInt exportBRPartInt = XmlSupport.getAsObject(TestSupport.getResourceAsString("booking_request_partner_message.xml"), ExportBRPartInt.class);
        ValidateAdditionalSync harmObj = mock(ValidateAdditionalSync.class);
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartnerObj(exportBRPartInt);
        bookingVO.setHarmObj(harmObj);

        RequestAmendContractTransformer transformer = new RequestAmendContractTransformer(enrichmentService, bookingLocator);
        BookingDetail bookingDetail = transformer.getBookingMessage(bookingVO);
        Assert.assertNotNull(bookingDetail);
        Contract contract = bookingDetail.getPayload();

        Assert.assertNotNull(contract);
        Assert.assertEquals(contract.getClass(), BookingRequestContract.class);
        Assert.assertEquals(contract.getBookingStateValue(), BookingState.REQUEST);
    }

    @Test
    public void requestAmendTransformerTestForAmend() throws Exception {

        ExportBRPartInt exportBRPartInt = XmlSupport.getAsObject(TestSupport.getResourceAsString("booking_amend_partner_message.xml"), ExportBRPartInt.class);
        ValidateAdditionalSync harmObj = mock(ValidateAdditionalSync.class);
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartnerObj(exportBRPartInt);
        bookingVO.setHarmObj(harmObj);

        Booking booking = mock(Booking.class);
        String bookingId = "BOOKINGID";
        when(booking.getBookingId()).thenReturn(bookingId);
        when(bookingLocator.findByInttraReferenceNumber(anyString())).thenReturn(booking);
        RequestAmendContractTransformer transformer = new RequestAmendContractTransformer(enrichmentService, bookingLocator);
        BookingDetail bookingDetail = transformer.getBookingMessage(bookingVO);
        Assert.assertNotNull(bookingDetail);
        Contract contract = bookingDetail.getPayload();

        Assert.assertNotNull(contract);
        Assert.assertEquals(contract.getClass(), BookingRequestContract.class);
        Assert.assertEquals(contract.getBookingStateValue(), BookingState.AMEND);
        Assert.assertEquals(bookingId, bookingDetail.getBookingId());
    }
}
