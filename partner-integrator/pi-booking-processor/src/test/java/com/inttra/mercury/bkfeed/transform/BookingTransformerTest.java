package com.inttra.mercury.bkfeed.transform;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.bkfeed.TestSupport;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBRPartInt;
import com.inttra.mercury.common.util.XmlSupport;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import static org.mockito.Mockito.mock;

public class BookingTransformerTest {

    public static ObjectMapper objectMapper;
    private EnrichmentService enrichmentService;

    @Before
    public void setUp() {
        objectMapper = new ObjectMapper();
        enrichmentService = mock(EnrichmentService.class);
    }

    @Test
    public void getContractTransformer_RequestAmendContract() throws Exception {

        ExportBRPartInt exportBRPartInt = XmlSupport.getAsObject(TestSupport.getResourceAsString("booking_request_partner_message.xml"), ExportBRPartInt.class);
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CUSTOMER);
        bookingVO.setPartnerObj(exportBRPartInt);
        BookingTransformer bookingTransformer = new BookingTransformer(enrichmentService);
        ContractTransformer contractTransformer = bookingTransformer.getContractTransformer(bookingVO);

        Assert.assertNotNull(contractTransformer);
        BookingDetail bookingDetail =  contractTransformer.getBookingMessage();
        Contract contract = bookingDetail.getPayload();

        Assert.assertNotNull(contract);
        Assert.assertEquals(contract.getClass(), BookingRequestContract.class);
        Assert.assertEquals(contract.getBookingStateValue(), BookingState.REQUEST);

        //System.out.println(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(bookingDetail));


    }
}